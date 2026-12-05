package ca.hccis.tracker.rest;

import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VehicleRentalTrackerServiceTest {

    private RentalRepository repo;
    private VehicleRentalTrackerService service;

    @BeforeEach
    void setUp() {
        repo = mock(RentalRepository.class);
        service = new VehicleRentalTrackerService(repo);
    }

    private VehicleRentalTrackerData validRental() {
        VehicleRentalTrackerData rental = new VehicleRentalTrackerData();
        rental.setRentDate("2026-12-04");
        rental.setCustFName("Test");
        rental.setCustLName("Name");
        rental.setCustAddress("123 Street");
        rental.setVehicleColour("Green");
        rental.setVehicleType("Van");
        rental.setRentalTimeDays(5);
        return rental;
    }

    @Test
    void createWithValidDateReturns201AndCalculatesTotal() {
        when(repo.save(any(VehicleRentalTrackerData.class))).thenAnswer(call -> call.getArgument(0));
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(false);

        ResponseEntity<VehicleRentalTrackerData> response = service.create(validRental(), result);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(281.75, response.getBody().getSaleTotal(), 0.001);
        verify(repo).save(any(VehicleRentalTrackerData.class));
    }

    @Test
    void createInvalidDateReturns400AndDoesNotSave() {
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(true);

        ResponseEntity<VehicleRentalTrackerData> response = service.create(new VehicleRentalTrackerData(), result);

        assertEquals(400, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(repo, never()).save(any(VehicleRentalTrackerData.class));


    }

    @Test
    void getByIdWithExistingRentalReturns200() {
        VehicleRentalTrackerData rental = validRental();
        rental.setSaleID(7);
        when(repo.findById(7)).thenReturn(Optional.of(rental));

        ResponseEntity<VehicleRentalTrackerData> response = service.getById(7);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(7, response.getBody().getSaleID());
    }

    @Test
    void deleteWithUnknownIdReturns404AndDeletesNothing() {
        when(repo.findById(9999)).thenReturn(Optional.empty());

        ResponseEntity<Object> response = service.delete(9999);

        assertEquals(404, response.getStatusCode().value());
        verify(repo, never()).delete(any(VehicleRentalTrackerData.class));
    }
}
