package com.example.balancetech_tcc_equipe05;

import static org.junit.Assert.assertTrue;

import com.example.balancetech_tcc_equipe05.activites.classes.QuestionarioValidador;

import org.junit.Test;

public class QuestionarioUnitTest {
    @Test
    public void testTU004_ValidarDadosFisicosValidos() {
        // Entrada / preparação (Idade: 25, Peso: 75.5 kg, Altura: 178 cm)
        boolean resultado = QuestionarioValidador.validarDadosFisicos(25, 75.5, 178);

        // Verificação: O resultado esperado é verdadeiro (dados válidos e positivos)
        assertTrue("Os dados físicos válidos deveriam ser aceitos", resultado);
    }
}
