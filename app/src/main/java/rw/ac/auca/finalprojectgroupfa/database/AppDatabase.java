package rw.ac.auca.finalprojectgroupfa.database;


import androidx.room.Database;
import androidx.room.RoomDatabase;
import rw.ac.auca.finalprojectgroupfa.database.entities.Patient;
import rw.ac.auca.finalprojectgroupfa.database.entities.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.database.entities.SyncItem;

@Database(entities = {Patient.class, ObservationDraft.class, SyncItem.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract PatientDao patientDao();
    public abstract ObservationDraftDao observationDraftDao();
    public abstract SyncItemDao syncItemDao();
}

