package ca.hccis.tracker.rest;

import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Secure version of the get all service
 *
 * @Jesse Da Silva
 * @since 2026-12-04
 */

@RestController
@RequestMapping("/apisecure/v1/vehicleRentals")
public class VehicleRentalTrackerSecureService {

    private final RentalRepository repo;

    public VehicleRentalTrackerSecureService(RentalRepository repo) {
        this.repo = repo;
    }

    /**
     * @return HTTP 200 with all rental when the JWT token is valid,
     * 204 if there are none
     */
    @Operation(summary = "Secure service to get all rentals (requires a valid JWT token)")
    @GetMapping
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public ResponseEntity<List<VehicleRentalTrackerData>> getAllRentals() {
        List<VehicleRentalTrackerData> rentals = repo.findAll();

        if (rentals.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(rentals);
    }

}
