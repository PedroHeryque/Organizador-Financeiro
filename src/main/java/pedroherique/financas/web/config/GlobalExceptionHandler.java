package pedroherique.financas.web.config;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import pedroherique.financas.exception.DadosInvalidosException;
import pedroherique.financas.exception.RecursoNaoEncontradoException;
import pedroherique.financas.exception.RendaInsuficienteException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return construirResposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({DadosInvalidosException.class, RendaInsuficienteException.class})
    public ResponseEntity<Map<String, Object>> handleDadosInvalidos(RuntimeException ex) {
        return construirResposta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex){
        Map<String, String>  camposComErros = new HashMap<>();
        for(FieldError error : ex.getBindingResult().getFieldErrors()){
            camposComErros.put(error.getField(), error.getDefaultMessage());

        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", LocalDateTime.now());
        corpo.put("status", HttpStatus.BAD_REQUEST.value());
        corpo.put("erro", "Dados inválidos");
        corpo.put("campos", camposComErros);

        return ResponseEntity.badRequest().body(corpo);
    }
    // Rota que nao existe: sem este handler o handler generico abaixo converte o
    // NoResourceFoundException do Spring em 500, escondendo o 404 real.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleRotaInexistente(NoResourceFoundException ex) {
        return construirResposta(HttpStatus.NOT_FOUND, "Rota não encontrada.");
    }

    // Metodo HTTP errado (ex.: DELETE onde so existe GET) vira 405 em vez de 500.
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMetodoNaoPermitido(HttpRequestMethodNotSupportedException ex) {
        return construirResposta(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP não suportado para esta rota.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenerico(Exception ex) {
        return construirResposta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado no servidor.");
    }

        private ResponseEntity<Map<String, Object>> construirResposta(HttpStatus status, String mensagem) {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("timestamp", LocalDateTime.now());
        corpo.put("status", status.value());
        corpo.put("erro", mensagem);
        return ResponseEntity.status(status).body(corpo);
    }





}
