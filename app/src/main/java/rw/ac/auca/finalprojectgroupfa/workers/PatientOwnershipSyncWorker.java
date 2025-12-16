package rw.ac.auca.finalprojectgroupfa.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.concurrent.TimeUnit;

import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.models.Patient;

public class PatientOwnershipSyncWorker extends Worker {
    private static final String TAG = "PatientOwnershipSync";

    public static final String KEY_USER_ID = "userId";

    public PatientOwnershipSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String userId = getInputData().getString(KEY_USER_ID);
        if (userId == null || userId.isEmpty()) {
            return Result.success();
        }

        try {
            QuerySnapshot snapshot = Tasks.await(
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(userId)
                            .collection("patients")
                            .get(),
                    20,
                    TimeUnit.SECONDS
            );

            if (snapshot == null) return Result.success();

            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                Patient p;
                try {
                    p = doc.toObject(Patient.class);
                } catch (Exception e) {
                    continue;
                }

                if (p == null) continue;

                // Ensure required fields
                if (p.getLocalUUID() == null || p.getLocalUUID().isEmpty()) {
                    p.setLocalUUID(doc.getId());
                }
                if (p.getCreatedByUserId() == null || p.getCreatedByUserId().isEmpty()) {
                    p.setCreatedByUserId(userId);
                }

                Patient existing = db.patientDao().getPatientByLocalUUID(p.getLocalUUID());
                if (existing != null) {
                    p.setId(existing.getId());
                    db.patientDao().update(p);
                } else {
                    db.patientDao().insert(p);
                }
            }

            return Result.success();
        } catch (Exception e) {
            Log.w(TAG, "Failed to sync patients from Firestore", e);
            return Result.retry();
        }
    }
}
