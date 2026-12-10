
package academic_learning_system.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentDashboardController {

    @GetMapping("/student/dashboard")
    public String showDashboard(
            HttpSession session,
            Model model) {

        // Check whether the student is logged in
        Object userId = session.getAttribute("userId");
        Object userRole = session.getAttribute("userRole");

        if (userId == null || !"STUDENT".equals(userRole)) {
            return "redirect:/login";
        }

        // Display the logged-in student's name
        model.addAttribute(
                "userName",
                session.getAttribute("userName")
        );

        return "student-dashboard";
    }
}
