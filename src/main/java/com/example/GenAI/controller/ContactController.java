package com.example.GenAI.controller;

import com.example.GenAI.dto.ContactForm;
import com.example.GenAI.service.ContactService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final Logger log = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private ContactService contactService;

    @PostMapping("/contact/send")
    public String sendContact(@Valid @ModelAttribute("contactForm") ContactForm form,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {

        // Log incoming raw values for debugging (avoid logging sensitive content in production)
        log.debug("Received contact form: name='{}' email='{}' subject='{}'",
                form.getName(), form.getEmail(), form.getSubject());

        if (bindingResult.hasErrors()) {
            // Log validation errors for debugging
            bindingResult.getFieldErrors().forEach(fe ->
                    log.warn("Contact form validation error: field='{}' rejectedValue='{}' message='{}'",
                            fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage())
            );

            // Preserve the form and an error message for the redirect
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.contactForm", bindingResult);
            redirectAttributes.addFlashAttribute("contactForm", form);
            redirectAttributes.addFlashAttribute("error", "Please correct the highlighted fields and try again.");
            return "redirect:/contact";
        }

        // Handle the contact (log / persist / email)
        contactService.handleContact(form);
        log.info("Contact form accepted from {} <{}>", form.getName(), form.getEmail());

        redirectAttributes.addFlashAttribute("success", "Thanks — your message has been sent. I will reply soon.");
        return "redirect:/contact";
    }
}