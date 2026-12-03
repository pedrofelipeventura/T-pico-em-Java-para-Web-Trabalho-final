package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicoController {

    private final EventoService eventoService;
    private final AtividadeService atividadeService;
    private final CategoriaService categoriaService;

    public PublicoController(EventoService eventoService, AtividadeService atividadeService,
                             CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.atividadeService = atividadeService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(name = "categoria", required = false) Long categoriaId,
                         @RequestParam(name = "pagina", defaultValue = "0") int pagina, Model model) {
        model.addAttribute("pagina", eventoService.listarPublicados(categoriaId, pagina));
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoriaId", categoriaId);
        return "index";
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable("id") Long id, Model model) {
        Evento evento = eventoService.buscarVisivel(id);
        model.addAttribute("evento", evento);
        model.addAttribute("atividades", atividadeService.listarComVagas(id));
        return "evento";
    }
}
