
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.net.Uri;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;

public class FotoPerfil {

    private static final String PREFS = "fotos_perfil";
    private static final String CHAVE_PREFIXO = "foto_usuario_";

    private FotoPerfil() {
    }

    // Salva a URI original da imagem.
    public static void salvar(Context context, int usuarioId, Uri uri) {

        SharedPreferences preferencias =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        preferencias.edit()
                .putString(CHAVE_PREFIXO + usuarioId, uri.toString())
                .apply();
    }

    // Salva a imagem ajustada no armazenamento interno.
    public static void salvarBitmap(Context context, int usuarioId, Bitmap bitmap)
            throws Exception {

        String nomeArquivo = "foto_perfil_" + usuarioId + ".jpg";

        File arquivo = new File(context.getFilesDir(), nomeArquivo);

        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, saida);
            saida.flush();
        }

        Uri uri = Uri.fromFile(arquivo);

        SharedPreferences preferencias =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        preferencias.edit()
                .putString(CHAVE_PREFIXO + usuarioId, uri.toString())
                .apply();
    }

    // Recupera a URI da foto.
    public static Uri obter(Context context, int usuarioId) {

        SharedPreferences preferencias =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        String endereco = preferencias.getString(
                CHAVE_PREFIXO + usuarioId,
                null
        );

        if (endereco == null) {
            return null;
        }

        try {
            return Uri.parse(endereco);
        } catch (Exception erro) {
            return null;
        }
    }

    // Aplica o recorte circular.
    public static void aplicarFormatoRedondo(ImageView imagem) {

        imagem.setScaleType(ImageView.ScaleType.CENTER_CROP);

        imagem.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {

                int largura = view.getWidth();
                int altura = view.getHeight();

                int tamanho = Math.min(largura, altura);

                int esquerda = (largura - tamanho) / 2;
                int topo = (altura - tamanho) / 2;

                outline.setOval(
                        esquerda,
                        topo,
                        esquerda + tamanho,
                        topo + tamanho
                );
            }
        });

        imagem.setClipToOutline(true);

        // Atualiza o recorte depois que a View receber suas dimensões.
        imagem.post(() -> {
            imagem.invalidateOutline();
            imagem.invalidate();
        });
    }

    // Carrega a foto salva ou a imagem padrão.
    public static void carregar(
            Context context,
            int usuarioId,
            ImageView imagem,
            int imagemPadrao
    ) {

        aplicarFormatoRedondo(imagem);

        Uri foto = obter(context, usuarioId);

        if (foto != null) {

            try {

                if ("file".equalsIgnoreCase(foto.getScheme())) {

                    Bitmap bitmap = BitmapFactory.decodeFile(foto.getPath());

                    if (bitmap != null) {
                        imagem.setImageBitmap(bitmap);
                    } else {
                        imagem.setImageResource(imagemPadrao);
                    }

                } else {

                    imagem.setImageURI(foto);

                    if (imagem.getDrawable() == null) {
                        imagem.setImageResource(imagemPadrao);
                    }
                }

            } catch (Exception erro) {

                android.util.Log.e(
                        "BalanceTech",
                        "Não foi possível carregar a foto.",
                        erro
                );

                imagem.setImageResource(imagemPadrao);
            }

        } else {
            imagem.setImageResource(imagemPadrao);
        }

        // Reaplica o formato após carregar a imagem.
        aplicarFormatoRedondo(imagem);
    }
}
