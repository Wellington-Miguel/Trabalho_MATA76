package br.ufba.mata76.chamados;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GerenciamentoChamadosApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    void deveListarTodosOsDezChamadosIniciais() throws Exception {
        mockMvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
    }

    @Test
    @Order(2)
    void deveConsultarChamadoPorIdExistente() throws Exception {
        mockMvc.perform(get("/chamados/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.setor").value("Financeiro"))
                .andExpect(jsonPath("$.prioridade").value("ALTA"))
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    @Order(3)
    void deveRetornar404ParaIdInexistente() throws Exception {
        mockMvc.perform(get("/chamados/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(4)
    void deveFiltrarPorSetorIgnorandoMaiusculasMinusculas() throws Exception {
        mockMvc.perform(get("/chamados/setor").param("nome", "financeiro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    @Order(5)
    void deveFiltrarPorPrioridadeIgnorandoMaiusculasMinusculas() throws Exception {
        mockMvc.perform(get("/chamados/prioridade").param("nivel", "alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    @Order(6)
    void deveBuscarPorTituloIgnorandoMaiusculasMinusculas() throws Exception {
        mockMvc.perform(get("/chamados/busca").param("texto", "impressora"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Order(7)
    void deveRetornarListaVaziaQuandoBuscaSemCorrespondencia() throws Exception {
        mockMvc.perform(get("/chamados/busca").param("texto", "projetor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Order(8)
    void deveListarChamadosCriticosAltaPrioridadeNaoResolvidos() throws Exception {
        mockMvc.perform(get("/chamados/criticos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    @Order(9)
    void deveRetornarResumoDosChamadosPorStatus() throws Exception {
        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abertos").value(4))
                .andExpect(jsonPath("$.emAndamento").value(3))
                .andExpect(jsonPath("$.resolvidos").value(3))
                .andExpect(jsonPath("$.total").value(10));
    }

    @Test
    @Order(10)
    void deveCadastrarNovoChamadoEPersistirNoBanco() throws Exception {
        String novoChamadoJson = """
                {
                  "titulo": "Monitor secundário não dá vídeo via HDMI",
                  "solicitante": "Bruno Ferreira",
                  "setor": "TI",
                  "prioridade": "MEDIA",
                  "status": "ABERTO"
                }
                """;

        mockMvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novoChamadoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.titulo").value("Monitor secundário não dá vídeo via HDMI"))
                .andExpect(jsonPath("$.solicitante").value("Bruno Ferreira"))
                .andExpect(jsonPath("$.setor").value("TI"))
                .andExpect(jsonPath("$.prioridade").value("MEDIA"))
                .andExpect(jsonPath("$.status").value("ABERTO"));

        mockMvc.perform(get("/chamados/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.solicitante").value("Bruno Ferreira"));

        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abertos").value(5))
                .andExpect(jsonPath("$.total").value(11));
    }

    @Test
    @Order(11)
    void deveAtualizarChamadoExistenteSemCriarOutroRegistro() throws Exception {
        String chamadoAtualizadoJson = """
                {
                  "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
                  "solicitante": "Bruno Ferreira",
                  "setor": "TI",
                  "prioridade": "ALTA",
                  "status": "EM_ANDAMENTO"
                }
                """;

        mockMvc.perform(put("/chamados/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chamadoAtualizadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.titulo").value("Monitor secundário não dá vídeo via HDMI (cabo substituído)"))
                .andExpect(jsonPath("$.prioridade").value("ALTA"))
                .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));

        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abertos").value(4))
                .andExpect(jsonPath("$.emAndamento").value(4))
                .andExpect(jsonPath("$.total").value(11));
    }

    @Test
    @Order(12)
    void deveRetornar404AoAtualizarChamadoInexistente() throws Exception {
        String chamadoAtualizadoJson = """
                {
                  "titulo": "Chamado inexistente",
                  "solicitante": "Teste",
                  "setor": "TI",
                  "prioridade": "BAIXA",
                  "status": "ABERTO"
                }
                """;

        mockMvc.perform(put("/chamados/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chamadoAtualizadoJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(13)
    void deveExcluirChamadoExistenteERetornar204() throws Exception {
        mockMvc.perform(delete("/chamados/11"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/chamados/11"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(10));
    }

    @Test
    @Order(14)
    void deveRetornar404AoExcluirChamadoInexistente() throws Exception {
        mockMvc.perform(delete("/chamados/999"))
                .andExpect(status().isNotFound());
    }
}
