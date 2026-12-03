package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import java.util.List;

/** Nao e entidade: montado a partir das inscricoes com presenca. */
public record Certificado(Usuario participante, Evento evento, List<Inscricao> inscricoes, int cargaHorariaTotal) {
}
