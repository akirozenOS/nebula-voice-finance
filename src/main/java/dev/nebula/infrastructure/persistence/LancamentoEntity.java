package dev.nebula.infrastructure.persistence;

import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.model.TipoLancamento;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lancamentos")
public class LancamentoEntity {
    @Id
    private String id;

    @Column(nullable = false, length = 140)
    private String descricao;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoLancamento tipo;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    protected LancamentoEntity() {}

    public LancamentoEntity(Lancamento item) {
        id = item.id().toString();
        descricao = item.descricao();
        valor = item.valor();
        categoria = item.categoria();
        tipo = item.tipo();
        criadoEm = item.criadoEm();
    }

    public Lancamento toDomain() {
        return new Lancamento(UUID.fromString(id), descricao, valor,
                categoria, tipo, criadoEm);
    }
}
