import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { DEFAULT_SETTINGS, SettingsService } from './settings.service';

describe('SettingsService', () => {
  let service: SettingsService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(SettingsService);
    http = TestBed.inject(HttpTestingController);
  });

  it('loads the restaurant settings', async () => {
    const loading = service.load();
    http.expectOne('/api/public/settings').flush({
      name: 'La Tea',
      theme: 'la-tea',
      demo: true,
      languages: ['es', 'en'],
    });
    await loading;

    expect(service.settings().name).toBe('La Tea');
    expect(service.settings().languages).toEqual(['es', 'en']);
  });

  it('keeps the defaults when the backend is not reachable', async () => {
    const loading = service.load();
    http.expectOne('/api/public/settings').error(new ProgressEvent('error'));
    await loading;

    expect(service.settings()).toEqual(DEFAULT_SETTINGS);
  });
});
