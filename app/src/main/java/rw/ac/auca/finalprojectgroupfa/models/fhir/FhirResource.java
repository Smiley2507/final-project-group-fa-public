package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class FhirResource implements Serializable {
    @SerializedName("resourceType")
    public String resourceType;

    @SerializedName("id")
    public String id;

    @SerializedName("meta")
    public Meta meta;

    public FhirResource() {
        this.meta = new Meta();
    }

    public FhirResource(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}