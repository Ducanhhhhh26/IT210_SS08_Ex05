package com.bookstore.ss08_ex02.controller;

import com.bookstore.ss08_ex02.dto.TourDto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tours")
public class TourController {

    @GetMapping("/create")
    public String showCreateTourForm(Model model) {
        if (!model.containsAttribute("tourDto")) {
            model.addAttribute("tourDto", new TourDto());
        }
        return "create-tour";
    }

    @PostMapping("/create")
    public String createTour(@Valid @ModelAttribute("tourDto") TourDto tourDto,
                             BindingResult result,
                             Model model) {
        if (result.hasErrors()) {
            return "create-tour";
        }
        return "redirect:/tours/success";
    }

    @GetMapping("/success")
    public String success() {
        return "success-tour";
    }
}
