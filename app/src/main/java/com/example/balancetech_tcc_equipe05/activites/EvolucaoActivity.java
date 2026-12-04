
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.dominio.Nutriente;
import com.example.balancetech_tcc_equipe05.activites.dominio.SerieEvolucao;

import java.text.NumberFormat;
import java.util.Map;

public class EvolucaoActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilEvolucao;

    private TextView btnCarbs;
    private TextView btnGorduras;
    private TextView btnProteinas;

    private TextView txtMeta;
    private TextView txtAtual;

    private TextView txtAvisoEvolucao;
    private TextView txtAvisoCaloriasEvolucao;

    private ProgressBar progressCalorias;

    private GraficoEvolucaoView graficoEvolucao;

    private static final int DIAS_NO_GRAFICO = 14;

    private static final int COR_ALERTA = Color.rgb(217, 67, 67);
    private static final int COR_CALORIAS = Color.rgb(87, 144, 92);

    private Map<Nutriente, SerieEvolucao> series;

    private Nutriente selecionado = Nutriente.CARBOIDRATOS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_evolucao);
        NavegacaoInferior.aplicar(this);

        // MENU.
        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        // PERFIL.
        btnPerfilEvolucao = findViewById(R.id.btnPerfilEvolucao);

        btnPerfilEvolucao.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EvolucaoActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
        });

        // BOTÕES.
        btnCarbs = findViewById(R.id.btnCarbs);
        btnGorduras = findViewById(R.id.btnGorduras);
        btnProteinas = findViewById(R.id.btnProteinas);

        // META / ATUAL.
        txtMeta = findViewById(R.id.txtMeta);
        txtAtual = findViewById(R.id.txtAtual);

        txtAvisoEvolucao = findViewById(R.id.txtAvisoEvolucao);
        txtAvisoCaloriasEvolucao =
                findViewById(R.id.txtAvisoCaloriasEvolucao);

        progressCalorias = findViewById(R.id.progressCalorias);
    }
}