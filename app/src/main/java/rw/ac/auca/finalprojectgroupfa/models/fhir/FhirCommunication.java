package rw.ac.auca.finalprojectgroupfa.models.fhir;


import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class FhirCommunication extends FhirResource {

    public FhirCommunication() {
        super();
        this.resourceType = "Communication";
    }

    @SerializedName("status")
    public String status = "completed";

    @SerializedName("category")
    public List<CommonTypes.CodeableConcept> category = new ArrayList<>();

    @SerializedName("subject")
    public CommonTypes.Reference subject;

    @SerializedName("encounter")
    public CommonTypes.Reference encounter;

    @SerializedName("sent")
    public String sent;

    @SerializedName("received")
    public String received;

    @SerializedName("sender")
    public CommonTypes.Reference sender;

    @SerializedName("recipient")
    public List<CommonTypes.Reference> recipient = new ArrayList<>();

    @SerializedName("payload")
    public List<Payload> payload = new ArrayList<>();

    @SerializedName("medium")
    public List<CommonTypes.CodeableConcept> medium = new ArrayList<>();

    public static class Payload {
        @SerializedName("contentString")
        public String contentString;

        public Payload(String contentString) {
            this.contentString = contentString;
        }
    }
}