package br.com.fiap.Goals.controller;

import br.com.fiap.Goals.dto.category.CategoryRequestDTO;
import br.com.fiap.Goals.dto.category.CategoryResponseDTO;
import br.com.fiap.Goals.service.CategoryService;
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
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryWebController {

    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<CategoryResponseDTO> categories = categoryService.findAll(PageRequest.of(page, 10));
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        return "categories/list";
    }

    @GetMapping("/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new CategoryRequestDTO());
        model.addAttribute("isEdit", false);
        return "categories/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        CategoryResponseDTO category = categoryService.findById(id);
        
        CategoryRequestDTO dto = new CategoryRequestDTO();
        dto.setName(category.getName());
        dto.setType(category.getType());
        dto.setMonthlyLimit(category.getMonthlyLimit());
        
        model.addAttribute("category", dto);
        model.addAttribute("categoryId", id);
        model.addAttribute("isEdit", true);
        return "categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") CategoryRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "categories/form";
        }

        try {
            categoryService.create(dto);
            redirectAttributes.addFlashAttribute("success", "Categoria criada com sucesso!");
            return "redirect:/categories";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isEdit", false);
            return "categories/form";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("category") CategoryRequestDTO dto,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categoryId", id);
            model.addAttribute("isEdit", true);
            return "categories/form";
        }

        try {
            categoryService.update(id, dto);
            redirectAttributes.addFlashAttribute("success", "Categoria atualizada com sucesso!");
            return "redirect:/categories";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categoryId", id);
            model.addAttribute("isEdit", true);
            return "categories/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Categoria excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir categoria: " + e.getMessage());
        }
        return "redirect:/categories";
    }
}
