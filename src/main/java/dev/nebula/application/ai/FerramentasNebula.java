package dev.nebula.application.ai;

import dev.nebula.application.usecase.ConsultarLancamentos;
import dev.nebula.application.usecase.RegistrarLancamento;
import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.model.TipoLancamento;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Component
public class FerramentasNebula {
    private final RegistrarLancamento registrar;
    private final ConsultarLancamentos consultar;

    public FerramentasNebula(RegistrarLancamento registrar, ConsultarLancamentos consultar) {
        this.registrar = registrar;
        this.consultar = consultar;
    }

    @Tool(description = "Registra uma despesa. Só use quando descrição, valor e categoria estiverem claros.")
    public String registrarDespesa(String descricao, String valor, String categoria) {
        return registrarLancamento(descricao, valor, categoria, TipoLancamento.DESPESA);
    }

    @Tool(description = "Registra uma receita ou entrada. Só use quando descrição, valor e categoria estiverem claros.")
    public String registrarReceita(String descricao, String valor, String categoria) {
        return registrarLancamento(descricao, valor, categoria, TipoLancamento.RECEITA);
    }

    @Tool(description = "Consulta lançamentos financeiros por categoria. Use 'todas' para consultar tudo.")
    public String consultarMovimentacoes(String categoria) {
        List<Lancamento> itens = "todas".equalsIgnoreCase(categoria)
                ? consultar.executar(null) : consultar.executar(categoria);

        if (itens.isEmpty()) return "Nenhum lançamento encontrado.";
        NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        return itens.stream()
                .map(item -> item.tipo() + " | " + item.descricao() + " | "
                        + moeda.format(item.valor()) + " | " + item.categoria())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("Nenhum lançamento encontrado.");
    }

    private String registrarLancamento(String descricao, String valor,
                                       String categoria, TipoLancamento tipo) {
        try {
            BigDecimal quantia = new BigDecimal(valor.trim().replace(",", "."));
            Lancamento salvo = registrar.executar(descricao, quantia, categoria, tipo);
            return tipo + " registrada: " + salvo.descricao() + ", valor "
                    + salvo.valor().toPlainString() + ", categoria " + salvo.categoria() + ".";
        } catch (NumberFormatException ex) {
            return "Não foi possível registrar: o valor informado não é válido.";
        } catch (IllegalArgumentException ex) {
            return "Não foi possível registrar: " + ex.getMessage();
        }
    }
}
