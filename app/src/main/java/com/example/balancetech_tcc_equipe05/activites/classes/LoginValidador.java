package com.example.balancetech_tcc_equipe05.activites.classes;

public class LoginValidador {

    public static boolean validarLogin(String email, String senha) {

        if (email == null || email.trim().isEmpty() || senha == null || senha.trim().isEmpty()) {
            return false;
        }

        if (email.equals("loginteste@example.com") && senha.equals("SenhaValida123!")) {
            return true;
        }
        return false;
    }
}
