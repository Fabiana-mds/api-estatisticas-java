package com.itau.desafio_itau;

import com.itau.desafio_itau.model.Estatisticas;
import com.itau.desafio_itau.model.Transacao;
import com.itau.desafio_itau.service.TransacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TransacaoServiceTest {

    private TransacaoService service;

    @BeforeEach
    void setup() {
        // Antes de cada teste, criamos um serviço novo e limpo
        service = new TransacaoService();
    }

    @Test
    void deveCalcularEstatisticasComSucesso() {
        // GIVEN (Dado que temos uma transação de 100 reais agora)
        Transacao t1 = new Transacao();
        t1.setValor(100.0);
        t1.setDataHora(OffsetDateTime.now());
        service.adicionarTransacao(t1);

        // WHEN (Quando pedimos as estatísticas)
        Estatisticas stats = service.calcularEstatisticas();

        // THEN (Então o count deve ser 1 e a soma 100)
        assertEquals(1, stats.getCount(), "O total de transações deveria ser 1");
        assertEquals(100.0, stats.getSum(), "A soma deveria ser 100.0");
    }

    @Test
    void deveIgnorarTransacoesMaisAntigasQue60Segundos() {
        // GIVEN (Uma transação de 50 reais feita há 2 minutos atrás)
        Transacao antiga = new Transacao();
        antiga.setValor(50.0);
        antiga.setDataHora(OffsetDateTime.now().minusMinutes(2));
        service.adicionarTransacao(antiga);

        // WHEN
        Estatisticas stats = service.calcularEstatisticas();

        // THEN (O count deve ser 0 porque ela é velha!)
        assertEquals(0, stats.getCount(), "Transações antigas devem ser ignoradas");
        assertEquals(0.0, stats.getSum());
    }
}