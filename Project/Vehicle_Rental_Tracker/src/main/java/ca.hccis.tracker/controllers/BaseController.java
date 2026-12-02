package ca.hccis.tracker.controllers;

import ca.hccis.tracker.bo.VehicleRentalTrackerBO;
import ca.hccis.tracker.entity.VehicleRentalTrackerData;
import ca.hccis.tracker.repositories.RentalRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
     * List all rentals
     */
    @RequestMapping({"/vehiclerentaltracker", "/vehiclerentaltracker/list"})
    public String list(Model model){
        logger.info("Listing all rentals");
        model.addAttribute("rentals", repository.findAll());
        return "rentals/list";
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