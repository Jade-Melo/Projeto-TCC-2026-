
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.dominio.Nutriente;
import com.example.balancetech_tcc_equipe05.activites.dominio.SerieEvolucao;

import java.text.NumberFormat;
import java.util.Map;

public class EvolucaoActivity extends AppCompatActivity {

    private ImageButton btnPerfilEvolucao;

    private TextView btnCarbs;
    private TextView btnGorduras;
    private TextView btnProteinas;

    private TextView txtMeta;
    private TextView txtAtual;
    private TextView txtCalorias;

    private TextView txtAvisoEvolucao;
    private TextView txtAvisoCaloriasEvolucao;

    private ProgressBar progressCalorias;
    private GraficoEvolucaoView graficoEvolucao;

    private NutricaoRepositorio repo;

    private static final int DIAS_NO_GRAFICO = 14;

    // CORES DO APLICATIVO.
    private static final int COR_VERDE = Color.parseColor("#57905C");
    private static final int COR_VERDE_ESCURO = Color.parseColor("#356B3B");
    private static final int COR_ALERTA = Color.parseColor("#D94343");

    // CORES DOS GRÁFICOS.
    private static final int COR_CARBS = 0xFFE65B68;
    private static final int COR_GORDURAS = 0xFF3295D5;
    private static final int COR_PROTEINAS = 0xFFB64ACB;

    private Map<Nutriente, SerieEvolucao> series;

    private Nutriente selecionado = Nutriente.CARBOIDRATOS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_evolucao);

        NavegacaoInferior.aplicar(this);

        repo = new NutricaoRepositorio(this);

        // MENU LATERAL.
        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        // PERFIL.
        btnPerfilEvolucao = findViewById(R.id.btnPerfilEvolucao);

        btnPerfilEvolucao.setOnClickListener(v ->
                startActivity(new Intent(
                        EvolucaoActivity.this,
                        PerfilActivity.class
                ))
        );

        // BOTÕES DOS NUTRIENTES.
        btnCarbs = findViewById(R.id.btnCarbs);
        btnGorduras = findViewById(R.id.btnGorduras);
        btnProteinas = findViewById(R.id.btnProteinas);

        // VALORES NUTRICIONAIS.
        txtMeta = findViewById(R.id.txtMeta);
        txtAtual = findViewById(R.id.txtAtual);
        txtCalorias = findViewById(R.id.txtCalorias);

        txtAvisoEvolucao = findViewById(R.id.txtAvisoEvolucao);

        txtAvisoCaloriasEvolucao =
                findViewById(R.id.txtAvisoCaloriasEvolucao);

        progressCalorias = findViewById(R.id.progressCalorias);

        graficoEvolucao = findViewById(R.id.graficoEvolucao);

        // CLIQUES DOS BOTÕES.
        btnCarbs.setOnClickListener(v ->
                selecionar(Nutriente.CARBOIDRATOS)
        );

        btnGorduras.setOnClickListener(v ->
                selecionar(Nutriente.GORDURA)
        );

        btnProteinas.setOnClickListener(v ->
                selecionar(Nutriente.PROTEINA)
        );

        // RECEBE O NUTRIENTE SELECIONADO NA HOME.
        String grafico = getIntent().getStringExtra("grafico");

        if ("proteinas".equalsIgnoreCase(grafico)
                || "proteina".equalsIgnoreCase(grafico)) {

            selecionado = Nutriente.PROTEINA;

        } else if ("gorduras".equalsIgnoreCase(grafico)
                || "gordura".equalsIgnoreCase(grafico)) {

            selecionado = Nutriente.GORDURA;

        } else {

            selecionado = Nutriente.CARBOIDRATOS;
        }

        // RECUPERA O NUTRIENTE SELECIONADO.
        if (savedInstanceState != null) {

            String nutrienteSalvo =
                    savedInstanceState.getString("nutriente");

            if (nutrienteSalvo != null) {
                selecionado = Nutriente.valueOf(nutrienteSalvo);
            }
        }

        // EVITA EXIBIR VALORES FICTÍCIOS.
        txtMeta.setText("-- g");
        txtAtual.setText("-- g");
        txtCalorias.setText("-- / -- Kcal");

        progressCalorias.setProgress(0);

        graficoEvolucao.mostrarSerie(
                new float[0],
                new String[0],
                500f,
                "g",
                COR_CARBS,
                -1f
        );

        selecionar(selecionado);
    }

    @Override
    protected void onResume() {
        super.onResume();

        atualizarFotoPerfil();
        carregarDados();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("nutriente", selecionado.name());

        super.onSaveInstanceState(outState);
    }

    // ATUALIZA A FOTO DO USUÁRIO.
    private void atualizarFotoPerfil() {

        int usuarioId = SessaoUsuario.atual();

        if (usuarioId > 0) {

            FotoPerfil.carregar(
                    this,
                    usuarioId,
                    btnPerfilEvolucao,
                    R.drawable.ic_perfil_home
            );
        }
    }

    // CARREGA OS DADOS REAIS DO BANCO.
    private void carregarDados() {

        final int usuarioId = SessaoUsuario.atual();

        if (usuarioId <= 0) {
            return;
        }

        repo.executar(
                () -> repo.evolucao(
                        usuarioId,
                        DIAS_NO_GRAFICO
                ),

                new NutricaoRepositorio.Resultado<
                        Map<Nutriente, SerieEvolucao>>() {

                    @Override
                    public void sucesso(
                            Map<Nutriente, SerieEvolucao> resultado
                    ) {

                        if (isFinishing()
                                || isDestroyed()
                                || SessaoUsuario.atual() != usuarioId) {
                            return;
                        }

                        series = resultado;

                        atualizarCalorias();
                        selecionar(selecionado);
                    }

                    @Override
                    public void erro(Exception erro) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(
                                EvolucaoActivity.this,
                                "Não foi possível carregar a evolução.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // ALTERNA O NUTRIENTE EXIBIDO.
    private void selecionar(Nutriente nutriente) {

        selecionado = nutriente;

        atualizarBotoes();

        if (series == null) {
            return;
        }

        SerieEvolucao serie = series.get(nutriente);

        if (serie == null) {
            return;
        }

        int cor;
        float limite;

        switch (nutriente) {

            case GORDURA:

                cor = COR_GORDURAS;
                limite = 200f;

                break;

            case PROTEINA:

                cor = COR_PROTEINAS;
                limite = 300f;

                break;

            default:

                cor = COR_CARBS;
                limite = 500f;

                break;
        }

        // ATUALIZA O GRÁFICO.
        graficoEvolucao.mostrarSerie(
                serie.valores,
                serie.rotulos,
                limite,
                "g",
                cor,
                serie.meta > 0 ? (float) serie.meta : -1f
        );

        // ATUALIZA A META.
        txtMeta.setText(
                serie.meta > 0
                        ? formatar(serie.meta) + " g"
                        : "-- g"
        );

        // ATUALIZA O CONSUMO.
        txtAtual.setText(
                formatar(serie.atual) + " g"
        );

        boolean acimaDaMeta =
                serie.meta > 0 && serie.atual > serie.meta;

        txtAtual.setTextColor(
                acimaDaMeta
                        ? COR_ALERTA
                        : getColor(R.color.bt_text)
        );

        // AVISO DE EXCESSO.
        if (acimaDaMeta) {

            double excesso = serie.atual - serie.meta;

            txtAvisoEvolucao.setText(
                    "Você ultrapassou a meta em "
                            + formatar(excesso)
                            + " g."
            );

            txtAvisoEvolucao.setVisibility(View.VISIBLE);

        } else {

            txtAvisoEvolucao.setVisibility(View.GONE);
        }
    }

    // ATUALIZA A APARÊNCIA DOS BOTÕES.
    private void atualizarBotoes() {

        estilizarBotao(
                btnCarbs,
                selecionado == Nutriente.CARBOIDRATOS
        );

        estilizarBotao(
                btnGorduras,
                selecionado == Nutriente.GORDURA
        );

        estilizarBotao(
                btnProteinas,
                selecionado == Nutriente.PROTEINA
        );
    }

    // PADRONIZA AS CORES DOS BOTÕES.
    private void estilizarBotao(
            TextView botao,
            boolean ativo
    ) {

        GradientDrawable fundo = new GradientDrawable();

        float densidade =
                getResources().getDisplayMetrics().density;

        // BORDAS ARREDONDADAS.
        fundo.setCornerRadius(12 * densidade);

        // VERDE ESCURO QUANDO SELECIONADO.
        if (ativo) {

            fundo.setColor(COR_VERDE_ESCURO);

        } else {

            fundo.setColor(COR_VERDE);
        }

        // TEXTO SEMPRE BRANCO.
        botao.setTextColor(Color.WHITE);

        botao.setBackgroundTintList(null);
        botao.setBackground(fundo);

        botao.setSelected(ativo);
    }

    // ATUALIZA AS CALORIAS.
    private void atualizarCalorias() {

        if (series == null) {
            return;
        }

        SerieEvolucao calorias = series.get(Nutriente.KCAL);

        if (calorias == null) {
            return;
        }

        double atual = calorias.atual;
        double meta = calorias.meta;

        txtCalorias.setText(
                formatar(atual)
                        + " / "
                        + (meta > 0 ? formatar(meta) : "--")
                        + " Kcal"
        );

        boolean acimaDaMeta = meta > 0 && atual > meta;

        int porcentagem = meta > 0
                ? (int) Math.round((atual / meta) * 100)
                : 0;

        progressCalorias.setMax(100);

        progressCalorias.setProgress(
                Math.max(0, Math.min(porcentagem, 100))
        );

        progressCalorias.setProgressTintList(
                ColorStateList.valueOf(
                        acimaDaMeta ? COR_ALERTA : COR_VERDE
                )
        );

        // AVISO DE EXCESSO DE CALORIAS.
        if (acimaDaMeta) {

            txtAvisoCaloriasEvolucao.setText(
                    "Meta calórica ultrapassada em "
                            + formatar(atual - meta)
                            + " Kcal."
            );

            txtAvisoCaloriasEvolucao.setVisibility(View.VISIBLE);

        } else {

            txtAvisoCaloriasEvolucao.setVisibility(View.GONE);
        }
    }

    // FORMATA OS VALORES NUMÉRICOS.
    private String formatar(double valor) {

        NumberFormat formato = NumberFormat.getNumberInstance();

        formato.setMaximumFractionDigits(1);
        formato.setMinimumFractionDigits(0);

        return formato.format(valor);
    }
}
