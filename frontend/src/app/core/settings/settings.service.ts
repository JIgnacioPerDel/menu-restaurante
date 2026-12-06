import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';

/** Ajustes públicos del restaurante (nombre, tema, idiomas). Vienen de app.restaurant.* en el backend. */
export interface RestaurantSettings {
  name: string;
  /** "default" (neutro) o "la-tea" (mantel de papel) */
  theme: string;
  /** Muestra el aviso de proyecto de demostración */
  demo: boolean;
  languages: string[];
}

export const DEFAULT_SETTINGS: RestaurantSettings = {
  name: 'Menú Restaurante',
  theme: 'default',
  demo: false,
  languages: ['es'],
};

@Injectable({ providedIn: 'root' })
export class SettingsService {
  private readonly http = inject(HttpClient);
  private readonly _settings = signal<RestaurantSettings>(DEFAULT_SETTINGS);

  readonly settings = this._settings.asReadonly();

  /** Se llama una vez al arrancar. Si falla, la app sigue con los ajustes por defecto. */
  async load(): Promise<void> {
    try {
      const settings = await firstValueFrom(
        this.http.get<RestaurantSettings>(`${environment.apiUrl}/public/settings`),
      );
      this._settings.set({ ...DEFAULT_SETTINGS, ...settings });
    } catch {
      // Sin backend la carta mostrará su propio error; aquí basta con los valores por defecto
    }
  }
}
