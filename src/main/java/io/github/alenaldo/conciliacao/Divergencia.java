package io.github.alenaldo.conciliacao;

/**
 * Uma diferença encontrada entre o extrato do banco e os lançamentos do sistema.
 *
 * @param tipo    o motivo da divergência
 * @param banco   a transação no extrato, ou {@code null} se ela não existe lá
 * @param sistema a transação no sistema, ou {@code null} se ela não existe lá
 */
public record Divergencia(Tipo tipo, Transacao banco, Transacao sistema) {

    public enum Tipo {
        /** Está no extrato do banco, mas não foi lançada no sistema. */
        FALTA_NO_SISTEMA,
        /** Foi lançada no sistema, mas não aparece no extrato do banco. */
        FALTA_NO_BANCO,
        /** Existe nos dois lados com valores diferentes. */
        VALOR_DIFERENTE,
        /** Existe nos dois lados com o mesmo valor, mas em datas diferentes. */
        DATA_DIFERENTE
    }

    public String id() {
        return banco != null ? banco.id() : sistema.id();
    }
}
