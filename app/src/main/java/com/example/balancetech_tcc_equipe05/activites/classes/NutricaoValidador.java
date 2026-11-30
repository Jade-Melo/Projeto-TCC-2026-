package com.example.balancetech_tcc_equipe05.activites.classes;



public class NutricaoValidador {

    public static boolean validarGramas(String textoPeso) {
        if (textoPeso == null || textoPeso.trim().isEmpty()) {
            return false;
        }
        try {
            double gramas = Double.parseDouble(textoPeso.trim().replace(',', '.'));
            // Respeita a regra do app: deve ser positivo e, no caso de simulação, até 5000g
            return gramas > 0 && gramas <= 5000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // TU-013: Valida se o prato possui itens antes de permitir a revisão/salvamento
    public static boolean validarPratoNaoVazio(int tamanhoListaPorcoes) {
        return tamanhoListaPorcoes > 0;
    }
}