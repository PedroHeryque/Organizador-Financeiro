package pedroherique.financas.web.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import pedroherique.financas.exception.DadosInvalidosException;
import pedroherique.financas.exception.ValidacaoNegocioException;
import pedroherique.financas.model.Divida;
import pedroherique.financas.model.Pessoa;
import pedroherique.financas.repository.DividaRepository;
import pedroherique.financas.repository.PessoaRepository;
import pedroherique.financas.web.dto.DividaDTO;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DividaControllerTest {

    @Mock
    private DividaRepository dividaRepository;

    @Mock
    private PessoaRepository pessoaRepository;

    @InjectMocks
    private DividaController controller;

    private DividaDTO dto(int quantidadeParcelas, int parcelasPagas) {
        DividaDTO dto = new DividaDTO();
        dto.setDescricao("Financiamento de teste");
        dto.setValorTotal(new BigDecimal("1000"));
        dto.setValorParcela(new BigDecimal("100"));
        dto.setQuantidadeParcelas(quantidadeParcelas);
        dto.setParcelasPagas(parcelasPagas);
        dto.setTaxaJurosMensal(new BigDecimal("1.9"));
        return dto;
    }

    @Test
    void deveRecusarQuandoParcelasPagasMaiorQueQuantidadeDeParcelas() {
        Pessoa pessoa = new Pessoa(null, "Pessoa Teste", "Profissão Teste", "0000-0000", "teste@email.com", null);
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        DividaDTO dto = dto(3, 5);

        assertThrows(ValidacaoNegocioException.class, () -> controller.criar(1L, dto));
        verify(dividaRepository, never()).save(any());
    }

    @Test
    void deveAceitarQuandoParcelasPagasIgualQuantidadeDeParcelas() {
        Pessoa pessoa = new Pessoa(null, "Pessoa Teste", "Profissão Teste", "0000-0000", "teste@email.com", null);
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        ResponseEntity<DividaDTO> resposta = controller.criar(1L, dto(3, 3));

        assertEquals(201, resposta.getStatusCode().value());
        verify(dividaRepository, times(1)).save(any(Divida.class));
    }
}