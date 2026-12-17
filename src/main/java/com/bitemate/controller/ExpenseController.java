package com.bitemate.controller;

import com.bitemate.entity.Expense;
import com.bitemate.entity.MonthlyBudget;
import com.bitemate.entity.User;
import com.bitemate.service.ExpenseService;
import com.bitemate.service.MonthlyBudgetService;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ExpenseController {

    private static final List<String> CATEGORIES = List.of("Groceries", "Mess", "Eating Out", "Snacks", "Other");
    private static final Set<String> CATEGORY_SET = Set.copyOf(CATEGORIES);
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    private final ExpenseService expenseService;
    private final MonthlyBudgetService monthlyBudgetService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, MonthlyBudgetService monthlyBudgetService, UserService userService) {
        this.expenseService = expenseService;
        this.monthlyBudgetService = monthlyBudgetService;
        this.userService = userService;
    }

    @GetMapping("/expense-tracker")
    public String expenseTracker(@RequestParam(required = false) String month, Model model, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        YearMonth selectedMonth = parseMonth(month);
        LocalDate monthStart = selectedMonth.atDay(1);
        List<Expense> expenses = expenseService.getExpenses(userId, monthStart, selectedMonth.atEndOfMonth());
        BigDecimal totalSpent = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        MonthlyBudget savedBudget = monthlyBudgetService.getBudget(userId, monthStart).orElse(null);
        BigDecimal budgetAmount = savedBudget == null ? BigDecimal.ZERO : savedBudget.getAmount();
        BigDecimal remaining = budgetAmount.subtract(totalSpent);

        Map<String, BigDecimal> totalsByCategory = new LinkedHashMap<>();
        CATEGORIES.forEach(category -> totalsByCategory.put(category, BigDecimal.ZERO));
        expenses.forEach(expense -> totalsByCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add));
        List<CategorySummary> categorySummaries = new ArrayList<>();
        int categoryIndex = 0;
        for (Map.Entry<String, BigDecimal> entry : totalsByCategory.entrySet()) {
            if (entry.getValue().signum() > 0) {
                double percent = totalSpent.signum() == 0 ? 0 : entry.getValue().multiply(BigDecimal.valueOf(100)).divide(totalSpent, 1, RoundingMode.HALF_UP).doubleValue();
                categorySummaries.add(new CategorySummary(entry.getKey(), entry.getValue(), percent, categoryIndex));
            }
            categoryIndex++;
        }

        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("selectedMonth", selectedMonth.toString());
        model.addAttribute("monthLabel", selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        model.addAttribute("monthStart", monthStart);
        model.addAttribute("expenses", expenses);
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("budget", budgetAmount);
        model.addAttribute("budgetSet", savedBudget != null);
        model.addAttribute("remaining", remaining);
        model.addAttribute("categorySummaries", categorySummaries);
        model.addAttribute("categories", CATEGORIES);
        return "expense-tracker";
    }

    @PostMapping("/expense-tracker/budget")
    public String saveBudget(@RequestParam String month, @RequestParam BigDecimal amount, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        YearMonth selectedMonth = parseMonth(month);
        if (!isValidMoney(amount, true)) return redirectToMonth(selectedMonth, "budgetError");

        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        monthlyBudgetService.saveBudget(user, selectedMonth.atDay(1), amount.setScale(2, RoundingMode.UNNECESSARY));
        return redirectToMonth(selectedMonth, null);
    }

    @PostMapping("/expense-tracker/add")
    public String addExpense(@RequestParam String month,
                             @RequestParam String category,
                             @RequestParam String description,
                             @RequestParam BigDecimal amount,
                             @RequestParam LocalDate spentOn,
                             HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        YearMonth selectedMonth = parseMonth(month);
        String trimmedDescription = description.trim();
        if (!CATEGORY_SET.contains(category) || trimmedDescription.isEmpty() || trimmedDescription.length() > 120 || !isValidMoney(amount, false) || !YearMonth.from(spentOn).equals(selectedMonth)) {
            return redirectToMonth(selectedMonth, "expenseError");
        }

        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        expenseService.addExpense(category, trimmedDescription, amount.setScale(2, RoundingMode.UNNECESSARY), spentOn, user);
        return redirectToMonth(selectedMonth, null);
    }

    @PostMapping("/expense-tracker/delete/{id}")
    public String deleteExpense(@PathVariable Long id, @RequestParam String month, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        YearMonth selectedMonth = parseMonth(month);
        expenseService.deleteExpense(id, userId);
        return redirectToMonth(selectedMonth, null);
    }

    private boolean isValidMoney(BigDecimal amount, boolean allowZero) {
        return amount != null && amount.compareTo(MAX_AMOUNT) <= 0 && (allowZero ? amount.signum() >= 0 : amount.signum() > 0) && amount.scale() <= 2;
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) return YearMonth.now();
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException ignored) {
            return YearMonth.now();
        }
    }

    private String redirectToMonth(YearMonth month, String message) {
        String redirect = "redirect:/expense-tracker?month=" + month;
        return message == null ? redirect : redirect + "&" + message;
    }

    private Long signedInUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        return userId instanceof Long id ? id : null;
    }

    public static class CategorySummary {
        private final String name;
        private final BigDecimal amount;
        private final double percent;
        private final int colorIndex;

        public CategorySummary(String name, BigDecimal amount, double percent, int colorIndex) {
            this.name = name;
            this.amount = amount;
            this.percent = percent;
            this.colorIndex = colorIndex;
        }

        public String getName() { return name; }
        public BigDecimal getAmount() { return amount; }
        public double getPercent() { return percent; }
        public int getColorIndex() { return colorIndex; }
    }
}
