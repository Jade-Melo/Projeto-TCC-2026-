package com.example.balancetech_tcc_equipe05.activites;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.balancetech_tcc_equipe05.R;

public final class AparenciaApp {
    private static final String PREFS = "balance_aparencia";
    private static final String TEMA = "tema";
    private static final int[] MODOS = {
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    };

    private AparenciaApp() {}

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static int selecionado(Context contexto) {
        int valor = preferencias(contexto).getInt(TEMA, 2);
        return valor >= 0 && valor < MODOS.length ? valor : 2;
    }

    public static void inicializar(Context contexto) {
        AppCompatDelegate.setDefaultNightMode(MODOS[selecionado(contexto)]);
    }

    public static boolean escuro(Context contexto) {
        return (contexto.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void mostrarConfiguracoes(AppCompatActivity activity) {
        int[] escolha = {selecionado(activity)};
        String[] opcoes = {"Modo claro", "Modo escuro", "Padrão do sistema"};
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Configurações · Aparência")
                .setSingleChoiceItems(opcoes, escolha[0], (d, pos) -> escolha[0] = pos)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Aplicar", (d, qual) -> {
                    preferencias(activity).edit().putInt(TEMA, escolha[0]).apply();
                    AppCompatDelegate.setDefaultNightMode(MODOS[escolha[0]]);
                })
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(activity.getColor(R.color.bt_green_text));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(activity.getColor(R.color.bt_green_text));
    }
}
