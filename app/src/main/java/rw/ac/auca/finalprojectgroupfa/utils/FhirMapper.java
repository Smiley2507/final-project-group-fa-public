package rw.ac.auca.finalprojectgroupfa.utils;


import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.fhir.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FhirMapper {
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault());

    // Map local Patient to FHIR Patient
    public static FhirPatient mapPatientToFhir(Patient localPatient) {
        FhirPatient fhirPatient = new FhirPatient();

        // Set identifier
        FhirPatient.Identifier identifier = new FhirPatient.Identifier(
                "https://telehealth.rw", localPatient.getLocalUUID()
        );
        fhirPatient.identifier.add(identifier);

        // Set name
        FhirPatient.HumanName name = new FhirPatient.HumanName();
        name.family = localPatient.getName(); // Simple mapping - in real app, split first/last name
        name.given.add(localPatient.getName());
        fhirPatient.name.add(name);

        // Set gender
        fhirPatient.gender = mapGender(localPatient.getGender());

        // Set telecom (contact)
        if (localPatient.getContactNumber() != null && !localPatient.getContactNumber().isEmpty()) {
            FhirPatient.ContactPoint telecom = new FhirPatient.ContactPoint();
            telecom.system = "phone";
            telecom.value = localPatient.getContactNumber();
            telecom.use = "home";
            fhirPatient.telecom.add(telecom);
        }

        // Set address
        if (localPatient.getVillage() != null && !localPatient.getVillage().isEmpty()) {
            FhirPatient.Address address = new FhirPatient.Address();
            address.text = localPatient.getVillage();
            address.district = localPatient.getVillage();
            address.country = "RW";
            fhirPatient.address.add(address);
        }

        return fhirPatient;
    }

    // Map local Observation to FHIR Observation
    public static FhirObservation mapObservationToFhir(ObservationDraft localObservation, String patientFhirId) {
        FhirObservation fhirObservation = new FhirObservation();

        // Set category
        CommonTypes.CodeableConcept category = new CommonTypes.CodeableConcept(
                "http://terminology.hl7.org/CodeSystem/observation-category",
                "vital-signs",
                "Vital Signs"
        );
        fhirObservation.category.add(category);

        // Set subject
        fhirObservation.subject = new CommonTypes.Reference("Patient/" + patientFhirId);

        // Set effective time
        fhirObservation.effectiveDateTime = DATE_FORMAT.format(localObservation.getRecordedAt());
        fhirObservation.issued = DATE_FORMAT.format(new Date());

        // Add temperature component
        if (localObservation.getTemperature() > 0) {
            FhirObservation.Component tempComponent = new FhirObservation.Component();
            tempComponent.code = new CommonTypes.CodeableConcept(
                    "http://loinc.org",
                    "8310-5",
                    "Body temperature"
            );
            tempComponent.valueQuantity = new CommonTypes.Quantity(
                    localObservation.getTemperature(),
                    "C",
                    "http://unitsofmeasure.org",
                    "Cel"
            );
            fhirObservation.component.add(tempComponent);
        }

        // Add blood pressure components
        if (localObservation.getSystolicBP() > 0) {
            FhirObservation.Component sysComponent = new FhirObservation.Component();
            sysComponent.code = new CommonTypes.CodeableConcept(
                    "http://loinc.org",
                    "8480-6",
                    "Systolic blood pressure"
            );
            sysComponent.valueQuantity = new CommonTypes.Quantity(
                    localObservation.getSystolicBP(),
                    "mm[Hg]",
                    "http://unitsofmeasure.org",
                    "mm[Hg]"
            );
            fhirObservation.component.add(sysComponent);
        }

        if (localObservation.getDiastolicBP() > 0) {
            FhirObservation.Component diaComponent = new FhirObservation.Component();
            diaComponent.code = new CommonTypes.CodeableConcept(
                    "http://loinc.org",
                    "8462-4",
                    "Diastolic blood pressure"
            );
            diaComponent.valueQuantity = new CommonTypes.Quantity(
                    localObservation.getDiastolicBP(),
                    "mm[Hg]",
                    "http://unitsofmeasure.org",
                    "mm[Hg]"
            );
            fhirObservation.component.add(diaComponent);
        }

        // Add heart rate component
        if (localObservation.getHeartRate() > 0) {
            FhirObservation.Component hrComponent = new FhirObservation.Component();
            hrComponent.code = new CommonTypes.CodeableConcept(
                    "http://loinc.org",
                    "8867-4",
                    "Heart rate"
            );
            hrComponent.valueQuantity = new CommonTypes.Quantity(
                    localObservation.getHeartRate(),
                    "/min",
                    "http://unitsofmeasure.org",
                    "/min"
            );
            fhirObservation.component.add(hrComponent);
        }

        // Add symptoms as note
        if (localObservation.getSymptoms() != null && !localObservation.getSymptoms().isEmpty()) {
            FhirObservation.Annotation note = new FhirObservation.Annotation(localObservation.getSymptoms());
            fhirObservation.note.add(note);
        }

        return fhirObservation;
    }

    private static String mapGender(String localGender) {
        if (localGender == null) return "unknown";
        switch (localGender.toLowerCase()) {
            case "male": return "male";
            case "female": return "female";
            case "other": return "other";
            default: return "unknown";
        }
    }
}