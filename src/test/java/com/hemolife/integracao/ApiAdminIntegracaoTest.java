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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "POSTGRES_USER=teste",
        "POSTGRES_PASSWORD=teste",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "hemolife.dados-iniciais.unidades=true",
        "hemolife.admin.nome=Admin Painel",
        "hemolife.admin.email=admin@painel.test",
        "hemolife.admin.senha=senha-admin"
})
@AutoConfigureMockMvc
@Import(PostgresPersistenceTestConfig.class)
class ApiAdminIntegracaoTest {
    private static final String ADMIN = basic("admin@painel.test", "senha-admin");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    void listasPublicasEAutenticacao() throws Exception {
        mvc.perform(get("/api/ongs")).andExpect(status().isOk());
        mvc.perform(get("/api/unidades")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItems("Unidade Central", "Unidade Norte", "Unidade Sul")));
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE))
                .andExpect(jsonPath("$.mensagem").value(containsString("administrador")));
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, basic("admin@painel.test", "errada")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.perfil").value("ADMIN"))
                .andExpect(jsonPath("$.nome").value("Admin Painel"));
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void corsDoPainelPermiteOCabecalhoAuthorization() throws Exception {
        mvc.perform(options("/api/auth/me")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsString("authorization")));
    }

    @Test
    void fluxoDoPainelAdministrativo() throws Exception {
        JsonNode doador = ler(enviar(post("/api/usuarios"), ADMIN, Map.of("nome", "Carla Dias",
                "email", "carla@painel.test", "senha", "senha-carla", "tipoSanguineo", "O-",
                "telefone", "(11) 98888-7777", "cidade", "Osasco"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("DOADOR"))
                .andExpect(jsonPath("$.telefone").value("(11) 98888-7777"))
                .andExpect(jsonPath("$.cidade").value("Osasco")));
        long doadorId = doador.get("id").asLong();
        enviar(post("/api/usuarios"), ADMIN, Map.of("nome", "Outra", "email", "carla@painel.test",
                "senha", "x", "tipoSanguineo", "O-"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
        enviar(post("/api/usuarios"), ADMIN, Map.of("nome", "Tipo Errado", "email", "tipo@painel.test",
                "senha", "x", "tipoSanguineo", "Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("Tipo sanguineo invalido")));

        String carla = basic("carla@painel.test", "senha-carla");
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, carla))
                .andExpect(jsonPath("$.perfil").value("DOADOR"));
        mvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, carla))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("Acesso restrito a administradores."));

        long ongId = ler(enviar(post("/api/ongs"), ADMIN, Map.of("nome", "Instituto Gota",
                "email", "gota@painel.test", "senha", "senha-ong", "cnpj", "10.200.300/0001-40"))
                .andExpect(status().isCreated())).get("id").asLong();
        long unidadeId = ler(enviar(post("/api/unidades"), ADMIN, Map.of("nome", "Posto Centro",
                "telefone", "(11) 3000-0000", "endereco", "Rua Um, 10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.endereco").value("Rua Um, 10"))).get("id").asLong();

        LocalDate data = LocalDate.now().plusDays(4);
        Map<String, Object> exame = new LinkedHashMap<>();
        exame.put("usuarioId", doadorId);
        exame.put("ongId", ongId);
        exame.put("unidadeId", unidadeId);
        exame.put("dataExame", data.toString());
        exame.put("horario", "10:30");
        enviar(post("/api/exames"), ADMIN, exame)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("Alerta:")));

        enviar(post("/api/inscricoes"), ADMIN, Map.of("usuarioId", doadorId, "ongId", ongId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(doadorId))
                .andExpect(jsonPath("$.ongId").value(ongId));
        enviar(post("/api/inscricoes"), ADMIN, Map.of("usuarioId", doadorId, "ongId", ongId))
                .andExpect(status().isBadRequest());

        long exameId = ler(enviar(post("/api/exames"), ADMIN, exame)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AGENDADO"))
                .andExpect(jsonPath("$.dataExame").value(data.toString()))
                .andExpect(jsonPath("$.horario").value("10:30"))).get("id").asLong();

        mvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/inscricoes").header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/exames").header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].unidadeId").value(unidadeId));

        mvc.perform(delete("/api/exames/" + exameId).header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
        mvc.perform(delete("/api/exames/999999").header(HttpHeaders.AUTHORIZATION, ADMIN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(delete("/api/exames/" + exameId).header(HttpHeaders.AUTHORIZATION, carla))
                .andExpect(status().isForbidden());
    }

    private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String autorizacao,
                                 Map<String, ?> corpo) throws Exception {
        return mvc.perform(requisicao
                .header(HttpHeaders.AUTHORIZATION, autorizacao)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(corpo)));
    }

    private JsonNode ler(ResultActions resultado) throws Exception {
        return json.readTree(resultado.andReturn().getResponse().getContentAsString());
    }

    private static String basic(String email, String senha) {
        return "Basic " + Base64.getEncoder().encodeToString((email + ":" + senha).getBytes(StandardCharsets.UTF_8));
    }
}
