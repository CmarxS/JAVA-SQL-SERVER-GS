package br.com.fiap.Goals.controller.web;

import br.com.fiap.Goals.dto.goal.GoalRequestDTO;
import br.com.fiap.Goals.dto.goal.GoalResponseDTO;
import br.com.fiap.Goals.dto.user.UserResponseDTO;
import br.com.fiap.Goals.service.GoalService;
import br.com.fiap.Goals.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/goals")
@RequiredArgsConstructor
public class WebGoalController {

    private final GoalService goalService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<GoalResponseDTO> goals = goalService.findAll(PageRequest.of(page, 20));
        model.addAttribute("goals", goals);
        return "goals/list";
    }

    @GetMapping("/new")
    public String newGoal(Model model) {
        model.addAttribute("goal", new GoalRequestDTO());
        Page<UserResponseDTO> users = userService.findAll(PageRequest.of(0, 100));
        model.addAttribute("users", users.getContent());
        return "goals/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        GoalResponseDTO goal = goalService.findById(id);
        GoalRequestDTO requestDTO = new GoalRequestDTO();
        requestDTO.setUserId(goal.getUserId());
        requestDTO.setTitle(goal.getTitle());
        requestDTO.setType(goal.getType());
        requestDTO.setTargetValue(goal.getTargetValue());
        requestDTO.setTargetDays(goal.getTargetDays());
        requestDTO.setDailyTargetQty(goal.getDailyTargetQty());
        requestDTO.setUnit(goal.getUnit());
        requestDTO.setStartDate(goal.getStartDate());
        requestDTO.setEndDate(goal.getEndDate());
        requestDTO.setStatus(goal.getStatus());
        
        model.addAttribute("goal", requestDTO);
        Page<UserResponseDTO> users = userService.findAll(PageRequest.of(0, 100));
        model.addAttribute("users", users.getContent());
        return "goals/form";
    }

    @PostMapping
    public String create(@ModelAttribute GoalRequestDTO goal, RedirectAttributes redirectAttributes) {
        goalService.create(goal);
        redirectAttributes.addFlashAttribute("message", "Meta criada com sucesso!");
        return "redirect:/web/goals";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute GoalRequestDTO goal, 
                        RedirectAttributes redirectAttributes) {
        goalService.update(id, goal);
        redirectAttributes.addFlashAttribute("message", "Meta atualizada com sucesso!");
        return "redirect:/web/goals";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        goalService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Meta excluída com sucesso!");
        return "redirect:/web/goals";
    }
}
