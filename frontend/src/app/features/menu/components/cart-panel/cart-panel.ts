import { Component, inject, input, model, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { I18nService } from '../../../../core/i18n/i18n.service';
import { CartStore } from '../../services/cart.store';

/** Hoja inferior con el resumen del pedido antes de enviarlo. */
@Component({
  selector: 'app-cart-panel',
  imports: [FormsModule],
  templateUrl: './cart-panel.html',
  styleUrl: './cart-panel.scss',
})
export class CartPanel {
  protected readonly cart = inject(CartStore);
  protected readonly i18n = inject(I18nService);

  readonly tableName = input.required<string>();
  readonly sending = input(false);
  readonly notes = model('');

  readonly close = output<void>();
  readonly submit = output<void>();
}
