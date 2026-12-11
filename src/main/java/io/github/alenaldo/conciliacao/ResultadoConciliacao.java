package io.github.alenaldo.conciliacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * O resultado de uma conciliação: quantas transações bateram e quais divergiram.
 */
public record ResultadoConciliacao(int conciliadas, List<Divergencia> divergencias) {

    public ResultadoConciliacao {
        divergencias = List.copyOf(divergencias);
    }

    public boolean semDivergencias() {
        return divergencias.isEmpty();
    }

    public Map<Divergencia.Tipo, Long> contagemPorTipo() {
        return divergencias.stream()
                .collect(Collectors.groupingBy(Divergencia::tipo, Collectors.counting()));
    }

    /**
     * Soma da diferença de valor (banco menos sistema) das divergências.
     * Uma transação que falta de um lado conta com valor zero desse lado.
     */
    public BigDecimal diferencaTotal() {
        return divergencias.stream()
                .map(d -> valorOuZero(d.banco()).subtract(valorOuZero(d.sistema())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal valorOuZero(Transacao t) {
        return t == null ? BigDecimal.ZERO : t.valor();
    }
}
