package ca.hccis.tracker.lookup;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Calls the NHSTA vPIC REST API
 * Looks up vehicle models
 *
 * @author Jesse Da Silva
 * @since 2026-12-07
 */
@Service
public class VehicleLookupService {

    private static final String BASE_URL = "https://vpic.nhtsa.dot.gov/api/vehicles";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Get NHSTA model lists for make and model year
     *
     * @param make
     * @param year
     * @return the models. Empty if cannot be found
     * @throws RestClientException if API cannot be reached
     */
    public List<NhtsaModel>
    getModelsForMakeYear(String make, int year) throws RestClientException {
        URI uri = UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/GetModelsForMakeYear/make/{make}/modelyear/{year}")
                .queryParam("format", "json")
                .buildAndExpand(make, year)
                .encode()
                .toUri();
        System.out.println("Calling web service: " + uri);
        NhtsaModelResponse response = restTemplate.getForObject(uri, NhtsaModelResponse.class);

        if (response == null || response.getResults() == null){
            return new ArrayList<>();
        }
        return response.getResults();
    }
}
