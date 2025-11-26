package rw.ac.auca.finalprojectgroupfa.activities;

import android.os.Bundle;
import android.view.View; // FIX: Use the correct View import
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.PatientDao;
import rw.ac.auca.finalprojectgroupfa.database.SyncItemDao;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirPatient;
import rw.ac.auca.finalprojectgroupfa.viewmodels.PatientViewModel;
import rw.ac.auca.finalprojectgroupfa.workers.SyncWorker;

public class AddPatientActivity extends AppCompatActivity {
    private PatientViewModel patientViewModel;
    private EditText nameEditText, ageEditText, villageEditText, contactEditText;
    private RadioGroup genderRadioGroup;
    private Button saveButton;
    private ProgressBar loadingProgress;
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_patient);

        initializeViews();
        setupViewModel();
    }

    private void initializeViews() {
        nameEditText = findViewById(R.id.nameEditText);
        ageEditText = findViewById(R.id.ageEditText);
        villageEditText = findViewById(R.id.villageEditText);
        contactEditText = findViewById(R.id.contactEditText);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        saveButton = findViewById(R.id.savePatientButton);
        loadingProgress = findViewById(R.id.loadingProgress);

        saveButton.setOnClickListener(v -> savePatient());
    }

    private void setupViewModel() {
        patientViewModel = new ViewModelProvider(this).get(PatientViewModel.class);

        patientViewModel.getIsLoading().observe(this, isLoading -> {
            // FIX: Use the correct android.view.View class
            loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            saveButton.setEnabled(!isLoading);
        });

        patientViewModel.getOperationStatus().observe(this, status -> {
            if (status != null && status.contains("successfully")) {
                Toast.makeText(this, "Patient saved locally. Queued for sync.", Toast.LENGTH_LONG).show();
                triggerSync();
                finish();
            } else if (status != null) {
                Toast.makeText(this, "Error: " + status, Toast.LENGTH_SHORT).show();
            }
            patientViewModel.clearStatus();
        });
    }

    private void savePatient() {
        String name = nameEditText.getText().toString().trim();
        String ageStr = ageEditText.getText().toString().trim();
        String village = villageEditText.getText().toString().trim();
        String contact = contactEditText.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Name and Age are required", Toast.LENGTH_SHORT).show();
            return;
        }
        int age = Integer.parseInt(ageStr);

        int selectedId = genderRadioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selectedRadioButton = findViewById(selectedId);
        String gender = selectedRadioButton.getText().toString();

        // --- THIS IS THE FINAL, SIMPLIFIED FIX ---

        // 1. Create the Patient object on the main thread. This is fast.
        Patient localPatient = new Patient();
        localPatient.setName(name);
        localPatient.setAge(age);
        localPatient.setGender(gender);
        localPatient.setVillage(village);
        localPatient.setContactNumber(contact);

        // 2. Do ALL database work on a background thread.
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // This code now runs completely in the background.

            // a. Insert the patient into the database.
            PatientDao patientDao = AppDatabase.getDatabase(getApplicationContext()).patientDao();
            patientDao.insert(localPatient);

            // b. Create the corresponding FHIR object and SyncItem.
            createSyncItemForPatient(localPatient);

            // c. After all background work is done, update the UI from the main thread.
            runOnUiThread(() -> {
                Toast.makeText(this, "Patient saved locally. Queued for sync.", Toast.LENGTH_LONG).show();
                triggerSync(); // Trigger the background sync.
                finish();      // Close the activity.
            });
        });
        // --- END OF FIX ---
    }



    private void createSyncItemForPatient(Patient localPatient) {
        // 1. Create the FHIR-compliant patient object.
        FhirPatient fhirPatient = new FhirPatient();

        // 2. Create and populate the HumanName object.
        FhirPatient.HumanName humanName = new FhirPatient.HumanName();
        humanName.given.add(localPatient.getName()); // Add the name to the 'given' list.

        // 3. Create a list, add the name object to it, and set it on the patient.
        List<FhirPatient.HumanName> nameList = new ArrayList<>();
        nameList.add(humanName);
        fhirPatient.setName(nameList); // THIS WILL NOW WORK

        // 4. Set the gender.
        fhirPatient.setGender(localPatient.getGender().toLowerCase()); // THIS WILL NOW WORK

        // 5. Create the SyncItem with the correctly built fhirPatient object.
        SyncItem syncItem = new SyncItem();
        syncItem.setResourceType("Patient");
        syncItem.setLocalId(localPatient.getLocalUUID());
        syncItem.setJsonData(gson.toJson(fhirPatient));

        // 6. Save the SyncItem to the database.
        AppDatabase.databaseWriteExecutor.execute(() -> {
            SyncItemDao dao = AppDatabase.getDatabase(getApplicationContext()).syncItemDao();
            dao.insert(syncItem);
        });
    }


    private void triggerSync() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest syncWorkRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueue(syncWorkRequest);
    }
}
