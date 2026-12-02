package com.deapm.pasoavoz.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

/** Preferencias guardadas SOLO en el dispositivo (sin cuentas ni internet). */
public class UserPrefs {

    private final SharedPreferences prefs;

    public UserPrefs(Context context) {
        prefs = context.getSharedPreferences("pasoavoz_prefs", Context.MODE_PRIVATE);
    }

    public String getContact() { return prefs.getString("contact", ""); }
    public void setContact(String v) { prefs.edit().putString("contact", v).apply(); }

    public float getSpeechRate() { return prefs.getFloat("rate", 1.0f); }
    public void setSpeechRate(float v) { prefs.edit().putFloat("rate", v).apply(); }

    public boolean isDarkMode() { return prefs.getBoolean("dark", false); }
    public void setDarkMode(boolean v) { prefs.edit().putBoolean("dark", v).apply(); }

    public int getColumns() { return prefs.getInt("columns", 3); }
    public void setColumns(int v) { prefs.edit().putInt("columns", v).apply(); }

    /** Lista completa de tarjetas editadas por el usuario (vacío = usar las de fábrica). */
    public String getCardsData() { return prefs.getString("cards", ""); }
    public void setCardsData(String data) { prefs.edit().putString("cards", data).apply(); }

    /** 0 = lentas, 1 = neutrales, 2 = avanzadas */
    public int getAnimMode() { return prefs.getInt("anim", 1); }
    public void setAnimMode(int v) { prefs.edit().putInt("anim", v).apply(); }

    /** Una frase por línea, palabras separadas por "|". Vacío = retos de fábrica. */
    public String getChallenges() { return prefs.getString("challenges", ""); }
    public void setChallenges(String v) { prefs.edit().putString("challenges", v).apply(); }

    public String getNotes() { return prefs.getString("notes", ""); }
    public void setNotes(String v) { prefs.edit().putString("notes", v).apply(); }

    public int getDoneCount() { return prefs.getInt("done", 0); }
    public void setDoneCount(int v) { prefs.edit().putInt("done", v).apply(); }
}
