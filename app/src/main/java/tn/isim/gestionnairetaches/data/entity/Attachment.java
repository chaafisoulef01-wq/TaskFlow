package tn.isim.gestionnairetaches.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Pièce jointe d'une tâche (on stocke l'URI du document choisi, pas une copie). */
@Entity(tableName = "attachments",
        foreignKeys = @ForeignKey(entity = Task.class, parentColumns = "id",
                childColumns = "taskId", onDelete = ForeignKey.CASCADE),
        indices = @Index("taskId"))
public class Attachment {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long taskId;
    @NonNull
    public String uri = "";
    public String name;
    public String mime;
}
