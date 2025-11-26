package rw.ac.auca.finalprojectgroupfa.api;


import rw.ac.auca.finalprojectgroupfa.models.fhir.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface FhirApiService {

    // Patient endpoints
    @POST("Patient")
    Call<FhirPatient> createPatient(@Body FhirPatient patient);

    @GET("Patient/{id}")
    Call<FhirPatient> getPatient(@Path("id") String id);

    @PUT("Patient/{id}")
    Call<FhirPatient> updatePatient(@Path("id") String id, @Body FhirPatient patient);


    @GET("Patient")
    Call<FhirBundle> searchPatients(@Query("name") String name,
                                    @Query("birthdate") String birthdate,
                                    @Query("identifier") String identifier);

    // Observation endpoints
    @POST("Observation")
    Call<FhirObservation> createObservation(@Body FhirObservation observation);

    @GET("Observation")
    Call<FhirBundle> getObservationsByPatient(@Query("patient") String patientId,
                                              @Query("category") String category);

    // ServiceRequest endpoints
    @POST("ServiceRequest")
    Call<FhirServiceRequest> createServiceRequest(@Body FhirServiceRequest serviceRequest);

    @GET("ServiceRequest")
    Call<FhirBundle> getServiceRequests(@Query("patient") String patientId,
                                        @Query("status") String status);

    @GET("ServiceRequest/{id}")
    Call<FhirServiceRequest> getServiceRequestById(@Path("id") String id);

    @PUT("ServiceRequest/{id}")
    Call<FhirServiceRequest> updateServiceRequest(@Path("id") String id,
                                                  @Body FhirServiceRequest serviceRequest);

    // Encounter endpoints
    @POST("Encounter")
    Call<FhirEncounter> createEncounter(@Body FhirEncounter encounter);

    @GET("Encounter")
    Call<FhirBundle> getEncountersByPatient(@Query("patient") String patientId,
                                            @Query("status") String status);

    @PUT("Encounter/{id}")
    Call<FhirEncounter> updateEncounter(@Path("id") String id,
                                        @Body FhirEncounter encounter);

    // Communication endpoints
    @POST("Communication")
    Call<FhirCommunication> createCommunication(@Body FhirCommunication communication);

    @GET("Communication")
    Call<FhirBundle> getCommunicationsByEncounter(@Query("encounter") String encounterId);
}
