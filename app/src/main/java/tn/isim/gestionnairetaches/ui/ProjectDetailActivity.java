package tn.isim.gestionnairetaches.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.data.entity.Project;
import tn.isim.gestionnairetaches.data.entity.Task;
import tn.isim.gestionnairetaches.databinding.ActivityProjectDetailBinding;
import tn.isim.gestionnairetaches.util.IntentHelper;
import tn.isim.gestionnairetaches.util.ProgressCalculator;
import tn.isim.gestionnairetaches.viewmodel.ProjectViewModel;
import tn.isim.gestionnairetaches.viewmodel.TaskViewModel;

public class ProjectDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PROJECT_ID = "project_id";

    private ActivityProjectDetailBinding b;
    private ProjectViewModel projectVm;
    private TaskViewModel taskVm;
    private TaskAdapter adapter;
    private long projectId;
    private Project project;
    private List<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProjectDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);
        projectVm = new ViewModelProvider(this).get(ProjectViewModel.class);
        taskVm = new ViewModelProvider(this).get(TaskViewModel.class);

        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onToggle(Task task, boolean done) {
                taskVm.setDone(task, done);
            }

            @Override
            public void onEdit(Task task) {
                openTaskEdit(task);
            }

            @Override
            public void onDelete(Task task) {
                confirmDeleteTask(task);
            }
        });
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        b.fabAdd.setOnClickListener(v -> openTaskEdit(null));
        b.chipGroup.setOnCheckedStateChangeListener((group, ids) -> refresh());

        projectVm.getProject(projectId).observe(this, p -> {
            if (p == null) { finish(); return; }
            project = p;
            setTitle(p.name);
        });
        taskVm.getTasks(projectId).observe(this, list -> {
            allTasks = list;
            refresh();
        });
    }

    /** Pourcentage calculé sur TOUTES les tâches ; le filtre n'agit que sur l'affichage. */
    private void refresh() {
        int total = allTasks.size();
        int pct = ProgressCalculator.percent(countDone(), total);
        b.tvProgress.setText(getString(R.string.progress_label, pct));
        b.progress.setProgress(pct);

        int checked = b.chipGroup.getCheckedChipId();
        List<Task> shown = new ArrayList<>();
        for (Task t : allTasks) {
            if (checked == R.id.chipTodo && t.done) continue;
            if (checked == R.id.chipDone && !t.done) continue;
            shown.add(t);
        }
        adapter.submitList(shown);
        b.tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        b.tvEmpty.setText(allTasks.isEmpty() ? R.string.empty_tasks : R.string.empty_filter);
    }

    private int countDone() {
        int done = 0;
        for (Task t : allTasks) if (t.done) done++;
        return done;
    }

    private void openTaskEdit(Task task) {
        Intent i = new Intent(this, TaskEditActivity.class);
        i.putExtra(TaskEditActivity.EXTRA_PROJECT_ID, projectId);
        if (task != null) {
            i.putExtra(TaskEditActivity.EXTRA_TASK_ID, task.id);
            i.putExtra(TaskEditActivity.EXTRA_TITLE, task.title);
            i.putExtra(TaskEditActivity.EXTRA_DESC, task.description);
            i.putExtra(TaskEditActivity.EXTRA_PRIORITY, task.priority);
            i.putExtra(TaskEditActivity.EXTRA_DONE, task.done);
        }
        startActivity(i);
    }

    private void confirmDeleteTask(Task task) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_task_title)
                .setMessage(R.string.confirm_delete_task_msg)
                .setPositiveButton(R.string.delete, (d, w) -> taskVm.deleteTask(task.id))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmDeleteProject() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_project_title)
                .setMessage(R.string.confirm_delete_project_msg)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    projectVm.deleteProject(projectId); // les tâches suivent (CASCADE)
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private String buildBilan() {
        int total = allTasks.size();
        int done = countDone();
        StringBuilder sb = new StringBuilder(getString(R.string.bilan_header,
                project.name, ProgressCalculator.percent(done, total), done, total));
        for (Task t : allTasks) {
            sb.append('\n').append(t.done ? "[x] " : "[ ] ").append(t.title);
        }
        return sb.toString();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (project == null) return super.onOptionsItemSelected(item);
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            Intent i = new Intent(this, ProjectEditActivity.class);
            i.putExtra(ProjectEditActivity.EXTRA_ID, project.id);
            i.putExtra(ProjectEditActivity.EXTRA_NAME, project.name);
            i.putExtra(ProjectEditActivity.EXTRA_DESC, project.description);
            startActivity(i);
        } else if (id == R.id.action_share) {
            IntentHelper.shareText(this, getString(R.string.bilan_subject, project.name), buildBilan());
        } else if (id == R.id.action_email) {
            IntentHelper.sendEmail(this, getString(R.string.bilan_subject, project.name), buildBilan());
        } else if (id == R.id.action_delete) {
            confirmDeleteProject();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
