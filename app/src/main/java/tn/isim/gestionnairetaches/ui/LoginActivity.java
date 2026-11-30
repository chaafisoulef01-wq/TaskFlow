package tn.isim.gestionnairetaches.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.databinding.ActivityLoginBinding;
import tn.isim.gestionnairetaches.util.PrefsManager;
import tn.isim.gestionnairetaches.util.SimpleTextWatcher;

/** Connexion à un compte existant OU création d'un nouveau compte (bouton de bascule). */
public class LoginActivity extends AppCompatActivity {
    private static final String STATE_REGISTER = "register_mode";
    private ActivityLoginBinding b;
    private PrefsManager prefs;
    private boolean register;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.app_name);

        prefs = new PrefsManager(this);
        // 1er lancement (aucun compte) : on propose la création ; sinon la connexion
        register = savedInstanceState != null
                ? savedInstanceState.getBoolean(STATE_REGISTER) : !prefs.hasAnyAccount();
        applyMode();

        SimpleTextWatcher clearErrors = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                clearErrors();
            }
        };
        b.etUser.addTextChangedListener(clearErrors);
        b.etPass.addTextChangedListener(clearErrors);
        b.etConfirm.addTextChangedListener(clearErrors);

        b.btnSwitch.setOnClickListener(v -> {
            register = !register;
            applyMode();
        });
        b.btnSubmit.setOnClickListener(v -> submit());
    }

    private void applyMode() {
        b.tvTitle.setText(register ? R.string.register_title : R.string.login_title);
        b.tvSubtitle.setText(register ? R.string.register_hint : R.string.login_welcome);
        b.tilConfirm.setVisibility(register ? View.VISIBLE : View.GONE);
        b.btnSubmit.setText(register ? R.string.register_button : R.string.login_button);
        b.btnSwitch.setText(register ? R.string.switch_to_login : R.string.switch_to_register);
        clearErrors();
    }

    private void clearErrors() {
        b.tilUser.setError(null);
        b.tilPass.setError(null);
        b.tilConfirm.setError(null);
    }

    private void submit() {
        String user = b.etUser.getText().toString().trim();
        String pass = b.etPass.getText().toString();
        String confirm = b.etConfirm.getText().toString();

        if (user.isEmpty()) {
            b.tilUser.setError(getString(R.string.error_username_empty));
            return;
        }
        if (register) {
            if (pass.length() < 4) {
                b.tilPass.setError(getString(R.string.error_password_short));
                return;
            }
            if (!pass.equals(confirm)) {
                b.tilConfirm.setError(getString(R.string.error_password_mismatch));
                return;
            }
            if (!prefs.register(user, pass)) {
                b.tilUser.setError(getString(R.string.error_user_exists));
                return;
            }
        } else if (!prefs.checkLogin(user, pass)) {
            b.tilPass.setError(getString(R.string.error_login_failed));
            return;
        }
        prefs.login(user);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_REGISTER, register);
    }
}
