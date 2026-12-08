package ca.hccis.tracker.controllers;

import ca.hccis.tracker.lookup.NhtsaModel;
import ca.hccis.tracker.lookup.VehicleLookupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

import java.time.Year;
import java.util.List;

/**
 * Controls the vehicle lookup page.
 * Uses the NHTSA vPIC REST API, listing models by make and year
 *
 * @author Jesse Da Silva
 * @since 2026-12-07
 */

@Controller
@RequestMapping("/lookup")
public class VehicleLookupController {

    private static final Logger logger = LoggerFactory.getLogger(VehicleLookupController.class);

    //vPIC has model data from 1981 on
    private static final int MIN_YEAR = 1981;

    private final VehicleLookupService lookupService;

    public VehicleLookupController(VehicleLookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("")
    public String lookup(@RequestParam(required = false) String make,
                         @RequestParam(required = false) Integer year,
                         Model model) {
        int maxYear = Year.now().getValue() + 1;
        model.addAttribute("minYear", MIN_YEAR);
        model.addAttribute("maxYear", maxYear);
        model.addAttribute("make", make);
        model.addAttribute("year", year);

        if((make == null || make.isBlank()) && year == null) {
            return "lookup/vehicleLookup";
        }

        if (make == null || !make.trim().matches("[A-Za-z0-9 \\-]{1,40}")){
            model.addAttribute("message", "Enter a make (e.g. Honda)");
            return "lookup/vehicleLookup";
        }
        if(year == null || year < MIN_YEAR || year > maxYear) {
            model.addAttribute("message", "Enter a model year between " + MIN_YEAR + " and " + maxYear + ".");
            return "lookup/vehicleLookup";
        }

        try {
            List<NhtsaModel> models = lookupService.getModelsForMakeYear(make.trim(), year);
            logger.info("Lookup {} {} returned {} models", make, year, models.size());

            //print to console
            for (NhtsaModel m : models) {
                System.out.println("Make ID: " + m.getMakeId()
                        + " | Make: " + m.getMakeName()
                        + " | Model ID: " + m.getModelId()
                        + " | Model: " + m.getModelName());
            }

            if(models.isEmpty()) {
                model.addAttribute("message", "No models found for " + make.trim() + " in " + year + "." );
            }

            model.addAttribute("models", models);
        } catch(RestClientException e){
            logger.error("NHTSA vehicle lookup failed", e);
            model.addAttribute("message", "The vehicle lookup service is not available right now, try again later");
        }
        return "lookup/vehicleLookup";
    }
}
