package tn.isim.gestionnairetaches.util;

import android.app.Application;

public class TaskFlowApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        new PrefsManager(this).applyTheme(); // thème mémorisé appliqué dès le démarrage
    }
}
