package dev.nebula.infrastructure.persistence;

import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.repository.LancamentoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JpaLancamentoRepositoryAdapter implements LancamentoRepository {
    private final SpringDataLancamentoRepository jpa;

    public JpaLancamentoRepositoryAdapter(SpringDataLancamentoRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Lancamento salvar(Lancamento item) {
        return jpa.save(new LancamentoEntity(item)).toDomain();
    }

    @Override
    public List<Lancamento> listarTodos() {
        return jpa.findAllByOrderByCriadoEmDesc()
                .stream().map(LancamentoEntity::toDomain).toList();
    }

    @Override
    public List<Lancamento> listarPorCategoria(String categoria) {
        return jpa.findByCategoriaIgnoreCaseOrderByCriadoEmDesc(categoria)
                .stream().map(LancamentoEntity::toDomain).toList();
    }
}
