package ca.hccis.tracker.repositories;

import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository <VehicleRentalTrackerData, Integer>{

    /**
     * Search rentals by the start of the first name, the start of the last name and the vehicle type.
     * The name patterns arrive ready to use (for example "B%"), with any typed % or _ escaped using !.
     * A pattern of just "%" matches every name, and an empty vehicle type matches every type, so a
     * criterion that was left blank does not limit the search. The Pageable limits the number of rows.
     */
    @Query("""
            SELECT r FROM VehicleRentalTrackerData r
            WHERE LOWER(r.custFName) LIKE LOWER(:firstPattern) ESCAPE '!'
              AND LOWER(r.custLName) LIKE LOWER(:lastPattern) ESCAPE '!'
              AND (:vehicleType = '' OR r.vehicleType = :vehicleType)
            ORDER BY r.saleID
            """)
    List<VehicleRentalTrackerData> search(@Param("firstPattern") String firstPattern,
                                          @Param("lastPattern") String lastPattern,
                                          @Param("vehicleType") String vehicleType,
                                          Pageable pageable);

    /** How many rentals match the same search, ignoring the row limit */
    @Query("""
            SELECT COUNT(r) FROM VehicleRentalTrackerData r
            WHERE LOWER(r.custFName) LIKE LOWER(:firstPattern) ESCAPE '!'
              AND LOWER(r.custLName) LIKE LOWER(:lastPattern) ESCAPE '!'
              AND (:vehicleType = '' OR r.vehicleType = :vehicleType)
            """)
    long countSearch(@Param("firstPattern") String firstPattern,
                     @Param("lastPattern") String lastPattern,
                     @Param("vehicleType") String vehicleType);

}