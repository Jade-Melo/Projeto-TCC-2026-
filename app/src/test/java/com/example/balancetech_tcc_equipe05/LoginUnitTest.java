package com.example.balancetech_tcc_equipe05;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.balancetech_tcc_equipe05.activites.classes.LoginValidador;

public class LoginUnitTest {

    @Test
    public void testTU005_ValidarCredenciaisCorretas() {
        boolean resultado = LoginValidador.validarLogin("loginteste@example.com", "SenhaValida123!");

        assertTrue("As credenciais corretas deveriam ser autenticadas", resultado);
    }

    @Test
    public void testTU006_RejeitarSenhaIncorreta() {

        boolean resultado = LoginValidador.validarLogin("loginteste@example.com", "senhaerrada");

        // Verificação: Deve rejeitar o login
        assertFalse("Tentativa com senha incorreta deveria ser rejeitada", resultado);
    }

    @Test
    public void testTU007_BloquearCamposVazios() {

        boolean resultado = LoginValidador.validarLogin("", "");

        assertFalse("Tentativa com campos vazios deveria ser bloqueada", resultado);
    }
}