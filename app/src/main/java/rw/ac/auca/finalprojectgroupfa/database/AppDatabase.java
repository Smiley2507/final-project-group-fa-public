package rw.ac.auca.finalprojectgroupfa.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import android.content.Context;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;

@Database(
        entities = {Patient.class, ObservationDraft.class, SyncItem.class, ConsultationRequest.class},
        version = 10,
        exportSchema = false
)
@TypeConverters({DateConverter.class})  // Add this line
public abstract class AppDatabase extends RoomDatabase {
    public abstract PatientDao patientDao();
    public abstract ObservationDraftDao observationDraftDao();
    public abstract SyncItemDao syncItemDao();
    public abstract rw.ac.auca.finalprojectgroupfa.database.ConsultationRequestDao consultationRequestDao();

    private static volatile AppDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "telehealth_database"
                            ).fallbackToDestructiveMigration() // For development - removes data on schema change
                            .allowMainThreadQueries() // <--- ADD THIS LINE
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}