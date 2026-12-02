package com.deapm.pasoavoz.data;

/** Categoría de tarjetas. El color se hereda a todas sus tarjetas (código de color ACC). */
public final class Category {
    private final String id;
    private final String name;
    private final String icon;
    private final int color;
    private final boolean listed;   // false = categoría "núcleo" (no aparece en la pantalla Categorías)

    public Category(String id, String name, String icon, int color, boolean listed) {
        this.id = id; this.name = name; this.icon = icon; this.color = color; this.listed = listed;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public int getColor() { return color; }
    public boolean isListed() { return listed; }
}
