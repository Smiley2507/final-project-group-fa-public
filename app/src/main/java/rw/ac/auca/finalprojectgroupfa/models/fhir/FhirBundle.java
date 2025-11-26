package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirBundle {
    @SerializedName("resourceType")
    public String resourceType = "Bundle";

    @SerializedName("type")
    public String type;

    @SerializedName("total")
    public int total;

    @SerializedName("entry")
    public List<Entry> entry;

    public static class Entry {
        @SerializedName("resource")
        public FhirResource resource;

        @SerializedName("fullUrl")
        public String fullUrl;

        @SerializedName("search")
        public Search search;
    }

    public static class Search {
        @SerializedName("mode")
        public String mode;
    }
}
