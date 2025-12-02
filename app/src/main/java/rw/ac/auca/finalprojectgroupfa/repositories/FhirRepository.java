package rw.ac.auca.finalprojectgroupfa.repositories;


import android.util.Log;

import rw.ac.auca.finalprojectgroupfa.api.ApiClient;
import rw.ac.auca.finalprojectgroupfa.api.FhirApiService;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.fhir.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class FhirRepository {
    private static final String TAG = "FhirRepository";
    private FhirApiService apiService;

    public interface FhirCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public FhirRepository() {
        this.apiService = ApiClient.getApiService();
    }

    // Patient operations
    public void createPatient(FhirPatient patient, FhirCallback<FhirPatient> callback) {
        apiService.createPatient(patient).enqueue(new Callback<FhirPatient>() {
            @Override
            public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create patient: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirPatient> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }



    public void getPatient(String patientId, FhirCallback<FhirPatient> callback) {
        apiService.getPatient(patientId).enqueue(new Callback<FhirPatient>() {
            @Override
            public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Patient not found: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirPatient> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    // Observation operations
    public void createObservation(FhirObservation observation, FhirCallback<FhirObservation> callback) {
        apiService.createObservation(observation).enqueue(new Callback<FhirObservation>() {
            @Override
            public void onResponse(Call<FhirObservation> call, Response<FhirObservation> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create observation: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirObservation> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void getObservationsByPatient(String patientId, FhirCallback<FhirBundle> callback) {
        apiService.getObservationsByPatient(patientId, "vital-signs").enqueue(new Callback<FhirBundle>() {
            @Override
            public void onResponse(Call<FhirBundle> call, Response<FhirBundle> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("No observations found: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirBundle> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    // ServiceRequest operations
    public void createServiceRequest(FhirServiceRequest serviceRequest, FhirCallback<FhirServiceRequest> callback) {
        apiService.createServiceRequest(serviceRequest).enqueue(new Callback<FhirServiceRequest>() {
            @Override
            public void onResponse(Call<FhirServiceRequest> call, Response<FhirServiceRequest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create service request: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirServiceRequest> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void getServiceRequestById(String serviceRequestId, FhirCallback<FhirServiceRequest> callback) {
        apiService.getServiceRequestById(serviceRequestId).enqueue(new Callback<FhirServiceRequest>() {
            @Override
            public void onResponse(Call<FhirServiceRequest> call, Response<FhirServiceRequest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("ServiceRequest not found: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirServiceRequest> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void updateServiceRequest(String serviceRequestId, FhirServiceRequest serviceRequest, FhirCallback<FhirServiceRequest> callback) {
        apiService.updateServiceRequest(serviceRequestId, serviceRequest).enqueue(new Callback<FhirServiceRequest>() {
            @Override
            public void onResponse(Call<FhirServiceRequest> call, Response<FhirServiceRequest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to update service request: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirServiceRequest> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    public void getServiceRequests(String patientId, String status, FhirCallback<FhirBundle> callback) {
        apiService.getServiceRequests(patientId, status).enqueue(new Callback<FhirBundle>() {
            @Override
            public void onResponse(Call<FhirBundle> call, Response<FhirBundle> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("No service requests found: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirBundle> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    // Encounter operations

    public FhirEncounter createEncounterForConsultation(ConsultationRequest request, String patientFhirId, String practitionerId, String doctorName) {
        FhirEncounter encounter = new FhirEncounter();
        encounter.status = "in-progress";

        // Set Class (virtual)
        encounter.encounterClass = new CommonTypes.Coding(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "VR",
                "virtual"
        );

        // --- FIX 1: Construct CodeableConcept correctly ---
        // Set Type (teleconsultation)
        CommonTypes.CodeableConcept encounterType = new CommonTypes.CodeableConcept();
        encounterType.text = "Telemedicine consultation";
        encounterType.coding.add(new CommonTypes.Coding("http://snomed.info/sct", "448337001", "Telemedicine consultation"));
        encounter.type.add(encounterType);
        // --- END OF FIX 1 ---

        // Set Subject (the patient)
        encounter.subject = new CommonTypes.Reference(patientFhirId, request.getPatientName());

        // Set Participant (the doctor)
        FhirEncounter.Participant doctorParticipant = new FhirEncounter.Participant();
        // --- FIX 2: Construct CodeableConcept correctly ---
        CommonTypes.CodeableConcept participantType = new CommonTypes.CodeableConcept();
        participantType.text = "primary performer";
        participantType.coding.add(new CommonTypes.Coding("http://terminology.hl7.org/CodeSystem/v3-ParticipationType", "PPRF", "primary performer"));
        doctorParticipant.type.add(participantType);
        // --- END OF FIX 2 ---
        doctorParticipant.individual = new CommonTypes.Reference(practitionerId, doctorName);
        encounter.participant.add(doctorParticipant);

        // --- FIX 3 & 4: Use the imported Locale and TimeZone ---
        // Set Period (start time)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        encounter.period = new CommonTypes.Period(sdf.format(new Date()), null);
        // --- END OF FIX 3 & 4 ---

        // Set Reason
        if (request.getReason() != null && !request.getReason().isEmpty()) {
            CommonTypes.CodeableConcept reasonCode = new CommonTypes.CodeableConcept();
            reasonCode.text = request.getReason();
            encounter.reasonCode.add(reasonCode);
        }

        return encounter;
    }

    public void createEncounter(FhirEncounter encounter, FhirCallback<FhirEncounter> callback) {
        apiService.createEncounter(encounter).enqueue(new Callback<FhirEncounter>() {
            @Override
            public void onResponse(Call<FhirEncounter> call, Response<FhirEncounter> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create encounter: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirEncounter> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    // Communication operations
    public void createCommunication(FhirCommunication communication, FhirCallback<FhirCommunication> callback) {
        apiService.createCommunication(communication).enqueue(new Callback<FhirCommunication>() {
            @Override
            public void onResponse(Call<FhirCommunication> call, Response<FhirCommunication> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create communication: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<FhirCommunication> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
}