package com.example.balancetech_tcc_equipe05.activites;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class GraficoEvolucaoView extends View {

    private Paint paintLinha;
    private Paint paintGrade;
    private Paint paintTexto;
    private Paint paintPonto;
    private Paint paintMeta;

    private float[] valores;
    private String[] dias;

    private String unidade = "g";

    private float valorMaximo = 500f;
    private float metaReferencia = -1f;

    private static final int COR_ALERTA = 0xFFD94343;

    public GraficoEvolucaoView(Context context) {
        super(context);
        inicializar();
    }

    public GraficoEvolucaoView(Context context, AttributeSet attrs) {
        super(context, attrs);
        inicializar();
    }

    public GraficoEvolucaoView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        inicializar();
    }

    private void inicializar() {

        paintLinha = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLinha.setStyle(Paint.Style.STROKE);
        paintLinha.setStrokeWidth(5f);
        paintLinha.setStrokeCap(Paint.Cap.ROUND);
        paintLinha.setStrokeJoin(Paint.Join.ROUND);

        paintGrade = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintGrade.setStyle(Paint.Style.STROKE);
        paintGrade.setStrokeWidth(1f);
        paintGrade.setColor(getContext().getColor(com.example.balancetech_tcc_equipe05.R.color.bt_border));

        paintTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintTexto.setColor(getContext().getColor(com.example.balancetech_tcc_equipe05.R.color.bt_text));

        paintPonto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintPonto.setStyle(Paint.Style.FILL);

        paintMeta = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintMeta.setColor(COR_ALERTA);
        paintMeta.setStyle(Paint.Style.STROKE);
        paintMeta.setStrokeWidth(2f);
        paintMeta.setPathEffect(
                new DashPathEffect(new float[]{12f, 8f}, 0f)
        );

        dias = new String[]{
                "S", "S", "T", "Q", "Q", "S", "S",
                "D", "S", "T", "Q", "Q", "S", "D"
        };

        mostrarCarbs();
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (valores == null || valores.length == 0) {
            return;
        }

        float largura = getWidth();
        float altura = getHeight();

        float margemEsquerda = 75f;
        float margemDireita = 30f;
        float margemSuperior = 35f;
        float margemInferior = 60f;

        float larguraGrafico =
                largura - margemEsquerda - margemDireita;

        float alturaGrafico =
                altura - margemSuperior - margemInferior;

        if (larguraGrafico <= 0 || alturaGrafico <= 0) {
            return;
        }

        // GRADE E VALORES LATERAIS.
        int quantidadeNiveis = 6;

        for (int i = 0; i < quantidadeNiveis; i++) {

            float proporcao =
                    (float) i / (quantidadeNiveis - 1);

            float y =
                    margemSuperior + (alturaGrafico * proporcao);

            canvas.drawLine(
                    margemEsquerda,
                    y,
                    largura - margemDireita,
                    y,
                    paintGrade
            );

            float valorNivel =
                    valorMaximo - (valorMaximo * proporcao);

            String textoNivel =
                    formatarValor(valorNivel) + " " + unidade;

            paintTexto.setTextAlign(Paint.Align.RIGHT);
            paintTexto.setTextSize(20f);

            canvas.drawText(
                    textoNivel,
                    margemEsquerda - 8f,
                    y + 7f,
                    paintTexto
            );
        }

        // DISTÂNCIA ENTRE OS PONTOS.
        float distanciaEntrePontos;

        if (valores.length > 1) {
            distanciaEntrePontos =
                    larguraGrafico / (valores.length - 1);
        } else {
            distanciaEntrePontos = 0;
        }

        // LINHA HORIZONTAL DA META.
        if (metaReferencia >= 0 && metaReferencia <= valorMaximo) {

            float porcentagemMeta = metaReferencia / valorMaximo;

            float yMeta =
                    margemSuperior
                            + alturaGrafico
                            - (porcentagemMeta * alturaGrafico);

            canvas.drawLine(
                    margemEsquerda,
                    yMeta,
                    largura - margemDireita,
                    yMeta,
                    paintMeta
            );
        }

        // LINHA DO GRÁFICO.
        for (int i = 0; i < valores.length - 1; i++) {

            float x1 =
                    margemEsquerda + distanciaEntrePontos * i;

            float x2 =
                    margemEsquerda + distanciaEntrePontos * (i + 1);

            float y1 = calcularY(
                    valores[i],
                    margemSuperior,
                    alturaGrafico
            );

            float y2 = calcularY(
                    valores[i + 1],
                    margemSuperior,
                    alturaGrafico
            );

            boolean trechoAcima =
                    metaReferencia >= 0
                            && (valores[i] > metaReferencia
                            || valores[i + 1] > metaReferencia);

            paintLinha.setColor(
                    trechoAcima ? COR_ALERTA : paintPonto.getColor()
            );

            canvas.drawLine(x1, y1, x2, y2, paintLinha);
        }

        // PONTOS DO GRÁFICO.
        for (int i = 0; i < valores.length; i++) {

            float x =
                    margemEsquerda + distanciaEntrePontos * i;

            float y = calcularY(
                    valores[i],
                    margemSuperior,
                    alturaGrafico
            );

            boolean acimaDaMeta =
                    metaReferencia >= 0
                            && valores[i] > metaReferencia;

            paintPonto.setColor(
                    acimaDaMeta ? COR_ALERTA : paintLinha.getColor()
            );

            canvas.drawCircle(
                    x,
                    y,
                    6f,
                    paintPonto
            );
        }

        // DIAS.
        paintTexto.setTextAlign(Paint.Align.CENTER);
        paintTexto.setTextSize(20f);

        for (int i = 0;
             i < dias.length && i < valores.length;
             i++) {

            float x =
                    margemEsquerda + distanciaEntrePontos * i;

            canvas.drawText(
                    dias[i],
                    x,
                    altura - 20f,
                    paintTexto
            );
        }
    }

    private float calcularY(
            float valor,
            float margemSuperior,
            float alturaGrafico
    ) {

        float porcentagem = valor / valorMaximo;

        porcentagem = Math.max(
                0f,
                Math.min(1f, porcentagem)
        );

        return margemSuperior
                + alturaGrafico
                - (porcentagem * alturaGrafico);
    }

    // CARBOIDRATOS.
    public void mostrarCarbs() {

        valores = new float[]{
                120, 180, 160, 220,
                145, 250, 190, 275,
                210, 300, 235, 315,
                280, 211
        };

        unidade = "g";
        valorMaximo = 500f;
        metaReferencia = 349f;

        paintLinha.setColor(0xFFE65B68);
        paintPonto.setColor(0xFFE65B68);

        invalidate();
    }

    // GORDURAS.
    public void mostrarGorduras() {

        valores = new float[]{
                45, 80, 72, 95,
                60, 110, 88, 120,
                100, 135, 92, 150,
                130, 165
        };

        unidade = "g";
        valorMaximo = 200f;
        metaReferencia = 175f;

        paintLinha.setColor(0xFF3295D5);
        paintPonto.setColor(0xFF3295D5);

        invalidate();
    }

    // PROTEÍNAS.
    public void mostrarProteinas() {

        valores = new float[]{
                70, 110, 95, 130,
                85, 145, 125, 160,
                140, 175, 155, 190,
                180, 205
        };

        unidade = "g";
        valorMaximo = 300f;
        metaReferencia = 209f;

        paintLinha.setColor(0xFFB64ACB);
        paintPonto.setColor(0xFFB64ACB);

        invalidate();
    }

    // DADOS REAIS.
    public void mostrarSerie(
            float[] novosValores,
            String[] novosRotulos,
            float novoValorMaximo,
            String novaUnidade,
            int cor
    ) {
        mostrarSerie(
                novosValores,
                novosRotulos,
                novoValorMaximo,
                novaUnidade,
                cor,
                -1f
        );
    }

    // DADOS REAIS COM META.
    public void mostrarSerie(
            float[] novosValores,
            String[] novosRotulos,
            float novoValorMaximo,
            String novaUnidade,
            int cor,
            float novaMeta
    ) {

        valores = novosValores;
        dias = novosRotulos;

        metaReferencia = novaMeta;
        unidade = novaUnidade;

        // Define a escala conforme o nutriente e a meta.
        float limiteBase = obterLimiteBase(cor);

        float maiorValor = Math.max(
                novaMeta,
                obterMaiorValor(novosValores)
        );

        valorMaximo = calcularLimite(
                maiorValor,
                limiteBase
        );

        paintLinha.setColor(cor);
        paintPonto.setColor(cor);

        invalidate();
    }

    // LIMITE BASE DE CADA NUTRIENTE.
    private float obterLimiteBase(int cor) {

        if (cor == 0xFFE65B68) {
            return 500f;
        }

        if (cor == 0xFF3295D5) {
            return 200f;
        }

        if (cor == 0xFFB64ACB) {
            return 300f;
        }

        return 500f;
    }

    // ENCONTRAR O MAIOR VALOR DA SÉRIE.
    private float obterMaiorValor(float[] dados) {

        if (dados == null || dados.length == 0) {
            return 0f;
        }

        float maior = 0f;

        for (float valor : dados) {
            maior = Math.max(maior, valor);
        }

        return maior;
    }

    // ARREDONDAR A ESCALA PARA UM LIMITE ADEQUADO.
    private float calcularLimite(
            float maiorValor,
            float limiteBase
    ) {

        if (maiorValor <= limiteBase) {
            return limiteBase;
        }

        float intervalo = limiteBase / 5f;

        return (float) Math.ceil(
                maiorValor / intervalo
        ) * intervalo;
    }

    // ATUALIZAR DADOS.
    public void atualizarDados(
            float[] novosValores,
            float novoValorMaximo,
            String novaUnidade
    ) {

        valores = novosValores;
        valorMaximo = novoValorMaximo > 0
                ? novoValorMaximo
                : 500f;

        unidade = novaUnidade;
        metaReferencia = -1f;

        invalidate();
    }

    private String formatarValor(float valor) {

        if (valor == (int) valor) {
            return String.valueOf((int) valor);
        }

        return String.valueOf(valor);
    }
}
