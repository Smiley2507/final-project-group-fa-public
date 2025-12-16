package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class FhirObservation extends FhirResource {

    public FhirObservation() {
        super();
        this.resourceType = "Observation";
    }

    @SerializedName("status")
    public String status = "final";

    @SerializedName("category")
    public List<CommonTypes.CodeableConcept> category = new ArrayList<>();

    @SerializedName("code")
    public CommonTypes.CodeableConcept code = new CommonTypes.CodeableConcept();

    @SerializedName("subject")
    public CommonTypes.Reference subject;

    @SerializedName("encounter")
    public CommonTypes.Reference encounter;

    @SerializedName("effectiveDateTime")
    public String effectiveDateTime;

    @SerializedName("issued")
    public String issued;

    @SerializedName("performer")
    public List<CommonTypes.Reference> performer = new ArrayList<>();

    @SerializedName("valueQuantity")
    public CommonTypes.Quantity valueQuantity;

    @SerializedName("component")
    public List<Component> component = new ArrayList<>();

    @SerializedName("note")
    public List<Annotation> note = new ArrayList<>();

    public static class Component {
        @SerializedName("code")
        public CommonTypes.CodeableConcept code = new CommonTypes.CodeableConcept();

        @SerializedName("valueQuantity")
        public CommonTypes.Quantity valueQuantity;
    }

    public static class Annotation {
        @SerializedName("text")
        public String text;

        public Annotation(String text) {
            this.text = text;
        }
    }
}