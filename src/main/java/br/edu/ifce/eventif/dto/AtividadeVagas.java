package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;

/** Atividade + vagas restantes, usado na pagina de detalhes do evento. */
public record AtividadeVagas(Atividade atividade, long restantes) {
}
