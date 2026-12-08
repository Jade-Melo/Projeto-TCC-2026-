
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.LayoutInflater;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.classes.AppDatabase;
import com.example.balancetech_tcc_equipe05.activites.classes.Usuario;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MenuActivity extends AppCompatActivity {

    public static final String EXTRA_TELA_ATUAL = "tela_atual";

    private static final String TAG_MENU = "menu_lateral_balance";

    private static final int COR_VERDE =
            Color.rgb(87, 144, 92);

    private static final int COR_VERMELHA =
            Color.rgb(217, 67, 67);

    public static void abrir(AppCompatActivity activity) {

        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        FrameLayout conteudo =
                activity.findViewById(android.R.id.content);

        if (conteudo == null) {
            return;
        }

        // Impede a abertura duplicada.

        if (conteudo.findViewWithTag(TAG_MENU) != null) {
            return;
        }

        View menu = LayoutInflater.from(activity)
                .inflate(R.layout.activity_menu, conteudo, false);

        menu.setTag(TAG_MENU);
        menu.setBackgroundColor(Color.TRANSPARENT);
        menu.setClickable(true);

        View painelMenu =
                menu.findViewById(R.id.painelMenu);

        View menuFora =
                menu.findViewById(R.id.menuFora);

        // Escurecimento de 33%.

        menuFora.setBackgroundColor(
                Color.argb(85, 0, 0, 0)
        );

        menuFora.setAlpha(0f);

        painelMenu.setVisibility(View.INVISIBLE);
        painelMenu.setClickable(true);

        FrameLayout.LayoutParams parametros =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        conteudo.addView(menu, parametros);

        menu.setElevation(
                24 * activity.getResources()
                        .getDisplayMetrics().density
        );

        menu.bringToFront();

        final boolean[] fechando = {false};

        final OnBackPressedCallback[] callbackVoltar =
                new OnBackPressedCallback[1];

        // REMOVER MENU

        Runnable removerMenu = () -> {

            painelMenu.animate().cancel();
            menuFora.animate().cancel();

            if (callbackVoltar[0] != null) {
                callbackVoltar[0].remove();
            }

            if (menu.getParent() == conteudo) {
                conteudo.removeView(menu);
            }
        };

        // FECHAR COM ANIMAÇÃO

        Runnable fecharMenu = () -> {

            if (fechando[0]) {
                return;
            }

            fechando[0] = true;

            painelMenu.animate().cancel();
            menuFora.animate().cancel();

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
                    .withEndAction(removerMenu)
                    .start();
        };

        menuFora.setOnClickListener(v ->
                fecharMenu.run()
        );

        // BOTÃO VOLTAR DO ANDROID

        callbackVoltar[0] =
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        fecharMenu.run();
                    }
                };

        activity.getOnBackPressedDispatcher()
                .addCallback(activity, callbackVoltar[0]);

        // FOTO E NOME DO USUÁRIO

        ImageView imgUsuario =
                menu.findViewById(R.id.imgUsuario);

        TextView txtNomeUsuario =
                menu.findViewById(R.id.txtNomeUsuario);

        carregarUsuario(
                activity,
                menu,
                imgUsuario,
                txtNomeUsuario
        );

        imgUsuario.setOnClickListener(v ->
                navegar(
                        activity,
                        PerfilActivity.class,
                        removerMenu
                )
        );

        txtNomeUsuario.setOnClickListener(v ->
                navegar(
                        activity,
                        PerfilActivity.class,
                        removerMenu
                )
        );

        // INÍCIO

        configurarItem(
                activity,
                menu,
                R.id.menuHome,
                HomeActivity.class,
                removerMenu
        );

        // CONECTAR BALANÇA

        configurarItem(
                activity,
                menu,
                R.id.menuBalanca,
                ConexaoActivity.class,
                removerMenu
        );

        // MINHAS REFEIÇÕES

        configurarItem(
                activity,
                menu,
                R.id.menuRefeicoes,
                RefeicoesActivity.class,
                removerMenu
        );

        // SOBRE NÓS

        configurarItem(
                activity,
                menu,
                R.id.btnSobreNos,
                SobreNosActivity.class,
                removerMenu
        );

        // CONFIGURAÇÕES

        configurarItem(
                activity,
                menu,
                R.id.menuConfiguracoes,
                ConfiguracoesActivity.class,
                removerMenu
        );

        // AJUDA E SUPORTE

        menu.findViewById(R.id.menuAjuda)
                .setOnClickListener(v -> {

                    removerMenu.run();

                    mostrarAjuda(activity);
                });

        // SAIR DA CONTA

        menu.findViewById(R.id.menuSair)
                .setOnClickListener(v -> {

                    removerMenu.run();

                    confirmarSaida(activity);
                });

        // ANIMAÇÃO DE ABERTURA

        painelMenu.post(() -> {

            if (fechando[0]
                    || menu.getParent() != conteudo) {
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

    // =========================================================
    // SELECIONAR ITEM ATUAL
    // =========================================================

    private static void configurarItem(
            AppCompatActivity activity,
            View menu,
            int id,
            Class<?> destino,
            Runnable removerMenu
    ) {

        View item = menu.findViewById(id);

        if (item == null) {
            return;
        }

        boolean selecionado =
                activity.getClass().equals(destino);

        // Mantém o fundo verde padronizado.

        item.setBackgroundResource(
                R.drawable.bg_menu_botao_verde
        );

        if (selecionado) {

            // Tela atual: botão desabilitado.

            item.setSelected(true);
            item.setEnabled(false);
            item.setClickable(false);
            item.setAlpha(0.55f);

        } else {

            // Demais telas: botões habilitados.

            item.setSelected(false);
            item.setEnabled(true);
            item.setClickable(true);
            item.setAlpha(1f);

            item.setOnClickListener(v ->
                    navegar(
                            activity,
                            destino,
                            removerMenu
                    )
            );
        }
    }

    // =========================================================
    // NAVEGAÇÃO SEM ANIMAÇÃO
    // =========================================================

    private static void navegar(
            AppCompatActivity activity,
            Class<?> destino,
            Runnable removerMenu
    ) {

        removerMenu.run();

        if (activity.getClass().equals(destino)) {
            return;
        }

        Intent intent = new Intent(activity, destino);

        if (destino.equals(HomeActivity.class)) {

            // Retorna à Home existente, sem duplicar a tela.

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

        } else {

            // Reutiliza as demais telas existentes.

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            );
        }

        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }

    // =========================================================
    // CONFIGURAÇÕES
    // =========================================================

    private static void mostrarConfiguracoes(
            AppCompatActivity activity
    ) {

        AparenciaApp.mostrarConfiguracoes(activity);
    }

    // =========================================================
    // AJUDA E SUPORTE
    // =========================================================

    private static void mostrarAjuda(
            AppCompatActivity activity
    ) {

        AlertDialog dialog =
                new AlertDialog.Builder(activity)
                        .setTitle("Ajuda e suporte")
                        .setMessage(
                                "Como conectar a balança?\n" +
                                        "Ative o Bluetooth e acesse a opção " +
                                        "Conectar balança.\n\n" +

                                        "Como registrar uma refeição?\n" +
                                        "Clique no botão + da barra inferior " +
                                        "e monte seu prato.\n\n" +

                                        "Como consultar minhas refeições?\n" +
                                        "Acesse Minhas refeições no menu lateral.\n\n" +

                                        "Como retornar à tela inicial?\n" +
                                        "Abra o menu lateral e clique em Início."
                        )
                        .setPositiveButton("Entendi", null)
                        .create();

        dialog.setOnShowListener(d ->

                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setTextColor(COR_VERDE)
        );

        dialog.show();
    }

    // =========================================================
    // CONFIRMAR SAÍDA DA CONTA
    // =========================================================

    private static void confirmarSaida(
            AppCompatActivity activity
    ) {

        AlertDialog dialog =
                new AlertDialog.Builder(activity)
                        .setTitle("Sair da conta")
                        .setMessage(
                                "Deseja realmente sair da sua conta?"
                        )
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Sair", (d, escolha) -> {

                            SessaoUsuario.encerrar();

                            Intent intent = new Intent(
                                    activity,
                                    LoginActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            activity.startActivity(intent);

                            activity.finish();

                            activity.overridePendingTransition(0, 0);
                        })
                        .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(
                    AlertDialog.BUTTON_NEGATIVE
            ).setTextColor(COR_VERDE);

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setTextColor(COR_VERMELHA);
        });

        dialog.show();
    }

    // =========================================================
    // CARREGAR FOTO E NOME DO USUÁRIO
    // =========================================================

    private static void carregarUsuario(
            AppCompatActivity activity,
            View menu,
            ImageView imgUsuario,
            TextView txtNomeUsuario
    ) {

        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.aplicarFormatoRedondo(imgUsuario);

        txtNomeUsuario.setText("Usuário");

        if (usuarioId <= 0) {

            imgUsuario.setImageResource(
                    R.drawable.ic_perfil_grande
            );

            return;
        }

        FotoPerfil.carregar(
                activity,
                usuarioId,
                imgUsuario,
                R.drawable.ic_perfil_grande
        );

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

                    if (activity.isFinishing()
                            || activity.isDestroyed()
                            || menu.getParent() == null
                            || SessaoUsuario.atual() != usuarioId) {
                        return;
                    }

                    if (usuario != null
                            && usuario.getNome() != null
                            && !usuario.getNome().trim().isEmpty()) {

                        txtNomeUsuario.setText(
                                usuario.getNome()
                        );
                    }
                });

            } catch (Exception erro) {

                android.util.Log.e(
                        "BalanceTech",
                        "Erro ao carregar usuário",
                        erro
                );

            } finally {

                executor.shutdown();
            }
        });
    }
}
