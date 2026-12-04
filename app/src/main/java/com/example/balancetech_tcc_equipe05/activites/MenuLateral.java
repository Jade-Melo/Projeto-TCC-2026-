
package com.example.balancetech_tcc_equipe05.activites;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.classes.AppDatabase;
import com.example.balancetech_tcc_equipe05.activites.classes.Usuario;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MenuLateral {

    private MenuLateral() {
    }

    public static void abrir(AppCompatActivity activity) {

        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        Dialog dialog = new Dialog(
                activity,
                android.R.style.Theme_Material_Light_NoActionBar
        );

        dialog.setContentView(R.layout.activity_menu);
        dialog.setCancelable(true);

        Window window = dialog.getWindow();

        if (window == null) {
            return;
        }

        window.setBackgroundDrawable(
                new ColorDrawable(Color.TRANSPARENT)
        );

        window.clearFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
        );

        window.setDimAmount(0f);
        window.setWindowAnimations(0);

        View painelMenu =
                dialog.findViewById(R.id.painelMenu);

        View menuFora =
                dialog.findViewById(R.id.menuFora);

        // Fundo preto com apenas 33% de opacidade.
        menuFora.setBackgroundColor(
                Color.argb(85, 0, 0, 0)
        );

        menuFora.setAlpha(0f);

        painelMenu.setVisibility(View.INVISIBLE);
        painelMenu.setClickable(true);

        ImageView imgUsuario =
                dialog.findViewById(R.id.imgUsuario);

        TextView txtNomeUsuario =
                dialog.findViewById(R.id.txtNomeUsuario);

        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.carregar(
                activity,
                usuarioId,
                imgUsuario,
                R.drawable.ic_perfil_grande
        );

        txtNomeUsuario.setText("Usuário");

        if (usuarioId > 0) {

            ExecutorService executor =
                    Executors.newSingleThreadExecutor();

            executor.execute(() -> {

                try {

                    Usuario usuario = AppDatabase
                            .getDatabase(
                                    activity.getApplicationContext()
                            )
                            .usuarioDao()
                            .buscarPorId(usuarioId);

                    activity.runOnUiThread(() -> {

                        if (dialog.isShowing()
                                && !activity.isDestroyed()
                                && SessaoUsuario.atual() == usuarioId
                                && usuario != null
                                && usuario.getNome() != null) {

                            txtNomeUsuario.setText(
                                    usuario.getNome()
                            );
                        }
                    });

                } finally {

                    executor.shutdown();
                }
            });
        }

        // NAVEGAÇÃO ENTRE AS TELAS

        configurarItem(
                dialog, activity,
                R.id.menuHome,
                HomeActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuBalanca,
                ConexaoActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuMontePrato,
                MontePratoActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuRefeicoes,
                RefeicoesActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuHistorico,
                HistoricoActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuEvolucao,
                EvolucaoActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.menuPerfil,
                PerfilActivity.class
        );

        configurarItem(
                dialog, activity,
                R.id.btnSobreNos,
                SobreNosActivity.class
        );

        imgUsuario.setOnClickListener(v ->
                navegar(
                        dialog,
                        activity,
                        PerfilActivity.class
                )
        );

        txtNomeUsuario.setOnClickListener(v ->
                navegar(
                        dialog,
                        activity,
                        PerfilActivity.class
                )
        );

        // FECHAR AO CLICAR FORA

        menuFora.setOnClickListener(v -> {

            painelMenu.animate().cancel();
            menuFora.animate().cancel();

            menuFora.setClickable(false);

            menuFora.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .start();

            painelMenu.animate()
                    .translationX(
                            -painelMenu.getWidth()
                                    - painelMenu.getLeft()
                    )
                    .setDuration(200)
                    .withEndAction(dialog::dismiss)
                    .start();
        });

        dialog.show();

        window.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
        );

        // ANIMAÇÃO DE ABERTURA

        painelMenu.post(() -> {

            if (!dialog.isShowing()) {
                return;
            }

            painelMenu.setTranslationX(
                    -painelMenu.getWidth()
                            - painelMenu.getLeft()
            );

            painelMenu.setVisibility(View.VISIBLE);

            painelMenu.animate()
                    .translationX(0f)
                    .setDuration(250)
                    .setInterpolator(
                            new DecelerateInterpolator()
                    )
                    .start();

            menuFora.animate()
                    .alpha(1f)
                    .setDuration(250)
                    .start();
        });
    }

    private static void configurarItem(
            Dialog dialog,
            AppCompatActivity activity,
            int id,
            Class<?> destino
    ) {

        View item = dialog.findViewById(id);

        if (activity.getClass().equals(destino)) {

            item.setBackgroundResource(
                    R.drawable.menu_item_background_selected
            );

            item.setSelected(true);
            item.setEnabled(false);

        } else {

            item.setOnClickListener(v ->
                    navegar(dialog, activity, destino)
            );
        }
    }

    private static void navegar(
            Dialog dialog,
            AppCompatActivity activity,
            Class<?> destino
    ) {

        dialog.dismiss();

        if (activity.getClass().equals(destino)) {
            return;
        }

        Intent intent = new Intent(activity, destino);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        );

        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }
}
