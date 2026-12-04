
package com.example.balancetech_tcc_equipe05.activites.dominio;

/**
 * Dados prontos para o gráfico:
 * um valor por dia, do mais antigo ao mais recente.
 */
public final class SerieEvolucao {

    private static final float VALOR_INVALIDO = 99999f;

    public final Nutriente nutriente;
    public final float[] valores;
    public final String[] rotulos;
    public final double meta;

    /**
     * Valor de hoje (último ponto).
     */
    public final double atual;

    public SerieEvolucao(
            Nutriente nutriente,
            float[] valores,
            String[] rotulos,
            double meta
    ) {

        this.nutriente = nutriente;

        // Copia e corrige valores inválidos.
        this.valores = valores == null
                ? new float[0]
                : valores.clone();

        for (int i = 0; i < this.valores.length; i++) {

            float valor = this.valores[i];

            if (!valorValido(valor)) {
                this.valores[i] = 0f;
            }
        }

        this.rotulos = rotulos == null
                ? new String[0]
                : rotulos.clone();

        // Corrige meta inválida.
        this.meta = valorValido(meta)
                ? meta
                : 0;

        this.atual = this.valores.length == 0
                ? 0
                : this.valores[this.valores.length - 1];
    }

    /**
     * Verifica se o valor é válido.
     */
    private static boolean valorValido(double valor) {

        return !Double.isNaN(valor)
                && !Double.isInfinite(valor)
                && valor >= 0
                && valor < VALOR_INVALIDO;
    }

    /**
     * Teto do eixo Y: a meta ou o maior valor,
     * caso algum valor ultrapasse a meta.
     */
    public float maximoGrafico() {

        float max = (float) Math.max(meta, 0);

        for (float valor : valores) {
            max = Math.max(max, valor);
        }

        return max > 0 ? max : 1f;
    }
}
