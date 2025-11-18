package br.com.fiap.Goals.controller.web;

import br.com.fiap.Goals.dto.category.CategoryRequestDTO;
import br.com.fiap.Goals.dto.category.CategoryResponseDTO;
import br.com.fiap.Goals.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/categories")
@RequiredArgsConstructor
public class WebCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<CategoryResponseDTO> categories = categoryService.findAll(PageRequest.of(page, 20));
        model.addAttribute("categories", categories);
        return "categories/list";
    }

    @GetMapping("/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new CategoryRequestDTO());
        return "categories/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        CategoryResponseDTO category = categoryService.findById(id);
        CategoryRequestDTO requestDTO = new CategoryRequestDTO();
        requestDTO.setName(category.getName());
        requestDTO.setType(category.getType());
        requestDTO.setMonthlyLimit(category.getMonthlyLimit());
        model.addAttribute("category", requestDTO);
        return "categories/form";
    }

    @PostMapping
    public String create(@ModelAttribute CategoryRequestDTO category, RedirectAttributes redirectAttributes) {
        categoryService.create(category);
        redirectAttributes.addFlashAttribute("message", "Categoria criada com sucesso!");
        return "redirect:/web/categories";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute CategoryRequestDTO category, 
                        RedirectAttributes redirectAttributes) {
        categoryService.update(id, category);
        redirectAttributes.addFlashAttribute("message", "Categoria atualizada com sucesso!");
        return "redirect:/web/categories";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Categoria excluída com sucesso!");
        return "redirect:/web/categories";
    }
}
