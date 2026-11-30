package tn.isim.gestionnairetaches.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.gestionnairetaches.data.entity.Task;

@Dao
public interface TaskDao {
    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Query("DELETE FROM tasks WHERE id = :id")
    void delete(long id);

    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY done ASC, priority DESC, id ASC")
    LiveData<List<Task>> observeByProject(long projectId);
}
