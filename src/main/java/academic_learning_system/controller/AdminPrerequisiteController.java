
package academic_learning_system.controller;

import academic_learning_system.entity.Prerequisite;
import academic_learning_system.repository.TopicRepository;
import academic_learning_system.service.PrerequisiteService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/prerequisites")
public class AdminPrerequisiteController {

    private final PrerequisiteService prerequisiteService;
    private final TopicRepository topicRepository;

    public AdminPrerequisiteController(
            PrerequisiteService prerequisiteService,
            TopicRepository topicRepository) {

        this.prerequisiteService = prerequisiteService;
        this.topicRepository = topicRepository;
    }

    // Check administrator access
    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Display all prerequisite relationships
    @GetMapping
    public String showPrerequisites(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "prerequisites",
                prerequisiteService.getAllPrerequisites()
        );

        return "admin-prerequisites";
    }

    // Display the add prerequisite form
    @GetMapping("/new")
    public String showAddForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("topics", topicRepository.findAll());

        return "admin-prerequisite-form";
    }

    // Save a prerequisite relationship
    @PostMapping("/save")
    public String savePrerequisite(
            @RequestParam Long topicId,
            @RequestParam Long prerequisiteTopicId,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            prerequisiteService.addPrerequisite(
                    topicId,
                    prerequisiteTopicId
            );

            return "redirect:/admin/prerequisites";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("topics", topicRepository.findAll());

            return "admin-prerequisite-form";
        }
    }

    // Delete a prerequisite relationship
    @PostMapping("/delete/{id}")
    public String deletePrerequisite(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            prerequisiteService.deletePrerequisite(id);
        } catch (IllegalArgumentException e) {
            // Relationship may already have been deleted.
        }

        return "redirect:/admin/prerequisites";
    }
}
