package br.com.fiap.Goals.controller;

import br.com.fiap.Goals.dto.goal.GoalRequestDTO;
import br.com.fiap.Goals.dto.goal.GoalResponseDTO;
import br.com.fiap.Goals.dto.user.UserResponseDTO;
import br.com.fiap.Goals.service.GoalService;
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

@Controller
@RequestMapping("/goals")
@RequiredArgsConstructor
public class GoalWebController {

    private final GoalService goalService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<GoalResponseDTO> goals = goalService.findAll(PageRequest.of(page, 10));
        model.addAttribute("goals", goals);
        model.addAttribute("currentPage", page);
        return "goals/list";
    }

    @GetMapping("/new")
    public String newGoal(Model model) {
        model.addAttribute("goal", new GoalRequestDTO());
        model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("isEdit", false);
        return "goals/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        GoalResponseDTO goal = goalService.findById(id);
        
        GoalRequestDTO dto = new GoalRequestDTO();
        dto.setTitle(goal.getTitle());
        dto.setType(goal.getType());
        dto.setTargetValue(goal.getTargetValue());
        dto.setTargetDays(goal.getTargetDays());
        dto.setDailyTargetQty(goal.getDailyTargetQty());
        dto.setUnit(goal.getUnit());
        dto.setStartDate(goal.getStartDate());
        dto.setEndDate(goal.getEndDate());
        dto.setUserId(goal.getUserId());
        
        model.addAttribute("goal", dto);
        model.addAttribute("goalId", id);
        model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
        model.addAttribute("isEdit", true);
        return "goals/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("goal") GoalRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", false);
            return "goals/form";
        }

        try {
            goalService.create(dto);
            redirectAttributes.addFlashAttribute("success", "Meta criada com sucesso!");
            return "redirect:/goals";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", false);
            return "goals/form";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("goal") GoalRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("goalId", id);
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", true);
            return "goals/form";
        }

        try {
            goalService.update(id, dto);
            redirectAttributes.addFlashAttribute("success", "Meta atualizada com sucesso!");
            return "redirect:/goals";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("goalId", id);
            model.addAttribute("users", userService.findAll(PageRequest.of(0, 100)).getContent());
            model.addAttribute("isEdit", true);
            return "goals/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            goalService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Meta excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir meta: " + e.getMessage());
        }
        return "redirect:/goals";
    }
}
