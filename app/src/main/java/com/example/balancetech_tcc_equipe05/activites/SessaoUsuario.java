
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Context;
import android.content.SharedPreferences;

final class SessaoUsuario {

    static final String EXTRA_ID = "id_usuario";

    private static final String PREFS_NAME = "sessao_balance_tech";
    private static final String CHAVE_USUARIO_ID = "usuario_id";

    private static volatile int usuarioId = 0;
    private static Context appContext;

    private SessaoUsuario() {
    }

    // Carrega a sessão salva no celular
    static void carregar(Context context) {
        appContext = context.getApplicationContext();

        SharedPreferences prefs = appContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        usuarioId = prefs.getInt(CHAVE_USUARIO_ID, 0);
    }

    // Retorna o ID do usuário conectado
    static int atual() {
        return usuarioId;
    }

    // Inicia e salva a sessão
    static void iniciar(Context context, int id) {
        appContext = context.getApplicationContext();
        usuarioId = id;

        SharedPreferences prefs = appContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .putInt(CHAVE_USUARIO_ID, id)
                .apply();
    }

    // Compatibilidade com chamadas antigas de iniciar
    static void iniciar(int id) {
        if (appContext != null) {
            iniciar(appContext, id);
        } else {
            usuarioId = id;
        }
    }

    // Encerra e apaga a sessão salva
    static void encerrar() {
        usuarioId = 0;

        if (appContext != null) {
            SharedPreferences prefs = appContext.getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
            );

            prefs.edit()
                    .remove(CHAVE_USUARIO_ID)
                    .apply();
        }
    }
}
