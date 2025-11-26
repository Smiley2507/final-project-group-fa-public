package rw.ac.auca.finalprojectgroupfa.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.entities.SyncItem;

import java.util.List;

public class SyncWorker extends Worker {

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        AppDatabase db = AppDatabaseSingleton.getInstance(getApplicationContext());
        List<SyncItem> pending = db.syncItemDao().getPendingItems();

        for (SyncItem item : pending) {
            boolean success = uploadToServer(item); // You’ll implement this
            if (success) {
                db.syncItemDao().markAsSynced(item.id);
            }
        }

        return Result.success();
    }

    private boolean uploadToServer(SyncItem item) {
        // TODO: Call FHIR API to push data
        return true; // placeholder
    }
}
