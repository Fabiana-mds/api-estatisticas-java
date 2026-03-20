package com.itau.desafio_itau.service;

import com.itau.desafio_itau.model.Transacao;
import com.itau.desafio_itau.model.Estatisticas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    @Value("${app.estatisticas.tempo-segundos:60}")
    private int tempoSegundos;

    /**
     * Utilização de lista sincronizada para garantir thread-safety em operações de memória.
     * Desafio Extra: Performance e Segurança.
     */
    private final List<Transacao> listaTransacoes = Collections.synchronizedList(new ArrayList<>());

    public void adicionarTransacao(Transacao transacao) {
        listaTransacoes.add(transacao);
        log.info("Transação registrada com sucesso. Total acumulado: {}", listaTransacoes.size());
    }

    public void limparTransacoes() {
        listaTransacoes.clear();
        log.info("Histórico de transações limpo com sucesso.");
    }

    /**
     * Calcula estatísticas das transações baseadas no intervalo configurado.
     * Utiliza Java Streams para processamento em O(n).
     */
    public Estatisticas calcularEstatisticas() {
        long inicio = System.currentTimeMillis();

        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime limiteTempo = agora.minusSeconds(tempoSegundos);

        log.debug("Iniciando processamento estatístico. Limite temporal: {}", limiteTempo);

        DoubleSummaryStatistics stats = listaTransacoes.stream()
                .filter(t -> t.getDataHora().isAfter(limiteTempo))
                .mapToDouble(Transacao::getValor)
                .summaryStatistics();

        long tempoExecucao = System.currentTimeMillis() - inicio;
        log.info("Estatísticas calculadas em {}ms para {} registros.", tempoExecucao, stats.getCount());

        if (stats.getCount() == 0) {
            return new Estatisticas(0, 0.0, 0.0, 0.0, 0.0);
        }

        return new Estatisticas(
                stats.getCount(),
                stats.getSum(),
                stats.getAverage(),
                stats.getMin(),
                stats.getMax()
        );
    }
}



