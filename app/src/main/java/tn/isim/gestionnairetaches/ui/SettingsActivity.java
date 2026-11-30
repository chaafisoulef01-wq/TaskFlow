package tn.isim.gestionnairetaches.ui;

import android.os.Bundle;
import android.text.Editable;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.databinding.ActivitySettingsBinding;
import tn.isim.gestionnairetaches.util.PrefsManager;
import tn.isim.gestionnairetaches.util.SimpleTextWatcher;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsBinding b = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.settings);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        PrefsManager prefs = new PrefsManager(this);

        // valeurs initiales d'abord, écouteurs ensuite
        b.switchDark.setChecked(prefs.isDark());
        b.rgSort.check(prefs.getSort() == 1 ? R.id.rbSortRecent : R.id.rbSortName);
        b.etUserName.setText(prefs.getUserName());

        b.switchDark.setOnCheckedChangeListener((v, checked) -> {
            prefs.setDark(checked);
            prefs.applyTheme(); // thème sombre appliqué immédiatement
        });
        b.rgSort.setOnCheckedChangeListener((group, id) ->
                prefs.setSort(id == R.id.rbSortRecent ? 1 : 0));
        b.etUserName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                prefs.setUserName(s.toString().trim());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
