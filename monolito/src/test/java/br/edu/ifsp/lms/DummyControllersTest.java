package br.edu.ifsp.lms;

import br.edu.ifsp.lms.analytics.web.*;
import br.edu.ifsp.lms.config.GlobalExceptionHandler;
import br.edu.ifsp.lms.gestaoacademica.web.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({GestaoAcademicaController.class, AnalyticsController.class})
@Import(GlobalExceptionHandler.class)
class DummyControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveResponderRotasDummyDeGestaoAcademicaEAnalytics() throws Exception {
        UUID disciplinaId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();

        mockMvc.perform(post("/api/academico/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"prof.exatas@ifsp.edu.br\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("PROFESSOR"));

        mockMvc.perform(get("/api/academico/disciplinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("CALC1"));

        mockMvc.perform(post("/api/academico/disciplinas/{id}/matriculas", disciplinaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alunoId\":\"" + alunoId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("MATRICULA_ATIVA_DUMMY"));

        mockMvc.perform(get("/api/analytics/alunos/{id}/progresso", alunoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simuladosRealizados").value(3));

        mockMvc.perform(get("/api/analytics/disciplinas/{id}/dificuldades", disciplinaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.top3Dificuldades").isArray());

        mockMvc.perform(post("/api/analytics/telemetria/respostas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tentativaId\":\"" + UUID.randomUUID() + "\",\"questaoId\":\""
                                + UUID.randomUUID() + "\",\"tempoSegundos\":45,\"acertou\":true}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("ACEITO_DUMMY"));
    }
}
