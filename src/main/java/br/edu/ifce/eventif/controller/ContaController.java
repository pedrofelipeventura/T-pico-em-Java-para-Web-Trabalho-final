package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContaController {

    private final UsuarioService usuarioService;

    public ContaController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // O POST /login e tratado pelo proprio Spring Security
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String formulario(Model model) {
        model.addAttribute("form", new CadastroForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("form") CadastroForm form, BindingResult result,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "cadastro";
        }
        try {
            usuarioService.cadastrar(form);
        } catch (RegraNegocioException e) {
            result.rejectValue("email", "duplicado", e.getMessage());
            return "cadastro";
        }
        redirect.addFlashAttribute("sucesso", "Conta criada. Faça o login.");
        return "redirect:/login";
    }
}
