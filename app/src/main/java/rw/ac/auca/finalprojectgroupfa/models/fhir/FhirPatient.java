package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class FhirPatient extends FhirResource {

    public FhirPatient() {
        super("Patient");
        this.resourceType = "Patient";
    }

    @SerializedName("identifier")
    public List<Identifier> identifier = new ArrayList<>();

    @SerializedName("name")
    public List<HumanName> name = new ArrayList<>();

    @SerializedName("telecom")
    public List<ContactPoint> telecom = new ArrayList<>();

    @SerializedName("gender")
    public String gender;

    @SerializedName("birthDate")
    public String birthDate;

    @SerializedName("address")
    public List<Address> address = new ArrayList<>();

    @SerializedName("active")
    public boolean active = true;

    // --- START: ADD THESE SETTER METHODS ---

    public void setName(List<HumanName> name) {
        this.name = name;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public static class Identifier {
        @SerializedName("system")
        public String system;

        @SerializedName("value")
        public String value;

        public Identifier(String system, String value) {
            this.system = system;
            this.value = value;
        }
    }

    public static class HumanName {
        @SerializedName("use")
        public String use = "official";

        @SerializedName("family")
        public String family;

        @SerializedName("given")
        public List<String> given = new ArrayList<>();
    }

    public static class ContactPoint {
        @SerializedName("system")
        public String system;

        @SerializedName("value")
        public String value;

        @SerializedName("use")
        public String use;
    }

    public static class Address {
        @SerializedName("use")
        public String use = "home";

        @SerializedName("type")
        public String type = "physical";

        @SerializedName("text")
        public String text;

        @SerializedName("city")
        public String city;

        @SerializedName("district")
        public String district;

        @SerializedName("state")
        public String state;

        @SerializedName("country")
        public String country = "RW";
    }
}