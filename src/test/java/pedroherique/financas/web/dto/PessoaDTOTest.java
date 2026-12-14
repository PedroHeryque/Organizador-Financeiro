package pedroherique.financas.web.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import pedroherique.financas.web.dto.PessoaDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PessoaDTOTest {

    private static final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private PessoaDTO pessoaComTelefone(String telefone) {
        PessoaDTO dto = new PessoaDTO();
        dto.setNome("Pessoa Teste");
        dto.setTelefone(telefone);
        return dto;
    }

    @Test
    void deveAceitarTelefonesNosFormatosComuns() {
        for (String telefone : List.of("(88) 91234-5678", "88912345678", "(88) 3333-4444", "(88) 921504338")) {
            assertTrue(validator.validateProperty(pessoaComTelefone(telefone), "telefone").isEmpty(),
                    "Deveria aceitar: " + telefone);
        }
    }

    @Test
    void deveAceitarTelefoneNaoInformado() {
        assertTrue(validator.validateProperty(pessoaComTelefone(null), "telefone").isEmpty());
    }

    @Test
    void deveRecusarTelefoneInvalido() {
        for (String telefone : List.of("9999999999999", "abc", "123")) {
            assertFalse(validator.validateProperty(pessoaComTelefone(telefone), "telefone").isEmpty(),
                    "Deveria recusar: " + telefone);
        }
    }
}