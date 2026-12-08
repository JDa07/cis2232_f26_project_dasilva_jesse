package ca.hccis.tracker.lookup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Vehicle model is returned by the NHTSA vPIC API
 *
 * @author Jesse Da Silva
 * @since 2026-12-07
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class NhtsaModel {

    @JsonProperty("Make_ID")
    private Integer makeId;

    @JsonProperty("Make_Name")
    private String makeName;

    @JsonProperty("Model_ID")
    private Integer modelId;

    @JsonProperty("Model_Name")
    private String modelName;

    public Integer getMakeId() {
        return makeId;
    }

    public String getMakeName() {
        return makeName;
    }

    public Integer getModelId() {
        return modelId;
    }

    public String getModelName() {
        return modelName;
    }
}
