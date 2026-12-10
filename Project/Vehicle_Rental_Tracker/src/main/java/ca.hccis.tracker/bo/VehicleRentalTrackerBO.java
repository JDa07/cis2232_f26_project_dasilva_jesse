package ca.hccis.tracker.bo;

import ca.hccis.tracker.dao.VehicleRentalTrackerDAO;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.util.CisUtilityFile;

import java.util.ArrayList;

public class VehicleRentalTrackerBO {
    //CONSTANTS//
    public static final int CAR_PRICE = 35;
    public static final int TRUCK_PRICE = 40;
    public static final int ELECTRIC_PRICE = 45;
    public static final int VAN_PRICE = 49;
    public static final double TAX_RATE = 1.15;

    public static Double calculateSaleTotal(VehicleRentalTrackerData data) {
        double costOfVehicle;

        if (data.getVehicleType() == null){
            data.setSaleTotal(0);
            return 0.0;
        }

        costOfVehicle = switch (data.getVehicleType().toLowerCase()) {
            case "car" -> CAR_PRICE;
            case "truck" -> TRUCK_PRICE;
            case "electric" -> ELECTRIC_PRICE;
            case "van" -> VAN_PRICE;
            default -> 0;
        };
        double total = (costOfVehicle * data.getRentalTimeDays()) * TAX_RATE;
        total = Math.round(total * 100.0) / 100.0;   // round to 2 decimal places
        data.setSaleTotal(total);
        return total;
    }

    /**
     * Get all rentals for customer and write data to file
     * @param firstName customer first name
     * @param lastName customer last name
     * @return list of matching rentals
     */

    public ArrayList<VehicleRentalTrackerData> processSelectAllByCustomerName (String firstName, String lastName) {

        VehicleRentalTrackerDAO dao = new VehicleRentalTrackerDAO();
        ArrayList<VehicleRentalTrackerData> rentals = dao.selectAllByCustomerName(firstName, lastName);

        //Write report to file
        CisUtilityFile.writeReportToFile("customerNameReport", rentals);
        return rentals;
    }

    /**
     * Search rentals by any combination of first name, last name (each matches from the start)
     * and vehicle type, then write the data to file.
     *
     * @param firstName   start of the customer first name, or blank to ignore
     * @param lastName    start of the customer last name, or blank to ignore
     * @param vehicleType Car, Truck, Electric or Van, or blank for any type
     * @return list of matching rentals
     */
    public ArrayList<VehicleRentalTrackerData> processSelectByCriteria(String firstName, String lastName, String vehicleType) {

        VehicleRentalTrackerDAO dao = new VehicleRentalTrackerDAO();
        ArrayList<VehicleRentalTrackerData> rentals = dao.selectAllByCriteria(firstName, lastName, vehicleType);

        //Write report to file
        CisUtilityFile.writeReportToFile("customerNameReport", rentals);
        return rentals;
    }
}