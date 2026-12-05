package ca.hccis.tracker.rest;

import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import com.google.gson.Gson;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for accessing using REST API
 *
 * @author Jesse Da Silva
 * @since 2026-12-03
 *
 */
@RestController
@OpenAPIDefinition(info =
@Info (title = "Vehicle Rental Tracker Service", version = "1", description = "Services to work with vehicle rental tracker data"))
@RequestMapping("/api/VehicleRentalTrackerService/v1/vehicleRentals")

public class VehicleRentalTrackerService {

    private final RentalRepository repo;

    @Autowired
    public VehicleRentalTrackerService(RentalRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all rentals
     *
     * @return HTTP 200,
     * 204 if empty
     */
    @Operation(summary = "Service to get all rentals")
    @GetMapping
    public ResponseEntity<List<VehicleRentalTrackerData>> getAllRentals() {

        List<VehicleRentalTrackerData> rentals = repo.findAll();

        if (rentals.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(rentals);
    }

    /**
     * Get a rental by its sale ID
     *
     * @return HTTP 200,
     * 404 if it does not exist
     */

    @GetMapping("/{saleID}")
    public ResponseEntity<VehicleRentalTrackerData> getById(@PathVariable Integer saleID) {

        return repo.findById(saleID)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     *
     * Delete rental by sale ID
     *
     * @return HTTP 204,
     * 404 if it does not exist
     */
    @DeleteMapping("/{saleID}")
    public ResponseEntity<Object> delete(@PathVariable Integer saleID) {

        Optional<VehicleRentalTrackerData> existingRental = repo.findById(saleID);

        if (existingRental.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        repo.delete(existingRental.get());
        return ResponseEntity.noContent().build();
    }

    /**
     *
     * Create rental
     *
     * @return HTTP 201,
     * 400 if data is invalid
     */
    @PostMapping
    public ResponseEntity<VehicleRentalTrackerData> create
            (@Valid @RequestBody VehicleRentalTrackerData rental,
             BindingResult result) {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }

        rental.setSaleID(null);
        VehicleRentalTrackerBO.calculateSaleTotal(rental);
        VehicleRentalTrackerData saved = repo.save(rental);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     *
     * Update rental information
     *
     * @return HTTP 200,
     * 400 if invalid,
     * 401 if it does not exist
     */
    @PutMapping("/{saleID}")
    public ResponseEntity<VehicleRentalTrackerData> update(
            @PathVariable Integer saleID,
            @Valid @RequestBody VehicleRentalTrackerData rental,
            BindingResult result) {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        if(!repo.existsById(saleID)) {
            return ResponseEntity.notFound().build();
        }

        rental.setSaleID(saleID);
        VehicleRentalTrackerBO.calculateSaleTotal(rental);
        VehicleRentalTrackerData saved = repo.save(rental);

        return ResponseEntity.ok(saved);
    }

}