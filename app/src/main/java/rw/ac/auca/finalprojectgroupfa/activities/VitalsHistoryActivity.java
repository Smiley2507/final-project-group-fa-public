package rw.ac.auca.finalprojectgroupfa.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Locale;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.VitalsHistoryAdapter;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.viewmodels.VitalsHistoryViewModel;

public class VitalsHistoryActivity extends AppCompatActivity implements VitalsHistoryAdapter.OnVitalsClickListener {
    private VitalsHistoryViewModel vitalsHistoryViewModel;
    private VitalsHistoryAdapter vitalsAdapter;
    private Patient currentPatient;
    private RecyclerView vitalsRecyclerView;
    private TextView emptyStateText;
    private ProgressBar loadingProgress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vitals_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Vitals History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get patient data from intent
        currentPatient = (Patient) getIntent().getSerializableExtra("PATIENT");
        if (currentPatient == null) {
            Toast.makeText(this, "Patient data not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupViewModel();
        setupRecyclerView();
    }

    private void initializeViews() {
        TextView patientInfoText = findViewById(R.id.patientInfoText);
        patientInfoText.setText(String.format("Vitals History: %s", currentPatient.getName()));

        loadingProgress = findViewById(R.id.loadingProgress);
        emptyStateText = findViewById(R.id.emptyStateText);
        vitalsRecyclerView = findViewById(R.id.vitalsRecyclerView);

        // Setup FAB to add new vitals
        com.google.android.material.floatingactionbutton.FloatingActionButton addVitalsFab =
                findViewById(R.id.addVitalsFab);
        addVitalsFab.setOnClickListener(v -> {
            Intent intent = new Intent(VitalsHistoryActivity.this, VitalsActivity.class);
            intent.putExtra("PATIENT", currentPatient);
            startActivity(intent);
        });
    }

    // In VitalsHistoryActivity.java

    // In VitalsHistoryActivity.java

    private void setupViewModel() {
        vitalsHistoryViewModel = new ViewModelProvider(this).get(VitalsHistoryViewModel.class);

        // --- FIX: Use the new getId() method which returns an int ---
        int patientId = currentPatient != null ? currentPatient.getId() : -1;

        if (patientId != -1) {
            vitalsHistoryViewModel.loadObservationsForPatient(patientId);
        }

        // This observer will now work correctly with the fixed adapter.
        vitalsHistoryViewModel.getAllObservations().observe(this, observations -> {
            if (observations != null && !observations.isEmpty()) {
                vitalsAdapter.setVitals(observations);
                emptyStateText.setVisibility(View.GONE);
                vitalsRecyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyStateText.setVisibility(View.VISIBLE);
                vitalsRecyclerView.setVisibility(View.GONE);
            }
        });
    }



    private void setupRecyclerView() {
        vitalsAdapter = new VitalsHistoryAdapter(null, this);
        vitalsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        vitalsRecyclerView.setAdapter(vitalsAdapter);
    }

    @Override
    public void onVitalClick(ObservationDraft observation) {
        Intent intent = new Intent(this, VitalsDetailActivity.class);
        intent.putExtra("OBSERVATION", observation);
        intent.putExtra("PATIENT", currentPatient);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}