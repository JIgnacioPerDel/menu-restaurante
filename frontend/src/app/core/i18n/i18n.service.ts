import { Injectable, computed, inject, signal } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { ApiError } from '../models/api-error';
import { Allergen } from '../models/menu';
import { OrderStatus } from '../models/order';
import { SettingsService } from '../settings/settings.service';
import { INTL_LOCALES, Lang, MESSAGES, MessageKey } from './messages';

const STORAGE_KEY = 'menu.lang';
const BASE: Lang = 'es';

/**
 * Idioma de las pantallas del cliente. Orden para elegirlo: ?lang= en la URL, lo que el cliente eligió
 * la última vez, el idioma del móvil y, si ninguno está disponible, español.
 */
@Injectable({ providedIn: 'root' })
export class I18nService {
  private readonly document = inject(DOCUMENT);
  private readonly settings = inject(SettingsService);
  private readonly _lang = signal<Lang>(BASE);

  readonly lang = this._lang.asReadonly();
  /** Idiomas que ofrece este restaurante (configurados en el backend). */
  readonly languages = computed(() =>
    this.settings.settings().languages.filter((l): l is Lang => l in MESSAGES),
  );

  private readonly messages = computed(() => MESSAGES[this._lang()]);
  private readonly priceFormat = computed(
    () => new Intl.NumberFormat(INTL_LOCALES[this._lang()], { style: 'currency', currency: 'EUR' }),
  );
  private readonly timeFormat = computed(
    () => new Intl.DateTimeFormat(INTL_LOCALES[this._lang()], { hour: '2-digit', minute: '2-digit' }),
  );

  /** Elige el idioma inicial. Lo llama el layout público al montarse. */
  init(): void {
    const view = this.document.defaultView;
    const candidates = [
      new URLSearchParams(view?.location.search ?? '').get('lang'),
      this.readStored(),
      ...(view?.navigator.languages ?? []),
    ];
    const available = this.languages();
    const match = candidates
      .map((c) => c?.toLowerCase().split('-')[0])
      .find((c): c is Lang => !!c && (available as string[]).includes(c));
    this.apply(match ?? BASE);
  }

  /** Cambia de idioma porque el cliente lo ha elegido: se recuerda para la próxima vez. */
  use(lang: Lang): void {
    this.apply(lang);
    try {
      localStorage.setItem(STORAGE_KEY, lang);
    } catch {
      // Sin almacenamiento solo dura esta visita
    }
  }

  /** Vuelve al español (al salir de las pantallas del cliente; el panel solo está en español). */
  reset(): void {
    this._lang.set(BASE);
    this.document.documentElement.lang = BASE;
  }

  /** Texto traducido. Los {parámetros} se sustituyen por los valores de params. */
  t(key: MessageKey, params?: Record<string, string | number>): string {
    let value: unknown = this.messages();
    for (const part of key.split('.')) {
      value = (value as Record<string, unknown>)?.[part];
    }
    let text = typeof value === 'string' ? value : key;
    for (const [name, param] of Object.entries(params ?? {})) {
      text = text.replaceAll(`{${name}}`, String(param));
    }
    return text;
  }

  allergen(allergen: Allergen): string {
    return this.messages().allergens[allergen];
  }

  orderStatus(status: OrderStatus): string {
    return this.messages().status[status];
  }

  /**
   * Nombre de la mesa para el cliente. Los nombres los pone el restaurante; los del tipo «Mesa 3» se
   * traducen («Table 3»), y cualquier otro («Terraza», «Barra») se deja tal cual.
   */
  tableName(name: string): string {
    const match = /^mesa\s+(\d+)$/i.exec(name.trim());
    return match ? this.t('table.name', { n: match[1] }) : name;
  }

  price(value: number): string {
    return this.priceFormat().format(value);
  }

  time(isoDate: string): string {
    return this.timeFormat().format(new Date(isoDate));
  }

  /**
   * Mensaje de error para el cliente. Los mensajes del backend están en español, así que en otros
   * idiomas se usa un texto genérico.
   */
  errorMessage(error: ApiError): string {
    if (error.status === 0) {
      return this.t('errors.offline');
    }
    if (error.status === 422) {
      return this.t('errors.unavailable');
    }
    return this._lang() === BASE && error.message ? error.message : this.t('errors.generic');
  }

  private apply(lang: Lang): void {
    this._lang.set(lang);
    this.document.documentElement.lang = lang;
  }

  private readStored(): string | null {
    try {
      return localStorage.getItem(STORAGE_KEY);
    } catch {
      return null;
    }
  }
}
