package com.deapm.pasoavoz.data;

/** Tarjeta de comunicación (modelo inmutable). Puede tener un ícono y/o una foto propia. */
public final class Card {
    private final int id;
    private final String text;
    private final String icon;         // clave del ícono (ver AppIcons.kt)
    private final String categoryId;
    private final boolean core;        // true = aparece en el tablero principal
    private final String imagePath;    // ruta de la foto guardada en el teléfono ("" = sin foto)

    public Card(int id, String text, String icon, String categoryId, boolean core, String imagePath) {
        this.id = id; this.text = text; this.icon = icon; this.categoryId = categoryId;
        this.core = core; this.imagePath = imagePath == null ? "" : imagePath;
    }

    public Card(int id, String text, String icon, String categoryId, boolean core) {
        this(id, text, icon, categoryId, core, "");
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public String getIcon() { return icon; }
    public String getCategoryId() { return categoryId; }
    public boolean isCore() { return core; }
    public String getImagePath() { return imagePath; }
}
