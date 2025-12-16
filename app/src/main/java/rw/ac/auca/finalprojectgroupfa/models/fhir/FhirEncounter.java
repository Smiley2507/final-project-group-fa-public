package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class FhirEncounter extends FhirResource {

    public FhirEncounter() {
        super();
        this.resourceType = "Encounter";
    }

    @SerializedName("status")
    public String status = "in-progress";

    @SerializedName("class")
    public CommonTypes.Coding encounterClass;

    @SerializedName("type")
    public List<CommonTypes.CodeableConcept> type = new ArrayList<>();

    @SerializedName("subject")
    public CommonTypes.Reference subject;

    @SerializedName("participant")
    public List<Participant> participant = new ArrayList<>();

    @SerializedName("period")
    public CommonTypes.Period period;

    @SerializedName("reasonCode")
    public List<CommonTypes.CodeableConcept> reasonCode = new ArrayList<>();

    public static class Participant {
        @SerializedName("type")
        public List<CommonTypes.CodeableConcept> type = new ArrayList<>();

        @SerializedName("individual")
        public CommonTypes.Reference individual;

        @SerializedName("period")
        public CommonTypes.Period period;
    }
}