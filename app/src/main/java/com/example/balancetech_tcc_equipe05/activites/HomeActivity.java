
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.dominio.Nutriente;
import com.example.balancetech_tcc_equipe05.activites.dominio.ResumoDia;

import java.text.NumberFormat;

public class HomeActivity extends AppCompatActivity {

    private static final int COR_VERDE =
            android.graphics.Color.rgb(87, 144, 92);

    private static final int COR_ALERTA =
            android.graphics.Color.rgb(217, 67, 67);

    private ImageButton btnMenu;
    private ImageButton btnPerfilHome;

    private LinearLayout btnHistorico;
    private LinearLayout btnEvolucao;
    private LinearLayout btnMontePrato;

    private LinearLayout cardCarboidratos;
    private LinearLayout cardProteina;
    private LinearLayout cardGordura;

    private LinearLayout cardJejum;
    private LinearLayout cardMassaMagra;

    private View btnBannerMontePrato;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_home);

        NavegacaoInferior.aplicar(this);

        // MENU LATERAL SOBRE A TELA ATUAL

        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        // PERFIL

        btnPerfilHome = findViewById(R.id.btnPerfilHome);

        FotoPerfil.aplicarFormatoRedondo(btnPerfilHome);

        atualizarFotoPerfil();

        btnPerfilHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    PerfilActivity.class
            );

            abrirTela(intent);
        });

        // HISTÓRICO

        btnHistorico = findViewById(R.id.btnHistorico);

        btnHistorico.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    HistoricoActivity.class
            );

            abrirTela(intent);
        });

        // EVOLUÇÃO

        btnEvolucao = findViewById(R.id.btnEvolucao);

        btnEvolucao.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    EvolucaoActivity.class
            );

            abrirTela(intent);
        });

        // MONTE SEU PRATO

        btnMontePrato = findViewById(R.id.btnMontePrato);

        btnMontePrato.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MontePratoActivity.class
            );

            abrirTela(intent);
        });

        // BANNER MONTE SEU PRATO

        btnBannerMontePrato =
                findViewById(R.id.btnBannerMontePrato);

        btnBannerMontePrato.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MontePratoActivity.class
            );

            abrirTela(intent);
        });

        // CARBOIDRATOS

        cardCarboidratos =
                findViewById(R.id.cardCarboidratos);

        cardCarboidratos.setOnClickListener(v ->
                abrirEvolucao("carboidratos")
        );

        // PROTEÍNAS

        cardProteina =
                findViewById(R.id.cardProteina);

        cardProteina.setOnClickListener(v ->
                abrirEvolucao("proteinas")
        );

        // GORDURAS

        cardGordura =
                findViewById(R.id.cardGordura);

        cardGordura.setOnClickListener(v ->
                abrirEvolucao("gorduras")
        );


        // =========================
        // CARD JEJUM

        cardJejum = findViewById(R.id.cardJejum);

        cardJejum.setOnClickListener(v -> {

            Intent intent = new Intent
                    (HomeActivity.this,ArtigoJejumActivity.class

                    );

            startActivity(intent);
        });

        // CARD MASSA MAGRA

        cardMassaMagra =
                findViewById(R.id.cardMassaMagra);

        cardMassaMagra.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ArtigoMassaMagraActivity.class);
            startActivity(intent);
        });
    }

    // ABERTURA DE TELAS SEM ANIMAÇÃO

    private void abrirTela(Intent intent) {

        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private void abrirEvolucao(String grafico) {

        Intent intent = new Intent(
                HomeActivity.this,
                EvolucaoActivity.class
        );

        intent.putExtra("grafico", grafico);

        abrirTela(intent);
    }

    // ATUALIZAR FOTO DE PERFIL

    private void atualizarFotoPerfil() {

        int usuarioId = SessaoUsuario.atual();

        if (usuarioId <= 0) {

            btnPerfilHome.setImageResource(
                    R.drawable.ic_perfil_grande
            );

            return;
        }

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilHome,
                R.drawable.ic_perfil_grande
        );
    }

    // RESUMO DO DIA

    @Override
    protected void onResume() {

        super.onResume();

        atualizarFotoPerfil();
        carregarResumoDoDia();
    }

    private void carregarResumoDoDia() {

        final int usuarioId = SessaoUsuario.atual();

        if (usuarioId <= 0) {
            return;
        }

        NutricaoRepositorio repo =
                new NutricaoRepositorio(this);

        repo.executar(

                () -> repo.resumoDoDia(
                        usuarioId,
                        System.currentTimeMillis()
                ),

                new NutricaoRepositorio.Resultado<ResumoDia>() {

                    @Override
                    public void sucesso(ResumoDia resumo) {

                        if (!isFinishing()
                                && !isDestroyed()
                                && SessaoUsuario.atual() == usuarioId) {

                            mostrarResumo(resumo);
                        }
                    }

                    @Override
                    public void erro(Exception erro) {

                        android.util.Log.e(
                                "BalanceTech",
                                "Erro ao carregar o resumo do dia",
                                erro
                        );
                    }
                }
        );
    }

    private void mostrarResumo(ResumoDia r) {

        NumberFormat inteiro =
                NumberFormat.getIntegerInstance(
                        Alimentacao.PT_BR
                );

        ((TextView) findViewById(R.id.txtCalorias))
                .setText(
                        "Consumir "
                                + inteiro.format(
                                Math.round(r.meta.kcal)
                        )
                                + " Kcal"
                );

        ((TextView) findViewById(R.id.txtConsumidas))
                .setText(
                        inteiro.format(
                                Math.round(r.consumido.kcal)
                        )
                                + " Consumidas"
                );

        atualizarBarraComAlerta(
                R.id.progressCalorias,
                R.id.txtAvisoCalorias,
                r.percentual(Nutriente.KCAL),
                r.consumido.kcal,
                r.meta.kcal,
                COR_VERDE
        );

        macro(
                R.id.txtCarboidratos,
                R.id.progressCarbs,
                R.id.txtAvisoCarbs,
                r,
                Nutriente.CARBOIDRATOS,
                android.graphics.Color.rgb(230, 91, 104)
        );

        macro(
                R.id.txtProteina,
                R.id.progressProteina,
                R.id.txtAvisoProteina,
                r,
                Nutriente.PROTEINA,
                android.graphics.Color.rgb(182, 74, 203)
        );

        macro(
                R.id.txtGordura,
                R.id.progressGordura,
                R.id.txtAvisoGordura,
                r,
                Nutriente.GORDURA,
                android.graphics.Color.rgb(50, 149, 213)
        );
    }

    private void macro(
            int idTexto,
            int idBarra,
            int idAviso,
            ResumoDia r,
            Nutriente nutriente,
            int corNormal
    ) {

        double consumido =
                r.consumido.valor(nutriente);

        double meta =
                r.meta.valor(nutriente);

        ((TextView) findViewById(idTexto))
                .setText(
                        Math.round(consumido)
                                + "/"
                                + Math.round(meta)
                                + "g"
                );

        atualizarBarraComAlerta(
                idBarra,
                idAviso,
                r.percentual(nutriente),
                consumido,
                meta,
                corNormal
        );
    }

    private void atualizarBarraComAlerta(
            int idBarra,
            int idAviso,
            int percentual,
            double consumido,
            double meta,
            int corNormal
    ) {

        ProgressBar barra =
                findViewById(idBarra);

        TextView aviso =
                findViewById(idAviso);

        boolean ultrapassou =
                meta > 0 && consumido > meta;

        barra.setMax(100);

        barra.setProgress(
                Math.max(0, Math.min(100, percentual))
        );

        barra.setProgressTintList(
                ColorStateList.valueOf(
                        ultrapassou
                                ? COR_ALERTA
                                : corNormal
                )
        );

        if (ultrapassou) {

            long excedente =
                    Math.round(consumido - meta);

            String unidade =
                    idBarra == R.id.progressCalorias
                            ? "kcal"
                            : "g";

            aviso.setText(
                    "Acima da meta em "
                            + excedente
                            + " "
                            + unidade
            );

            aviso.setTextColor(COR_ALERTA);
            aviso.setVisibility(View.VISIBLE);

        } else {

            aviso.setText("");
            aviso.setVisibility(View.GONE);
        }
    }

    // RETORNO SEM ANIMAÇÃO

    @Override
    public void finish() {

        super.finish();
        overridePendingTransition(0, 0);
    }
}
