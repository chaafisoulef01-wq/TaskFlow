package tn.isim.gestionnairetaches.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import tn.isim.gestionnairetaches.data.entity.Project;
import tn.isim.gestionnairetaches.data.entity.ProjectSummary;

@Dao
public interface ProjectDao {
    @Insert
    long insert(Project project);

    @Query("UPDATE projects SET name = :name, description = :description WHERE id = :id")
    void update(long id, String name, String description);

    @Query("DELETE FROM projects WHERE id = :id")
    void delete(long id);

    @Query("SELECT * FROM projects WHERE id = :id")
    LiveData<Project> observe(long id);

    /** Recherche par nom, tri paramétré (0 = nom, 1 = récents) et compteurs par sous-requêtes. */
    @Query("SELECT p.id AS id, p.name AS name, p.description AS description, "
            + "(SELECT COUNT(*) FROM tasks t WHERE t.projectId = p.id) AS totalTasks, "
            + "(SELECT COUNT(*) FROM tasks t WHERE t.projectId = p.id AND t.done = 1) AS doneTasks "
            + "FROM projects p WHERE p.owner = :owner AND p.name LIKE '%' || :query || '%' "
            + "ORDER BY CASE WHEN :sort = 0 THEN p.name END COLLATE NOCASE ASC, "
            + "CASE WHEN :sort = 1 THEN p.createdAt END DESC")
    LiveData<List<ProjectSummary>> search(String owner, String query, int sort);
}
