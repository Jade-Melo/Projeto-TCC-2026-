package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ConfiguracoesActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilConfiguracoes;
    private SwitchMaterial switchModoEscuro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_configuracoes);

        NavegacaoInferior.aplicar(this);

        // COMPONENTES DA TELA

        btnMenu = findViewById(R.id.btnMenu);

        btnPerfilConfiguracoes =
                findViewById(R.id.btnPerfilConfiguracoes);

        switchModoEscuro =
                findViewById(R.id.switchModoEscuro);

        // MENU LATERAL

        btnMenu.setEnabled(true);
        btnMenu.setClickable(true);
        btnMenu.bringToFront();

        btnMenu.setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        // PERFIL

        btnPerfilConfiguracoes.setEnabled(true);
        btnPerfilConfiguracoes.setClickable(true);
        btnPerfilConfiguracoes.bringToFront();

        btnPerfilConfiguracoes.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ConfiguracoesActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        FotoPerfil.aplicarFormatoRedondo(
                btnPerfilConfiguracoes
        );

        atualizarFotoPerfil();

        // ESTADO ATUAL DO TEMA

        switchModoEscuro.setChecked(
                AparenciaApp.escuro(this)
        );

        configurarCoresSwitch();

        // ALTERAR TEMA AUTOMATICAMENTE

        switchModoEscuro.setOnCheckedChangeListener(
                (buttonView, ativado) -> {

                    AparenciaApp.definirModoEscuro(
                            this,
                            ativado
                    );
                }
        );
    }

    // CORES DO BOTÃO DESLIZANTE

    private void configurarCoresSwitch() {

        int[][] estados = new int[][] {

                new int[]{android.R.attr.state_checked},

                new int[]{-android.R.attr.state_checked}
        };

        int[] coresBotao = new int[] {

                0xFFFFFFFF,

                0xFFFFFFFF
        };

        int[] coresFundo = new int[] {

                0xFF57905C,

                0xFFB8BDB8
        };

        switchModoEscuro.setUseMaterialThemeColors(false);

        switchModoEscuro.setThumbTintList(
                new ColorStateList(estados, coresBotao)
        );

        switchModoEscuro.setTrackTintList(
                new ColorStateList(estados, coresFundo)
        );
    }

    // ATUALIZAR FOTO DO USUÁRIO

    private void atualizarFotoPerfil() {

        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilConfiguracoes,
                R.drawable.ic_perfil_grande
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        atualizarFotoPerfil();
    }

    // RETORNO SEM ANIMAÇÃO

    @Override
    public void finish() {

        super.finish();

        overridePendingTransition(0, 0);
    }
}
