
package academic_learning_system.controller;

import academic_learning_system.entity.Topic;
import academic_learning_system.service.TopicService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/topics")
public class AdminTopicController {

    private final TopicService topicService;

    public AdminTopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    // Check administrator access
    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Display all topics
    @GetMapping
    public String showTopics(HttpSession session, Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("topics", topicService.getAllTopics());

        return "admin-topics";
    }

    // Display Add Topic form
    @GetMapping("/new")
    public String showAddForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("topic", new Topic());

        return "admin-topic-form";
    }

    // Save a new topic
    @PostMapping("/save")
    public String saveTopic(
            @ModelAttribute Topic topic,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            topicService.addTopic(topic);
            return "redirect:/admin/topics";

        } catch (IllegalArgumentException e) {
            model.addAttribute("topic", topic);
            model.addAttribute("error", e.getMessage());

            return "admin-topic-form";
        }
    }

    // Display Edit Topic form
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            model.addAttribute(
                    "topic",
                    topicService.getTopicById(id)
            );

            return "admin-topic-form";

        } catch (IllegalArgumentException e) {
            return "redirect:/admin/topics";
        }
    }

    // Update an existing topic
    @PostMapping("/update/{id}")
    public String updateTopic(
            @PathVariable Long id,
            @ModelAttribute Topic topic,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            topicService.updateTopic(id, topic);
            return "redirect:/admin/topics";

        } catch (IllegalArgumentException e) {
            topic.setId(id);
            model.addAttribute("topic", topic);
            model.addAttribute("error", e.getMessage());

            return "admin-topic-form";
        }
    }

    // Delete a topic
    @PostMapping("/delete/{id}")
    public String deleteTopic(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            topicService.deleteTopic(id);
        } catch (IllegalArgumentException e) {
            // Topic was not found.
        }

        return "redirect:/admin/topics";
    }
}
