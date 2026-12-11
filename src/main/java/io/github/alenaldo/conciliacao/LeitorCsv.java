package io.github.alenaldo.conciliacao;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê transações de um CSV separado por ponto e vírgula, no formato:
 *
 * <pre>
 * id;data;valor;descricao
 * TX-001;2026-12-01;150.00;Pagamento fornecedor
 * </pre>
 *
 * A primeira linha é o cabeçalho. Linhas em branco são ignoradas.
 */
public final class LeitorCsv {

    private static final String SEPARADOR = ";";

    public List<Transacao> ler(Path arquivo) throws IOException {
        try (Reader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            return ler(reader);
        }
    }

    public List<Transacao> ler(Reader reader) throws IOException {
        List<Transacao> transacoes = new ArrayList<>();
        BufferedReader linhas = reader instanceof BufferedReader br ? br : new BufferedReader(reader);

        String linha = linhas.readLine(); // cabeçalho
        int numero = 1;
        while ((linha = linhas.readLine()) != null) {
            numero++;
            if (linha.isBlank()) {
                continue;
            }
            transacoes.add(converter(linha, numero));
        }
        return transacoes;
    }

    private static Transacao converter(String linha, int numero) {
        String[] campos = linha.split(SEPARADOR, -1);
        if (campos.length < 3) {
            throw new FormatoInvalidoException(numero, "esperado id;data;valor[;descricao]");
        }
        try {
            String descricao = campos.length > 3 ? campos[3].trim() : "";
            return new Transacao(
                    campos[0].trim(),
                    LocalDate.parse(campos[1].trim()),
                    new BigDecimal(campos[2].trim()),
                    descricao);
        } catch (DateTimeParseException e) {
            throw new FormatoInvalidoException(numero, "data inválida: " + campos[1]);
        } catch (NumberFormatException e) {
            throw new FormatoInvalidoException(numero, "valor inválido: " + campos[2]);
        } catch (IllegalArgumentException e) {
            throw new FormatoInvalidoException(numero, e.getMessage());
        }
    }

    /** Uma linha do CSV não segue o formato esperado. */
    public static final class FormatoInvalidoException extends RuntimeException {
        public FormatoInvalidoException(int linha, String motivo) {
            super("linha " + linha + ": " + motivo);
        }
    }
}
