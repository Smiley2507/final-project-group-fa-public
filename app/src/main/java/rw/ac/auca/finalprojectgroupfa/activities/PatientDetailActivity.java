package rw.ac.auca.finalprojectgroupfa.activities;

import android.os.Bundle;
import android.view.Menu;
import android.widget.TextView;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.view.MenuItem;
import androidx.appcompat.widget.PopupMenu;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.ChwConsultationAdapter;
import rw.ac.auca.finalprojectgroupfa.adapters.VitalsHistoryAdapter;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.viewmodels.PatientDetailViewModel;

public class PatientDetailActivity extends AppCompatActivity {

    private PatientDetailViewModel viewModel;
    private Patient currentPatient;

    private TextView patientName, patientDemographics, patientContact;
    private RecyclerView vitalsRecyclerView, consultationsRecyclerView;
    private VitalsHistoryAdapter vitalsAdapter;
    private ChwConsultationAdapter consultationAdapter;
    private TextView noVitalsText, noConsultationsText;
    private FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Patient Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        currentPatient = (Patient) getIntent().getSerializableExtra("PATIENT");
        if (currentPatient == null) {
            Toast.makeText(this, "Patient data not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupViewModel();
        setupRecyclerViews();
    }

    private void initializeViews() {
        patientName = findViewById(R.id.patientName);
        patientDemographics = findViewById(R.id.patientDemographics);
        patientContact = findViewById(R.id.patientContact);
        vitalsRecyclerView = findViewById(R.id.vitalsRecyclerView);
        consultationsRecyclerView = findViewById(R.id.consultationsRecyclerView);
        noVitalsText = findViewById(R.id.noVitalsText);
        noConsultationsText = findViewById(R.id.noConsultationsText);
        fab = findViewById(R.id.fab);

        // Set patient info
        patientName.setText(currentPatient.getName());
        patientDemographics.setText(String.format("%d years • %s • %s",
                currentPatient.getAge(), currentPatient.getGender(), currentPatient.getVillage()));
        patientContact.setText("Contact: " + currentPatient.getContactNumber());

        // --- THIS IS THE IMPLEMENTATION OF THE ACTION MENU ---
        fab.setOnClickListener(view -> showFabMenu(view));
    }

    private void showFabMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.patient_detail_fab_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_add_vitals) {
                navigateToAddVitals();
                return true;
            } else if (itemId == R.id.action_request_consultation) {
                navigateToRequestConsultation();
                return true;
            }
            return false;
        });

        popup.show();
    }

    private void navigateToAddVitals() {
        Intent intent = new Intent(this, VitalsActivity.class);
        intent.putExtra("PATIENT", currentPatient);
        startActivity(intent);
    }

    private void navigateToRequestConsultation() {
        Intent intent = new Intent(this, ConsultationRequestActivity.class);
        intent.putExtra("PATIENT", currentPatient);
        startActivity(intent);
    }

    private void setupViewModel() {
        // We will create this ViewModel next
        viewModel = new ViewModelProvider(this).get(PatientDetailViewModel.class);
        viewModel.loadPatientData(currentPatient.getId(), currentPatient.getLocalUUID());

        // Observe Vitals
        viewModel.getVitals().observe(this, vitals -> {
            if (vitals != null && !vitals.isEmpty()) {
                vitalsAdapter.setVitals(vitals);
                // --- FIX: Use the correct 'View' class ---
                vitalsRecyclerView.setVisibility(View.VISIBLE);
                noVitalsText.setVisibility(View.GONE);
            } else {
                vitalsRecyclerView.setVisibility(View.GONE);
                noVitalsText.setVisibility(View.VISIBLE);
            }
        });

        // Observe Consultations
        viewModel.getConsultations().observe(this, consultations -> {
            if (consultations != null && !consultations.isEmpty()) {
                consultationAdapter.setConsultations(consultations);
                // --- FIX: Use the correct 'View' class ---
                consultationsRecyclerView.setVisibility(View.VISIBLE);
                noConsultationsText.setVisibility(View.GONE);
            } else {
                consultationsRecyclerView.setVisibility(View.GONE);
                noConsultationsText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerViews() {
        // Vitals RecyclerView
        vitalsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // We will create the listener logic later
        vitalsAdapter = new VitalsHistoryAdapter(null, null);
        vitalsRecyclerView.setAdapter(vitalsAdapter);

        // Consultations RecyclerView
        consultationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // We will create the listener logic and adapter next
        consultationAdapter = new ChwConsultationAdapter(null, null);
        consultationsRecyclerView.setAdapter(consultationAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
