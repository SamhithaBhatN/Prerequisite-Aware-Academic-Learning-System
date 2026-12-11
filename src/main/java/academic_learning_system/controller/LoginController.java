
package academic_learning_system.controller;

import academic_learning_system.entity.User;
import academic_learning_system.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    // Display Login Page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // Process Login
    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Optional<User> userOptional =
                userService.authenticateUser(email, password);

        if (userOptional.isPresent()) {

            User user = userOptional.get();

            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", user.getRole());

            // Redirect according to user role
            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/admin/topics";
            }

            if ("STUDENT".equals(user.getRole())) {
                return "redirect:/student/dashboard";
            }

            session.invalidate();

            model.addAttribute(
                    "error",
                    "Your account does not have a valid role."
            );

            return "login";
        }

        model.addAttribute(
                "error",
                "Invalid email or password."
        );

        return "login";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}
