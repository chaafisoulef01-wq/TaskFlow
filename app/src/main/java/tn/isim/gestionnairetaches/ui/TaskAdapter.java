package tn.isim.gestionnairetaches.ui;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.data.entity.Task;
import tn.isim.gestionnairetaches.databinding.ItemTaskBinding;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.VH> {

    public interface Listener {
        void onToggle(Task task, boolean done);

        void onEdit(Task task);

        void onDelete(Task task);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.title.equals(b.title) && Objects.equals(a.description, b.description)
                    && a.priority == b.priority && a.done == b.done;
        }
    };

    private final Listener listener;

    public TaskAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemTaskBinding b;

        VH(ItemTaskBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemTaskBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Task t = getItem(position);
        Context c = h.b.getRoot().getContext();
        h.b.tvTitle.setText(t.title);
        int flags = h.b.tvTitle.getPaintFlags();
        h.b.tvTitle.setPaintFlags(t.done ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
        h.b.cbDone.setChecked(t.done);
        int label, color;
        switch (t.priority) {
            case 3: label = R.string.priority_high; color = R.color.tf_high; break;
            case 1: label = R.string.priority_low; color = R.color.tf_low; break;
            default: label = R.string.priority_medium; color = R.color.tf_medium; break;
        }
        h.b.tvPriority.setText(label);
        h.b.tvPriority.setTextColor(ContextCompat.getColor(c, color));
        // OnClickListener (et non OnCheckedChange) : pas de déclenchement lors du recyclage
        h.b.cbDone.setOnClickListener(v -> listener.onToggle(t, h.b.cbDone.isChecked()));
        h.b.getRoot().setOnClickListener(v -> listener.onEdit(t));
        h.b.btnDelete.setOnClickListener(v -> listener.onDelete(t));
    }
}
