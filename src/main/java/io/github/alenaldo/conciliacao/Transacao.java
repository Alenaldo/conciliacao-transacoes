package io.github.alenaldo.conciliacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Uma transação financeira identificada por um código único.
 *
 * <p>O valor usa {@link BigDecimal} para não perder centavos em arredondamentos
 * de ponto flutuante.
 */
public record Transacao(String id, LocalDate data, BigDecimal valor, String descricao) {

    public Transacao {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(data, "data");
        Objects.requireNonNull(valor, "valor");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id não pode ser vazio");
        }
        descricao = descricao == null ? "" : descricao;
    }
}
