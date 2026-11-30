package tn.isim.gestionnairetaches.ui;

import android.os.Bundle;
import android.text.Editable;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.databinding.ActivityProjectEditBinding;
import tn.isim.gestionnairetaches.util.SimpleTextWatcher;
import tn.isim.gestionnairetaches.viewmodel.ProjectViewModel;

public class ProjectEditActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "project_id";
    public static final String EXTRA_NAME = "project_name";
    public static final String EXTRA_DESC = "project_desc";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityProjectEditBinding b = ActivityProjectEditBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        setTitle(id == -1 ? R.string.new_project : R.string.edit_project);
        ProjectViewModel vm = new ViewModelProvider(this).get(ProjectViewModel.class);

        // champs remplis seulement au premier affichage : à la rotation, Android les restaure
        if (savedInstanceState == null) {
            b.etName.setText(getIntent().getStringExtra(EXTRA_NAME));
            b.etDesc.setText(getIntent().getStringExtra(EXTRA_DESC));
        }
        b.etName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                b.tilName.setError(null);
            }
        });
        b.btnSave.setOnClickListener(v -> {
            String name = b.etName.getText().toString().trim();
            if (name.isEmpty()) {
                b.tilName.setError(getString(R.string.error_name_empty));
                return;
            }
            vm.saveProject(id, name, b.etDesc.getText().toString().trim());
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
