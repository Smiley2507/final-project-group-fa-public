package rw.ac.auca.finalprojectgroupfa.database.daos;



import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;
import rw.ac.auca.finalprojectgroupfa.database.entities.Patient;

@Dao
public interface PatientDao {
    @Insert
    void insert(Patient patient);

    @Query("SELECT * FROM Patient WHERE name LIKE :name")
    List<Patient> searchByName(String name);

    @Query("SELECT * FROM Patient")
    List<Patient> getAll();
}

