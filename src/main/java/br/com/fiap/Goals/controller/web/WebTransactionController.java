package br.com.fiap.Goals.controller.web;

import br.com.fiap.Goals.dto.category.CategoryResponseDTO;
import br.com.fiap.Goals.dto.goal.GoalResponseDTO;
import br.com.fiap.Goals.dto.transaction.TransactionRequestDTO;
import br.com.fiap.Goals.dto.transaction.TransactionResponseDTO;
import br.com.fiap.Goals.dto.user.UserResponseDTO;
import br.com.fiap.Goals.service.CategoryService;
import br.com.fiap.Goals.service.GoalService;
import br.com.fiap.Goals.service.TransactionService;
import br.com.fiap.Goals.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/transactions")
@RequiredArgsConstructor
public class WebTransactionController {

    private final TransactionService transactionService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final GoalService goalService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<TransactionResponseDTO> transactions = transactionService.findAll(PageRequest.of(page, 20));
        model.addAttribute("transactions", transactions);
        return "transactions/list";
    }

    @GetMapping("/new")
    public String newTransaction(Model model) {
        model.addAttribute("transaction", new TransactionRequestDTO());
        loadFormData(model);
        return "transactions/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        TransactionResponseDTO transaction = transactionService.findById(id);
        TransactionRequestDTO requestDTO = new TransactionRequestDTO();
        requestDTO.setUserId(transaction.getUserId());
        requestDTO.setCategoryId(transaction.getCategoryId());
        requestDTO.setGoalId(transaction.getGoalId());
        requestDTO.setType(transaction.getType());
        requestDTO.setValue(transaction.getValue());
        requestDTO.setDescription(transaction.getDescription());
        requestDTO.setMerchant(transaction.getMerchant());
        requestDTO.setTransactionDate(transaction.getTransactionDate() != null ? transaction.getTransactionDate().toLocalDate() : null);
        
        model.addAttribute("transaction", requestDTO);
        loadFormData(model);
        return "transactions/form";
    }

    @PostMapping
    public String create(@ModelAttribute TransactionRequestDTO transaction, RedirectAttributes redirectAttributes) {
        transactionService.create(transaction);
        redirectAttributes.addFlashAttribute("message", "Transação criada com sucesso!");
        return "redirect:/web/transactions";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute TransactionRequestDTO transaction, 
                        RedirectAttributes redirectAttributes) {
        transactionService.update(id, transaction);
        redirectAttributes.addFlashAttribute("message", "Transação atualizada com sucesso!");
        return "redirect:/web/transactions";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        transactionService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Transação excluída com sucesso!");
        return "redirect:/web/transactions";
    }

    private void loadFormData(Model model) {
        Page<UserResponseDTO> users = userService.findAll(PageRequest.of(0, 100));
        Page<CategoryResponseDTO> categories = categoryService.findAll(PageRequest.of(0, 100));
        Page<GoalResponseDTO> goals = goalService.findAll(PageRequest.of(0, 100));
        
        model.addAttribute("users", users.getContent());
        model.addAttribute("categories", categories.getContent());
        model.addAttribute("goals", goals.getContent());
    }
}
