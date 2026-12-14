package pedroherique.financas.web.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import pedroherique.financas.exception.DadosInvalidosException;
import pedroherique.financas.exception.RendaInsuficienteException;
import pedroherique.financas.exception.ValidacaoNegocioException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void dadosInvalidosDeveRetornar404() {
        ResponseEntity<Map<String, Object>> resposta =
                handler.handleDadosInvalidos(new DadosInvalidosException("Pessoa não encontrada"));

        assertEquals(404, resposta.getStatusCode().value());
        assertEquals("Pessoa não encontrada", resposta.getBody().get("erro"));
    }

    @Test
    void validacaoDeNegocioDeveRetornar400() {
        ResponseEntity<Map<String, Object>> resposta =
                handler.handleValidacaoNegocio(new ValidacaoNegocioException("Parcelas pagas maior que o total"));

        assertEquals(400, resposta.getStatusCode().value());
        assertEquals("Parcelas pagas maior que o total", resposta.getBody().get("erro"));
    }

    @Test
    void rendaInsuficienteDeveRetornar400() {
        ResponseEntity<Map<String, Object>> resposta =
                handler.handleRendaInsuficiente(new RendaInsuficienteException("Sem renda cadastrada"));

        assertEquals(400, resposta.getStatusCode().value());
    }

    @Test
    void jsonInvalidoDeveRetornar400() {
        ResponseEntity<Map<String, Object>> resposta = handler.handleJsonInvalido(
                new HttpMessageNotReadableException("JSON quebrado", mock(HttpInputMessage.class)));

        assertEquals(400, resposta.getStatusCode().value());
    }

    @Test
    void metodoNaoSuportadoDeveRetornar405() {
        ResponseEntity<Map<String, Object>> resposta = handler.handleMetodoNaoSuportado(
                new HttpRequestMethodNotSupportedException("PATCH"));

        assertEquals(405, resposta.getStatusCode().value());
    }

    @Test
    void erroGenericoDeveRetornar500SemExporDetalhes() {
        ResponseEntity<Map<String, Object>> resposta =
                handler.handleGenerico(new RuntimeException("detalhe interno secreto"));

        assertEquals(500, resposta.getStatusCode().value());
        assertEquals("Ocorreu um erro inesperado no servidor.", resposta.getBody().get("erro"));
    }
}