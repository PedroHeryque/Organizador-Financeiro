package pedroherique.financas.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TipoValorTest {

    @Test
    void deveTerOsTiposFixoEVariavel() {
        assertEquals(TipoValor.FIXO, TipoValor.valueOf("FIXO"));
        assertEquals(TipoValor.VARIAVEL, TipoValor.valueOf("VARIAVEL"));
    }

    @Test
    void naoDeveMaisExistirOTipoComGrafiaErrada() {
        assertThrows(IllegalArgumentException.class, () -> TipoValor.valueOf("VARIVAEL"));
    }
}