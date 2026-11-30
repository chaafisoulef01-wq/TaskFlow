package tn.isim.gestionnairetaches.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import tn.isim.gestionnairetaches.data.entity.Attachment;

@Dao
public interface AttachmentDao {
    @Insert
    void insert(Attachment attachment);

    @Query("DELETE FROM attachments WHERE id = :id")
    void delete(long id);

    @Query("SELECT * FROM attachments WHERE taskId = :taskId ORDER BY id ASC")
    LiveData<List<Attachment>> observeByTask(long taskId);
}
