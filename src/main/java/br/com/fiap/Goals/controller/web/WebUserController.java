package br.com.fiap.Goals.controller.web;

import br.com.fiap.Goals.dto.user.UserRequestDTO;
import br.com.fiap.Goals.dto.user.UserResponseDTO;
import br.com.fiap.Goals.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/users")
@RequiredArgsConstructor
public class WebUserController {

    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<UserResponseDTO> users = userService.findAll(PageRequest.of(page, 20));
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String newUser(Model model) {
        model.addAttribute("user", new UserRequestDTO());
        return "users/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        UserResponseDTO user = userService.findById(id);
        UserRequestDTO requestDTO = new UserRequestDTO();
        requestDTO.setName(user.getName());
        requestDTO.setEmail(user.getEmail());
        model.addAttribute("user", requestDTO);
        return "users/form";
    }

    @PostMapping
    public String create(@ModelAttribute UserRequestDTO user, RedirectAttributes redirectAttributes) {
        userService.create(user);
        redirectAttributes.addFlashAttribute("message", "Usuário criado com sucesso!");
        return "redirect:/web/users";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute UserRequestDTO user, 
                        RedirectAttributes redirectAttributes) {
        userService.update(id, user);
        redirectAttributes.addFlashAttribute("message", "Usuário atualizado com sucesso!");
        return "redirect:/web/users";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Usuário excluído com sucesso!");
        return "redirect:/web/users";
    }
}
