package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.*;
import br.edu.ifce.eventif.repository.*;
import br.edu.ifce.eventif.service.UsuarioService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** RS07 e RT04: dados carregados na subida da aplicacao. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioService usuarioService;
    private final String adminEmail;
    private final String adminSenha;

    public DadosIniciais(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository,
                         CategoriaRepository categoriaRepository, EventoRepository eventoRepository,
                         InscricaoRepository inscricaoRepository, UsuarioService usuarioService,
                         @Value("${app.admin.email}") String adminEmail,
                         @Value("${app.admin.senha}") String adminSenha) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioService = usuarioService;
        this.adminEmail = adminEmail.trim().toLowerCase();
        this.adminSenha = adminSenha;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (NomePerfil nome : NomePerfil.values()) {
            if (perfilRepository.findByNome(nome).isEmpty()) {
                perfilRepository.save(new Perfil(nome));
            }
        }
        if (!usuarioRepository.existsByEmail(adminEmail)) {
            usuarioService.criar("Administrador", adminEmail, adminSenha, NomePerfil.ROLE_ADMIN);
        }
        // Os exemplos so sao criados em um banco novo
        if (categoriaRepository.count() > 0) {
            return;
        }

        Usuario organizador = usuarioService.criar(
                "Olívia Organizadora", "organizador@eventif.com", "org123", NomePerfil.ROLE_ORGANIZADOR);
        Usuario outroOrganizador = usuarioService.criar(
                "Otávio Organizador", "organizador2@eventif.com", "org123", NomePerfil.ROLE_ORGANIZADOR);
        Usuario participante = usuarioService.criar(
                "Paulo Participante", "participante@eventif.com", "part123", NomePerfil.ROLE_PARTICIPANTE);

        Categoria tecnologia = categoria("Tecnologia");
        Categoria educacao = categoria("Educação");
        LocalDate hoje = LocalDate.now();

        // Evento futuro e publicado: permite testar inscricao e cancelamento
        LocalDate inicio = hoje.plusDays(15);
        Evento semana = evento("Semana de Informática", "Palestras e minicursos sobre desenvolvimento de software.",
                "IFCE - Campus Fortaleza", inicio, inicio.plusDays(2), StatusEvento.PUBLICADO, tecnologia, organizador);
        atividade(semana, "Introdução ao Spring Boot", TipoAtividade.MINICURSO, "Ana Souza",
                inicio.atTime(8, 0), 4, 30);
        atividade(semana, "Carreira em tecnologia", TipoAtividade.PALESTRA, "Bruno Lima",
                inicio.atTime(14, 0), 2, 100);
        atividade(semana, "Oficina de Git", TipoAtividade.OFICINA, "Carla Dias",
                inicio.plusDays(1).atTime(9, 0), 3, 1);
        eventoRepository.save(semana);

        // Evento ja encerrado, com presenca: permite testar o certificado
        LocalDate passado = hoje.minusDays(30);
        Evento jornada = evento("Jornada Pedagógica", "Encontro sobre práticas de ensino.",
                "Auditório central", passado, passado.plusDays(1), StatusEvento.ENCERRADO, educacao, organizador);
        Atividade palestra = atividade(jornada, "Metodologias ativas", TipoAtividade.PALESTRA, "Daniela Rocha",
                passado.atTime(9, 0), 2, 50);
        eventoRepository.save(jornada);

        // Rascunho de outro organizador: usado para demonstrar o erro 403
        Evento rascunho = evento("Congresso de Pesquisa", "Evento ainda em preparação.",
                "Bloco de pesquisa", hoje.plusDays(60), hoje.plusDays(61), StatusEvento.RASCUNHO,
                educacao, outroOrganizador);
        eventoRepository.save(rascunho);

        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(participante);
        inscricao.setAtividade(palestra);
        inscricao.setDataHora(passado.minusDays(5).atTime(10, 0));
        inscricao.setPresente(true);
        inscricaoRepository.save(inscricao);
    }

    private Categoria categoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    private Evento evento(String titulo, String descricao, String local, LocalDate inicio, LocalDate fim,
                          StatusEvento status, Categoria categoria, Usuario organizador) {
        Evento evento = new Evento();
        evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setLocal(local);
        evento.setDataInicio(inicio);
        evento.setDataFim(fim);
        evento.setStatus(status);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        return evento;
    }

    // A atividade e salva junto com o evento (cascade)
    private Atividade atividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante,
                                LocalDateTime inicio, int horas, int vagas) {
        Atividade atividade = new Atividade();
        atividade.setEvento(evento);
        atividade.setTitulo(titulo);
        atividade.setTipo(tipo);
        atividade.setMinistrante(ministrante);
        atividade.setInicio(inicio);
        atividade.setFim(inicio.plusHours(horas));
        atividade.setCargaHoraria(horas);
        atividade.setVagas(vagas);
        evento.getAtividades().add(atividade);
        return atividade;
    }
}
