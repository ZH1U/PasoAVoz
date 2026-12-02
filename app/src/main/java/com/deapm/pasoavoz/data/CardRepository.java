package com.deapm.pasoavoz.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * PATRÓN SINGLETON: solo existe una instancia de CardRepository en toda la app.
 * Se obtiene con getInstance(); todas las pantallas leen las mismas tarjetas.
 */
public final class CardRepository {

    private static CardRepository instance;

    private final List<Category> categories;
    private final List<Card> cards;

    // Constructor privado: nadie puede crear otra instancia con "new"
    private CardRepository() {
        categories = Arrays.asList(
                new Category("personalizado", "Personalizado", "star", 0xFFE6E8EF, true),
                new Category("comida", "Comida", "restaurant", 0xFFF28B82, true),
                new Category("emociones", "Emociones", "mood", 0xFFA8EFB9, true),
                new Category("necesidades", "Necesidades", "heart", 0xFFC9A7F0, true),
                new Category("actividades", "Actividades", "palette", 0xFFF4B183, true),
                new Category("ocupaciones", "Ocupaciones", "work", 0xFFD9B99B, true),
                new Category("personas", "Personas", "person", 0xFFF5F3B3, true),
                new Category("acciones", "Acciones", "bolt", 0xFFE9A8D8, true)
        );

        cards = Arrays.asList(
                new Card(1, "Yo", "person", "personas", true),
                new Card(2, "Tú", "face", "personas", true),
                new Card(3, "Mamá", "woman", "personas", false),
                new Card(4, "Papá", "man", "personas", false),

                new Card(5, "Quiero", "heart", "acciones", true),
                new Card(6, "Ir", "walk", "acciones", true),
                new Card(7, "Jugar", "games", "acciones", true),

                new Card(8, "Sopa", "restaurant", "comida", true),
                new Card(9, "Agua", "drink", "comida", false),
                new Card(10, "Pan", "fastfood", "comida", false),
                new Card(11, "Fruta", "leaf", "comida", false),
                new Card(12, "Leche", "cafe", "comida", false),

                new Card(13, "Cansancio", "tired", "emociones", true),
                new Card(14, "Tristeza", "sad", "emociones", true),
                new Card(15, "Alegría", "happy", "emociones", false),
                new Card(16, "Enojo", "angry", "emociones", false),
                new Card(17, "Miedo", "scared", "emociones", false),

                new Card(18, "Baño", "toilet", "necesidades", false),
                new Card(19, "Dormir", "sleep", "necesidades", false),
                new Card(20, "Medicina", "medicine", "necesidades", false),
                new Card(21, "Frío", "cold", "necesidades", false),
                new Card(22, "Calor", "hot", "necesidades", false),

                new Card(23, "Parque", "park", "actividades", false),
                new Card(24, "Dibujar", "brush", "actividades", false),
                new Card(25, "Música", "music", "actividades", false),
                new Card(26, "Bailar", "party", "actividades", false),
                new Card(27, "Leer", "book", "actividades", false),

                new Card(28, "Doctor", "doctor", "ocupaciones", false),
                new Card(29, "Maestro", "school", "ocupaciones", false),
                new Card(30, "Terapeuta", "voice", "ocupaciones", false),
                new Card(31, "Bombero", "fire", "ocupaciones", false),
                new Card(32, "Policía", "police", "ocupaciones", false)
        );
    }

    public static synchronized CardRepository getInstance() {
        if (instance == null) instance = new CardRepository();
        return instance;
    }

    public List<Category> getCategories() { return categories; }

    public List<Category> getListedCategories() {
        List<Category> out = new ArrayList<>();
        for (Category c : categories) if (c.isListed()) out.add(c);
        return out;
    }

    public Category getCategory(String id) {
        for (Category c : categories) if (c.getId().equals(id)) return c;
        return categories.get(0);
    }

    /** Tarjetas de fábrica; el usuario puede editarlas y se guardan con CardCodec. */
    public List<Card> getDefaultCards() {
        return new ArrayList<>(cards);
    }
}
