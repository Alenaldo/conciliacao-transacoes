package io.github.alenaldo.conciliacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConciliadorTest {

    private final Conciliador conciliador = new Conciliador();

    private static Transacao tx(String id, String data, String valor) {
        return new Transacao(id, LocalDate.parse(data), new BigDecimal(valor), "");
    }

    @Test
    void transacoesIguaisSaoConciliadas() {
        var banco = List.of(tx("A", "2026-12-01", "10.00"), tx("B", "2026-12-02", "20.00"));
        var sistema = List.of(tx("B", "2026-12-02", "20.00"), tx("A", "2026-12-01", "10.00"));

        ResultadoConciliacao r = conciliador.conciliar(banco, sistema);

        assertEquals(2, r.conciliadas());
        assertTrue(r.semDivergencias());
    }

    @Test
    void escalaDiferenteDoMesmoValorNaoEhDivergencia() {
        var r = conciliador.conciliar(
                List.of(tx("A", "2026-12-01", "10.0")),
                List.of(tx("A", "2026-12-01", "10.00")));

        assertTrue(r.semDivergencias());
    }

    @Test
    void apontaCadaTipoDeDivergencia() {
        var banco = List.of(
                tx("A", "2026-12-01", "10.00"),
                tx("B", "2026-12-01", "20.00"),
                tx("C", "2026-12-01", "30.00"));
        var sistema = List.of(
                tx("A", "2026-12-01", "10.50"),
                tx("B", "2026-12-03", "20.00"),
                tx("D", "2026-12-01", "40.00"));

        ResultadoConciliacao r = conciliador.conciliar(banco, sistema);

        assertEquals(0, r.conciliadas());
        assertEquals(Map.of(
                Divergencia.Tipo.VALOR_DIFERENTE, 1L,
                Divergencia.Tipo.DATA_DIFERENTE, 1L,
                Divergencia.Tipo.FALTA_NO_SISTEMA, 1L,
                Divergencia.Tipo.FALTA_NO_BANCO, 1L), r.contagemPorTipo());
        assertEquals(List.of("A", "B", "C", "D"),
                r.divergencias().stream().map(Divergencia::id).toList());
    }

    @Test
    void calculaDiferencaTotalEntreBancoESistema() {
        var banco = List.of(tx("A", "2026-12-01", "10.00"), tx("C", "2026-12-01", "30.00"));
        var sistema = List.of(tx("A", "2026-12-01", "10.50"), tx("D", "2026-12-01", "40.00"));

        // A: 10.00 - 10.50 = -0.50 | C: 30.00 - 0 | D: 0 - 40.00
        assertEquals(new BigDecimal("-10.50"), conciliador.conciliar(banco, sistema).diferencaTotal());
    }

    @Test
    void recusaIdDuplicado() {
        var banco = List.of(tx("A", "2026-12-01", "10.00"), tx("A", "2026-12-02", "5.00"));

        var erro = assertThrows(IllegalArgumentException.class,
                () -> conciliador.conciliar(banco, List.of()));
        assertEquals("id duplicado no banco: A", erro.getMessage());
    }

    @Test
    void conciliaUmMilhaoDeTransacoes() {
        int total = 1_000_000;
        List<Transacao> banco = new ArrayList<>(total);
        List<Transacao> sistema = new ArrayList<>(total);
        LocalDate dia = LocalDate.of(2026, 12, 1);
        for (int i = 0; i < total; i++) {
            Transacao t = new Transacao("TX-" + i, dia, BigDecimal.valueOf(i, 2), "");
            banco.add(t);
            sistema.add(t);
        }
        sistema.set(42, new Transacao("TX-42", dia, new BigDecimal("999.99"), ""));

        ResultadoConciliacao r = conciliador.conciliar(banco, sistema);

        assertEquals(total - 1, r.conciliadas());
        assertEquals(Divergencia.Tipo.VALOR_DIFERENTE, r.divergencias().get(0).tipo());
    }
}
