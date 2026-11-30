package tn.isim.gestionnairetaches.ui;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.data.entity.Attachment;
import tn.isim.gestionnairetaches.databinding.ActivityTaskEditBinding;
import tn.isim.gestionnairetaches.databinding.ItemAttachmentBinding;
import tn.isim.gestionnairetaches.util.IntentHelper;
import tn.isim.gestionnairetaches.util.SimpleTextWatcher;
import tn.isim.gestionnairetaches.viewmodel.TaskViewModel;

public class TaskEditActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_PROJECT_ID = "task_project_id";
    public static final String EXTRA_TITLE = "task_title";
    public static final String EXTRA_DESC = "task_desc";
    public static final String EXTRA_PRIORITY = "task_priority";
    public static final String EXTRA_DONE = "task_done";

    private ActivityTaskEditBinding b;
    private TaskViewModel vm;
    private long taskId;

    private final ActivityResultLauncher<String[]> filePicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::onFilePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityTaskEditBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);
        long projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);
        setTitle(taskId == -1 ? R.string.new_task : R.string.edit_task);
        vm = new ViewModelProvider(this).get(TaskViewModel.class);

        // champs remplis seulement au premier affichage : à la rotation, Android les restaure
        if (savedInstanceState == null) {
            b.etTitle.setText(getIntent().getStringExtra(EXTRA_TITLE));
            b.etDesc.setText(getIntent().getStringExtra(EXTRA_DESC));
            b.cbDone.setChecked(getIntent().getBooleanExtra(EXTRA_DONE, false));
            int p = getIntent().getIntExtra(EXTRA_PRIORITY, 2);
            b.rgPriority.check(p == 1 ? R.id.rbLow : p == 3 ? R.id.rbHigh : R.id.rbMedium);
        }
        b.etTitle.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                b.tilTitle.setError(null);
            }
        });

        // ----- pièces jointes (uniquement pour une tâche déjà enregistrée) -----
        boolean existing = taskId != -1;
        b.extras.tvAttachHint.setVisibility(existing ? View.GONE : View.VISIBLE);
        b.extras.btnAddAttachment.setVisibility(existing ? View.VISIBLE : View.GONE);
        if (existing) {
            b.extras.btnAddAttachment.setOnClickListener(v -> filePicker.launch(new String[]{"*/*"}));
            vm.getAttachments(taskId).observe(this, this::renderAttachments);
        }

        b.btnSave.setOnClickListener(v -> {
            String title = b.etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                b.tilTitle.setError(getString(R.string.error_title_empty));
                return;
            }
            int checked = b.rgPriority.getCheckedRadioButtonId();
            int priority = checked == R.id.rbLow ? 1 : checked == R.id.rbHigh ? 3 : 2;
            vm.saveTask(taskId, projectId, title, b.etDesc.getText().toString().trim(),
                    priority, b.cbDone.isChecked());
            finish();
        });
    }

    private void onFilePicked(Uri uri) {
        if (uri == null) return;
        try {
            // garde l'accès au fichier après le redémarrage de l'application
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
            // certains fournisseurs ne permettent pas la permission persistante
        }
        String mime = getContentResolver().getType(uri);
        vm.addAttachment(taskId, uri.toString(), queryName(uri), mime == null ? "*/*" : mime);
    }

    private String queryName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && cursor.getString(idx) != null) return cursor.getString(idx);
            }
        } catch (Exception ignored) {
            // nom inconnu
        }
        return getString(R.string.attachment_unknown);
    }

    private void renderAttachments(List<Attachment> list) {
        b.extras.llAttachments.removeAllViews();
        for (Attachment a : list) {
            ItemAttachmentBinding ib = ItemAttachmentBinding.inflate(getLayoutInflater(),
                    b.extras.llAttachments, false);
            ib.tvName.setText(a.name);
            ib.tvName.setOnClickListener(v -> IntentHelper.openFile(this, Uri.parse(a.uri), a.mime));
            ib.btnRemove.setOnClickListener(v -> vm.deleteAttachment(a.id));
            b.extras.llAttachments.addView(ib.getRoot());
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
