package rw.ac.auca.finalprojectgroupfa.repositories;


import android.app.Application;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.SyncItemDao;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncRepository {
    private SyncItemDao syncItemDao;
    private ExecutorService executor;

    public SyncRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        syncItemDao = database.syncItemDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void addToSyncQueue(SyncItem syncItem) {
        executor.execute(() -> {
            syncItemDao.insert(syncItem);
        });
    }

    public List<SyncItem> getPendingSyncItems() {
        final List<SyncItem>[] items = new List[1];
        executor.execute(() -> {
            items[0] = syncItemDao.getPendingSyncItems();
        });
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return items[0];
    }

    public void updateSyncItem(SyncItem syncItem) {
        executor.execute(() -> {
            syncItemDao.update(syncItem);
        });
    }
}