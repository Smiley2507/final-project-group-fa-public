package rw.ac.auca.finalprojectgroupfa.database.daos;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;
import rw.ac.auca.finalprojectgroupfa.database.entities.SyncItem;

@Dao
public interface SyncItemDao {
    @Insert
    void insert(SyncItem item);

    @Query("SELECT * FROM SyncItem WHERE synced = 0")
    List<SyncItem> getPendingItems();

    @Query("UPDATE SyncItem SET synced = 1 WHERE id = :id")
    void markAsSynced(int id);
}
