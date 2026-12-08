
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

public class ArtigoJejumActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilArtigo;
    private TextView btnFonte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_artigo_jejum);

        // COMPONENTES DA TELA

        btnMenu = findViewById(R.id.btnMenu);
        btnPerfilArtigo = findViewById(R.id.btnPerfilArtigo);
        btnFonte = findViewById(R.id.btnFonteCientifica);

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
                    ArtigoJejumActivity.this,
                    PerfilActivity.class
            );

            abrirTela(intent);
        });

        // FONTE CIENTÍFICA

        btnFonte.setOnClickListener(v -> {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://doi.org/10.1002/14651858.CD015610.pub2")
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
