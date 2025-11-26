package rw.ac.auca.finalprojectgroupfa.models.fhir;


import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
public class CommonTypes {

    public static class CodeableConcept {
        @SerializedName("coding")
        public List<Coding> coding = new ArrayList<>();
        @SerializedName("text")
        public String text;

        public CodeableConcept() {}

        public CodeableConcept(String system, String code, String display) {
            this.coding.add(new Coding(system, code, display));
        }
    }

    public static class Coding {
        @SerializedName("system")
        public String system;

        @SerializedName("code")
        public String code;

        @SerializedName("display")
        public String display;

        public Coding(String system, String code, String display) {
            this.system = system;
            this.code = code;
            this.display = display;
        }
    }

    public static class Reference {
        @SerializedName("reference")
        public String reference;

        @SerializedName("display")
        public String display;

        public Reference(String reference) {
            this.reference = reference;
        }

        public Reference(String reference, String display) {
            this.reference = reference;
            this.display = display;
        }

        public Reference() {

        }
    }

    public static class Quantity {
        @SerializedName("value")
        public double value;

        @SerializedName("unit")
        public String unit;

        @SerializedName("system")
        public String system;

        @SerializedName("code")
        public String code;

        public Quantity(double value, String unit, String system, String code) {
            this.value = value;
            this.unit = unit;
            this.system = system;
            this.code = code;
        }
    }

    public static class Period {
        @SerializedName("start")
        public String start;

        @SerializedName("end")
        public String end;

        public Period(String start, String end) {
            this.start = start;
            this.end = end;
        }
    }
}