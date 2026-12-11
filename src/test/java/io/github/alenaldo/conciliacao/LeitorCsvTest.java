package io.github.alenaldo.conciliacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeitorCsvTest {

    private final LeitorCsv leitor = new LeitorCsv();

    @Test
    void lePulandoCabecalhoELinhasEmBranco() throws Exception {
        String csv = """
                id;data;valor;descricao
                TX-1;2026-12-01;150.00;Pagamento fornecedor

                TX-2;2026-12-02;-35.90
                """;

        List<Transacao> lidas = leitor.ler(new StringReader(csv));

        assertEquals(List.of(
                new Transacao("TX-1", LocalDate.of(2026, 12, 1), new BigDecimal("150.00"), "Pagamento fornecedor"),
                new Transacao("TX-2", LocalDate.of(2026, 12, 2), new BigDecimal("-35.90"), "")), lidas);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "TX-1;2026-12-01      | linha 2: esperado id;data;valor[;descricao]",
            "TX-1;01/12/2026;10   | linha 2: data inválida: 01/12/2026",
            "TX-1;2026-12-01;dez  | linha 2: valor inválido: dez",
            " ;2026-12-01;10      | linha 2: id não pode ser vazio"
    })
    void informaALinhaEOMotivoDoErro(String linha, String mensagem) {
        var erro = assertThrows(LeitorCsv.FormatoInvalidoException.class,
                () -> leitor.ler(new StringReader("id;data;valor\n" + linha)));
        assertEquals(mensagem, erro.getMessage());
    }
}
