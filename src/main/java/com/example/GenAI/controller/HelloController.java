package com.example.GenAI.controller;

import com.example.GenAI.dto.ContactForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "home"; // Matches `home.html` in `src/main/resources/templates`
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "about"; // Matches `about.html` in `src/main/resources/templates`
    }

    @GetMapping("/projects")
    public String projectsPage() {
        return "projects";
    }

    @GetMapping("/contact")
    public String contactPage(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactForm());
        }
        return "contact";
    }


//    @GetMapping("/chatPage")
//    public String chatPage() {
//        return "chat"; // Matches `chat.html` in `src/main/resources/templates`
//    }
}