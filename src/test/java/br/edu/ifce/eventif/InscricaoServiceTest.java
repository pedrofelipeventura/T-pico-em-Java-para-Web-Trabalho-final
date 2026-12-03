package br.edu.ifce.eventif;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.*;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.InscricaoService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

/** EX04: testes das regras de negocio, com repositorios simulados (Mockito). */
class InscricaoServiceTest {

    private final InscricaoRepository inscricoes = mock(InscricaoRepository.class);
    private final AtividadeRepository atividades = mock(AtividadeRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    // "Agora" fixo: 10/06/2026 12:00
    private final Clock clock = Clock.fixed(Instant.parse("2026-06-10T12:00:00Z"), ZoneOffset.UTC);
    private final InscricaoService service = new InscricaoService(inscricoes, atividades, usuarios, clock);

    private Evento evento;
    private Atividade atividade;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("p@x.com");

        evento = new Evento();
        evento.setStatus(StatusEvento.PUBLICADO);

        atividade = new Atividade();
        atividade.setId(10L);
        atividade.setEvento(evento);
        atividade.setVagas(2);
        atividade.setInicio(LocalDateTime.of(2026, 6, 20, 8, 0));
        atividade.setFim(LocalDateTime.of(2026, 6, 20, 10, 0));

        when(usuarios.findByEmail("p@x.com")).thenReturn(Optional.of(usuario));
        when(atividades.buscarComBloqueio(10L)).thenReturn(Optional.of(atividade));
    }

    @Test
    void rn03NaoInscreveEmEventoNaoPublicado() {
        evento.setStatus(StatusEvento.RASCUNHO);

        assertThrows(RegraNegocioException.class, () -> service.inscrever(10L, "p@x.com"));
        verify(inscricoes, never()).save(any());
    }

    @Test
    void rn04NaoInscreveDuasVezes() {
        when(inscricoes.existsByUsuarioIdAndAtividadeId(1L, 10L)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.inscrever(10L, "p@x.com"));
        verify(inscricoes, never()).save(any());
    }

    @Test
    void rn05NaoInscreveSemVagas() {
        when(inscricoes.countByAtividadeId(10L)).thenReturn(2L);

        assertThrows(RegraNegocioException.class, () -> service.inscrever(10L, "p@x.com"));
        verify(inscricoes, never()).save(any());
    }

    @Test
    void ex02NaoInscreveComHorarioSobreposto() {
        when(inscricoes.existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                1L, atividade.getFim(), atividade.getInicio())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.inscrever(10L, "p@x.com"));
        verify(inscricoes, never()).save(any());
    }

    @Test
    void rn06NaoCancelaDepoisDoInicio() {
        atividade.setInicio(LocalDateTime.of(2026, 6, 10, 11, 0));
        Inscricao inscricao = inscricaoDoUsuario();

        assertThrows(RegraNegocioException.class, () -> service.cancelar(5L, "p@x.com"));
        verify(inscricoes, never()).delete(inscricao);
    }

    @Test
    void rs06NaoCancelaInscricaoDeOutroUsuario() {
        Inscricao inscricao = inscricaoDoUsuario();

        assertThrows(AccessDeniedException.class, () -> service.cancelar(5L, "outro@x.com"));
        verify(inscricoes, never()).delete(inscricao);
    }

    private Inscricao inscricaoDoUsuario() {
        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        when(inscricoes.findById(5L)).thenReturn(Optional.of(inscricao));
        return inscricao;
    }
}
