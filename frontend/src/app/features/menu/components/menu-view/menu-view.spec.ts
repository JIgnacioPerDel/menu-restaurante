import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { Dish } from '../../../../core/models/menu';
import { SettingsService } from '../../../../core/settings/settings.service';
import { MenuView } from './menu-view';

const dish = (id: number, name: string, available: boolean): Dish => ({
  id,
  categoryId: 1,
  name,
  description: null,
  price: 4.5,
  available,
  allergens: [],
  position: id,
});

describe('MenuView', () => {
  it('shows sold-out dishes without the add button', async () => {
    TestBed.configureTestingModule({
      imports: [MenuView],
      providers: [
        {
          provide: SettingsService,
          useValue: { settings: signal({ name: 'La Tea', theme: 'default', demo: false, languages: ['es'] }) },
        },
      ],
    });
    const fixture = TestBed.createComponent(MenuView);
    fixture.componentRef.setInput('categories', [
      { id: 1, name: 'Postres', dishes: [dish(1, 'Quesillo', true), dish(2, 'Frangollo', false)] },
    ]);
    fixture.componentRef.setInput('canOrder', true);
    await fixture.whenStable();

    const items = fixture.nativeElement.querySelectorAll('.dish') as NodeListOf<HTMLElement>;
    expect(items[0].querySelector('.add-btn')?.getAttribute('aria-label')).toBe('Añadir: Quesillo');
    expect(items[1].classList).toContain('sold-out');
    expect(items[1].querySelector('.add-btn')).toBeNull();
    expect(items[1].querySelector('.sold-out-tag')?.textContent?.trim()).toBe('Agotado');
  });
});
