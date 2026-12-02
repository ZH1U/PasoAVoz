package com.deapm.pasoavoz.data;

import java.util.ArrayList;
import java.util.List;

/** Convierte la lista de tarjetas a texto (y de vuelta) para guardarla en el dispositivo. */
public final class CardCodec {

    private CardCodec() {}

    public static String encode(List<Card> cards) {
        StringBuilder sb = new StringBuilder();
        for (Card c : cards) {
            sb.append(c.getId()).append('|')
              .append(clean(c.getText())).append('|')
              .append(clean(c.getIcon())).append('|')
              .append(c.getCategoryId()).append('|')
              .append(c.isCore() ? "1" : "0").append('|')
              .append(clean(c.getImagePath())).append('\n');
        }
        return sb.toString();
    }

    public static List<Card> decode(String raw) {
        List<Card> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String line : raw.split("\n")) {
            String[] p = line.split("\\|", -1);
            if (p.length < 6) continue;
            try {
                out.add(new Card(Integer.parseInt(p[0]), p[1], p[2], p[3], "1".equals(p[4]), p[5]));
            } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace("|", " ").replace("\n", " ");
    }
}
