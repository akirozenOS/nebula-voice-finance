package dev.nebula.infrastructure.http;

import dev.nebula.application.usecase.ConsultarLancamentos;
import dev.nebula.application.usecase.RegistrarLancamento;
import dev.nebula.domain.model.Lancamento;
import dev.nebula.domain.model.TipoLancamento;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lancamentos")
public class LancamentoController {
    private final RegistrarLancamento registrar;
    private final ConsultarLancamentos consultar;

    public LancamentoController(RegistrarLancamento registrar, ConsultarLancamentos consultar) {
        this.registrar = registrar;
        this.consultar = consultar;
    }

    @GetMapping
    public List<Lancamento> listar(@RequestParam(required = false) String categoria) {
        return consultar.executar(categoria);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Lancamento criar(@RequestBody NovoLancamento pedido) {
        return registrar.executar(pedido.descricao(), pedido.valor(),
                pedido.categoria(), pedido.tipo());
    }

    public record NovoLancamento(String descricao, BigDecimal valor,
                                 String categoria, TipoLancamento tipo) {}
}
