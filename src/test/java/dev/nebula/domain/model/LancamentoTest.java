package dev.nebula.domain.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class LancamentoTest {
    @Test
    void criaLancamentoComIdentificadorEData() {
        Lancamento item = new Lancamento(null, "Almoço", new BigDecimal("32.50"),
                "Alimentação", TipoLancamento.DESPESA, null);
        assertNotNull(item.id());
        assertNotNull(item.criadoEm());
        assertEquals(new BigDecimal("32.50"), item.valor());
    }

    @Test
    void recusaValorZerado() {
        assertThrows(IllegalArgumentException.class, () ->
                new Lancamento(null, "Almoço", BigDecimal.ZERO,
                        "Alimentação", TipoLancamento.DESPESA, null));
    }

    @Test
    void recusaDescricaoVazia() {
        assertThrows(IllegalArgumentException.class, () ->
                new Lancamento(null, " ", new BigDecimal("10.00"),
                        "Outros", TipoLancamento.DESPESA, null));
    }
}
