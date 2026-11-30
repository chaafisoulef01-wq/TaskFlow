package tn.isim.gestionnairetaches.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.databinding.ActivityMainBinding;
import tn.isim.gestionnairetaches.util.PrefsManager;
import tn.isim.gestionnairetaches.util.SimpleTextWatcher;
import tn.isim.gestionnairetaches.viewmodel.ProjectViewModel;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;
    private ProjectViewModel vm;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.my_projects);

        prefs = new PrefsManager(this);
        vm = new ViewModelProvider(this).get(ProjectViewModel.class);

        ProjectAdapter adapter = new ProjectAdapter(p -> {
            Intent i = new Intent(this, ProjectDetailActivity.class);
            i.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, p.id);
            startActivity(i);
        });
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        b.fabAdd.setOnClickListener(v -> startActivity(new Intent(this, ProjectEditActivity.class)));
        b.etSearch.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                vm.setQuery(s.toString().trim()); // filtre à chaque lettre
            }
        });

        vm.getProjects().observe(this, list -> {
            adapter.submitList(list);
            boolean empty = list.isEmpty();
            b.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            b.tvEmpty.setText(vm.getQuery().isEmpty() ? R.string.empty_projects : R.string.empty_search);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String name = prefs.getUserName();
        b.tvGreeting.setText(name.isEmpty() ? getString(R.string.greeting_anonymous)
                : getString(R.string.greeting, name));
        vm.setSort(prefs.getSort()); // réglage éventuellement modifié dans l'écran Réglages
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            prefs.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
