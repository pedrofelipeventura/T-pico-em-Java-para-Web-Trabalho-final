package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoIdOrderByInicioAsc(Long eventoId);

    // Bloqueia a linha ate o fim da transacao: duas pessoas nao pegam a ultima vaga juntas
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Atividade a where a.id = :id")
    Optional<Atividade> buscarComBloqueio(@Param("id") Long id);
}
