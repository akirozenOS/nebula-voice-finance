package dev.nebula.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpringDataLancamentoRepository
        extends JpaRepository<LancamentoEntity, String> {
    List<LancamentoEntity> findByCategoriaIgnoreCaseOrderByCriadoEmDesc(String categoria);
    List<LancamentoEntity> findAllByOrderByCriadoEmDesc();
}
