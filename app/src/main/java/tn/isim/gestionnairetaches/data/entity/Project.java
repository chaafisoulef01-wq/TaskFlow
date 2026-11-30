package tn.isim.gestionnairetaches.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "projects")
public class Project {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull
    public String name = "";
    public String description;
    public long createdAt;
    /** Compte propriétaire du projet. */
    @NonNull
    public String owner = "";
}
