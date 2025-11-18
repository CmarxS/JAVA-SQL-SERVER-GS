package br.com.fiap.Goals.controller;

import br.com.fiap.Goals.dto.transaction.TransactionRequestDTO;
import br.com.fiap.Goals.dto.transaction.TransactionResponseDTO;
import br.com.fiap.Goals.dto.category.CategoryResponseDTO;
import br.com.fiap.Goals.dto.user.UserResponseDTO;
import br.com.fiap.Goals.service.TransactionService;
import br.com.fiap.Goals.service.CategoryService;
import br.com.fiap.Goals.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionWebController {

    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<TransactionResponseDTO> transactions = transactionService.findAll(PageRequest.of(page, 10));
        model.addAttribute("transactions", transactions);
        model.addAttribute("currentPage", page);
        return "transactions/list";
    }

    @GetMapping("/new")
    public String newTransaction(Model model) {
        model.addAttribute("transaction", new TransactionRequestDTO());
        model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("isEdit", false);
        return "transactions/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        TransactionResponseDTO transaction = transactionService.findById(id);
        
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setDescription(transaction.getDescription());
        dto.setValue(transaction.getValue());
        dto.setTransactionDate(transaction.getTransactionDate() != null ? transaction.getTransactionDate().toLocalDate() : null);
        dto.setType(transaction.getType());
        dto.setMerchant(transaction.getMerchant());
        dto.setCategoryId(transaction.getCategoryId());
        dto.setUserId(transaction.getUserId());
        if (transaction.getGoalId() != null) {
            dto.setGoalId(transaction.getGoalId());
        }
        
        model.addAttribute("transaction", dto);
        model.addAttribute("transactionId", id);
        model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("isEdit", true);
        return "transactions/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("transaction") TransactionRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", false);
            return "transactions/form";
        }

        try {
            transactionService.create(dto);
            redirectAttributes.addFlashAttribute("success", "Transação criada com sucesso!");
            return "redirect:/transactions";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", false);
            return "transactions/form";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("transaction") TransactionRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("transactionId", id);
            model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", true);
            return "transactions/form";
        }

        try {
            transactionService.update(id, dto);
            redirectAttributes.addFlashAttribute("success", "Transação atualizada com sucesso!");
            return "redirect:/transactions";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("transactionId", id);
            model.addAttribute("categories", categoryService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", true);
            return "transactions/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Transação excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir transação: " + e.getMessage());
        }
        return "redirect:/transactions";
    }
}
