package ca.hccis.tracker.graphql;

import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GraphQL access to vehicle rental data
 *
 * @author Jesse Da Silva
 * @since 2026-12-04
 */
@Controller
public class VehicleRentalTrackerGraphQLController {

    private final RentalRepository repo;
    private final Validator validator;

    public VehicleRentalTrackerGraphQLController(RentalRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    public record RentalInput(String rentDate,
                              String custFName,
                              String custLName,
                              String custAddress,
                              String vehicleColour,
                              String vehicleType,
                              int rentalTimeDays) {

    }

    @QueryMapping
    public List<VehicleRentalTrackerData> rentals() {
        return repo.findAll();
    }

    @QueryMapping
    public VehicleRentalTrackerData rentalById(@Argument Integer saleID) {
        return repo.findById(saleID).orElse(null);
    }

    @MutationMapping
    public VehicleRentalTrackerData createRental(@Argument RentalInput input) {
        return validateAndSave(new VehicleRentalTrackerData(), input);
    }

    @MutationMapping
    public VehicleRentalTrackerData updateRental(@Argument Integer saleID, @Argument RentalInput input) {
        VehicleRentalTrackerData rental = repo.findById(saleID)
                .orElseThrow(() -> new IllegalArgumentException("Rental" + saleID + " not found."));
        return validateAndSave(rental, input);
    }

    @MutationMapping
    public boolean deleteRental(@Argument Integer saleID) {
        if (!repo.existsById(saleID)) {
            return false;
        }
        repo.deleteById(saleID);
        return true;
    }

    private VehicleRentalTrackerData validateAndSave(VehicleRentalTrackerData rental, RentalInput input) {
        rental.setRentDate(input.rentDate);
        rental.setCustFName(input.custFName);
        rental.setCustLName(input.custLName);
        rental.setCustAddress(input.custAddress);
        rental.setVehicleColour(input.vehicleColour);
        rental.setVehicleType(input.vehicleType);
        rental.setRentalTimeDays(input.rentalTimeDays);

        Set<ConstraintViolation<VehicleRentalTrackerData>> violations = validator.validate(rental);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(message);
        }

        VehicleRentalTrackerBO.calculateSaleTotal(rental);
        return repo.save(rental);
    }


}
