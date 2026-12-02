package com.deapm.pasoavoz.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * Cuentas guardadas SOLO en este teléfono. Cada cuenta con su correo y su tipo (paciente o terapeuta).
 * La contraseña nunca se guarda tal cual: se guarda su hash SHA-256 con sal aleatoria.
 */
public class AccountManager {

    private final SharedPreferences prefs;

    public AccountManager(Context context) {
        prefs = context.getSharedPreferences("pasoavoz_account", Context.MODE_PRIVATE);
        migrateLegacyAccount();
    }

    // ---------- Estado de la sesión ----------

    public boolean hasAccount() { return accounts().length() > 0; }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged", false) && findIndex(prefs.getString("current", "")) >= 0;
    }

    public String getEmail() {
        return isLoggedIn() ? prefs.getString("current", "") : "";
    }

    /** Tipo de la cuenta con sesión iniciada; "paciente" si no hay sesión. */
    public String getRole() {
        if (!isLoggedIn()) return "paciente";
        JSONObject acc = accountAt(findIndex(prefs.getString("current", "")));
        return acc == null ? "paciente" : acc.optString("role", "paciente");
    }

    // ---------- Acciones ----------

    /** @return null si todo salió bien, o el mensaje de error para mostrar. */
    public String register(String email, String password, String role) {
        String error = validate(email, password);
        if (error != null) return error;
        String mail = normalize(email);
        if (findIndex(mail) >= 0) return "Ese correo ya tiene una cuenta en este teléfono. Inicia sesión.";

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP);
        try {
            JSONObject acc = new JSONObject();
            acc.put("email", mail);
            acc.put("salt", saltB64);
            acc.put("hash", hash(password, saltB64));
            acc.put("role", "terapeuta".equals(role) ? "terapeuta" : "paciente");
            JSONArray list = accounts();
            list.put(acc);
            prefs.edit()
                    .putString("accounts", list.toString())
                    .putString("current", mail)
                    .putBoolean("logged", true)
                    .apply();
        } catch (JSONException e) {
            return "No se pudo guardar la cuenta.";
        }
        return null;
    }

    /** @return null si todo salió bien, o el mensaje de error para mostrar. */
    public String login(String email, String password) {
        if (!hasAccount()) return "Aún no hay una cuenta. Crea una primero.";
        String mail = normalize(email);
        JSONObject acc = accountAt(findIndex(mail));
        boolean ok = acc != null
                && acc.optString("hash").equals(hash(password, acc.optString("salt")));
        if (!ok) return "Correo o contraseña incorrectos.";
        prefs.edit().putString("current", mail).putBoolean("logged", true).apply();
        return null;
    }

    public void logout() {
        prefs.edit().putBoolean("logged", false).apply();
    }

    // ---------- Internos ----------

    private JSONArray accounts() {
        try {
            return new JSONArray(prefs.getString("accounts", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private JSONObject accountAt(int i) {
        return i < 0 ? null : accounts().optJSONObject(i);
    }

    private int findIndex(String normalizedEmail) {
        if (normalizedEmail == null || normalizedEmail.isEmpty()) return -1;
        JSONArray list = accounts();
        for (int i = 0; i < list.length(); i++) {
            JSONObject o = list.optJSONObject(i);
            if (o != null && normalizedEmail.equals(o.optString("email"))) return i;
        }
        return -1;
    }

    /** Pasa la cuenta única de versiones anteriores al nuevo formato de varias cuentas. */
    private void migrateLegacyAccount() {
        if (prefs.contains("accounts")) return;
        String email = prefs.getString("email", "");
        if (email.isEmpty()) return;
        try {
            JSONObject acc = new JSONObject();
            acc.put("email", email);
            acc.put("salt", prefs.getString("salt", ""));
            acc.put("hash", prefs.getString("hash", ""));
            acc.put("role", prefs.getString("role", "paciente"));
            prefs.edit()
                    .putString("accounts", new JSONArray().put(acc).toString())
                    .putString("current", email)
                    .apply();
        } catch (JSONException ignored) { }
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String validate(String email, String password) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Escribe un correo válido.";
        }
        if (password == null || password.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        return null;
    }

    private static String hash(String password, String saltB64) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.decode(saltB64, Base64.NO_WRAP));
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(digest, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
