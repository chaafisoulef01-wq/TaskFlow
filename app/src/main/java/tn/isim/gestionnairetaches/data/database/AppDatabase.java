package tn.isim.gestionnairetaches.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import tn.isim.gestionnairetaches.data.dao.AttachmentDao;
import tn.isim.gestionnairetaches.data.dao.ProjectDao;
import tn.isim.gestionnairetaches.data.dao.TaskDao;
import tn.isim.gestionnairetaches.data.entity.Attachment;
import tn.isim.gestionnairetaches.data.entity.Project;
import tn.isim.gestionnairetaches.data.entity.Task;

@Database(entities = {Project.class, Task.class, Attachment.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ProjectDao projectDao();

    public abstract TaskDao taskDao();

    public abstract AttachmentDao attachmentDao();

    private static volatile AppDatabase instance;

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "taskflow.db")
                            .fallbackToDestructiveMigration().build();
                }
            }
        }
        return instance;
    }
}
