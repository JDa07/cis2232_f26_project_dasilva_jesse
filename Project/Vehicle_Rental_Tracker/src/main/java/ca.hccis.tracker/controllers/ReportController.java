package ca.hccis.tracker.controllers;

import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import ca.hccis.tracker.entity.ReportTracker;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller to administer reports of the project
 *
 * @author Jesse Da Silva
 * @since 15/10/2026
 */

@Controller
@RequestMapping("/report")
public class ReportController {

    public static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    private static final List<String> VEHICLE_TYPES = List.of("Car", "Truck", "Electric", "Van");
    private static final List<String> PERIODS = List.of("weekly", "monthly", "yearly", "all");

    private final RentalRepository repository;

    public ReportController(RentalRepository repository) {
        this.repository = repository;
    }

    /**
     * Send the user to list of reports view
     *
     * @param model
     * @param session
     * @return To appropriate view
     * @author Jesse Da Silva
     * @since 15/10/2026
     */

    @RequestMapping("")
    public String home(Model model, HttpSession session) {
        logger.info("Running the reports controller base method");
        return "report/list";
    }

    /**
     * Method to send user to customer name report
     *
     * @param model
     * @return view for list
     * @author Jesse Da Silva
     * @since 15/10/2026
     */

    @RequestMapping("/tracker/name")
    public String reportTrackerName(Model model) {
        logger.info("Running the reports controller tracker name method");
        model.addAttribute("reportInput", new ReportTracker());
        model.addAttribute("vehicleTypes", VEHICLE_TYPES);
        return "report/reportTrackerName";
    }

    /**
     * Rental income report for a rolling window that ends today: the last 7 days (weekly),
     * the last month (monthly), the last year (yearly), or all rentals (all).
     * It can be limited to one vehicle type.
     *
     * @param type   All, Car, Truck, Electric or Van
     * @param period weekly, monthly, yearly or all
     * @param model
     * @return view with the chart and table
     */

    @RequestMapping("/tracker/rental")
    public String reportTrackerRental(@RequestParam(defaultValue = "All") String type,
                                      @RequestParam(defaultValue = "monthly") String period,
                                      Model model) {
        logger.info("Running the reports controller income report: type={}, period={}", type, period);

        // Fall back to the defaults if someone edits the URL with a value we don't know
        if (!type.equals("All") && !VEHICLE_TYPES.contains(type)) {
            type = "All";
        }
        if (!PERIODS.contains(period)) {
            period = "monthly";
        }

        // The rolling window: from the same date one week / month / year ago, up to and including today
        LocalDate today = LocalDate.now();
        LocalDate windowStart;
        String windowLabel;
        switch (period) {
            case "weekly" -> {
                windowStart = today.minusWeeks(1);
                windowLabel = "Last 7 days";
            }
            case "yearly" -> {
                windowStart = today.minusYears(1);
                windowLabel = "Last year";
            }
            case "all" -> {
                windowStart = null;         // no start date: every rental counts
                windowLabel = "All time";
            }
            default -> {
                windowStart = today.minusMonths(1);
                windowLabel = "Last month";
            }
        }

        List<String> shownTypes = type.equals("All") ? VEHICLE_TYPES : List.of(type);

        // Every shown type starts at 0 so a type with no rentals in the window still appears
        Map<String, Double> incomeByType = new LinkedHashMap<>();
        Map<String, Integer> countByType = new LinkedHashMap<>();
        for (String shownType : shownTypes) {
            incomeByType.put(shownType, 0.0);
            countByType.put(shownType, 0);
        }

        int skipped = 0;
        for (VehicleRentalTrackerData rental : repository.findAll()) {
            String rentalType = rental.getVehicleType();
            if (rentalType == null || !shownTypes.contains(rentalType)) {
                continue;
            }

            // All time has no date limits, so the rental date is not checked at all
            if (windowStart != null) {
                LocalDate date;
                try {
                    date = LocalDate.parse(rental.getRentDate());   // yyyy-MM-dd
                } catch (DateTimeParseException | NullPointerException e) {
                    skipped++;      // the date text is not a real date, so it cannot be placed in the window
                    continue;
                }

                // Only rentals dated inside the window count
                if (date.isBefore(windowStart) || date.isAfter(today)) {
                    continue;
                }
            }

            incomeByType.merge(rentalType, rental.getSaleTotal(), Double::sum);
            countByType.merge(rentalType, 1, Integer::sum);
        }

        // Highest income first, rounded to 2 decimal places
        Map<String, Double> sortedIncome = incomeByType.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> round2(entry.getValue()),
                        (a, b) -> a,
                        LinkedHashMap::new));

        double totalIncome = round2(sortedIncome.values().stream().mapToDouble(Double::doubleValue).sum());
        int totalCount = countByType.values().stream().mapToInt(Integer::intValue).sum();

        List<String> typeOptions = new ArrayList<>();
        typeOptions.add("All");
        typeOptions.addAll(VEHICLE_TYPES);

        model.addAttribute("typeOptions", typeOptions);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedPeriod", period);
        model.addAttribute("windowLabel", windowLabel);
        model.addAttribute("windowStart", windowStart == null ? null : windowStart.toString());
        model.addAttribute("windowEnd", today.toString());
        model.addAttribute("incomeByType", sortedIncome);
        model.addAttribute("countByType", countByType);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("skipped", skipped);
        return "report/reportTrackerRental";
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Process name report
     *
     * @param model
     * @param reportTracker Object containing inputs for the report
     * @return view to show report
     * @author Jesse Da Silva
     * @since 15/10/2026
     */

    @PostMapping("/tracker/name/submit")
    public String reportTrackerNameSubmit(Model model, @ModelAttribute("reportInput") ReportTracker reportTracker) {

        // Any of the three boxes can be left empty (all empty shows every rental). The names match from the start of the name.
        String firstName = clean(reportTracker.getfName());
        String lastName = clean(reportTracker.getlName());
        String vehicleType = clean(reportTracker.getVehicleType());

        // Ignore a vehicle type that is not in the list (for example if the form was edited by hand)
        if (!vehicleType.isEmpty() && !VEHICLE_TYPES.contains(vehicleType)) {
            vehicleType = "";
        }

        logger.info("Search from input form: first='{}' last='{}' type='{}'", firstName, lastName, vehicleType);

        model.addAttribute("vehicleTypes", VEHICLE_TYPES);
        model.addAttribute("reportInput", reportTracker);

        // With every box empty the search has no limits, so it returns all rentals

        VehicleRentalTrackerBO vehicleRentalTrackerBO = new VehicleRentalTrackerBO();
        ArrayList<VehicleRentalTrackerData> list =
                vehicleRentalTrackerBO.processSelectByCriteria(firstName, lastName, vehicleType);
        reportTracker.setVehicleRentalTrackerData(list);

        if (list == null || list.isEmpty()) {
            model.addAttribute("message", "No rentals found matching that search.");
            logger.info("No data found for the search");
        }

        return "report/reportTrackerName";
    }

    /** Null becomes empty text, and the spaces at the ends are removed */
    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

}