package rw.ac.auca.finalprojectgroupfa.database;


import androidx.room.*;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import java.util.List;

@Dao
public interface SyncItemDao {
    @Insert
    void insert(SyncItem syncItem);

    @Update
    void update(SyncItem syncItem);

    @Delete
    void delete(SyncItem syncItem);

    @Query("SELECT * FROM sync_queue WHERE isSynced = 0 ORDER BY createdAt ASC LIMIT 10")
    List<SyncItem> getPendingSyncItems();

    @Query("SELECT * FROM sync_queue WHERE resourceType = :resourceType AND localId = :localId")
    SyncItem getSyncItemByLocalId(String resourceType, String localId);

    @Query("DELETE FROM sync_queue WHERE isSynced = 1 AND createdAt < :olderThan")
    void deleteOldSyncedItems(long olderThan);
}