package tn.isim.gestionnairetaches.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.gestionnairetaches.data.TaskRepository;
import tn.isim.gestionnairetaches.data.entity.Attachment;
import tn.isim.gestionnairetaches.data.entity.Task;

public class TaskViewModel extends AndroidViewModel {
    private final TaskRepository repository;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
    }

    public LiveData<List<Task>> getTasks(long projectId) {
        return repository.getTasks(projectId);
    }

    public void saveTask(long id, long projectId, String title, String description,
                         int priority, boolean done) {
        Task t = new Task();
        t.id = (id == -1) ? 0 : id;
        t.projectId = projectId;
        t.title = title;
        t.description = description;
        t.priority = priority;
        t.done = done;
        if (id == -1) repository.insertTask(t);
        else repository.updateTask(t);
    }

    public void setDone(Task task, boolean done) {
        repository.updateTask(task.copyWithDone(done)); // copie → DiffUtil détecte le changement
    }

    public void deleteTask(long id) {
        repository.deleteTask(id);
    }

    public LiveData<List<Attachment>> getAttachments(long taskId) {
        return repository.getAttachments(taskId);
    }

    public void addAttachment(long taskId, String uri, String name, String mime) {
        Attachment a = new Attachment();
        a.taskId = taskId;
        a.uri = uri;
        a.name = name;
        a.mime = mime;
        repository.insertAttachment(a);
    }

    public void deleteAttachment(long id) {
        repository.deleteAttachment(id);
    }
}
