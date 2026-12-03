package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador/eventos")
public class OrganizadorEventoController {

    private final EventoService eventoService;
    private final CategoriaService categoriaService;

    public OrganizadorEventoController(EventoService eventoService, CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String meusEventos(Principal principal, Model model) {
        model.addAttribute("eventos", eventoService.listarDoOrganizador(principal.getName()));
        return "organizador/eventos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new EventoForm());
        return formulario(null, model);
    }

    @PostMapping("/novo")
    public String criar(@Valid @ModelAttribute("form") EventoForm form, BindingResult result,
                        Principal principal, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return formulario(null, model);
        }
        try {
            eventoService.criar(form, principal.getName());
        } catch (RegraNegocioException e) {
            result.reject("regra", e.getMessage());
            return formulario(null, model);
        }
        redirect.addFlashAttribute("sucesso", "Evento criado como rascunho.");
        return "redirect:/organizador/eventos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Principal principal, Model model) {
        Evento evento = eventoService.buscarDoOrganizador(id, principal.getName());
        EventoForm form = new EventoForm();
        form.setTitulo(evento.getTitulo());
        form.setDescricao(evento.getDescricao());
        form.setLocal(evento.getLocal());
        form.setDataInicio(evento.getDataInicio());
        form.setDataFim(evento.getDataFim());
        form.setCategoriaId(evento.getCategoria().getId());
        model.addAttribute("form", form);
        return formulario(id, model);
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable("id") Long id, @Valid @ModelAttribute("form") EventoForm form,
                            BindingResult result, Principal principal, Model model, RedirectAttributes redirect) {
        // Confere o dono antes de qualquer coisa, inclusive com formulario invalido
        eventoService.buscarDoOrganizador(id, principal.getName());
        if (result.hasErrors()) {
            return formulario(id, model);
        }
        try {
            eventoService.atualizar(id, form, principal.getName());
        } catch (RegraNegocioException e) {
            result.reject("regra", e.getMessage());
            return formulario(id, model);
        }
        redirect.addFlashAttribute("sucesso", "Evento atualizado.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirect) {
        return executar(() -> eventoService.excluir(id, principal.getName()), "Evento excluído.", redirect);
    }

    @PostMapping("/{id}/publicar")
    public String publicar(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirect) {
        return executar(() -> eventoService.publicar(id, principal.getName()), "Evento publicado.", redirect);
    }

    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirect) {
        return executar(() -> eventoService.encerrar(id, principal.getName()), "Evento encerrado.", redirect);
    }

    private String executar(Runnable acao, String mensagem, RedirectAttributes redirect) {
        try {
            acao.run();
            redirect.addFlashAttribute("sucesso", mensagem);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    private String formulario(Long eventoId, Model model) {
        model.addAttribute("eventoId", eventoId);
        model.addAttribute("categorias", categoriaService.listar());
        return "organizador/evento-form";
    }
}
