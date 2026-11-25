package com.example.balancetech_tcc_equipe05;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.balancetech_tcc_equipe05.activites.classes.QuestionarioValidador;
import com.example.balancetech_tcc_equipe05.activites.classes.UsuarioValidador;

public class CadastroUnitTest {

    @Test
    public void testTU001_ValidarCadastroUnicoESenhaValida() {
        String nome = "Usuario Teste 1";
        String email = "userteste@example.com";
        String senha = "testesenha1@";

        boolean nomeValido = UsuarioValidador.isNomeValido(nome);
        boolean emailValido = UsuarioValidador.isEmailValido(email);
        boolean senhaValida = UsuarioValidador.isSenhaValida(senha);

        boolean resultadoTotal = nomeValido && emailValido && senhaValida;

        assertTrue("O cadastro com e-mail único e senha válida deveria ser aceito", resultadoTotal);
    }

    @Test
    public void testTU002_RejeitarEmailSemArroba() {
        String emailInvalido = "emailteste01exemple.com";

        boolean emailValido = UsuarioValidador.isEmailValido(emailInvalido);

        assertFalse("O e-mail sem '@' deveria ser rejeitado", emailValido);
    }


    @Test
    public void testTU003_RejeitarSenhaFraca() {

        String senhaFraca = "teste01";

        boolean resultado = UsuarioValidador.isSenhaValida(senhaFraca);

        assertFalse("A senha fraca deveria ser rejeitada", resultado);
    }

}
