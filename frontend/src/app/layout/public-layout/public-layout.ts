import { Component, DOCUMENT, OnDestroy, effect, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { I18nService } from '../../core/i18n/i18n.service';
import { LANGUAGE_NAMES, Lang } from '../../core/i18n/messages';
import { SettingsService } from '../../core/settings/settings.service';

/**
 * Marco de las pantallas del cliente: nombre del restaurante, selector de idioma y aviso de demo.
 * Aplica el tema configurado (data-theme en <html>) solo mientras el cliente está aquí: el panel no lo usa.
 */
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

  constructor() {
    this.i18n.init();
    effect(() => {
      this.document.documentElement.dataset['theme'] = this.settings().theme;
    });
  }

  protected choose(lang: Lang): void {
    this.i18n.use(lang);
  }

  ngOnDestroy(): void {
    delete this.document.documentElement.dataset['theme'];
    this.i18n.reset();
  }
}
