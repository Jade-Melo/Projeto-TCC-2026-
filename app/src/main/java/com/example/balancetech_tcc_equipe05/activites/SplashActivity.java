
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Surface;
import android.view.TextureView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.balancetech_tcc_equipe05.R;

public class SplashActivity extends AppCompatActivity {

    private static final boolean PULAR_VIDEO = false;
    private static final float VELOCIDADE_VIDEO = 1.3f;

    private TextureView textureView;
    private MediaPlayer mediaPlayer;
    private Surface surface;

    private boolean telaAberta = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        SessaoUsuario.carregar(this);

        if (PULAR_VIDEO) {
            abrirProximaTela();
            return;
        }

        // TELA CHEIA

        WindowCompat.setDecorFitsSystemWindows(
                getWindow(), false
        );

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.hide(
                WindowInsetsCompat.Type.systemBars()
        );

        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );

        setContentView(R.layout.activity_splash);

        textureView = findViewById(R.id.textureVideo);

        textureView.setSurfaceTextureListener(
                new TextureView.SurfaceTextureListener() {

                    @Override
                    public void onSurfaceTextureAvailable(
                            SurfaceTexture surfaceTexture,
                            int width,
                            int height) {

                        iniciarVideo(surfaceTexture);
                    }

                    @Override
                    public void onSurfaceTextureSizeChanged(
                            SurfaceTexture surfaceTexture,
                            int width,
                            int height) {

                        ajustarVideo();
                    }

                    @Override
                    public boolean onSurfaceTextureDestroyed(
                            SurfaceTexture surfaceTexture) {

                        liberarVideo();

                        return true;
                    }

                    @Override
                    public void onSurfaceTextureUpdated(
                            SurfaceTexture surfaceTexture) {
                    }
                });

        if (textureView.isAvailable()) {

            iniciarVideo(textureView.getSurfaceTexture());
        }
    }

    // INICIAR VÍDEO

    private void iniciarVideo(SurfaceTexture surfaceTexture) {

        if (mediaPlayer != null || telaAberta) return;

        try {

            surface = new Surface(surfaceTexture);

            mediaPlayer = new MediaPlayer();

            Uri videoUri = Uri.parse(
                    "android.resource://" + getPackageName()
                            + "/" + R.raw.screen
            );

            mediaPlayer.setDataSource(this, videoUri);

            mediaPlayer.setSurface(surface);

            mediaPlayer.setLooping(false);

            mediaPlayer.setOnPreparedListener(mp -> {

                ajustarVideo();

                if (Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.M) {

                    try {

                        mp.setPlaybackParams(
                                mp.getPlaybackParams()
                                        .setSpeed(VELOCIDADE_VIDEO)
                        );

                    } catch (Exception ignored) {
                    }
                }

                mp.start();
            });

            mediaPlayer.setOnVideoSizeChangedListener(
                    (mp, width, height) -> ajustarVideo()
            );

            mediaPlayer.setOnCompletionListener(mp ->
                    abrirProximaTela()
            );

            mediaPlayer.setOnErrorListener(
                    (mp, what, extra) -> {

                        abrirProximaTela();

                        return true;
                    }
            );

            mediaPlayer.prepareAsync();

        } catch (Exception erro) {

            abrirProximaTela();
        }
    }

    // CENTER CROP AUTOMÁTICO

    private void ajustarVideo() {

        if (mediaPlayer == null || textureView == null) {
            return;
        }

        int larguraVideo = mediaPlayer.getVideoWidth();
        int alturaVideo = mediaPlayer.getVideoHeight();

        int larguraTela = textureView.getWidth();
        int alturaTela = textureView.getHeight();

        if (larguraVideo <= 0 || alturaVideo <= 0
                || larguraTela <= 0 || alturaTela <= 0) {
            return;
        }

        float escala = Math.max(
                (float) larguraTela / larguraVideo,
                (float) alturaTela / alturaVideo
        );

        float escalaX =
                (larguraVideo * escala) / larguraTela;

        float escalaY =
                (alturaVideo * escala) / alturaTela;

        Matrix matrix = new Matrix();

        matrix.setScale(
                escalaX,
                escalaY,
                larguraTela / 2f,
                alturaTela / 2f
        );

        textureView.setTransform(matrix);
    }

    // ABRIR PRÓXIMA TELA

    private void abrirProximaTela() {

        if (telaAberta || isFinishing() || isDestroyed()) {
            return;
        }

        telaAberta = true;

        liberarVideo();

        Intent intent = new Intent(
                this,
                SessaoUsuario.atual() != 0
                        ? HomeActivity.class
                        : BemVindoActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();

        overridePendingTransition(0, 0);
    }

    // LIBERAR RECURSOS

    private void liberarVideo() {

        if (mediaPlayer != null) {

            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (surface != null) {

            surface.release();
            surface = null;
        }
    }

    @Override
    protected void onDestroy() {

        liberarVideo();

        super.onDestroy();
    }
}
