package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.NaoEncontradoException;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, EventoRepository eventoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Categoria não encontrada."));
    }

    /** id nulo cria; id preenchido atualiza. */
    public Categoria salvar(Long id, String nome) {
        String nomeLimpo = nome.trim();
        categoriaRepository.findByNomeIgnoreCase(nomeLimpo)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("Já existe uma categoria com este nome.");
                });
        Categoria categoria = id == null ? new Categoria() : buscar(id);
        categoria.setNome(nomeLimpo);
        return categoriaRepository.save(categoria);
    }

    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (eventoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Não é possível excluir: há eventos nesta categoria.");
        }
        categoriaRepository.delete(categoria);
    }
}
