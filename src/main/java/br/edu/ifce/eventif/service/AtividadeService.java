package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.dto.AtividadeVagas;
import br.edu.ifce.eventif.exception.NaoEncontradoException;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;

    public AtividadeService(AtividadeRepository atividadeRepository, InscricaoRepository inscricaoRepository,
                            EventoService eventoService) {
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.eventoService = eventoService;
    }

    @Transactional(readOnly = true)
    public List<Atividade> listarDoEvento(Long eventoId) {
        return atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId);
    }

    /** RF10: atividades com as vagas restantes. */
    @Transactional(readOnly = true)
    public List<AtividadeVagas> listarComVagas(Long eventoId) {
        return listarDoEvento(eventoId).stream()
                .map(a -> new AtividadeVagas(a,
                        Math.max(0, a.getVagas() - inscricaoRepository.countByAtividadeId(a.getId()))))
                .toList();
    }

    /** RS05: a atividade so e acessivel pelo dono do evento. */
    @Transactional(readOnly = true)
    public Atividade buscarDoOrganizador(Long atividadeId, String email) {
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));
        eventoService.buscarDoOrganizador(atividade.getEvento().getId(), email); // lanca 403 se nao for o dono
        return atividade;
    }

    public Atividade criar(Long eventoId, AtividadeForm form, String email) {
        Evento evento = eventoService.buscarDoOrganizador(eventoId, email);
        eventoService.exigirNaoEncerrado(evento);
        validarHorarios(evento, form);
        Atividade atividade = new Atividade();
        atividade.setEvento(evento);
        preencher(atividade, form);
        return atividadeRepository.save(atividade);
    }

    public void atualizar(Long atividadeId, AtividadeForm form, String email) {
        Atividade atividade = buscarDoOrganizador(atividadeId, email);
        eventoService.exigirNaoEncerrado(atividade.getEvento());
        validarHorarios(atividade.getEvento(), form);
        long inscritos = inscricaoRepository.countByAtividadeId(atividadeId);
        if (form.getVagas() < inscritos) {
            throw new RegraNegocioException("Já existem " + inscritos + " inscritos; as vagas não podem ser menores.");
        }
        preencher(atividade, form);
    }

    public void excluir(Long atividadeId, String email) {
        Atividade atividade = buscarDoOrganizador(atividadeId, email);
        eventoService.exigirNaoEncerrado(atividade.getEvento());
        if (inscricaoRepository.existsByAtividadeId(atividadeId)) {
            throw new RegraNegocioException("Não é possível excluir uma atividade com inscritos.");
        }
        atividadeRepository.delete(atividade);
    }

    // RN02: fim > inicio e dentro do periodo do evento
    private void validarHorarios(Evento evento, AtividadeForm form) {
        if (!form.getFim().isAfter(form.getInicio())) {
            throw new RegraNegocioException("O fim da atividade deve ser depois do início.");
        }
        if (form.getInicio().toLocalDate().isBefore(evento.getDataInicio())
                || form.getFim().toLocalDate().isAfter(evento.getDataFim())) {
            throw new RegraNegocioException("A atividade deve estar dentro do período do evento.");
        }
    }

    private void preencher(Atividade atividade, AtividadeForm form) {
        atividade.setTitulo(form.getTitulo().trim());
        atividade.setTipo(form.getTipo());
        atividade.setMinistrante(form.getMinistrante().trim());
        atividade.setInicio(form.getInicio());
        atividade.setFim(form.getFim());
        atividade.setCargaHoraria(form.getCargaHoraria());
        atividade.setVagas(form.getVagas());
    }
}
