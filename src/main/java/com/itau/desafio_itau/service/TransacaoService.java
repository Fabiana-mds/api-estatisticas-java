package com.itau.desafio_itau.service;

//Biblioteca Spring
import com.itau.desafio_itau.model.Transacao;
import org.springframework.stereotype.Service;

//Bibliotecas para Arrays
import java.util.ArrayList;
import java.util.List;

//Bibliotecas para calcular estatisticas
import java.util.DoubleSummaryStatistics;
import java.time.OffsetDateTime;
import com.itau.desafio_itau.model.Estatisticas;

@Service // Isso avisa ao Java que esta classe é o "cérebro" da aplicação
public class TransacaoService {

    // Criamos uma lista na memória do PC para guardar as transações
    private final List<Transacao> listaTransacoes = new ArrayList<>();

    // Método para salvar a transação na lista
    public void adicionarTransacao(Transacao transacao) {
        listaTransacoes.add(transacao);
        System.out.println("Transação salva com sucesso! Total na lista: " + listaTransacoes.size());
    }

    // Método para apagar tudo (o Itaú pediu o endpoint DELETE /transacao)
    public void limparTransacoes() {
        listaTransacoes.clear();
        System.out.println("Memória limpa!");
    }

    //Método para calculo das Estatisticas
    public Estatisticas calcularEstatisticas() {
        // Forçamos o 'agora' a ser em UTC (o padrão universal Z)
        OffsetDateTime agora = OffsetDateTime.now(java.time.ZoneOffset.UTC);
        OffsetDateTime limiteTempo = agora.minusSeconds(60);

        System.out.println("--- Início do Cálculo (MODO UTC) ---");
        System.out.println("Hora atual (UTC): " + agora);
        System.out.println("Ponto de corte (UTC): " + limiteTempo);
        System.out.println("Total de transações na lista: " + listaTransacoes.size());

        // Vamos ver o que tem dentro da lista antes de filtrar
        for (Transacao t : listaTransacoes) {
            System.out.println("Transação na lista: Valor=" + t.getValor() + " Hora=" + t.getDataHora());
        }

        // Filtrando as transações dos últimos 60 segundos
        DoubleSummaryStatistics stats = listaTransacoes.stream()
                .filter(t -> t.getDataHora().isAfter(limiteTempo)) // Só as recentes
                .mapToDouble(Transacao::getValor) // Pega só os valores
                .summaryStatistics(); // Faz a mágica da matemática

        System.out.println("Total após o filtro: " + stats.getCount());
        System.out.println("--- Fim do Cálculo ---");

        // Se não houver nada, o Java coloca valores infinitos no min/max.
        // O Itaú quer que retorne 0 nesse caso.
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




