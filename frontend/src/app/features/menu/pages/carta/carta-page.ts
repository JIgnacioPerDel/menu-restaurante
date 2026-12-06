import { Component, effect, inject, signal, untracked } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { I18nService } from '../../../../core/i18n/i18n.service';
import { ApiError } from '../../../../core/models/api-error';
import { MenuCategory } from '../../../../core/models/menu';
import { SettingsService } from '../../../../core/settings/settings.service';
import { ErrorMessage } from '../../../../shared/components/error-message/error-message';
import { MenuView } from '../../components/menu-view/menu-view';
import { PublicApiService } from '../../services/public-api.service';

/** Carta de solo lectura, sin mesa (RF-04). Se vuelve a pedir al cambiar de idioma. */
@Component({
  selector: 'app-carta-page',
  imports: [MenuView, ErrorMessage],
  template: `
    <h1 class="page-title">{{ i18n.t('carta.title') }}</h1>
    <p class="muted intro">{{ i18n.t('carta.intro') }}</p>
    <app-error-message [message]="error()" />
    @if (loading()) {
      <p class="muted">{{ i18n.t('carta.loading') }}</p>
    } @else {
      <app-menu-view [categories]="menu()" />
    }
  `,
  styles: `
    .intro {
      margin-top: -0.5rem;
    }
  `,
})
export class CartaPage {
  private readonly api = inject(PublicApiService);
  private readonly title = inject(Title);
  private readonly settings = inject(SettingsService).settings;
  protected readonly i18n = inject(I18nService);

  protected readonly menu = signal<MenuCategory[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      const lang = this.i18n.lang();
      this.title.setTitle(`${this.i18n.t('carta.docTitle')} · ${this.settings().name}`);
      untracked(() => this.load(lang));
    });
  }

  private load(lang: string): void {
    this.error.set(null);
    this.api.getMenu(lang).subscribe({
      next: (menu) => {
        this.menu.set(menu);
        this.loading.set(false);
      },
      error: (err: ApiError) => {
        this.error.set(this.i18n.errorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
