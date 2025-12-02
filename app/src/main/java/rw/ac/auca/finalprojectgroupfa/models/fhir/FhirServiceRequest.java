package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class FhirServiceRequest extends FhirResource {

    @SerializedName("status")
    public String status = "active";

    @SerializedName("intent")
    public String intent = "order";

    @SerializedName("priority")
    public String priority = "routine";

    @SerializedName("code")
    public CommonTypes.CodeableConcept code = new CommonTypes.CodeableConcept();

    @SerializedName("subject")
    public CommonTypes.Reference subject;

    @SerializedName("encounter")
    public CommonTypes.Reference encounter;

    @SerializedName("occurrenceDateTime")
    public String occurrenceDateTime;

    @SerializedName("authoredOn")
    public String authoredOn;

    @SerializedName("requester")
    public CommonTypes.Reference requester;

    @SerializedName("performer")
    public List<CommonTypes.Reference> performer = new ArrayList<>();

    @SerializedName("reasonCode")
    public List<CommonTypes.CodeableConcept> reasonCode = new ArrayList<>();

    @SerializedName("note")
    public List<FhirObservation.Annotation> note = new ArrayList<>();
    public FhirServiceRequest() {
        super();
        this.resourceType = "ServiceRequest";
        // Initialize lists and objects to prevent NullPointerExceptions
        this.reasonCode = new ArrayList<>();
        this.note = new ArrayList<>();
        this.performer = new ArrayList<>();
        this.subject = new CommonTypes.Reference(); // Crucial initialization
        this.encounter = new CommonTypes.Reference();
        this.requester = new CommonTypes.Reference();
        this.code = new CommonTypes.CodeableConcept();
    }
}