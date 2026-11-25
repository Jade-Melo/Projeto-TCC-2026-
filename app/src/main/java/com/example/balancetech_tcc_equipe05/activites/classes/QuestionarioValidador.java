package com.example.balancetech_tcc_equipe05.activites.classes;


import com.example.balancetech_tcc_equipe05.activites.Alimentacao;

public class QuestionarioValidador {

    public static boolean validarDadosFisicos(int idade, double peso, int altura) {
        // Regra exata que já estava na sua Activity
        if (idade <= 0 || !Alimentacao.positivo(peso) || altura <= 0) {
            return false;
        }
        return true;
    }
}
