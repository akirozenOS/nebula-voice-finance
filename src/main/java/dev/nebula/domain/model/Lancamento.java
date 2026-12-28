package dev.nebula.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Lancamento(
        UUID id,
        String descricao,
        BigDecimal valor,
        String categoria,
        TipoLancamento tipo,
        LocalDateTime criadoEm
) {
    public Lancamento {
        if (descricao == null || descricao.isBlank())
            throw new IllegalArgumentException("A descrição é obrigatória.");
        if (descricao.length() > 140)
            throw new IllegalArgumentException("A descrição deve ter até 140 caracteres.");
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        if (valor.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais.");
        if (valor.precision() - valor.scale() > 12)
            throw new IllegalArgumentException("O valor informado é muito alto.");
        if (categoria == null || categoria.isBlank())
            throw new IllegalArgumentException("A categoria é obrigatória.");
        if (categoria.length() > 60)
            throw new IllegalArgumentException("A categoria deve ter até 60 caracteres.");
        if (tipo == null)
            throw new IllegalArgumentException("O tipo do lançamento é obrigatório.");
        if (id == null) id = UUID.randomUUID();
        if (criadoEm == null) criadoEm = LocalDateTime.now();
    }
}
