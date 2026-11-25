package com.example.balancetech_tcc_equipe05;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.balancetech_tcc_equipe05.activites.classes.NutricaoValidador;

public class NutricaoUnitTest {

    @Test
    public void testTU011_ValidarPesoGramasValido() {
        // Entrada: String de peso válido em gramas
        boolean resultado = NutricaoValidador.validarGramas("150.5");

        // Verificação: Deve aceitar o peso
        assertTrue("O peso em gramas válido deveria ser aceito", resultado);
    }

    @Test
    public void testTU012_RejeitarPesoGramasInvalidoOuNegativo() {
        // Entrada: Peso negativo ou inválido
        boolean resultadoNegativo = NutricaoValidador.validarGramas("-50");
        boolean resultadoInvalido = NutricaoValidador.validarGramas("abc");

        // Verificação: Devem ser rejeitados
        assertFalse("Peso negativo deveria ser rejeitado", resultadoNegativo);
        assertFalse("Texto não numérico deveria ser rejeitado", resultadoInvalido);
    }

    @Test
    public void testTU013_ValidarPratoComItens() {
        // Entrada: Prato com 1 ou mais porções adicionadas
        boolean resultado = NutricaoValidador.validarPratoNaoVazio(2);

        // Verificação: O prato pode ser revisado/salvo
        assertTrue("Um prato com porções deveria ser aceito para revisão", resultado);
    }

    @Test
    public void testTU014_RejeitarPratoVazio() {
        // Entrada: Prato sem nenhuma porção (tamanho 0)
        boolean resultado = NutricaoValidador.validarPratoNaoVazio(0);

        // Verificação: Deve impedir a revisão
        assertFalse("Um prato vazio deveria ser rejeitado", resultado);
    }
}