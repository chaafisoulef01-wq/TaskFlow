package tn.isim.gestionnairetaches.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.gestionnairetaches.data.dao.AttachmentDao;
import tn.isim.gestionnairetaches.data.dao.ProjectDao;
import tn.isim.gestionnairetaches.data.dao.TaskDao;
import tn.isim.gestionnairetaches.data.database.AppDatabase;
import tn.isim.gestionnairetaches.data.entity.Attachment;
import tn.isim.gestionnairetaches.data.entity.Project;
import tn.isim.gestionnairetaches.data.entity.ProjectSummary;
import tn.isim.gestionnairetaches.data.entity.Task;

/** Lectures : LiveData (Room). Écritures : thread secondaire (Executor). */
public class TaskRepository {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private final ProjectDao projectDao;
    private final TaskDao taskDao;
    private final AttachmentDao attachmentDao;

    public TaskRepository(Context context) {
        AppDatabase db = AppDatabase.get(context.getApplicationContext());
        projectDao = db.projectDao();
        taskDao = db.taskDao();
        attachmentDao = db.attachmentDao();
    }

    // ----- projets -----
    public LiveData<List<ProjectSummary>> searchProjects(String owner, String query, int sort) {
        return projectDao.search(owner, query, sort);
    }

    public LiveData<Project> getProject(long id) {
        return projectDao.observe(id);
    }

    public void insertProject(String owner, String name, String description) {
        Project p = new Project();
        p.owner = owner;
        p.name = name;
        p.description = description;
        p.createdAt = System.currentTimeMillis();
        IO.execute(() -> projectDao.insert(p));
    }

    public void updateProject(long id, String name, String description) {
        IO.execute(() -> projectDao.update(id, name, description));
    }

    public void deleteProject(long id) {
        IO.execute(() -> projectDao.delete(id)); // les tâches suivent (CASCADE)
    }

    // ----- tâches -----
    public LiveData<List<Task>> getTasks(long projectId) {
        return taskDao.observeByProject(projectId);
    }

    public void insertTask(Task t) {
        IO.execute(() -> taskDao.insert(t));
    }

    public void updateTask(Task t) {
        IO.execute(() -> taskDao.update(t));
    }

    public void deleteTask(long id) {
        IO.execute(() -> taskDao.delete(id));
    }

    // ----- pièces jointes -----
    public LiveData<List<Attachment>> getAttachments(long taskId) {
        return attachmentDao.observeByTask(taskId);
    }

    public void insertAttachment(Attachment a) {
        IO.execute(() -> attachmentDao.insert(a));
    }

    public void deleteAttachment(long id) {
        IO.execute(() -> attachmentDao.delete(id));
    }
}
