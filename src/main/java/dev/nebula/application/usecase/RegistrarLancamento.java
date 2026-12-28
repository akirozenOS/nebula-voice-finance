package dev.nebula.application.usecase;

import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.model.TipoLancamento;
import dev.nebula.domain.repository.LancamentoRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class RegistrarLancamento {
    private final LancamentoRepository repository;

    public RegistrarLancamento(LancamentoRepository repository) {
        this.repository = repository;
    }

    public Lancamento executar(String descricao, BigDecimal valor,
                               String categoria, TipoLancamento tipo) {
        return repository.salvar(new Lancamento(
                null, descricao, valor, categoria, tipo, null
        ));
    }
}
