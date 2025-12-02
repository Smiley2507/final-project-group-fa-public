package rw.ac.auca.finalprojectgroupfa.activities;

import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.utils.NetworkUtils;
import rw.ac.auca.finalprojectgroupfa.viewmodels.VitalsViewModel;
import androidx.appcompat.widget.Toolbar;

public class VitalsActivity extends AppCompatActivity {
    private VitalsViewModel vitalsViewModel;
    private Patient currentPatient;

    private EditText temperatureInput, systolicBPInput, diastolicBPInput;
    private EditText heartRateInput, respiratoryRateInput, symptomsInput;
    private Button submitButton;
    private ProgressBar loadingProgress;
    private TextView patientInfoText, connectionStatusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vitals);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Record Vitals");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Get patient data from intent
        currentPatient = (Patient) getIntent().getSerializableExtra("PATIENT");
        if (currentPatient == null) {
            Toast.makeText(this, "Patient data not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupViewModel();
        updatePatientInfo();

        if (currentPatient.getFhirPatientId() == null || currentPatient.getFhirPatientId().isEmpty()) {
            submitButton.setEnabled(false);
            Toast.makeText(this, "Patient has not been synced to the server yet. Please try again later.", Toast.LENGTH_LONG).show();
        }
    }

    private void initializeViews() {
        temperatureInput = findViewById(R.id.temperatureInput);
        systolicBPInput = findViewById(R.id.systolicBPInput);
        diastolicBPInput = findViewById(R.id.diastolicBPInput);
        heartRateInput = findViewById(R.id.heartRateInput);
        respiratoryRateInput = findViewById(R.id.respiratoryRateInput);
        symptomsInput = findViewById(R.id.symptomsInput);
        submitButton = findViewById(R.id.submitVitalsButton);
        loadingProgress = findViewById(R.id.loadingProgress);
        patientInfoText = findViewById(R.id.patientInfoText);
        connectionStatusText = findViewById(R.id.connectionStatusText);

        submitButton.setOnClickListener(v -> submitVitals());

        // Setup input validation
        setupInputValidation();
    }

    private void setupViewModel() {
        vitalsViewModel = new ViewModelProvider(this).get(VitalsViewModel.class);

        vitalsViewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            submitButton.setEnabled(!isLoading);
        });

        vitalsViewModel.getOperationStatus().observe(this, status -> {
            if (status != null) {
                if (status.contains("successfully") || status.contains("saved offline")) {
                    Toast.makeText(this, status, Toast.LENGTH_LONG).show();
                    finish(); // Close activity on success
                } else if (status.contains("Error") || status.contains("must be")) {
                    // Show validation errors
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("Validation Error")
                            .setMessage(status)
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    Toast.makeText(this, status, Toast.LENGTH_LONG).show();
                }
                vitalsViewModel.clearStatus();
            }
        });

        vitalsViewModel.getIsOnline().observe(this, isOnline -> {
            if (isOnline) {
                connectionStatusText.setText("Online - Submitting directly to server");
                connectionStatusText.setTextColor(getColor(android.R.color.holo_green_dark));
            } else {
                connectionStatusText.setText("Offline - Saving locally for later sync");
                connectionStatusText.setTextColor(getColor(android.R.color.holo_orange_dark));
            }
        });

        // Check network status
        checkNetworkStatus();
    }

    private void updatePatientInfo() {
        if (currentPatient != null) {
            String patientInfo = String.format("Recording vitals for:\n%s\n%d years • %s • %s",
                    currentPatient.getName(),
                    currentPatient.getAge(),
                    currentPatient.getGender(),
                    currentPatient.getVillage());
            patientInfoText.setText(patientInfo);
        }
    }

    private void setupInputValidation() {
        // Add text watchers for real-time validation
        TextWatcher validationWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateInputs();
            }
        };

        temperatureInput.addTextChangedListener(validationWatcher);
        systolicBPInput.addTextChangedListener(validationWatcher);
        diastolicBPInput.addTextChangedListener(validationWatcher);
        heartRateInput.addTextChangedListener(validationWatcher);
        respiratoryRateInput.addTextChangedListener(validationWatcher);
    }

    private void validateInputs() {
        try {
            double temp = temperatureInput.getText().toString().isEmpty() ? 0 :
                    Double.parseDouble(temperatureInput.getText().toString());
            int systolic = systolicBPInput.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(systolicBPInput.getText().toString());
            int diastolic = diastolicBPInput.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(diastolicBPInput.getText().toString());
            int heartRate = heartRateInput.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(heartRateInput.getText().toString());
            int respRate = respiratoryRateInput.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(respiratoryRateInput.getText().toString());

            // Basic validation for submit button
            boolean hasRequiredData = temp > 0 && systolic > 0 && diastolic > 0 && heartRate > 0;
            submitButton.setEnabled(hasRequiredData);

        } catch (NumberFormatException e) {
            submitButton.setEnabled(false);
        }
    }

    private void checkNetworkStatus() {
        boolean isOnline = NetworkUtils.isNetworkAvailable(this);
        vitalsViewModel.setOnlineStatus(isOnline);
    }

    private void submitVitals() {
        try {
            // Get input values
            double temperature = Double.parseDouble(temperatureInput.getText().toString());
            int systolicBP = Integer.parseInt(systolicBPInput.getText().toString());
            int diastolicBP = Integer.parseInt(diastolicBPInput.getText().toString());
            int heartRate = Integer.parseInt(heartRateInput.getText().toString());
            int respiratoryRate = respiratoryRateInput.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(respiratoryRateInput.getText().toString());
            String symptoms = symptomsInput.getText().toString().trim();

            // Validate vitals
            vitalsViewModel.validateVitals(temperature, systolicBP, diastolicBP, heartRate, respiratoryRate);

            // If no validation errors, proceed with submission
            if (vitalsViewModel.getOperationStatus().getValue() == null) {
                // Create observation draft
                ObservationDraft observation = new ObservationDraft();
                observation.setTemperature(temperature);
                observation.setSystolicBP(systolicBP);
                observation.setDiastolicBP(diastolicBP);
                observation.setHeartRate(heartRate);
                observation.setRespiratoryRate(respiratoryRate);
                observation.setSymptoms(symptoms);
                observation.setPatientId(currentPatient.getId());
                observation.setPatientLocalUUID(currentPatient.getLocalUUID());

                // Get online status
                boolean isOnline = Boolean.TRUE.equals(vitalsViewModel.getIsOnline().getValue());

                // Submit vitals
                vitalsViewModel.submitVitals(observation, currentPatient, isOnline);
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for all required fields", Toast.LENGTH_SHORT).show();
        }
    }

    // Simple TextWatcher implementation
    private abstract class TextWatcher implements android.text.TextWatcher {
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

}