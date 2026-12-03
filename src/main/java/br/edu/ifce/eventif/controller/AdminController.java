package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CategoriaForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public AdminController(CategoriaService categoriaService, UsuarioService usuarioService) {
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("form", new CategoriaForm());
        return telaCategorias(null, model);
    }

    @PostMapping("/categorias")
    public String criar(@Valid @ModelAttribute("form") CategoriaForm form, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        return salvar(null, form, result, model, redirect);
    }

    @GetMapping("/categorias/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {
        CategoriaForm form = new CategoriaForm();
        form.setNome(categoriaService.buscar(id).getNome());
        model.addAttribute("form", form);
        return telaCategorias(id, model);
    }

    @PostMapping("/categorias/{id}/editar")
    public String atualizar(@PathVariable("id") Long id, @Valid @ModelAttribute("form") CategoriaForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        return salvar(id, form, result, model, redirect);
    }

    @PostMapping("/categorias/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            categoriaService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/categorias";
    }

    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/conceder-organizador")
    public String conceder(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            usuarioService.concederOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador concedido (vale no próximo login).");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/retirar-organizador")
    public String retirar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            usuarioService.retirarOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador retirado (vale no próximo login).");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    private String salvar(Long id, CategoriaForm form, BindingResult result, Model model,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return telaCategorias(id, model);
        }
        try {
            categoriaService.salvar(id, form.getNome());
        } catch (RegraNegocioException e) {
            result.rejectValue("nome", "duplicado", e.getMessage());
            return telaCategorias(id, model);
        }
        redirect.addFlashAttribute("sucesso", "Categoria salva.");
        return "redirect:/admin/categorias";
    }

    private String telaCategorias(Long categoriaId, Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoriaId", categoriaId);
        return "admin/categorias";
    }
}
