package com.instrument.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminArtistController {

    @GetMapping("/artists")
    public String artists(Model model) {
        model.addAttribute("activePage", "artists");
        return "admin/artists";
    }

    @GetMapping("/artist-details")
    public String artistDetails(Model model) {
        model.addAttribute("activePage", "artist-details");
        return "admin/artist-details";
    }
}