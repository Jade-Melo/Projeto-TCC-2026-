package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.HomeActivity;

public class ArtigoJejumActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artigo_jejum);

        TextView btnFonte = findViewById(R.id.btnFonteCientifica);
        TextView btnVoltar = findViewById(R.id.btnVoltarArtigo);

        btnVoltar.setOnClickListener(v->{
            Intent intent = new Intent (ArtigoJejumActivity.this,
                    HomeActivity.class);
            startActivity(intent);
        });

        btnFonte.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://doi.org/10.1002/14651858.CD015610.pub2")
            );

            startActivity(intent);
        });
    }
}


