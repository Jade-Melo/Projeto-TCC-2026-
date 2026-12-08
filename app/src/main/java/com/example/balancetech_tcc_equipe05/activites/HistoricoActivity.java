
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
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
import java.util.List;

public class HistoricoActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilHistorico;

    private static final int DIAS_NO_HISTORICO = 30;

    private static final int COR_ALERTA = Color.rgb(217, 67, 67);
    private static final int COR_CALORIAS = Color.rgb(87, 144, 92);
    private static final int COR_CARBOIDRATOS = Color.rgb(230, 91, 104);
    private static final int COR_PROTEINA = Color.rgb(182, 74, 203);
    private static final int COR_GORDURA = Color.rgb(50, 149, 213);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);
        NavegacaoInferior.aplicar(this);

        // MENU
        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );
        // PERFIL
        btnPerfilHistorico = findViewById(R.id.btnPerfilHistorico);

        btnPerfilHistorico.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HistoricoActivity.this,
                    PerfilActivity.class
            );
            startActivity(intent);
        });

        FotoPerfil.aplicarFormatoRedondo(btnPerfilHistorico);
        atualizarFotoPerfil();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarFotoPerfil();
        final int usuarioId = SessaoUsuario.atual();

        if (usuarioId <= 0) {
            return;
        }

        NutricaoRepositorio repo = new NutricaoRepositorio(this);

        repo.executar(
                () -> repo.historico(usuarioId, DIAS_NO_HISTORICO),
                new NutricaoRepositorio.Resultado<List<ResumoDia>>() {
                    @Override
                    public void sucesso(List<ResumoDia> dias) {
                        if (!isFinishing()
                                && !isDestroyed()
                                && SessaoUsuario.atual() == usuarioId) {
                            mostrar(dias);
                        }
                    }

                    @Override
                    public void erro(Exception erro) {
                        android.util.Log.e(
                                "BalanceTech",
                                "Erro ao carregar o histórico",
                                erro
                        );
                    }
                }
        );
    }

    private void mostrar(List<ResumoDia> dias) {
        LinearLayout container = findViewById(R.id.containerHistorico);
        TextView txtHistoricoVazio = findViewById(R.id.txtHistoricoVazio);

        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        NumberFormat inteiro = NumberFormat.getIntegerInstance(Alimentacao.PT_BR);

        boolean algumRegistro = false;

        for (int i = 0; i < dias.size(); i++) {
            ResumoDia dia = dias.get(i);

            boolean hoje = i == 0;

            algumRegistro |= dia.registros > 0;

            if (!hoje && dia.registros == 0) {
                continue;
            }

            View item = inflater.inflate(
                    R.layout.item_historico_dia,
                    container,
                    false
            );

            ((TextView) item.findViewById(R.id.txtDia))
                    .setText(dia.rotulo);

            ((TextView) item.findViewById(R.id.txtMetaDia))
                    .setText(
                            "Consumir "
                                    + inteiro.format(Math.round(dia.meta.kcal))
                                    + " Kcal"
                    );

            ((TextView) item.findViewById(R.id.txtConsumidasDia))
                    .setText(
                            inteiro.format(Math.round(dia.consumido.kcal))
                                    + " Consumidas"
                    );

            atualizarBarra(
                    item,
                    R.id.progressDia,
                    R.id.txtAvisoCaloriasDia,
                    dia.consumido.kcal,
                    dia.meta.kcal,
                    dia.percentual(Nutriente.KCAL),
                    "kcal",
                    COR_CALORIAS
            );

            macro(
                    item,
                    R.id.txtCarbsDia,
                    R.id.progressCarbsDia,
                    R.id.txtAvisoCarbsDia,
                    dia,
                    Nutriente.CARBOIDRATOS,
                    COR_CARBOIDRATOS
            );

            macro(
                    item,
                    R.id.txtProteinaDia,
                    R.id.progressProteinaDia,
                    R.id.txtAvisoProteinaDia,
                    dia,
                    Nutriente.PROTEINA,
                    COR_PROTEINA
            );

            macro(
                    item,
                    R.id.txtGorduraDia,
                    R.id.progressGorduraDia,
                    R.id.txtAvisoGorduraDia,
                    dia,
                    Nutriente.GORDURA,
                    COR_GORDURA
            );

            container.addView(item);
        }

        txtHistoricoVazio.setVisibility(
                algumRegistro ? View.GONE : View.VISIBLE
        );
    }

    private void macro(
            View item,
            int idTexto,
            int idBarra,
            int idAviso,
            ResumoDia dia,
            Nutriente nutriente,
            int corNormal
    ) {
        double consumido = dia.consumido.valor(nutriente);
        double meta = dia.meta.valor(nutriente);

        TextView texto = item.findViewById(idTexto);

        texto.setText(
                Math.round(consumido)
                        + "/"
                        + Math.round(meta)
                        + "g"
        );

        atualizarBarra(
                item,
                idBarra,
                idAviso,
                consumido,
                meta,
                dia.percentual(nutriente),
                "g",
                corNormal
        );
    }

    private void atualizarBarra(
            View item,
            int idBarra,
            int idAviso,
            double consumido,
            double meta,
            int percentual,
            String unidade,
            int corNormal
    ) {
        ProgressBar barra = item.findViewById(idBarra);
        TextView aviso = item.findViewById(idAviso);

        barra.setMax(100);
        barra.setProgress(Math.max(0, Math.min(100, percentual)));

        boolean ultrapassou = meta > 0 && consumido > meta;

        int cor = ultrapassou ? COR_ALERTA : corNormal;

        barra.setProgressTintList(
                ColorStateList.valueOf(cor)
        );

        if (ultrapassou) {
            long excesso = Math.round(consumido - meta);

            aviso.setText(
                    "Acima da meta em "
                            + NumberFormat.getIntegerInstance(Alimentacao.PT_BR)
                            .format(excesso)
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

    private void atualizarFotoPerfil() {
        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilHistorico,
                R.drawable.ic_perfil_grande
        );
    }

}
