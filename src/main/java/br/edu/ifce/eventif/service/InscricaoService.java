package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.exception.NaoEncontradoException;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock; // "relogio" injetado: facilita testar a RN06

    public InscricaoService(InscricaoRepository inscricaoRepository, AtividadeRepository atividadeRepository,
                            UsuarioRepository usuarioRepository, Clock clock) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    /** RF11. O email vem sempre da sessao (RS06). */
    public Inscricao inscrever(Long atividadeId, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
        Atividade atividade = atividadeRepository.buscarComBloqueio(atividadeId)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));

        // RN03
        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em eventos publicados.");
        }
        // RN04
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(usuario.getId(), atividadeId)) {
            throw new RegraNegocioException("Você já está inscrito nesta atividade.");
        }
        // RN05
        if (inscricaoRepository.countByAtividadeId(atividadeId) >= atividade.getVagas()) {
            throw new RegraNegocioException("As vagas desta atividade estão esgotadas.");
        }
        // EX02
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                usuario.getId(), atividade.getFim(), atividade.getInicio())) {
            throw new RegraNegocioException("Você já tem inscrição em uma atividade neste horário.");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(LocalDateTime.now(clock));
        return inscricaoRepository.save(inscricao);
    }

    /** RF12 */
    public void cancelar(Long inscricaoId, String email) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new NaoEncontradoException("Inscrição não encontrada."));
        // RS06: so cancela a propria inscricao
        if (!inscricao.getUsuario().getEmail().equals(email)) {
            throw new AccessDeniedException("Esta inscrição pertence a outro usuário.");
        }
        // RN06
        if (!LocalDateTime.now(clock).isBefore(inscricao.getAtividade().getInicio())) {
            throw new RegraNegocioException("Não é possível cancelar: a atividade já começou.");
        }
        inscricaoRepository.delete(inscricao);
    }

    /** RF13 */
    @Transactional(readOnly = true)
    public List<Inscricao> listarDoUsuario(String email) {
        return inscricaoRepository.findByUsuarioEmailOrderByAtividadeInicioAsc(email);
    }

    /** RF08. Quem chama ja validou o dono da atividade. */
    @Transactional(readOnly = true)
    public List<Inscricao> listarDaAtividade(Long atividadeId) {
        return inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
    }

    /** RF08: marca presentes os ids recebidos e desmarca os demais desta atividade. */
    public void registrarPresenca(Long atividadeId, List<Long> presentes) {
        for (Inscricao inscricao : inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId)) {
            inscricao.setPresente(presentes.contains(inscricao.getId()));
        }
    }

    /** RF14 e RN07 */
    @Transactional(readOnly = true)
    public Certificado gerarCertificado(Long eventoId, String email) {
        List<Inscricao> comPresenca = inscricaoRepository
                .findByUsuarioEmailAndAtividadeEventoIdAndPresenteTrueOrderByAtividadeInicioAsc(email, eventoId);
        if (comPresenca.isEmpty()) {
            throw new RegraNegocioException("Certificado indisponível: você não tem presença neste evento.");
        }
        Inscricao primeira = comPresenca.get(0);
        if (primeira.getAtividade().getEvento().getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só fica disponível após o encerramento do evento.");
        }
        int cargaHoraria = comPresenca.stream().mapToInt(i -> i.getAtividade().getCargaHoraria()).sum();
        return new Certificado(primeira.getUsuario(), primeira.getAtividade().getEvento(), comPresenca, cargaHoraria);
    }
}
