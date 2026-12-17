package com.bitemate.controller;

import com.bitemate.entity.User;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(@RequestParam(required = false) String profileError,
                          @RequestParam(required = false) String passwordError,
                          @RequestParam(required = false) String profileSaved,
                          @RequestParam(required = false) String passwordSaved,
                          Model model, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        String displayName = user.getName() == null ? "" : user.getName().trim();
        model.addAttribute("userName", displayName);
        model.addAttribute("email", user.getEmail());
        model.addAttribute("userInitial", displayName.isBlank() ? "B" : displayName.substring(0, 1).toUpperCase());
        model.addAttribute("profileError", profileError);
        model.addAttribute("passwordError", passwordError);
        model.addAttribute("profileSaved", profileSaved != null);
        model.addAttribute("passwordSaved", passwordSaved != null);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String email,
                                HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        String cleanName = name.trim();
        String cleanEmail = email.trim().toLowerCase();
        if (cleanName.length() < 2 || cleanName.length() > 100 || !cleanEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "redirect:/profile?profileError=details";
        }
        if (userService.findByEmail(cleanEmail).filter(other -> !other.getId().equals(userId)).isPresent()) {
            return "redirect:/profile?profileError=taken";
        }

        userService.updateProfile(user, cleanName, cleanEmail);
        session.setAttribute("userName", cleanName);
        return "redirect:/profile?profileSaved";
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        if (!userService.passwordMatches(user, currentPassword)) {
            return "redirect:/profile?passwordError=current";
        }
        if (newPassword.length() < 8) {
            return "redirect:/profile?passwordError=length";
        }
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            return "redirect:/profile?passwordError=tooLong";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/profile?passwordError=mismatch";
        }

        userService.updatePassword(user, newPassword);
        return "redirect:/profile?passwordSaved";
    }

    private Long signedInUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        return userId instanceof Long id ? id : null;
    }
}
