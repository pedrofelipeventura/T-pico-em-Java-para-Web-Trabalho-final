package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.exception.NaoEncontradoException;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.NomePerfil;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** RF01: toda conta nova recebe ROLE_PARTICIPANTE. */
    public Usuario cadastrar(CadastroForm form) {
        return criar(form.getNome(), form.getEmail(), form.getSenha(), NomePerfil.ROLE_PARTICIPANTE);
    }

    public Usuario criar(String nome, String email, String senha, NomePerfil nomePerfil) {
        String emailNormalizado = email.trim().toLowerCase();
        // RN01: email unico
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta com este email.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(senha)); // RS03
        usuario.getPerfis().add(buscarPerfil(nomePerfil));
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }

    /** RF04 */
    public void concederOrganizador(Long usuarioId) {
        Usuario usuario = buscarParaAlterarPerfil(usuarioId);
        if (!usuario.isOrganizador()) {
            usuario.getPerfis().add(buscarPerfil(NomePerfil.ROLE_ORGANIZADOR));
        }
    }

    /** RF04 */
    public void retirarOrganizador(Long usuarioId) {
        Usuario usuario = buscarParaAlterarPerfil(usuarioId);
        usuario.getPerfis().removeIf(p -> p.getNome() == NomePerfil.ROLE_ORGANIZADOR);
        if (usuario.getPerfis().isEmpty()) {
            usuario.getPerfis().add(buscarPerfil(NomePerfil.ROLE_PARTICIPANTE));
        }
    }

    private Usuario buscarParaAlterarPerfil(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
        if (usuario.isAdmin()) {
            throw new RegraNegocioException("O perfil de um administrador não pode ser alterado.");
        }
        return usuario;
    }

    private Perfil buscarPerfil(NomePerfil nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil não cadastrado: " + nome));
    }
}
