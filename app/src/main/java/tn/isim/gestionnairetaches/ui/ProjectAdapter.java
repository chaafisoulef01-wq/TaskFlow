package tn.isim.gestionnairetaches.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.gestionnairetaches.R;
import tn.isim.gestionnairetaches.data.entity.ProjectSummary;
import tn.isim.gestionnairetaches.databinding.ItemProjectBinding;
import tn.isim.gestionnairetaches.util.ProgressCalculator;

public class ProjectAdapter extends ListAdapter<ProjectSummary, ProjectAdapter.VH> {

    public interface Listener {
        void onProjectClick(ProjectSummary project);
    }

    private static final DiffUtil.ItemCallback<ProjectSummary> DIFF =
            new DiffUtil.ItemCallback<ProjectSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull ProjectSummary a, @NonNull ProjectSummary b) {
                    return a.id == b.id; // même projet ?
                }

                @Override
                public boolean areContentsTheSame(@NonNull ProjectSummary a, @NonNull ProjectSummary b) {
                    return Objects.equals(a.name, b.name) && Objects.equals(a.description, b.description)
                            && a.totalTasks == b.totalTasks && a.doneTasks == b.doneTasks; // contenu changé ?
                }
            };

    private final Listener listener;

    public ProjectAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemProjectBinding b;

        VH(ItemProjectBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemProjectBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ProjectSummary p = getItem(position);
        Context c = h.b.getRoot().getContext();
        int pct = ProgressCalculator.percent(p.doneTasks, p.totalTasks);
        h.b.tvName.setText(p.name);
        boolean hasDesc = p.description != null && !p.description.trim().isEmpty();
        h.b.tvDesc.setVisibility(hasDesc ? View.VISIBLE : View.GONE);
        h.b.tvDesc.setText(p.description);
        h.b.progress.setProgress(pct);
        h.b.tvProgress.setText(c.getString(R.string.progress_line, pct, p.doneTasks, p.totalTasks));
        h.b.getRoot().setOnClickListener(v -> listener.onProjectClick(p));
    }
}
