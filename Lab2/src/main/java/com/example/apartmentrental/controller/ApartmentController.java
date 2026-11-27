package com.example.apartmentrental.controller;

import com.example.apartmentrental.model.Apartment;
import com.example.apartmentrental.model.ApartmentSearchParameters;
import com.example.apartmentrental.service.ApartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ApartmentController {

    private final ApartmentService apartmentService;

    public ApartmentController(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/apartments";
    }

    @GetMapping("/apartments")
    public String apartments(@ModelAttribute("search") ApartmentSearchParameters search,
                             Model model) {
        model.addAttribute("apartments", apartmentService.search(search));
        model.addAttribute("currencyLabel", apartmentService.getCurrencyLabel());
        return "apartments";
    }

    @GetMapping("/apartments/new")
    public String newApartment(Model model) {
        model.addAttribute("apartment", new Apartment());
        model.addAttribute("pageTitle", "Додати квартиру");
        return "apartment-form";
    }

    @GetMapping("/apartments/{id}/edit")
    public String editApartment(@PathVariable Long id, Model model) {
        Apartment apartment = apartmentService.findById(id).orElse(null);
        if (apartment == null) {
            return "redirect:/apartments";
        }

        model.addAttribute("apartment", apartment);
        model.addAttribute("pageTitle", "Редагувати квартиру");
        return "apartment-form";
    }

    @PostMapping("/apartments/save")
    public String saveApartment(@ModelAttribute("apartment") Apartment apartment,
                                Model model) {
        try {
            apartmentService.save(apartment);
            return "redirect:/apartments";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle",
                    apartment.getId() == null ? "Додати квартиру" : "Редагувати квартиру");
            model.addAttribute("error", exception.getMessage());
            return "apartment-form";
        }
    }

    @PostMapping("/apartments/{id}/delete")
    public String deleteApartment(@PathVariable Long id) {
        apartmentService.delete(id);
        return "redirect:/apartments";
    }
}
