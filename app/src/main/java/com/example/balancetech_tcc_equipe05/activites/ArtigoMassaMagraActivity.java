package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

public class ArtigoMassaMagraActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artigo_massa_magra);

        TextView btnFonte = findViewById(R.id.btnFonteCientifica2);
        TextView btnVoltar = findViewById(R.id.btnVoltarArtigo2);

        btnVoltar.setOnClickListener(v->{
            Intent intent = new Intent(
                    ArtigoMassaMagraActivity.this, HomeActivity.class);
            startActivity(intent);
        });

        btnFonte.setOnClickListener(v->{
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://pubmed.ncbi.nlm.nih.gov/28698222/")

            );
            startActivity(intent);
        });







    }
}
