import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { RestaurantSettings, SettingsService } from '../settings/settings.service';
import { I18nService } from './i18n.service';

describe('I18nService', () => {
  const settings = signal<RestaurantSettings>({
    name: 'La Tea',
    theme: 'la-tea',
    demo: true,
    languages: ['es', 'en', 'de'],
  });
  let i18n: I18nService;

  beforeEach(() => {
    localStorage.clear();
    history.replaceState(null, '', '/');
    TestBed.configureTestingModule({
      providers: [{ provide: SettingsService, useValue: { settings } }],
    });
    i18n = TestBed.inject(I18nService);
  });

  it('translates keys and replaces parameters', () => {
    i18n.use('en');
    expect(i18n.t('cart.title', { table: 'Mesa 1' })).toBe('Your order · Mesa 1');
    expect(i18n.allergen('MILK')).toBe('Milk');
    expect(i18n.orderStatus('READY')).toBe('Ready');
  });

  it('takes the language from the URL first', () => {
    localStorage.setItem('menu.lang', 'en');
    history.replaceState(null, '', '/carta?lang=de');

    i18n.init();

    expect(i18n.lang()).toBe('de');
    expect(document.documentElement.lang).toBe('de');
  });

  it('remembers the language the customer chose', () => {
    i18n.use('de');
    i18n.init();
    expect(i18n.lang()).toBe('de');
  });

  it('ignores languages the restaurant does not offer', () => {
    history.replaceState(null, '', '/carta?lang=fr');
    i18n.init();
    // fr no está en los idiomas del restaurante: se pasa al idioma del navegador (en-US en jsdom)
    expect(i18n.lang()).toBe('en');
  });

  it('translates "Mesa N" table names and leaves other names as they are', () => {
    i18n.use('de');
    expect(i18n.tableName('Mesa 4')).toBe('Tisch 4');
    expect(i18n.tableName('mesa  12 ')).toBe('Tisch 12');
    expect(i18n.tableName('Terraza 2')).toBe('Terraza 2');
    expect(i18n.tableName('Mesa de la ventana')).toBe('Mesa de la ventana');
  });

  it('formats prices for each language', () => {
    i18n.use('en');
    expect(i18n.price(4.5)).toBe('€4.50');
    i18n.use('de');
    expect(i18n.price(4.5).replace(/\s/g, ' ')).toBe('4,50 €');
  });

  it('shows backend messages only in Spanish', () => {
    const conflict = { status: 409, message: 'Mensaje del servidor', fieldErrors: {} };
    i18n.reset();
    expect(i18n.errorMessage(conflict)).toBe('Mensaje del servidor');

    i18n.use('en');
    expect(i18n.errorMessage(conflict)).toBe(i18n.t('errors.generic'));
    expect(i18n.errorMessage({ ...conflict, status: 0 })).toBe(i18n.t('errors.offline'));
    expect(i18n.errorMessage({ ...conflict, status: 422 })).toBe(i18n.t('errors.unavailable'));
  });
});
