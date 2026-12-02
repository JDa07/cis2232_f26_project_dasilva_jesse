package ca.hccis.tracker.controllers;

import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import ca.hccis.tracker.entity.ReportTracker;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;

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

    // CHANGED: repository injected so the rental information page can load all rentals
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
        return "report/reportTrackerRental";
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
        return "report/reportTrackerName";
    }

    /**
     * Method to send user to vehicle rental information page.
     * CHANGED: now loads every rental so the page can list them with CRUD links.
     *
     * @param model
     * @return view for list
     * @author Jesse Da Silva
     * @since 15/10/2026
     */

    @RequestMapping("/tracker/rental")
    public String reportTrackerRental(Model model) {
        logger.info("Running the reports controller rental info method");
        model.addAttribute("rentals", repository.findAll(Sort.by(Sort.Direction.DESC, "saleTotal")));
        return "report/reportTrackerRental";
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

        String firstName = reportTracker.getfName() == null ? "" : reportTracker.getfName().trim();
        String lastName = reportTracker.getlName() == null ? "" : reportTracker.getlName().trim();

        logger.info("Name from input form: {} {}",  firstName, lastName);

        VehicleRentalTrackerBO vehicleRentalTrackerBO = new VehicleRentalTrackerBO();
        ArrayList<VehicleRentalTrackerData> list =
                vehicleRentalTrackerBO.processSelectAllByCustomerName(firstName, lastName);
        reportTracker.setVehicleRentalTrackerData(list);

        if (list == null || list.isEmpty()) {
            model.addAttribute("message", "There are no records found under that name.");
            logger.info("No data found for {} {}", firstName, lastName);
        }

        model.addAttribute("reportInput", reportTracker);

        return "report/reportTrackerName";
    }


}