package io.github.alenaldo.conciliacao;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Linha de comando: {@code java -jar conciliacao-transacoes.jar extrato.csv sistema.csv}.
 *
 * <p>Sai com código 0 quando tudo bate e 1 quando há divergências.
 */
public final class App {

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("uso: java -jar conciliacao-transacoes.jar <extrato-banco.csv> <lancamentos-sistema.csv>");
            System.exit(2);
        }

        LeitorCsv leitor = new LeitorCsv();
        List<Transacao> banco = leitor.ler(Path.of(args[0]));
        List<Transacao> sistema = leitor.ler(Path.of(args[1]));

        ResultadoConciliacao resultado = new Conciliador().conciliar(banco, sistema);

        System.out.printf("Conciliadas: %d%n", resultado.conciliadas());
        System.out.printf("Divergências: %d%n", resultado.divergencias().size());
        resultado.contagemPorTipo().forEach((tipo, qtd) -> System.out.printf("  %-17s %d%n", tipo, qtd));
        for (Divergencia d : resultado.divergencias()) {
            System.out.printf("  %s  %s%n", d.id(), d.tipo());
        }
        System.out.printf("Diferença total (banco - sistema): %s%n", resultado.diferencaTotal());

        System.exit(resultado.semDivergencias() ? 0 : 1);
    }
}
