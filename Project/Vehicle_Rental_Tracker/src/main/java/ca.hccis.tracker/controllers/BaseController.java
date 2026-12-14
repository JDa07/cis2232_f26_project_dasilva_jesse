package ca.hccis.tracker.controllers;

import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class BaseController {

    private static final Logger logger = LoggerFactory.getLogger(BaseController.class);

    private static final List<String> VEHICLE_TYPES = List.of("Car", "Truck", "Electric", "Van");
    private static final List<String> ROW_LIMITS = List.of("10", "25", "50", "100", "all");

    private final RentalRepository repository;

    public BaseController(RentalRepository repository) {
        this.repository = repository;
    }

    /**
     *
     * Drop-down of vehicle types on add/edit form
     */
    @ModelAttribute("vehicleTypes")
    public List<String> vehicleTypes() {
        return List.of("Car", "Truck", "Electric", "Van");
    }

    /**
     * Home page (rentals chart)
     */
    @RequestMapping("/")
    public String index(Model model) {
        model.addAttribute("rentals", repository.findAll());
        return "index";
    }

    /**
     * List rentals, with search by first name, last name and vehicle type, and a limit on the rows shown.
     * The names match from the start (B finds Bob and Barbara). A blank box does not limit the search.
     */
    @RequestMapping({"/vehiclerentaltracker", "/vehiclerentaltracker/list"})
    public String list(@RequestParam(defaultValue = "") String firstName,
                       @RequestParam(defaultValue = "") String lastName,
                       @RequestParam(defaultValue = "") String vehicleType,
                       @RequestParam(defaultValue = "25") String limit,
                       Model model){
        logger.info("Listing rentals: first='{}' last='{}' type='{}' limit={}", firstName, lastName, vehicleType, limit);

        firstName = firstName.trim();
        lastName = lastName.trim();
        vehicleType = vehicleType.trim();

        // Ignore values we do not know (for example if the address was edited by hand)
        if (!vehicleType.isEmpty() && !VEHICLE_TYPES.contains(vehicleType)) {
            vehicleType = "";
        }
        if (!ROW_LIMITS.contains(limit)) {
            limit = "25";
        }

        String firstPattern = escapeLike(firstName) + "%";
        String lastPattern = escapeLike(lastName) + "%";

        Pageable pageable = limit.equals("all") ? Pageable.unpaged() : PageRequest.of(0, Integer.parseInt(limit));

        List<VehicleRentalTrackerData> rentals = repository.search(firstPattern, lastPattern, vehicleType, pageable);
        long totalMatches = repository.countSearch(firstPattern, lastPattern, vehicleType);

        model.addAttribute("rentals", rentals);
        model.addAttribute("totalMatches", totalMatches);
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("vehicleType", vehicleType);
        model.addAttribute("limit", limit);
        return "rentals/list";
    }

    /** Make a typed % or _ match itself instead of acting as a LIKE wildcard (the escape character is !) */
    private String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    /**
     * Show empty form to add rental
     */
    @RequestMapping("/vehiclerentaltracker/add")
    public String add(Model model){
        model.addAttribute("rental",  new VehicleRentalTrackerData());
        return "rentals/add";

    }

    /**
     * Show form filled in with an existing rental
     * (CHANGED: mapping was /vehiclerentaltrackerdata/edit, now matches list.html)
     */
    @RequestMapping("/vehiclerentaltracker/edit")
    public String edit(Model model, @RequestParam("id") int id){
        Optional<VehicleRentalTrackerData> rental = repository.findById(id);

        if (rental.isEmpty()){
            logger.info("Rental {} not found", id);
            return "redirect:/vehiclerentaltracker";
        }

        model.addAttribute("rental",  rental.get());
        return "rentals/add";
    }

    /**
     * Save a new or edited rental
     */
    @PostMapping("/vehiclerentaltracker/submit")
    public String submit(@Valid @ModelAttribute("rental") VehicleRentalTrackerData rental, BindingResult result){

        if (result.hasErrors()){
            return "rentals/add";
        }

        VehicleRentalTrackerBO.calculateSaleTotal(rental);
        repository.save(rental);
        logger.info("Saved rental {}", rental.getSaleID());

        return "redirect:/vehiclerentaltracker";
    }

    /**
     * Delete a rental
     */
    @PostMapping("/vehiclerentaltracker/delete")
    public String delete(@RequestParam("id") Integer id) {
        repository.deleteById(id);
        logger.info("Deleted rental {}", id);
        return "redirect:/vehiclerentaltracker";
    }
}