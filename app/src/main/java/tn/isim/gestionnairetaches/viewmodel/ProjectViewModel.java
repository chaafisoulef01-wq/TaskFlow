package tn.isim.gestionnairetaches.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import tn.isim.gestionnairetaches.data.TaskRepository;
import tn.isim.gestionnairetaches.data.entity.Project;
import tn.isim.gestionnairetaches.data.entity.ProjectSummary;
import tn.isim.gestionnairetaches.util.PrefsManager;

public class ProjectViewModel extends AndroidViewModel {
    private static class Filter {
        final String query;
        final int sort;

        Filter(String query, int sort) {
            this.query = query;
            this.sort = sort;
        }
    }

    private final TaskRepository repository;
    private final String owner;
    private final MutableLiveData<Filter> filter = new MutableLiveData<>(new Filter("", 0));
    private final LiveData<List<ProjectSummary>> projects;

    public ProjectViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
        final String ownerId = new PrefsManager(application).getCurrentUser();
        owner = ownerId;
        // à chaque changement de recherche ou de tri, la requête est relancée
        projects = Transformations.switchMap(filter,
                f -> repository.searchProjects(ownerId, f.query, f.sort));
    }

    public LiveData<List<ProjectSummary>> getProjects() {
        return projects;
    }

    public LiveData<Project> getProject(long id) {
        return repository.getProject(id);
    }

    public String getQuery() {
        return filter.getValue().query;
    }

    public void setQuery(String query) {
        Filter f = filter.getValue();
        if (!f.query.equals(query)) filter.setValue(new Filter(query, f.sort));
    }

    public void setSort(int sort) {
        Filter f = filter.getValue();
        if (f.sort != sort) filter.setValue(new Filter(f.query, sort));
    }

    public void saveProject(long id, String name, String description) {
        if (id == -1) repository.insertProject(owner, name, description); // création
        else repository.updateProject(id, name, description);      // modification
    }

    public void deleteProject(long id) {
        repository.deleteProject(id);
    }
}
