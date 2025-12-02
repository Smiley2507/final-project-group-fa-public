package rw.ac.auca.finalprojectgroupfa.models.fhir;

import com.google.gson.annotations.SerializedName;

/**
 * Minimal FHIR Meta representation.
 *
 * NOTE: We intentionally do NOT set lastUpdated on the client side.
 * HAPI FHIR was rejecting resources because our previous value
 * ("Wed Nov 26 01:56:02 GMT+02:00 2025") was not a valid FHIR dateTime.
 * The server will populate lastUpdated automatically.
 */
public class Meta {
    @SerializedName("versionId")
    public String versionId;

    @SerializedName("lastUpdated")
    public String lastUpdated;

    @SerializedName("source")
    public String source;

    public Meta() {
        // leave all fields null; let the FHIR server manage meta
    }
}