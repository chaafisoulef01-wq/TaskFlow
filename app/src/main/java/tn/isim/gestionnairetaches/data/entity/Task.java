package tn.isim.gestionnairetaches.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Une tâche appartient à un projet ; supprimer le projet supprime ses tâches (CASCADE). */
@Entity(tableName = "tasks",
        foreignKeys = @ForeignKey(entity = Project.class, parentColumns = "id",
                childColumns = "projectId", onDelete = ForeignKey.CASCADE),
        indices = @Index("projectId"))
public class Task {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long projectId;
    @NonNull
    public String title = "";
    public String description;
    public int priority = 2; // 1 = basse, 2 = moyenne, 3 = haute
    public boolean done;

    /** Copie (DiffUtil ne voit pas un objet modifié sur place). */
    public Task copyWithDone(boolean newDone) {
        Task t = new Task();
        t.id = id;
        t.projectId = projectId;
        t.title = title;
        t.description = description;
        t.priority = priority;
        t.done = newDone;
        return t;
    }
}
