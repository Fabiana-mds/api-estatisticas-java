package com.itau.desafio_itau;

import com.itau.desafio_itau.model.Estatisticas;
import com.itau.desafio_itau.model.Transacao;
import com.itau.desafio_itau.service.TransacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoServiceTest {

    private TransacaoService service;

    @BeforeEach
    void setup() {
        service = new TransacaoService();
    }

    @Test
    @DisplayName("Deve calcular estatísticas com sucesso para transações recentes")
    void deveCalcularEstatisticasComSucesso() {
        // Arrange
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);
        service.adicionarTransacao(new Transacao(100.0, agora));
        service.adicionarTransacao(new Transacao(50.0, agora.minusSeconds(10)));

        // Act
        Estatisticas stats = service.calcularEstatisticas();

        // Assert
        assertAll("Verificando cálculos estatísticos",
                () -> assertEquals(2, stats.getCount(), "Quantidade total incorreta"),
                () -> assertEquals(150.0, stats.getSum(), "Soma total incorreta"),
                () -> assertEquals(75.0, stats.getAvg(), "Média incorreta"),
                () -> assertEquals(50.0, stats.getMin(), "Valor mínimo incorreto"),
                () -> assertEquals(100.0, stats.getMax(), "Valor máximo incorreto")
        );
    }

    @Test
    @DisplayName("Deve ignorar transações fora da janela de 60 segundos")
    void deveIgnorarTransacoesForaDaJanela() {
        // Arrange
        OffsetDateTime antiga = OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(61);
        service.adicionarTransacao(new Transacao(50.0, antiga));

        // Act
        Estatisticas stats = service.calcularEstatisticas();

        // Assert
        assertEquals(0, stats.getCount(), "Transações expiradas não foram filtradas");
        assertEquals(0.0, stats.getSum(), "Soma deveria ser zero para lista vazia");
    }

    @Test
    @DisplayName("Deve limpar o histórico de transações com sucesso")
    void deveLimparTransacoes() {
        // Arrange
        service.adicionarTransacao(new Transacao(10.0, OffsetDateTime.now()));

        // Act
        service.limparTransacoes();
        Estatisticas stats = service.calcularEstatisticas();

        // Assert
        assertEquals(0, stats.getCount(), "A lista deveria estar vazia após o clear");
    }
}