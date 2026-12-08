package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

public class ArtigoMassaMagraActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilArtigo;
    private TextView btnFonte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_artigo_massa_magra);

        // COMPONENTES DA TELA

        btnMenu = findViewById(R.id.btnMenu);
        btnPerfilArtigo = findViewById(R.id.btnPerfilArtigo);
        btnFonte = findViewById(R.id.btnFonteCientifica2);

        // MENU LATERAL SOBRE A TELA ATUAL

        btnMenu.setEnabled(true);
        btnMenu.setClickable(true);
        btnMenu.bringToFront();

        btnMenu.setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        // PERFIL

        btnPerfilArtigo.setEnabled(true);
        btnPerfilArtigo.setClickable(true);
        btnPerfilArtigo.bringToFront();

        FotoPerfil.aplicarFormatoRedondo(btnPerfilArtigo);

        btnPerfilArtigo.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ArtigoMassaMagraActivity.this,
                    PerfilActivity.class
            );

            abrirTela(intent);
        });

        // FONTE CIENTÍFICA

        btnFonte.setOnClickListener(v -> {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://pubmed.ncbi.nlm.nih.gov/28698222/")
            );

            startActivity(intent);
        });

        atualizarFotoPerfil();
    }

    // ABERTURA DE TELAS SEM ANIMAÇÃO

    private void abrirTela(Intent intent) {

        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    // ATUALIZAR FOTO DO PERFIL

    private void atualizarFotoPerfil() {

        int usuarioId = SessaoUsuario.atual();

        if (usuarioId <= 0) {

            btnPerfilArtigo.setImageResource(
                    R.drawable.ic_perfil_grande
            );

            return;
        }

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilArtigo,
                R.drawable.ic_perfil_grande
        );
    }

    // ATUALIZAR AO RETORNAR PARA A TELA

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
