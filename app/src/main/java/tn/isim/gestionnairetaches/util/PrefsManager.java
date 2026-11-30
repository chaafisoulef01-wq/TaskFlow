package tn.isim.gestionnairetaches.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import androidx.appcompat.app.AppCompatDelegate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class PrefsManager {
    private static final String FILE = "taskflow_prefs";
    private static final String KEY_DARK = "dark_theme";
    private static final String KEY_SORT = "sort";
    private static final String KEY_ACCOUNTS = "accounts";
    private static final String KEY_CURRENT = "current_user";
    private static final String KEY_LOGGED = "logged_in";
    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // ----- réglages -----
    public boolean isDark() { return prefs.getBoolean(KEY_DARK, false); }

    public void setDark(boolean dark) { prefs.edit().putBoolean(KEY_DARK, dark).apply(); }

    /** 0 = par nom, 1 = plus récents d'abord. */
    public int getSort() { return prefs.getInt(KEY_SORT, 0); }

    public void setSort(int sort) { prefs.edit().putInt(KEY_SORT, sort).apply(); }

    /** Nom affiché : propre à chaque compte. */
    public String getUserName() { return prefs.getString("name_" + getCurrentUser(), ""); }

    public void setUserName(String name) {
        prefs.edit().putString("name_" + getCurrentUser(), name).apply();
    }

    public void applyTheme() {
        AppCompatDelegate.setDefaultNightMode(isDark()
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    // ----- comptes locaux (plusieurs comptes possibles) -----
    private static String norm(String user) { return user.trim().toLowerCase(Locale.ROOT); }

    private Set<String> accounts() {
        return prefs.getStringSet(KEY_ACCOUNTS, Collections.<String>emptySet());
    }

    public boolean hasAnyAccount() { return !accounts().isEmpty(); }

    public boolean accountExists(String user) { return accounts().contains(norm(user)); }

    /** Crée un compte (mot de passe haché avec sel, jamais en clair). false si le nom existe déjà. */
    public boolean register(String user, String password) {
        if (accountExists(user)) return false;
        String id = norm(user);
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP);
        Set<String> set = new HashSet<>(accounts()); // copie : l'ensemble renvoyé ne doit pas être modifié
        set.add(id);
        prefs.edit()
                .putStringSet(KEY_ACCOUNTS, set)
                .putString("salt_" + id, salt)
                .putString("hash_" + id, hash(salt, password))
                .putString("name_" + id, user.trim())
                .apply();
        return true;
    }

    public boolean checkLogin(String user, String password) {
        if (!accountExists(user)) return false;
        String id = norm(user);
        String salt = prefs.getString("salt_" + id, "");
        return hash(salt, password).equals(prefs.getString("hash_" + id, ""));
    }

    public void login(String user) {
        prefs.edit().putString(KEY_CURRENT, norm(user)).putBoolean(KEY_LOGGED, true).apply();
    }

    public void logout() { prefs.edit().putBoolean(KEY_LOGGED, false).apply(); }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED, false) && !getCurrentUser().isEmpty();
    }

    /** Identifiant du compte connecté (propriétaire des projets). */
    public String getCurrentUser() { return prefs.getString(KEY_CURRENT, ""); }

    private static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(digest, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
