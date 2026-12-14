package pedroherique.financas.web.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import pedroherique.financas.exception.ValidacaoNegocioException;
import pedroherique.financas.model.CategoriaDespesa;
import pedroherique.financas.model.Despesa;
import pedroherique.financas.model.Pessoa;
import pedroherique.financas.model.TipoValor;
import pedroherique.financas.repository.DespesaRepository;
import pedroherique.financas.repository.PessoaRepository;
import pedroherique.financas.web.dto.DespesaDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DespesaControllerTest {

    @Mock
    private DespesaRepository despesaRepository;

    @Mock
    private PessoaRepository pessoaRepository;

    @InjectMocks
    private DespesaController controller;

    private DespesaDTO dto(CategoriaDespesa categoria) {
        DespesaDTO dto = new DespesaDTO();
        dto.setDescricao("Despesa de teste");
        dto.setValor(new BigDecimal("400"));
        dto.setCategoria(categoria);
        dto.setTipo(TipoValor.FIXO);
        dto.setDataVencimento(LocalDateTime.of(2026, 12, 20, 0, 0));
        dto.setPaga(false);
        return dto;
    }

    @Test
    void deveRecusarDespesaDaCategoriaDivida() {
        DespesaDTO dto = dto(CategoriaDespesa.DIVIDA);

        assertThrows(ValidacaoNegocioException.class, () -> controller.criar(1L, dto));
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void deveAceitarDespesaDeOutraCategoria() {
        Pessoa pessoa = new Pessoa(null, "Pessoa Teste", "Profissão Teste", "0000-0000", "teste@email.com", null);
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        ResponseEntity<DespesaDTO> resposta = controller.criar(1L, dto(CategoriaDespesa.MORADIA));

        assertEquals(201, resposta.getStatusCode().value());
        verify(despesaRepository, times(1)).save(any(Despesa.class));
    }
}