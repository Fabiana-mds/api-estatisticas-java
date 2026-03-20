package com.itau.desafio_itau.model;

public class Estatisticas {
    private long count;
    private Double sum;
    private Double avg;
    private Double min;
    private Double max;

    public Estatisticas(long count, Double sum, Double avg, Double min, Double max) {
        this.count = count;
        this.sum = sum;
        this.avg = avg;
        this.min = min;
        this.max = max;
    }

    // Getters (para o Spring conseguir ler e transformar em JSON)
    public long getCount() { return count; }
    public Double getSum() { return sum; }
    public Double getAvg() { return avg; }
    public Double getMin() { return min; }
    public Double getMax() { return max; }
}
