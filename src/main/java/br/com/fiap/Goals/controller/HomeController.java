package br.com.fiap.Goals.controller;

import br.com.fiap.Goals.dto.transaction.TransactionResponseDTO;
import br.com.fiap.Goals.dto.goal.GoalResponseDTO;
import br.com.fiap.Goals.service.TransactionService;
import br.com.fiap.Goals.service.GoalService;
import br.com.fiap.Goals.service.UserService;
import br.com.fiap.Goals.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final TransactionService transactionService;
    private final GoalService goalService;
    private final UserService userService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "redirect:/auth/login";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements());
        model.addAttribute("totalCategories", categoryService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements());
        model.addAttribute("totalGoals", goalService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements());
        model.addAttribute("totalTransactions", transactionService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements());
        
        List<TransactionResponseDTO> recentTransactions = transactionService.findAll(PageRequest.of(0, 5)).getContent();
        model.addAttribute("recentTransactions", recentTransactions);
        
        List<TransactionResponseDTO> allTransactions = transactionService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        BigDecimal totalIncome = allTransactions.stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .map(TransactionResponseDTO::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpense = allTransactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(TransactionResponseDTO::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalBalance = totalIncome.subtract(totalExpense);
        
        long activeGoals = goalService.findAll(PageRequest.of(0, Integer.MAX_VALUE)).getContent().stream()
                .filter(goal -> "ACTIVE".equals(goal.getStatus()))
                .count();
        
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("activeGoals", activeGoals);
        
        return "index";
    }
}
