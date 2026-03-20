package com.itau.desafio_itau.model;

/**
 * Representa o conjunto de estatísticas calculadas para as transações.
 * Classe imutável para garantir a integridade dos dados calculados.
 */
public final class Estatisticas {
    private final long count;
    private final double sum;
    private final double avg;
    private final double min;
    private final double max;

    public Estatisticas(long count, double sum, double avg, double min, double max) {
        this.count = count;
        this.sum = sum;
        this.avg = avg;
        this.min = min;
        this.max = max;
    }

    public long getCount() { return count; }
    public double getSum() { return sum; }
    public double getAvg() { return avg; }
    public double getMin() { return min; }
    public double getMax() { return max; }
}