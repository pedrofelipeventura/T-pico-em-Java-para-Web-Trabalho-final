package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.NaoEncontradoException;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventoService {

    private static final int TAMANHO_PAGINA = 5;

    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public EventoService(EventoRepository eventoRepository, InscricaoRepository inscricaoRepository,
                         CategoriaService categoriaService, UsuarioService usuarioService) {
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    /** RF09: somente publicados, paginado, com filtro opcional por categoria. */
    @Transactional(readOnly = true)
    public Page<Evento> listarPublicados(Long categoriaId, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANHO_PAGINA, Sort.by("dataInicio", "id"));
        if (categoriaId == null) {
            return eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);
        }
        return eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
    }

    /** Pagina publica: rascunhos nao sao visiveis. */
    @Transactional(readOnly = true)
    public Evento buscarVisivel(Long id) {
        Evento evento = buscar(id);
        if (evento.getStatus() == StatusEvento.RASCUNHO) {
            throw new NaoEncontradoException("Evento não encontrado.");
        }
        return evento;
    }

    @Transactional(readOnly = true)
    public List<Evento> listarDoOrganizador(String email) {
        return eventoRepository.findByOrganizadorEmailOrderByDataInicioDesc(email);
    }

    /** RS05: so o dono acessa. Trocar o id na URL resulta em 403. */
    @Transactional(readOnly = true)
    public Evento buscarDoOrganizador(Long id, String email) {
        Evento evento = buscar(id);
        if (!evento.getOrganizador().getEmail().equals(email)) {
            throw new AccessDeniedException("Este evento pertence a outro organizador.");
        }
        return evento;
    }

    /** RF05: o evento nasce em RASCUNHO. */
    public Evento criar(EventoForm form, String email) {
        validarDatas(form);
        Evento evento = new Evento();
        evento.setStatus(StatusEvento.RASCUNHO);
        evento.setOrganizador(usuarioService.buscarPorEmail(email));
        preencher(evento, form);
        return eventoRepository.save(evento);
    }

    public void atualizar(Long id, EventoForm form, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        exigirNaoEncerrado(evento);
        validarDatas(form);
        // RN02: as atividades ja cadastradas precisam continuar dentro do periodo
        for (Atividade atividade : evento.getAtividades()) {
            if (atividade.getInicio().toLocalDate().isBefore(form.getDataInicio())
                    || atividade.getFim().toLocalDate().isAfter(form.getDataFim())) {
                throw new RegraNegocioException(
                        "A atividade \"" + atividade.getTitulo() + "\" ficaria fora do período do evento.");
            }
        }
        preencher(evento, form);
    }

    public void excluir(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (inscricaoRepository.existsByAtividadeEventoId(id)) {
            throw new RegraNegocioException("Não é possível excluir um evento que já possui inscrições.");
        }
        eventoRepository.delete(evento);
    }

    /** RF06 */
    public void publicar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Somente eventos em rascunho podem ser publicados.");
        }
        evento.setStatus(StatusEvento.PUBLICADO);
    }

    /** RF06 */
    public void encerrar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Somente eventos publicados podem ser encerrados.");
        }
        evento.setStatus(StatusEvento.ENCERRADO);
    }

    public void exigirNaoEncerrado(Evento evento) {
        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Um evento encerrado não pode ser alterado.");
        }
    }

    private Evento buscar(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Evento não encontrado."));
    }

    // RN02: dataFim >= dataInicio
    private void validarDatas(EventoForm form) {
        if (form.getDataFim().isBefore(form.getDataInicio())) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início.");
        }
    }

    private void preencher(Evento evento, EventoForm form) {
        evento.setTitulo(form.getTitulo().trim());
        evento.setDescricao(form.getDescricao().trim());
        evento.setLocal(form.getLocal().trim());
        evento.setDataInicio(form.getDataInicio());
        evento.setDataFim(form.getDataFim());
        evento.setCategoria(categoriaService.buscar(form.getCategoriaId()));
    }
}
