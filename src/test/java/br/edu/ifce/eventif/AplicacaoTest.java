package br.edu.ifce.eventif;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Sobe a aplicacao inteira (com H2), abre as telas e confere a seguranca. */
@SpringBootTest
@AutoConfigureMockMvc
class AplicacaoTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EventoRepository eventos;
    @Autowired
    private AtividadeRepository atividades;
    @Autowired
    private CategoriaRepository categorias;

    private final RequestPostProcessor participante =
            user("participante@eventif.com").roles("PARTICIPANTE");
    private final RequestPostProcessor organizador =
            user("organizador@eventif.com").roles("ORGANIZADOR");
    private final RequestPostProcessor admin = user("admin@eventif.com").roles("ADMIN");

    private Evento evento(String titulo) {
        return eventos.findAll().stream().filter(e -> e.getTitulo().equals(titulo)).findFirst().orElseThrow();
    }

    @Test
    void telasPublicas() throws Exception {
        Long id = evento("Semana de Informática").getId();
        for (String url : List.of("/", "/login", "/cadastro", "/eventos/" + id)) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        mvc.perform(get("/eventos/" + id).with(participante)).andExpect(status().isOk());
    }

    @Test
    void loginComUsuarioDoBanco() throws Exception {
        mvc.perform(formLogin("/login").user("email", "admin@eventif.com").password("senha", "admin123"))
                .andExpect(authenticated().withRoles("ADMIN"));
    }

    @Test
    void cadastroInvalidoVoltaParaOFormulario() throws Exception {
        mvc.perform(post("/cadastro").with(csrf()).param("nome", "").param("email", "x").param("senha", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void telasDoParticipante() throws Exception {
        Long encerrado = evento("Jornada Pedagógica").getId();
        mvc.perform(get("/inscricoes").with(participante)).andExpect(status().isOk());
        mvc.perform(get("/certificados/" + encerrado).with(participante)).andExpect(status().isOk());
    }

    @Test
    void telasDoOrganizador() throws Exception {
        Long id = evento("Semana de Informática").getId();
        Long atividade = atividades.findByEventoIdOrderByInicioAsc(id).get(0).getId();
        for (String url : List.of("/organizador/eventos", "/organizador/eventos/novo",
                "/organizador/eventos/" + id + "/editar", "/organizador/eventos/" + id + "/atividades",
                "/organizador/atividades/" + atividade + "/editar",
                "/organizador/atividades/" + atividade + "/inscritos")) {
            mvc.perform(get(url).with(organizador)).andExpect(status().isOk());
        }
    }

    @Test
    void telasDoAdmin() throws Exception {
        Long categoria = categorias.findAll().get(0).getId();
        for (String url : List.of("/admin/categorias", "/admin/categorias/" + categoria + "/editar",
                "/admin/usuarios")) {
            mvc.perform(get(url).with(admin)).andExpect(status().isOk());
        }
    }

    @Test
    void acessoNegadoPorPerfil() throws Exception {
        mvc.perform(get("/inscricoes")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/usuarios").with(participante)).andExpect(status().isForbidden());
        mvc.perform(get("/organizador/eventos").with(admin)).andExpect(status().isForbidden());
        mvc.perform(get("/inscricoes").with(organizador)).andExpect(status().isForbidden());
    }

    @Test
    void organizadorNaoAlteraEventoDeOutro() throws Exception {
        Long alheio = evento("Congresso de Pesquisa").getId();
        mvc.perform(get("/organizador/eventos/" + alheio + "/editar").with(organizador))
                .andExpect(status().isForbidden());
        mvc.perform(post("/organizador/eventos/" + alheio + "/excluir").with(organizador).with(csrf()))
                .andExpect(status().isForbidden());
    }
}
