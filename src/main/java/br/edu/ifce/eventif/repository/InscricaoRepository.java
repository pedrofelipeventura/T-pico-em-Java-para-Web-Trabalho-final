package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Inscricao;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    long countByAtividadeId(Long atividadeId);

    boolean existsByAtividadeId(Long atividadeId);

    boolean existsByAtividadeEventoId(Long eventoId);

    List<Inscricao> findByAtividadeIdOrderByUsuarioNomeAsc(Long atividadeId);

    List<Inscricao> findByUsuarioEmailOrderByAtividadeInicioAsc(String email);

    List<Inscricao> findByUsuarioEmailAndAtividadeEventoIdAndPresenteTrueOrderByAtividadeInicioAsc(
            String email, Long eventoId);

    // Sobreposicao de horarios (EX02): existente.inicio < nova.fim E existente.fim > nova.inicio
    boolean existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
            Long usuarioId, LocalDateTime fim, LocalDateTime inicio);
}
