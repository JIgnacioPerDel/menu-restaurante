import { Component, DOCUMENT, OnDestroy, effect, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { I18nService } from '../../core/i18n/i18n.service';
import { LANGUAGE_NAMES, Lang } from '../../core/i18n/messages';
import { SettingsService } from '../../core/settings/settings.service';

/**
 * Marco de las pantallas del cliente: nombre del restaurante, selector de idioma y aviso de demo.
 * Aplica el tema configurado (data-theme en <html>) solo mientras el cliente está aquí: el panel no lo usa.
 */
/** Color de la barra del navegador en el móvil para cada tema (el de index.html es el del panel). */
const THEME_COLORS: Record<string, string> = {
  default: '#faf7f2',
  'la-tea': '#d2b08a',
};

@Component({
  selector: 'app-public-layout',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './public-layout.html',
  styleUrl: './public-layout.scss',
})
export class PublicLayout implements OnDestroy {
  private readonly document = inject(DOCUMENT);
  protected readonly i18n = inject(I18nService);
  protected readonly settings = inject(SettingsService).settings;
  protected readonly languageNames = LANGUAGE_NAMES;

  private readonly themeColorMeta = this.document.querySelector<HTMLMetaElement>('meta[name="theme-color"]');
  private readonly adminThemeColor = this.themeColorMeta?.content ?? null;

  constructor() {
    this.i18n.init();
    effect(() => {
      const theme = this.settings().theme;
      this.document.documentElement.dataset['theme'] = theme;
      this.themeColorMeta?.setAttribute('content', THEME_COLORS[theme] ?? THEME_COLORS['default']);
    });
  }

  protected choose(lang: Lang): void {
    this.i18n.use(lang);
  }

  ngOnDestroy(): void {
    delete this.document.documentElement.dataset['theme'];
    if (this.adminThemeColor) {
      this.themeColorMeta?.setAttribute('content', this.adminThemeColor);
    }
    this.i18n.reset();
  }
}
