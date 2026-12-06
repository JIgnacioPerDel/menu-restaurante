-- Traducciones de la carta. El idioma base (español) sigue en categories.name y dishes.name/description;
-- aquí solo se guardan los otros idiomas. Si falta una traducción se muestra el texto en español.

CREATE TABLE category_translations (
    category_id BIGINT      NOT NULL REFERENCES categories (id) ON DELETE CASCADE,
    locale      VARCHAR(5)  NOT NULL,
    name        VARCHAR(60) NOT NULL,
    PRIMARY KEY (category_id, locale)
);

CREATE TABLE dish_translations (
    dish_id     BIGINT       NOT NULL REFERENCES dishes (id) ON DELETE CASCADE,
    locale      VARCHAR(5)   NOT NULL,
    name        VARCHAR(100),
    description VARCHAR(500),
    PRIMARY KEY (dish_id, locale)
);
