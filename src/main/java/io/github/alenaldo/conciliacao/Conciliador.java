package io.github.alenaldo.conciliacao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Concilia o extrato do banco com os lançamentos do sistema, casando as transações pelo id.
 *
 * <p>A busca usa um {@link HashMap}, então o custo é O(n + m), e não O(n × m),
 * o que importa quando os arquivos têm milhões de linhas.
 */
public final class Conciliador {

    public ResultadoConciliacao conciliar(Collection<Transacao> banco, Collection<Transacao> sistema) {
        Map<String, Transacao> porIdNoSistema = indexarPorId(sistema, "sistema");
        Map<String, Transacao> porIdNoBanco = indexarPorId(banco, "banco");

        List<Divergencia> divergencias = new ArrayList<>();
        int conciliadas = 0;

        for (Transacao noBanco : porIdNoBanco.values()) {
            Transacao noSistema = porIdNoSistema.get(noBanco.id());
            if (noSistema == null) {
                divergencias.add(new Divergencia(Divergencia.Tipo.FALTA_NO_SISTEMA, noBanco, null));
            } else if (noBanco.valor().compareTo(noSistema.valor()) != 0) {
                divergencias.add(new Divergencia(Divergencia.Tipo.VALOR_DIFERENTE, noBanco, noSistema));
            } else if (!noBanco.data().equals(noSistema.data())) {
                divergencias.add(new Divergencia(Divergencia.Tipo.DATA_DIFERENTE, noBanco, noSistema));
            } else {
                conciliadas++;
            }
        }

        for (Transacao noSistema : porIdNoSistema.values()) {
            if (!porIdNoBanco.containsKey(noSistema.id())) {
                divergencias.add(new Divergencia(Divergencia.Tipo.FALTA_NO_BANCO, null, noSistema));
            }
        }

        divergencias.sort(Comparator.comparing(Divergencia::id));
        return new ResultadoConciliacao(conciliadas, divergencias);
    }

    private static Map<String, Transacao> indexarPorId(Collection<Transacao> transacoes, String origem) {
        Map<String, Transacao> porId = new HashMap<>(Math.max(16, transacoes.size() * 2));
        for (Transacao t : transacoes) {
            if (porId.putIfAbsent(t.id(), t) != null) {
                throw new IllegalArgumentException("id duplicado no " + origem + ": " + t.id());
            }
        }
        return porId;
    }
}
