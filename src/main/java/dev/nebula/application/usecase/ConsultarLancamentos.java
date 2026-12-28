package dev.nebula.application.usecase;

import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.repository.LancamentoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ConsultarLancamentos {
    private final LancamentoRepository repository;

    public ConsultarLancamentos(LancamentoRepository repository) {
        this.repository = repository;
    }

    public List<Lancamento> executar(String categoria) {
        if (categoria == null || categoria.isBlank())
            return repository.listarTodos();
        return repository.listarPorCategoria(categoria);
    }
}
