import { Component, DestroyRef, OnInit, computed, effect, inject, input, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { EMPTY, forkJoin, skip, switchMap, timer } from 'rxjs';
import { I18nService } from '../../../../core/i18n/i18n.service';
import { ApiError } from '../../../../core/models/api-error';
import { Dish, MenuCategory } from '../../../../core/models/menu';
import { Order } from '../../../../core/models/order';
import { PublicTable, ServiceCallType } from '../../../../core/models/table';
import { SettingsService } from '../../../../core/settings/settings.service';
import { ErrorMessage } from '../../../../shared/components/error-message/error-message';
import { CartPanel } from '../../components/cart-panel/cart-panel';
import { MenuView } from '../../components/menu-view/menu-view';
import { CartStore } from '../../services/cart.store';
import { MyOrdersStore } from '../../services/my-orders.store';
import { PublicApiService } from '../../services/public-api.service';

const ORDERS_REFRESH_MS = 10_000;

/** Página que abre el QR de la mesa: carta + carrito + seguimiento de pedidos. */
@Component({
  selector: 'app-table-page',
  imports: [MenuView, CartPanel, ErrorMessage],
  providers: [CartStore],
  templateUrl: './table-page.html',
  styleUrl: './table-page.scss',
})
export class TablePage implements OnInit {
  private readonly api = inject(PublicApiService);
  private readonly myOrders = inject(MyOrdersStore);
  private readonly destroyRef = inject(DestroyRef);
  private readonly title = inject(Title);
  private readonly settings = inject(SettingsService).settings;
  protected readonly cart = inject(CartStore);
  protected readonly i18n = inject(I18nService);

  /** Token de la mesa, viene de la ruta /mesa/:token */
  readonly token = input.required<string>();

  protected readonly table = signal<PublicTable | null>(null);
  protected readonly menu = signal<MenuCategory[]>([]);
  protected readonly orders = signal<Order[]>([]);
  protected readonly state = signal<'loading' | 'ready' | 'not-found'>('loading');
  protected readonly error = signal<string | null>(null);
  protected readonly cartOpen = signal(false);
  protected readonly sending = signal(false);
  protected readonly notes = signal('');
  protected readonly justSent = signal<Order | null>(null);
  private readonly orderIds = signal<number[]>([]);
  /** Avisos (camarero, cuenta) que el personal todavía no ha atendido */
  protected readonly pendingCalls = signal<ServiceCallType[]>([]);
  protected readonly calling = signal<ServiceCallType | null>(null);

  protected readonly canOrder = computed(() => this.table()?.active ?? false);
  protected readonly quantityOf = (dishId: number) => this.cart.quantityOf(dishId);
  protected readonly callTypes = [
    { type: 'WAITER', label: 'table.callWaiter', done: 'table.waiterCalled' },
    { type: 'BILL', label: 'table.askBill', done: 'table.billAsked' },
  ] as const;

  constructor() {
    effect(() => {
      this.title.setTitle(`${this.i18n.t('table.docTitle')} · ${this.settings().name}`);
    });
    // Al cambiar de idioma se vuelve a pedir la carta; el carrito se conserva y toma los nombres nuevos
    toObservable(this.i18n.lang)
      .pipe(
        skip(1),
        switchMap((lang) => this.api.getMenu(lang)),
        takeUntilDestroyed(),
      )
      .subscribe({ next: (menu) => this.setMenu(menu), error: () => undefined });
  }

  ngOnInit(): void {
    this.orderIds.set(this.myOrders.getIds(this.token()));

    forkJoin({ table: this.api.getTable(this.token()), menu: this.api.getMenu(this.i18n.lang()) }).subscribe({
      next: ({ table, menu }) => {
        this.table.set(table);
        this.setMenu(menu);
        this.state.set('ready');
        this.pollOrders();
        this.pollCalls();
      },
      error: (err: ApiError) => {
        if (err.status === 404) {
          this.state.set('not-found');
        } else {
          this.error.set(this.i18n.errorMessage(err));
          this.state.set('ready');
        }
      },
    });
  }

  protected callStaff(type: ServiceCallType): void {
    if (this.calling() || this.pendingCalls().includes(type)) {
      return;
    }
    this.calling.set(type);
    this.error.set(null);
    this.api.callStaff(this.token(), type).subscribe({
      next: () => {
        this.calling.set(null);
        this.pendingCalls.update((calls) => [...calls, type]);
      },
      error: (err: ApiError) => {
        this.calling.set(null);
        this.error.set(this.i18n.errorMessage(err));
      },
    });
  }

  protected decrease(dish: Dish): void {
    this.cart.setQuantity(dish.id, this.cart.quantityOf(dish.id) - 1);
  }

  protected sendOrder(): void {
    if (!this.cart.lines().length || this.sending()) {
      return;
    }
    this.sending.set(true);
    this.error.set(null);

    const request = {
      lines: this.cart.lines().map((line) => ({
        dishId: line.dish.id,
        quantity: line.quantity,
        notes: line.notes.trim() || null,
      })),
      notes: this.notes().trim() || null,
    };

    this.api.createOrder(this.token(), request).subscribe({
      next: (order) => {
        this.myOrders.add(this.token(), order.id);
        this.orderIds.set(this.myOrders.getIds(this.token()));
        this.orders.update((orders) => [order, ...orders]);
        this.cart.clear();
        this.notes.set('');
        this.cartOpen.set(false);
        this.sending.set(false);
        this.justSent.set(order);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (err: ApiError) => {
        this.sending.set(false);
        this.error.set(this.i18n.errorMessage(err));
        this.cartOpen.set(false);
        // Si un plato se ha agotado mientras tanto, recargamos la carta y el carrito se ajusta solo
        if (err.status === 422) {
          this.api.getMenu(this.i18n.lang()).subscribe((menu) => this.setMenu(menu));
        }
      },
    });
  }

  private setMenu(menu: MenuCategory[]): void {
    this.menu.set(menu);
    // Los agotados salen en la carta pero no en el carrito
    this.cart.init(
      this.token(),
      menu.flatMap((category) => category.dishes).filter((dish) => dish.available),
    );
  }

  /** Cuando el personal atiende un aviso, el botón vuelve a estar disponible. */
  private pollCalls(): void {
    timer(0, ORDERS_REFRESH_MS)
      .pipe(
        switchMap(() => this.api.getCalls(this.token())),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({ next: (calls) => this.pendingCalls.set(calls), error: () => undefined });
  }

  /** Actualiza el estado de los pedidos de este dispositivo cada pocos segundos (RF-09). */
  private pollOrders(): void {
    timer(0, ORDERS_REFRESH_MS)
      .pipe(
        switchMap(() => {
          const ids = this.orderIds();
          return ids.length ? this.api.getOrders(this.token(), ids) : EMPTY;
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({ next: (orders) => this.orders.set(orders), error: () => undefined });
  }
}
