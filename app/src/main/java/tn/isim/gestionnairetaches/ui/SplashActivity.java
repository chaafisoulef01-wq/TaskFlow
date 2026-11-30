package tn.isim.gestionnairetaches.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.gestionnairetaches.databinding.ActivitySplashBinding;
import tn.isim.gestionnairetaches.util.PrefsManager;

public class SplashActivity extends AppCompatActivity {
    private static final long DELAY_MS = 1500;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goHome = () -> {
        boolean logged = new PrefsManager(this).isLoggedIn();
        startActivity(new Intent(this, logged ? MainActivity.class : LoginActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding b = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        handler.postDelayed(goHome, DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(goHome); // évite de lancer l'accueil après la fermeture/rotation
        super.onDestroy();
    }
}
