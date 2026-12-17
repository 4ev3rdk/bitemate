package com.bitemate.controller;

import com.bitemate.entity.GroceryItem;
import com.bitemate.entity.User;
import com.bitemate.service.GroceryItemService;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GroceryController {

    private final GroceryItemService groceryItemService;
    private final UserService userService;

    public GroceryController(GroceryItemService groceryItemService, UserService userService) {
        this.groceryItemService = groceryItemService;
        this.userService = userService;
    }

    @GetMapping("/groceries")
    public String groceries(@RequestParam(required = false, defaultValue = "list") String view,
                            Model model, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        List<GroceryItem> allItems = groceryItemService.getItemsForUser(userId);
        LocalDate today = LocalDate.now();
        LocalDate alertThrough = today.plusDays(3);
        List<GroceryItem> alertItems = allItems.stream()
                .filter(item -> !item.getExpiryDate().isAfter(alertThrough))
                .toList();
        boolean alertsView = "alerts".equals(view);

        model.addAttribute("userName", session.getAttribute("userName"));
        List<GroceryRow> rows = (alertsView ? alertItems : allItems).stream()
                .map(item -> toRow(item, today))
                .toList();
        model.addAttribute("items", rows);
        model.addAttribute("alertCount", alertItems.size());
        model.addAttribute("alertsView", alertsView);
        model.addAttribute("today", today);
        model.addAttribute("itemCount", allItems.size());
        model.addAttribute("defaultExpiryDate", today.plusDays(7));
        return "groceries";
    }

    @PostMapping("/groceries/add")
    public String addItem(@RequestParam String name,
                          @RequestParam String quantity,
                          @RequestParam LocalDate expiryDate,
                          HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        String trimmedName = name.trim();
        String trimmedQuantity = quantity.trim();
        if (trimmedName.isEmpty() || trimmedName.length() > 100 || trimmedQuantity.isEmpty() || trimmedQuantity.length() > 50) {
            return "redirect:/groceries?error=invalid";
        }
        User owner = userService.findById(userId).orElse(null);
        if (owner == null) {
            session.invalidate();
            return "redirect:/login";
        }
        groceryItemService.addItem(trimmedName, trimmedQuantity, expiryDate, owner);
        return "redirect:/groceries";
    }

    @PostMapping("/groceries/delete/{id}")
    public String deleteItem(@PathVariable Long id, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        groceryItemService.deleteItem(id, userId);
        return "redirect:/groceries";
    }

    private Long signedInUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        return userId instanceof Long id ? id : null;
    }

    private GroceryRow toRow(GroceryItem item, LocalDate today) {
        LocalDate expiryDate = item.getExpiryDate();
        boolean expired = expiryDate.isBefore(today);
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryDate);
        String status;
        String statusClass;
        if (expired) {
            status = "Expired";
            statusClass = "expired";
        } else if (daysUntilExpiry == 0) {
            status = "Expires today";
            statusClass = "soon";
        } else if (daysUntilExpiry <= 3) {
            status = "Expires in " + daysUntilExpiry + (daysUntilExpiry == 1 ? " day" : " days");
            statusClass = "soon";
        } else {
            status = "Fresh";
            statusClass = "fresh";
        }
        return new GroceryRow(item.getId(), item.getName(), item.getQuantity(),
                expiryDate.format(DateTimeFormatter.ofPattern("d MMM yyyy")), status, statusClass);
    }

    public static class GroceryRow {
        private final Long id;
        private final String name;
        private final String quantity;
        private final String expiryLabel;
        private final String status;
        private final String statusClass;

        public GroceryRow(Long id, String name, String quantity, String expiryLabel, String status, String statusClass) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
            this.expiryLabel = expiryLabel;
            this.status = status;
            this.statusClass = statusClass;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getQuantity() { return quantity; }
        public String getExpiryLabel() { return expiryLabel; }
        public String getStatus() { return status; }
        public String getStatusClass() { return statusClass; }
    }
}
