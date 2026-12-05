package com.project.foodwaste.controller;

import com.project.foodwaste.model.FoodDonation;
import com.project.foodwaste.model.User;
import com.project.foodwaste.repository.DonationRepository;
import com.project.foodwaste.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        List<FoodDonation> delivered = donationRepository.findByStatus("DELIVERED");
        model.addAllAttributes(WorkflowController.calculateImpactMetrics(delivered));
        model.addAttribute("isLoggedIn", isAuthenticated(authentication));
        return "index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model, Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user) {
        String normalizedEmail = user.getEmail() == null ? "" : user.getEmail().trim().toLowerCase();
        if (normalizedEmail.isEmpty() || userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            return "redirect:/register?error";
        }
        user.setEmail(normalizedEmail);

        String role = user.getRole();
        if (role == null || role.isBlank()) {
            role = "ROLE_DONOR";
        } else if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        user.setRole(role);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/login?registered";
    }

    @GetMapping("/dashboard")
    public String defaultDashboard(Authentication authentication,
                                   @RequestParam(required = false) String denied) {
        if (!isAuthenticated(authentication) || authentication.getAuthorities().isEmpty()) {
            return "redirect:/login";
        }
        String suffix = denied != null ? "?denied" : "";
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return switch (role) {
            case "ROLE_DONOR" -> "redirect:/donor/dashboard" + suffix;
            case "ROLE_NGO" -> "redirect:/ngo/dashboard" + suffix;
            case "ROLE_VOLUNTEER" -> "redirect:/volunteer/dashboard" + suffix;
            case "ROLE_ADMIN" -> "redirect:/admin/dashboard" + suffix;
            default -> "redirect:/";
        };
    }
}
