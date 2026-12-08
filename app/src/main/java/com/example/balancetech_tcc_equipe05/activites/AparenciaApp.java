
package com.example.balancetech_tcc_equipe05.activites;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public final class AparenciaApp {

    private static final String PREFS = "balance_aparencia";

    private static final String TEMA = "tema";

    private static final int[] MODOS = {

            AppCompatDelegate.MODE_NIGHT_NO,

            AppCompatDelegate.MODE_NIGHT_YES,

            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    };

    private AparenciaApp() {
    }

    // PREFERÊNCIAS DO APLICATIVO

    private static SharedPreferences preferencias(
            Context contexto
    ) {

        return contexto.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    // RECUPERAR TEMA SALVO

    private static int selecionado(Context contexto) {

        int valor = preferencias(contexto)
                .getInt(TEMA, 2);

        return valor >= 0 && valor < MODOS.length
                ? valor
                : 2;
    }

    // INICIALIZAR TEMA DO APLICATIVO

    public static void inicializar(Context contexto) {

        AppCompatDelegate.setDefaultNightMode(
                MODOS[selecionado(contexto)]
        );
    }

    // VERIFICAR SE O MODO ESCURO ESTÁ ATIVO

    public static boolean escuro(Context contexto) {

        return (
                contexto.getResources()
                        .getConfiguration().uiMode

                        & Configuration.UI_MODE_NIGHT_MASK

        ) == Configuration.UI_MODE_NIGHT_YES;
    }

    // ATIVAR OU DESATIVAR MODO ESCURO

    public static void definirModoEscuro(
            Context contexto,
            boolean ativado
    ) {

        int escolha = ativado ? 1 : 0;

        preferencias(contexto)
                .edit()
                .putInt(TEMA, escolha)
                .apply();

        AppCompatDelegate.setDefaultNightMode(
                MODOS[escolha]
        );
    }

    // ABRIR NOVA TELA DE CONFIGURAÇÕES

    public static void mostrarConfiguracoes(
            AppCompatActivity activity
    ) {

        Intent intent = new Intent(
                activity,
                ConfiguracoesActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        );

        activity.startActivity(intent);

        activity.overridePendingTransition(0, 0);
    }
}
