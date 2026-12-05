package info.hccis.model.jpa;

import info.hccis.student.util.CisUtility;

/**
 * @author Jesse Da  Silva
 * @since 2026-12-04
 */
public class VehicleRental {

    private static final String[] VEHICLE_TYPES = {"Car", "Truck", "Electric", "Van"};

    private Integer saleID;
    private String rentDate;
    private String custFName;
    private String custLName;
    private String custAddress;
    private String vehicleType;
    private String vehicleColour;
    private int rentalTimeDays;
    private double saleTotal;

    public VehicleRental() {
        this.rentDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        this.rentalTimeDays = 0;
        this.saleTotal = 0;
    }

    /**
     * Get user input
     */
    public void getInformation() {
        String date;
        do {
            date = CisUtility.getInputString("Enter rental date (yyyy-MM-dd), leave blank to set date for today:");
            if (date == null || date.isEmpty()) {
                date = CisUtility.getCurrentDate("yyyy-MM-dd");
            }
            date = date.trim();
            if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Date must be in yyyy-MM-dd format");
                date = null;
            }
        } while (date == null);
        rentDate = date;

        custFName = validateString("Enter customer first name:");
        custLName = validateString("Enter customer last name:");
        custAddress = validateString("Enter customer address:");
        vehicleColour = validateString("Enter vehicle colour:");

        String type;
        do {
            type = validateVehicleType(
                    CisUtility.getInputString("Enter vehicle type (Car, Truck, Electric, Van):"
                    ));
            if (type == null) {
                System.out.println("Invalid vehicle type");
            }

        } while (type == null);
        vehicleType = type;

        int days;
        do {
            days = CisUtility.getInputInt("Enter amount of days rented (min. 1):");
            if (days < 1) {
                System.out.println("Rental days must be a minimum of 1");
            }
        } while (days < 1);
        rentalTimeDays = days;
    }

    /**
     * Validate user input, ensure they answer required fields
     * @param prompt
     * @return user input validation for required fields
     */
    private static String validateString(String prompt) {
        String value;
        do {
            value = CisUtility.getInputString(prompt);
            value = (value == null) ? "" : value.trim();
            if (value.isEmpty() || value.length() > 50) {
                System.out.println("This field is required, please enter a valid value");
            }
        } while (value.isEmpty() || value.length() > 50);
        return value;
    }

    /**
     * Ensure user enters a valid vehicle type from array
     * @param text
     * @return user input validation for vehicle type
     */
    private static String validateVehicleType(String text) {
        if (text == null) {
            return null;
        }
        for (String type : VEHICLE_TYPES) {
            if (type.equalsIgnoreCase(text.trim())) {
                return type;
            }
        }
        return null;
    }

    public Integer getSaleID() {
        return saleID;
    }

    public void setSaleID(Integer saleID) {
        this.saleID = saleID;
    }

    public String getRentDate() {
        return rentDate;
    }

    public void setRentDate(String rentDate) {
        this.rentDate = rentDate;
    }

    public String getCustFName() {
        return custFName;
    }

    public void setCustFName(String custFName) {
        this.custFName = custFName;
    }

    public String getCustLName() {
        return custLName;
    }

    public void setCustLName(String custLName) {
        this.custLName = custLName;
    }

    public String getCustAddress() {
        return custAddress;
    }

    public void setCustAddress(String custAddress) {
        this.custAddress = custAddress;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleColour() {
        return vehicleColour;
    }

    public void setVehicleColour(String vehicleColour) {
        this.vehicleColour = vehicleColour;
    }

    public int getRentalTimeDays() {
        return rentalTimeDays;
    }

    public void setRentalTimeDays(int rentalTimeDays) {
        this.rentalTimeDays = rentalTimeDays;
    }

    public double getSaleTotal() {
        return saleTotal;
    }

    public void setSaleTotal(double saleTotal) {
        this.saleTotal = saleTotal;
    }

    @Override
    public String toString() {
        return "\n========== VEHICLE RENTAL ==========\n" +
                "Sale ID:        " + saleID + "\n" +
                "Rental Date:    " + rentDate + "\n" +
                "---------------------------------\n" +
                "Customer:       " + custFName + " " + custLName + "\n" +
                "Address:        " + custAddress + "\n" +
                "---------------------------------\n" +
                "Vehicle:        " + vehicleColour + " " + vehicleType + "\n" +
                "Rental Days:    " + rentalTimeDays + "\n" +
                "Sale Total:     $" + String.format("%.2f", saleTotal) + "\n" +
                "=================================";
    }
}
