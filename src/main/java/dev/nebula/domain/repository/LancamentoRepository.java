package dev.nebula.domain.repository;

import dev.nebula.domain.model.Lancamento;
import java.util.List;

public interface LancamentoRepository {
    Lancamento salvar(Lancamento lancamento);
    List<Lancamento> listarTodos();
    List<Lancamento> listarPorCategoria(String categoria);
}
