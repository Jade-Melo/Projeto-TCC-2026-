
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

public class SplashActivity extends AppCompatActivity {

    private static final boolean PULAR_VIDEO = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Recupera a sessão salva
        SessaoUsuario.carregar(this);

        if (PULAR_VIDEO) {
            abrirProximaTela();
            return;
        }

        setContentView(R.layout.activity_splash);

        VideoView videoView = findViewById(R.id.videoView);

        Uri videoUri = Uri.parse(
                "android.resource://" + getPackageName() + "/" + R.raw.screen
        );

        videoView.setVideoURI(videoUri);

        videoView.setScaleX(1f);
        videoView.setScaleY(1f);

        videoView.setOnCompletionListener(mp -> {

            new Handler(android.os.Looper.getMainLooper())
                    .postDelayed(this::abrirProximaTela, 300);
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
            abrirProximaTela();
            return true;
        });

        videoView.start();
    }
    private void abrirProximaTela() {
        if (isFinishing() || isDestroyed()) return;
        Intent intent = new Intent(this, SessaoUsuario.atual() != 0
                ? HomeActivity.class : BemVindoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}
