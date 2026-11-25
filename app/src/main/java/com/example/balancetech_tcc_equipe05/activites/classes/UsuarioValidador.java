package com.example.balancetech_tcc_equipe05.activites.classes;

public class UsuarioValidador {

    public static boolean isNomeValido(String nome) {
        return nome != null && !nome.trim().isEmpty();
    }

    public static boolean isEmailValido(String email) {
        if (email == null) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isSenhaValida(String senha) {
        if (senha == null || senha.length() < 8) {
            return false;
        }
        String regexSenha = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&._-]).*$";
        return senha.matches(regexSenha);
    }

}