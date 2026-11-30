package tn.isim.gestionnairetaches.util;

public final class ProgressCalculator {
    private ProgressCalculator() { }

    /** Pourcentage d'avancement arrondi ; 0 si le projet n'a aucune tâche. */
    public static int percent(int done, int total) {
        if (total <= 0) return 0;
        return Math.round(done * 100f / total);
    }
}
