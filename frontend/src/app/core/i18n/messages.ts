/**
 * Textos de las pantallas del cliente (carta y mesa) en los 4 idiomas.
 * El panel de administración solo está en español. Al añadir una clave, añádela en los 4 idiomas:
 * TypeScript avisa si falta alguna.
 */
const es = {
  layout: {
    demo: 'Proyecto de demostración',
    demoNote: 'Restaurante inventado: los pedidos no llegan a ninguna cocina real.',
    language: 'Idioma',
  },
  carta: {
    docTitle: 'Carta',
    title: 'Nuestra carta',
    intro: 'Para pedir desde el móvil, escanea el código QR de tu mesa.',
    loading: 'Cargando carta…',
  },
  menu: {
    categories: 'Categorías',
    allergens: 'Alérgenos',
    add: 'Añadir: {name}',
    addAnother: 'Añadir otro: {name}',
    removeOne: 'Quitar uno: {name}',
    empty: 'La carta todavía no tiene platos.',
  },
  table: {
    docTitle: 'Pedir en mesa',
    loading: 'Cargando tu mesa…',
    notFoundTitle: 'No encontramos esta mesa',
    notFoundText: 'Es posible que el código QR haya cambiado. Pide ayuda al personal o consulta la carta.',
    seeMenu: 'Ver la carta',
    intro: 'Elige tus platos y envía el pedido desde aquí.',
    inactive: 'Esta mesa no admite pedidos ahora mismo. Avisa al personal.',
    sent: '¡Pedido n.º {id} enviado!',
    sentText: 'La cocina ya lo tiene. Total: {total}',
    close: 'Cerrar',
    myOrders: 'Tus pedidos',
    viewOrder: 'Ver pedido',
  },
  cart: {
    title: 'Tu pedido · {table}',
    close: 'Cerrar',
    removeOne: 'Quitar uno',
    addOne: 'Añadir uno',
    lineNote: 'Nota (p. ej. sin cebolla)',
    kitchenNote: 'Nota para la cocina',
    kitchenNotePlaceholder: 'Alergias, preferencias…',
    total: 'Total',
    sending: 'Enviando…',
    send: 'Enviar pedido a cocina',
    payHint: 'Pagarás en el local al terminar.',
    empty: 'Todavía no has añadido nada.',
  },
  status: {
    PENDING: 'Pendiente',
    PREPARING: 'En preparación',
    READY: 'Listo',
    SERVED: 'Servido',
    CANCELLED: 'Cancelado',
  },
  allergens: {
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
  },
  errors: {
    offline: 'No se puede conectar. Revisa tu conexión e inténtalo otra vez.',
    unavailable: 'Algún plato de tu pedido se ha agotado. Hemos actualizado la carta: revisa el pedido.',
    generic: 'Algo ha fallado. Inténtalo otra vez o avisa al personal.',
  },
};

export type Messages = typeof es;

const en: Messages = {
  layout: {
    demo: 'Demo project',
    demoNote: 'A made-up restaurant: orders do not reach a real kitchen.',
    language: 'Language',
  },
  carta: {
    docTitle: 'Menu',
    title: 'Our menu',
    intro: 'To order from your phone, scan the QR code on your table.',
    loading: 'Loading the menu…',
  },
  menu: {
    categories: 'Sections',
    allergens: 'Allergens',
    add: 'Add: {name}',
    addAnother: 'Add one more: {name}',
    removeOne: 'Remove one: {name}',
    empty: 'There are no dishes on the menu yet.',
  },
  table: {
    docTitle: 'Order at your table',
    loading: 'Loading your table…',
    notFoundTitle: 'We can’t find this table',
    notFoundText: 'The QR code may have changed. Ask a member of staff or have a look at the menu.',
    seeMenu: 'See the menu',
    intro: 'Choose your dishes and send your order from here.',
    inactive: 'This table can’t take orders right now. Please ask a member of staff.',
    sent: 'Order no. {id} sent!',
    sentText: 'The kitchen has it. Total: {total}',
    close: 'Close',
    myOrders: 'Your orders',
    viewOrder: 'View order',
  },
  cart: {
    title: 'Your order · {table}',
    close: 'Close',
    removeOne: 'Remove one',
    addOne: 'Add one',
    lineNote: 'Note (e.g. no onion)',
    kitchenNote: 'Note for the kitchen',
    kitchenNotePlaceholder: 'Allergies, preferences…',
    total: 'Total',
    sending: 'Sending…',
    send: 'Send order to the kitchen',
    payHint: 'You pay at the restaurant when you finish.',
    empty: 'You haven’t added anything yet.',
  },
  status: {
    PENDING: 'Received',
    PREPARING: 'Being prepared',
    READY: 'Ready',
    SERVED: 'Served',
    CANCELLED: 'Cancelled',
  },
  allergens: {
    GLUTEN: 'Gluten',
    CRUSTACEANS: 'Crustaceans',
    EGGS: 'Egg',
    FISH: 'Fish',
    PEANUTS: 'Peanuts',
    SOY: 'Soy',
    MILK: 'Milk',
    NUTS: 'Tree nuts',
    CELERY: 'Celery',
    MUSTARD: 'Mustard',
    SESAME: 'Sesame',
    SULPHITES: 'Sulphites',
    LUPIN: 'Lupin',
    MOLLUSCS: 'Molluscs',
  },
  errors: {
    offline: 'Can’t connect. Check your connection and try again.',
    unavailable: 'A dish in your order has sold out. We’ve updated the menu: please check your order.',
    generic: 'Something went wrong. Try again or ask a member of staff.',
  },
};

const fr: Messages = {
  layout: {
    demo: 'Projet de démonstration',
    demoNote: 'Restaurant inventé : les commandes n’arrivent dans aucune vraie cuisine.',
    language: 'Langue',
  },
  carta: {
    docTitle: 'Carte',
    title: 'Notre carte',
    intro: 'Pour commander depuis votre téléphone, scannez le code QR de votre table.',
    loading: 'Chargement de la carte…',
  },
  menu: {
    categories: 'Rubriques',
    allergens: 'Allergènes',
    add: 'Ajouter : {name}',
    addAnother: 'En ajouter un : {name}',
    removeOne: 'En retirer un : {name}',
    empty: 'La carte n’a pas encore de plats.',
  },
  table: {
    docTitle: 'Commander à table',
    loading: 'Chargement de votre table…',
    notFoundTitle: 'Nous ne trouvons pas cette table',
    notFoundText: 'Le code QR a peut-être changé. Demandez au personnel ou consultez la carte.',
    seeMenu: 'Voir la carte',
    intro: 'Choisissez vos plats et envoyez votre commande d’ici.',
    inactive: 'Cette table ne prend pas de commandes pour le moment. Prévenez le personnel.',
    sent: 'Commande n° {id} envoyée !',
    sentText: 'La cuisine l’a reçue. Total : {total}',
    close: 'Fermer',
    myOrders: 'Vos commandes',
    viewOrder: 'Voir la commande',
  },
  cart: {
    title: 'Votre commande · {table}',
    close: 'Fermer',
    removeOne: 'En retirer un',
    addOne: 'En ajouter un',
    lineNote: 'Remarque (ex. sans oignon)',
    kitchenNote: 'Remarque pour la cuisine',
    kitchenNotePlaceholder: 'Allergies, préférences…',
    total: 'Total',
    sending: 'Envoi…',
    send: 'Envoyer la commande en cuisine',
    payHint: 'Vous payez sur place à la fin du repas.',
    empty: 'Vous n’avez encore rien ajouté.',
  },
  status: {
    PENDING: 'Reçue',
    PREPARING: 'En préparation',
    READY: 'Prête',
    SERVED: 'Servie',
    CANCELLED: 'Annulée',
  },
  allergens: {
    GLUTEN: 'Gluten',
    CRUSTACEANS: 'Crustacés',
    EGGS: 'Œuf',
    FISH: 'Poisson',
    PEANUTS: 'Arachides',
    SOY: 'Soja',
    MILK: 'Lait',
    NUTS: 'Fruits à coque',
    CELERY: 'Céleri',
    MUSTARD: 'Moutarde',
    SESAME: 'Sésame',
    SULPHITES: 'Sulfites',
    LUPIN: 'Lupin',
    MOLLUSCS: 'Mollusques',
  },
  errors: {
    offline: 'Connexion impossible. Vérifiez votre réseau et réessayez.',
    unavailable: 'Un plat de votre commande n’est plus disponible. La carte est à jour : vérifiez votre commande.',
    generic: 'Une erreur est survenue. Réessayez ou prévenez le personnel.',
  },
};

const de: Messages = {
  layout: {
    demo: 'Demoprojekt',
    demoNote: 'Erfundenes Lokal: Bestellungen gehen an keine echte Küche.',
    language: 'Sprache',
  },
  carta: {
    docTitle: 'Speisekarte',
    title: 'Unsere Speisekarte',
    intro: 'Um mit dem Handy zu bestellen, scanne den QR-Code auf deinem Tisch.',
    loading: 'Speisekarte wird geladen…',
  },
  menu: {
    categories: 'Rubriken',
    allergens: 'Allergene',
    add: 'Hinzufügen: {name}',
    addAnother: 'Noch eins: {name}',
    removeOne: 'Eins weniger: {name}',
    empty: 'Die Speisekarte hat noch keine Gerichte.',
  },
  table: {
    docTitle: 'Am Tisch bestellen',
    loading: 'Dein Tisch wird geladen…',
    notFoundTitle: 'Diesen Tisch finden wir nicht',
    notFoundText: 'Vielleicht hat sich der QR-Code geändert. Frag das Personal oder sieh dir die Speisekarte an.',
    seeMenu: 'Zur Speisekarte',
    intro: 'Wähle deine Gerichte und schick die Bestellung von hier ab.',
    inactive: 'An diesem Tisch kann gerade nicht bestellt werden. Bitte sag dem Personal Bescheid.',
    sent: 'Bestellung Nr. {id} gesendet!',
    sentText: 'Die Küche hat sie. Summe: {total}',
    close: 'Schließen',
    myOrders: 'Deine Bestellungen',
    viewOrder: 'Bestellung ansehen',
  },
  cart: {
    title: 'Deine Bestellung · {table}',
    close: 'Schließen',
    removeOne: 'Eins weniger',
    addOne: 'Eins mehr',
    lineNote: 'Hinweis (z. B. ohne Zwiebel)',
    kitchenNote: 'Hinweis für die Küche',
    kitchenNotePlaceholder: 'Allergien, Wünsche…',
    total: 'Summe',
    sending: 'Wird gesendet…',
    send: 'Bestellung an die Küche senden',
    payHint: 'Bezahlt wird am Ende im Lokal.',
    empty: 'Du hast noch nichts hinzugefügt.',
  },
  status: {
    PENDING: 'Eingegangen',
    PREPARING: 'In Zubereitung',
    READY: 'Fertig',
    SERVED: 'Serviert',
    CANCELLED: 'Storniert',
  },
  allergens: {
    GLUTEN: 'Gluten',
    CRUSTACEANS: 'Krebstiere',
    EGGS: 'Ei',
    FISH: 'Fisch',
    PEANUTS: 'Erdnüsse',
    SOY: 'Soja',
    MILK: 'Milch',
    NUTS: 'Schalenfrüchte',
    CELERY: 'Sellerie',
    MUSTARD: 'Senf',
    SESAME: 'Sesam',
    SULPHITES: 'Sulfite',
    LUPIN: 'Lupinen',
    MOLLUSCS: 'Weichtiere',
  },
  errors: {
    offline: 'Keine Verbindung. Prüfe dein Netz und versuch es noch einmal.',
    unavailable: 'Ein Gericht deiner Bestellung ist ausverkauft. Die Karte ist aktualisiert: Bitte prüfe deine Bestellung.',
    generic: 'Etwas ist schiefgelaufen. Versuch es noch einmal oder sag dem Personal Bescheid.',
  },
};

export type Lang = 'es' | 'en' | 'fr' | 'de';

export const MESSAGES: Record<Lang, Messages> = { es, en, fr, de };

/** Nombre de cada idioma en su propio idioma, para el selector. */
export const LANGUAGE_NAMES: Record<Lang, string> = {
  es: 'Español',
  en: 'English',
  fr: 'Français',
  de: 'Deutsch',
};

/** Locale completo para formatear precios y horas. */
export const INTL_LOCALES: Record<Lang, string> = {
  es: 'es-ES',
  en: 'en-GB',
  fr: 'fr-FR',
  de: 'de-DE',
};

/** Todas las claves "grupo.clave" de los textos. */
type Leaves<T, P extends string = ''> = {
  [K in keyof T & string]: T[K] extends string ? `${P}${K}` : Leaves<T[K], `${P}${K}.`>;
}[keyof T & string];

export type MessageKey = Leaves<Messages>;
