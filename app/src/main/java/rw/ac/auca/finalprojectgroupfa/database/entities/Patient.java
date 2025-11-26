package rw.ac.auca.finalprojectgroupfa.database.entities;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Patient {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String uuid;  // Local UUID
    public String name;
    public int age;
    public String sex;
}

