package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.InscricaoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** O usuario vem sempre da sessao (Principal), nunca do formulario (RS06). */
@Controller
public class ParticipanteController {

    private final InscricaoService inscricaoService;

    public ParticipanteController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/inscricoes")
    public String minhasInscricoes(Principal principal, Model model) {
        model.addAttribute("inscricoes", inscricaoService.listarDoUsuario(principal.getName()));
        return "participante/inscricoes";
    }

    @PostMapping("/inscricoes/atividade/{atividadeId}")
    public String inscrever(@PathVariable("atividadeId") Long atividadeId, Principal principal,
                            RedirectAttributes redirect) {
        try {
            inscricaoService.inscrever(atividadeId, principal.getName());
            redirect.addFlashAttribute("sucesso", "Inscrição realizada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inscricoes";
    }

    @PostMapping("/inscricoes/{id}/cancelar")
    public String cancelar(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirect) {
        try {
            inscricaoService.cancelar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Inscrição cancelada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inscricoes";
    }

    @GetMapping("/certificados/{eventoId}")
    public String certificado(@PathVariable("eventoId") Long eventoId, Principal principal, Model model,
                              RedirectAttributes redirect) {
        try {
            model.addAttribute("certificado", inscricaoService.gerarCertificado(eventoId, principal.getName()));
            return "participante/certificado";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/inscricoes";
        }
    }
}
