package com.hemolife.integracao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemolife.support.PostgresPersistenceTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "POSTGRES_USER=teste",
        "POSTGRES_PASSWORD=teste",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "hemolife.admin.codigo-cadastro=codigo-teste",
        "hemolife.dados-iniciais.unidades=true"
})
@AutoConfigureMockMvc
@Import(PostgresPersistenceTestConfig.class)
class ApiPlataformaIntegracaoTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    void sessaoAnonimaERotasProtegidas() throws Exception {
        mvc.perform(get("/usuarios/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false));
        mvc.perform(get("/usuarios/ongs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Acesso nao autorizado. Faca login."));
        mvc.perform(get("/usuarios/admin/ongs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/ong/membros")).andExpect(status().isUnauthorized());
    }

    @Test
    void formularioDeOutroSiteEhBloqueadoPeloCsrf() throws Exception {
        mvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", "a@example.test")
                        .param("senha", "x"))
                .andExpect(status().isForbidden());
    }

    @Test
    void corsLiberaSomenteOFrontend() throws Exception {
        mvc.perform(options("/usuarios/login")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
        mvc.perform(options("/usuarios/login")
                        .header(HttpHeaders.ORIGIN, "http://site-malicioso.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void fluxoCompletoDaPlataforma() throws Exception {
        enviar(post("/usuarios/cadastrar"), null, Map.of("nome", "Bruna", "email", "Bruna@Api.test",
                "senha", "senha123", "perfil", "doador", "tipo_sanguineo", "A+"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
        enviar(post("/usuarios/cadastrar"), null, Map.of("nome", "Outra", "email", "bruna@api.test",
                "senha", "senha123", "perfil", "doador", "tipo_sanguineo", "A+"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
        enviar(post("/usuarios/cadastrar"), null, Map.of("nome", "Sem Tipo", "email", "semtipo@api.test",
                "senha", "senha123", "perfil", "doador"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tipo sanguineo obrigatorio para doador."));
        enviar(post("/usuarios/cadastrar"), null, Map.of("nome", "Admin", "email", "admin@api.test",
                "senha", "senha123", "perfil", "admin", "codigo_admin", "errado"))
                .andExpect(status().isForbidden());
        enviar(post("/usuarios/cadastrar"), null, Map.of("nome", "Admin", "email", "admin@api.test",
                "senha", "senha123", "perfil", "admin", "codigo_admin", "codigo-teste"))
                .andExpect(status().isCreated());

        MockHttpSession admin = login("/usuarios/login", "admin@api.test", "senha123", "admin");
        mvc.perform(get("/usuarios/session").session(admin))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.user.perfil").value("admin"));
        enviar(post("/usuarios/admin/ongs/cadastrar"), admin, Map.of("nome", "Vida Plena",
                "email", "vida@api.test", "senha", "senha-ong", "cnpj", "11.222.333/0001-44"))
                .andExpect(status().isCreated());
        JsonNode ongs = ler(mvc.perform(get("/usuarios/admin/ongs").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn());
        long ongId = ongs.get(0).get("id").asLong();
        enviar(put("/usuarios/admin/ongs/" + ongId), admin, Map.of("nome", "Vida Plena BR",
                "email", "vida@api.test", "cnpj", "11.222.333/0001-44"))
                .andExpect(status().isOk());
        mvc.perform(get("/usuarios/admin/ongs/" + ongId).session(admin))
                .andExpect(jsonPath("$.nome").value("Vida Plena BR"));
        mvc.perform(get("/usuarios/admin/ongs/999999").session(admin))
                .andExpect(status().isNotFound());

        enviar(post("/usuarios/login"), null, Map.of("email", "bruna@api.test", "senha", "errada", "perfil", "doador"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou senha invalidos."));
        enviar(post("/usuarios/login"), null, Map.of("email", "bruna@api.test", "senha", "senha123", "perfil", "admin"))
                .andExpect(status().isUnauthorized());
        MockHttpSession doador = login("/usuarios/login", "bruna@api.test", "senha123", "doador");
        mvc.perform(get("/usuarios/admin/ongs").session(doador))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Acesso negado para este perfil."));
        mvc.perform(get("/usuarios/ongs").session(admin)).andExpect(status().isForbidden());

        mvc.perform(get("/usuarios/ongs").session(doador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ongs", hasSize(1)))
                .andExpect(jsonPath("$.inscritas", hasSize(0)));
        enviar(post("/usuarios/ongs/inscrever/" + ongId), doador, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sucesso: Inscricao realizada para Bruna."));
        enviar(post("/usuarios/ongs/inscrever/" + ongId), doador, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
        mvc.perform(get("/usuarios/minhas-ongs").session(doador))
                .andExpect(jsonPath("$.ongs[0].nome").value("Vida Plena BR"));

        JsonNode exames = ler(mvc.perform(get("/usuarios/exames").session(doador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exames", hasSize(0)))
                .andExpect(jsonPath("$.ongs", hasSize(1)))
                .andExpect(jsonPath("$.unidades", hasSize(3)))
                .andReturn());
        String unidadeId = exames.get("unidades").get(0).get("id").asText();
        LocalDate data = LocalDate.now().plusDays(3);
        Map<String, Object> agendamento = new LinkedHashMap<>();
        agendamento.put("ong_id", String.valueOf(ongId));
        agendamento.put("unidade_id", unidadeId);
        agendamento.put("data_exame", data.toString());
        agendamento.put("horario", "09:00");
        enviar(post("/usuarios/exames"), doador, agendamento)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Sucesso: Exame agendado para " + data + " as 09:00."));
        enviar(post("/usuarios/exames"), doador, agendamento)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Alerta: Usuario ja possui exame nesta data e horario."));
        JsonNode lista = ler(mvc.perform(get("/usuarios/exames").session(doador))
                .andExpect(jsonPath("$.exames[0].status").value("agendado"))
                .andExpect(jsonPath("$.exames[0].data_exame").value(data.toString()))
                .andExpect(jsonPath("$.exames[0].ong.nome").value("Vida Plena BR"))
                .andExpect(jsonPath("$.exames[0].unidade.nome").exists())
                .andReturn());
        long exameId = lista.get("exames").get(0).get("id").asLong();
        enviar(post("/usuarios/exames/" + exameId + "/cancelar"), doador, null)
                .andExpect(status().isOk());
        mvc.perform(get("/usuarios/exames").session(doador))
                .andExpect(jsonPath("$.exames[0].status").value("cancelado"));

        enviar(post("/ong/cadastrar"), null, Map.of("nome", "Sangue Bom", "email", "sangue@api.test",
                "senha", "senha-ong", "cnpj", "99.888.777/0001-66"))
                .andExpect(status().isCreated());
        MockHttpSession ong = login("/ong/login", "vida@api.test", "senha-ong", null);
        mvc.perform(get("/usuarios/session").session(ong))
                .andExpect(jsonPath("$.user.perfil").value("ong"));
        mvc.perform(get("/ong/membros").session(ong))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membros", hasSize(1)))
                .andExpect(jsonPath("$.membros[0].nome").value("Bruna"))
                .andExpect(jsonPath("$.membros[0].tipo_sanguineo").value("A+"));
        mvc.perform(get("/ong/membros").session(doador)).andExpect(status().isForbidden());

        enviar(delete("/usuarios/admin/ongs/" + ongId), admin, null)
                .andExpect(status().isConflict());

        enviar(post("/usuarios/ongs/cancelar/" + ongId), doador, null)
                .andExpect(status().isOk());
        mvc.perform(get("/usuarios/minhas-ongs").session(doador))
                .andExpect(jsonPath("$.ongs", hasSize(0)));

        enviar(post("/usuarios/logout"), doador, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/usuarios/session").session(doador))
                .andExpect(jsonPath("$.authenticated").value(false));
    }

    private MockHttpSession login(String rota, String email, String senha, String perfil) throws Exception {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("email", email);
        dados.put("senha", senha);
        if (perfil != null) {
            dados.put("perfil", perfil);
        }
        MvcResult resultado = enviar(post(rota), null, dados)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        MockHttpSession sessao = (MockHttpSession) resultado.getRequest().getSession(false);
        assertThat(sessao).isNotNull();
        return sessao;
    }

    private ResultActions enviar(MockHttpServletRequestBuilder requisicao, MockHttpSession sessao,
                                 Map<String, ?> corpo) throws Exception {
        requisicao.contentType(MediaType.APPLICATION_JSON);
        if (corpo != null) {
            requisicao.content(json.writeValueAsString(corpo));
        }
        if (sessao != null) {
            requisicao.session(sessao);
        }
        return mvc.perform(requisicao);
    }

    private JsonNode ler(MvcResult resultado) throws Exception {
        return json.readTree(resultado.getResponse().getContentAsString());
    }
}
