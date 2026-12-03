package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.EventoService;
import br.edu.ifce.eventif.service.InscricaoService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador")
public class OrganizadorAtividadeController {

    private final AtividadeService atividadeService;
    private final EventoService eventoService;
    private final InscricaoService inscricaoService;

    public OrganizadorAtividadeController(AtividadeService atividadeService, EventoService eventoService,
                                          InscricaoService inscricaoService) {
        this.atividadeService = atividadeService;
        this.eventoService = eventoService;
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/eventos/{eventoId}/atividades")
    public String listar(@PathVariable("eventoId") Long eventoId, Principal principal, Model model) {
        model.addAttribute("form", new AtividadeForm());
        return tela(eventoId, null, principal, model);
    }

    @PostMapping("/eventos/{eventoId}/atividades")
    public String criar(@PathVariable("eventoId") Long eventoId,
                        @Valid @ModelAttribute("form") AtividadeForm form, BindingResult result,
                        Principal principal, Model model, RedirectAttributes redirect) {
        eventoService.buscarDoOrganizador(eventoId, principal.getName());
        if (result.hasErrors()) {
            return tela(eventoId, null, principal, model);
        }
        try {
            atividadeService.criar(eventoId, form, principal.getName());
        } catch (RegraNegocioException e) {
            result.reject("regra", e.getMessage());
            return tela(eventoId, null, principal, model);
        }
        redirect.addFlashAttribute("sucesso", "Atividade criada.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @GetMapping("/atividades/{id}/editar")
    public String editar(@PathVariable("id") Long id, Principal principal, Model model) {
        Atividade atividade = atividadeService.buscarDoOrganizador(id, principal.getName());
        AtividadeForm form = new AtividadeForm();
        form.setTitulo(atividade.getTitulo());
        form.setTipo(atividade.getTipo());
        form.setMinistrante(atividade.getMinistrante());
        form.setInicio(atividade.getInicio());
        form.setFim(atividade.getFim());
        form.setCargaHoraria(atividade.getCargaHoraria());
        form.setVagas(atividade.getVagas());
        model.addAttribute("form", form);
        return tela(atividade.getEvento().getId(), id, principal, model);
    }

    @PostMapping("/atividades/{id}/editar")
    public String atualizar(@PathVariable("id") Long id, @Valid @ModelAttribute("form") AtividadeForm form,
                            BindingResult result, Principal principal, Model model, RedirectAttributes redirect) {
        Long eventoId = atividadeService.buscarDoOrganizador(id, principal.getName()).getEvento().getId();
        if (result.hasErrors()) {
            return tela(eventoId, id, principal, model);
        }
        try {
            atividadeService.atualizar(id, form, principal.getName());
        } catch (RegraNegocioException e) {
            result.reject("regra", e.getMessage());
            return tela(eventoId, id, principal, model);
        }
        redirect.addFlashAttribute("sucesso", "Atividade atualizada.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @PostMapping("/atividades/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirect) {
        Long eventoId = atividadeService.buscarDoOrganizador(id, principal.getName()).getEvento().getId();
        try {
            atividadeService.excluir(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Atividade excluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @GetMapping("/atividades/{id}/inscritos")
    public String inscritos(@PathVariable("id") Long id, Principal principal, Model model) {
        model.addAttribute("atividade", atividadeService.buscarDoOrganizador(id, principal.getName()));
        model.addAttribute("inscricoes", inscricaoService.listarDaAtividade(id));
        return "organizador/inscritos";
    }

    @PostMapping("/atividades/{id}/presenca")
    public String presenca(@PathVariable("id") Long id,
                           @RequestParam(name = "presentes", required = false) List<Long> presentes,
                           Principal principal, RedirectAttributes redirect) {
        atividadeService.buscarDoOrganizador(id, principal.getName());
        // Nenhum checkbox marcado: o parametro nem e enviado
        inscricaoService.registrarPresenca(id, presentes == null ? List.of() : presentes);
        redirect.addFlashAttribute("sucesso", "Presença registrada.");
        return "redirect:/organizador/atividades/" + id + "/inscritos";
    }

    private String tela(Long eventoId, Long atividadeId, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
        model.addAttribute("atividades", atividadeService.listarDoEvento(eventoId));
        model.addAttribute("tipos", TipoAtividade.values());
        model.addAttribute("atividadeId", atividadeId);
        return "organizador/atividades";
    }
}
