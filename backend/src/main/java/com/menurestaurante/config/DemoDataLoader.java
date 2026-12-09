package com.menurestaurante.config;

import com.menurestaurante.model.Allergen;
import com.menurestaurante.model.Category;
import com.menurestaurante.model.Dish;
import com.menurestaurante.model.DishTranslation;
import com.menurestaurante.model.RestaurantTable;
import com.menurestaurante.repository.CategoryRepository;
import com.menurestaurante.repository.DishRepository;
import com.menurestaurante.repository.RestaurantTableRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/**
 * Carta y mesas de ejemplo para enseñar la aplicación: la de Guachinche La Tea, el restaurante inventado de la
 * web de demostración (mismos platos y precios), en español con traducciones al inglés, francés y alemán.
 * Los alérgenos son orientativos, para la demo. Solo se ejecuta con {@code app.demo-data=true}
 * y si la base de datos no tiene categorías.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataLoader implements ApplicationRunner {

    /** Token fijo de la mesa de demostración, para poder enlazarla desde el README: /mesa/demo */
    public static final String DEMO_TABLE_TOKEN = "demo";

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;
    private final RestaurantTableRepository tableRepository;
    private int nextPosition = 1;

    public DemoDataLoader(CategoryRepository categoryRepository, DishRepository dishRepository,
                          RestaurantTableRepository tableRepository) {
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
        this.tableRepository = tableRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category starters = category("Para empezar", 1,
                "To start", "Pour commencer", "Zum Anfang");
        Category meat = category("Carnes", 2,
                "Meat", "Viandes", "Fleisch");
        Category desserts = category("Postres", 3,
                "Desserts", "Desserts", "Nachtisch");
        Category wine = category("Vino del país", 4,
                "Local wine", "Vin du pays", "Landwein");

        dish(starters, "Papas arrugadas con mojo", "Papas bonitas guisadas con sal gorda, con mojo rojo y mojo verde hechos aquí.", "4.50",
                descriptions("Small potatoes boiled in coarse salt, with red and green mojo sauces made here.",
                        "Petites pommes de terre cuites au gros sel, avec des sauces mojo rouge et verte faites maison.",
                        "Kleine Kartoffeln in grobem Salz gekocht, mit roter und grüner Mojo-Soße aus eigener Küche."));
        dish(starters, "Queso asado con mojo", "Queso de cabra a la plancha con mojo rojo por encima.", "6.50",
                descriptions("Grilled goat's cheese topped with red mojo.",
                        "Fromage de chèvre grillé, nappé de mojo rouge.",
                        "Gegrillter Ziegenkäse mit roter Mojo."), Allergen.MILK);
        dish(starters, "Escaldón de gofio", "Gofio escaldado con caldo de la olla, cebolla cruda y mojo.", "5.00",
                descriptions("Toasted maize flour mixed with stock, served with raw onion and mojo.",
                        "Farine de maïs grillé mélangée au bouillon, avec oignon cru et mojo.",
                        "Geröstetes Maismehl mit Brühe angerührt, dazu rohe Zwiebel und Mojo."), Allergen.CELERY);
        dish(starters, "Garbanzas compuestas", "Garbanzas con carne de cochino, chorizo y papa.", "7.50",
                descriptions("Chickpea stew with pork, chorizo and potato.",
                        "Ragoût de pois chiches au porc, au chorizo et aux pommes de terre.",
                        "Kichererbseneintopf mit Schweinefleisch, Chorizo und Kartoffeln."), Allergen.SULPHITES);
        dish(meat, "Carne fiesta con papas", "Taquitos de cochino adobados con ajo, pimentón y vino, fritos y con papas.", "8.50",
                descriptions("Pork bites marinated in garlic, paprika and wine, fried and served with potatoes.",
                        "Morceaux de porc marinés à l'ail, au paprika et au vin, frits et servis avec des pommes de terre.",
                        "Schweinefleischwürfel in Knoblauch, Paprika und Wein mariniert, gebraten, mit Kartoffeln."), Allergen.SULPHITES);
        dish(meat, "Costillas con papas y piña", "Costillas saladas guisadas, con papas y piña de millo. Para compartir.", "11.00",
                descriptions("Salted pork ribs, stewed and served with potatoes and corn on the cob. For sharing.",
                        "Côtes de porc salées et mijotées, avec pommes de terre et épi de maïs. À partager.",
                        "Gesalzene Schweinerippchen, geschmort, mit Kartoffeln und Maiskolben. Zum Teilen."));
        dish(meat, "Chuletas de cochino", "Chuletas a la brasa con papas fritas y ensalada.", "9.00",
                descriptions("Chargrilled pork chops with chips and salad.",
                        "Côtelettes de porc à la braise, frites et salade.",
                        "Schweinekoteletts vom Holzkohlegrill mit Pommes und Salat."));
        dish(desserts, "Quesillo", "El flan canario, con leche condensada y caramelo.", "3.50",
                descriptions("Canarian flan made with condensed milk and caramel.",
                        "Le flan canarien, au lait concentré et au caramel.",
                        "Der kanarische Flan, mit Kondensmilch und Karamell."), Allergen.MILK, Allergen.EGGS);
        dish(desserts, "Bienmesabe", "Crema de almendra y huevo, con un poco de helado.", "4.00",
                descriptions("Almond and egg cream, with a little ice cream.",
                        "Crème d'amande et d'œuf, avec un peu de glace.",
                        "Mandel-Ei-Creme mit etwas Eis."), Allergen.NUTS, Allergen.EGGS, Allergen.MILK);
        dish(desserts, "Frangollo", "Dulce de harina de millo con leche, pasas y almendras.", "3.50",
                descriptions("Maize flour pudding with milk, raisins and almonds.",
                        "Dessert à la farine de maïs, au lait, aux raisins secs et aux amandes.",
                        "Süßspeise aus Maismehl mit Milch, Rosinen und Mandeln."), Allergen.MILK, Allergen.NUTS);
        dish(wine, "Vaso de vino", "Vino de cosecha propia, mientras quede.", "1.50",
                descriptions("Our own wine, while it lasts.",
                        "Notre propre vin, tant qu'il en reste.",
                        "Eigener Wein, solange er reicht."), Allergen.SULPHITES);
        dish(wine, "Media jarra", "Medio litro de vino de la casa.", "4.00",
                descriptions("Half a litre of house wine.",
                        "Un demi-litre de vin de la maison.",
                        "Ein halber Liter Hauswein."), Allergen.SULPHITES);
        dish(wine, "Jarra de litro", "Un litro de vino de la casa.", "7.00",
                descriptions("A litre of house wine.",
                        "Un litre de vin de la maison.",
                        "Ein Liter Hauswein."), Allergen.SULPHITES);

        for (int i = 1; i <= 8; i++) {
            RestaurantTable table = new RestaurantTable();
            table.setName("Mesa " + i);
            if (i == 1) {
                table.setToken(DEMO_TABLE_TOKEN);
            }
            tableRepository.save(table);
        }
        log.info("Datos de demostración cargados. Mesa 1 disponible en /mesa/{}", DEMO_TABLE_TOKEN);
    }

    private Category category(String name, int position, String en, String fr, String de) {
        Category category = new Category();
        category.setName(name);
        category.setPosition(position);
        category.setTranslations(Map.of("en", en, "fr", fr, "de", de));
        return categoryRepository.save(category);
    }

    /**
     * Los nombres de los platos canarios no se traducen (igual que en la web de La Tea): solo la descripción,
     * que es lo que explica al turista qué va a comer.
     */
    private static Map<String, DishTranslation> descriptions(String en, String fr, String de) {
        return Map.of(
                "en", new DishTranslation(null, en),
                "fr", new DishTranslation(null, fr),
                "de", new DishTranslation(null, de));
    }

    private void dish(Category category, String name, String description, String price,
                      Map<String, DishTranslation> translations, Allergen... allergens) {
        Dish dish = new Dish();
        dish.setCategory(category);
        dish.setName(name);
        dish.setDescription(description);
        dish.setPrice(new BigDecimal(price));
        dish.setAllergens(Set.of(allergens));
        dish.setTranslations(translations);
        // En el orden en que se escriben aquí, que es el de la carta de la web
        dish.setPosition(nextPosition++);
        dishRepository.save(dish);
    }
}
