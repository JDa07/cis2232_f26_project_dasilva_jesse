package info.hccis.main;

import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;

/**
 * @author Jesse Da Silva
 * @since 2026-12-04
 */
public class Controller {

    private static final String DEFAULT_URL=
            "http://localhost:8080/api/VehicleRentalTrackerService/v1/vehicleRentals";

    private static final String DEFAULT_JSON = "{"
            + "\"rentDate\": \"2026-12-03\","
            + "\"custFName\": \"Test\","
            + "\"custLName\": \"User\","
            + "\"custAddress\": \"1 Main St\","
            + "\"vehicleColour\": \"Blue\","
            + "\"vehicleType\": \"Car\","
            + "\"rentalTimeDays\": 2"
            + "}";

    public static void main(String[] args) {

        String input1 = CisUtility.getInputString("Enter the end point, leave blank for default");
        if(input1 == null || input1.isEmpty()){
            input1 = DEFAULT_URL;
        }
        String parameter = CisUtility.getInputString("Enter the parameter input for the service");
        if(parameter == null || parameter.isEmpty()){
            parameter = DEFAULT_JSON;
        }

        String result = (String) UtilityRest.postUsingRest(input1, parameter );
        System.out.println(result);


    }
}