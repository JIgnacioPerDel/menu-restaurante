export type Allergen =
  | 'GLUTEN' | 'CRUSTACEANS' | 'EGGS' | 'FISH' | 'PEANUTS' | 'SOY' | 'MILK'
  | 'NUTS' | 'CELERY' | 'MUSTARD' | 'SESAME' | 'SULPHITES' | 'LUPIN' | 'MOLLUSCS';

/** Nombre y descripción en otro idioma. Vacíos = se muestra el texto en español. */
export interface DishTranslation {
  name: string | null;
  description: string | null;
}

/** Idiomas en los que se pueden traducir los textos de la carta (el español es el base). */
export const TRANSLATION_LANGUAGES = ['en', 'fr', 'de'] as const;
export type TranslationLanguage = (typeof TRANSLATION_LANGUAGES)[number];

export interface Dish {
  id: number;
  categoryId: number;
  /** En la carta pública ya viene en el idioma pedido */
  name: string;
  description: string | null;
  price: number;
  /** false = agotado: se muestra en la carta pero no se puede pedir */
  available: boolean;
  allergens: Allergen[];
  /** Orden dentro de la categoría */
  position: number;
  /** Solo en el panel */
  translations?: Partial<Record<TranslationLanguage, DishTranslation>>;
}

export interface MenuCategory {
  id: number;
  name: string;
  dishes: Dish[];
}

export interface Category {
  id: number;
  name: string;
  position: number;
  translations: Partial<Record<TranslationLanguage, string>>;
}

/** Nombres en español para el panel. La carta del cliente usa los textos de core/i18n. */
export const ALLERGEN_LABELS: Record<Allergen, string> = {
  GLUTEN: 'Gluten',
  CRUSTACEANS: 'Crustáceos',
  EGGS: 'Huevo',
  FISH: 'Pescado',
  PEANUTS: 'Cacahuetes',
  SOY: 'Soja',
  MILK: 'Lácteos',
  NUTS: 'Frutos de cáscara',
  CELERY: 'Apio',
  MUSTARD: 'Mostaza',
  SESAME: 'Sésamo',
  SULPHITES: 'Sulfitos',
  LUPIN: 'Altramuces',
  MOLLUSCS: 'Moluscos',
};

export const ALLERGENS = Object.keys(ALLERGEN_LABELS) as Allergen[];
