package ca.hccis.tracker.lookup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
/**
 * List results
 *
 * @author Jesse Da Silva
 * @since 2026-12-07
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public class NhtsaModelResponse {

    @JsonProperty("Count")
    private int count;

    @JsonProperty("Results")
    private List<NhtsaModel> results;

    public List<NhtsaModel> getResults() {
        return results;
    }

    public int getCount() {
        return count;
    }
}
