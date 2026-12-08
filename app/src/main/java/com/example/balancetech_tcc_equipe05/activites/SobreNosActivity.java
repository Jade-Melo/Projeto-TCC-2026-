package com.example.balancetech_tcc_equipe05.activites;

import static com.example.balancetech_tcc_equipe05.R.id.btnMenu;
import static com.example.balancetech_tcc_equipe05.R.id.btnPerfilSobreNos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

public class SobreNosActivity extends AppCompatActivity {

    private ImageButton btnMenu;
    private ImageButton btnPerfilSobreNos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sobre_nos);

        // =========================
        // MENU
        // =========================

        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );


        // =========================
        // PERFIL
        // =========================

        btnPerfilSobreNos = findViewById(R.id.btnPerfilSobreNos);

        btnPerfilSobreNos.setOnClickListener(v -> {
            FotoPerfil.aplicarFormatoRedondo(btnPerfilSobreNos);
            atualizarFotoPerfil();


            Intent intent = new Intent(
                    SobreNosActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
        });
    }

    private void atualizarFotoPerfil() {
        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilSobreNos,
                R.drawable.ic_perfil_grande
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarFotoPerfil();
    }


}