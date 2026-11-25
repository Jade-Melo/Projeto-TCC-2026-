package com.example.balancetech_tcc_equipe05;


import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.Assert.*;

import com.example.balancetech_tcc_equipe05.activites.classes.BluetoothValidador;

public class BluetoothUnitTest {

    @Test
    public void testTU008_ValidarDisponibilidadeBluetooth() {
        boolean disponivel = BluetoothValidador.isBluetoothDisponivel(true);
        assertTrue("O adaptador Bluetooth deveria estar disponível", disponivel);
    }

    @Test
    public void testTU009_ValidarBluetoothAtivado() {
        boolean ativado = BluetoothValidador.isBluetoothAtivado(true);
        assertTrue("O Bluetooth deveria estar ativado", ativado);
    }

    @Test
    public void testTU010_ValidarLeituraPesoBluetoothValida() {
        boolean leituraValida = BluetoothValidador.validarLeituraPesoBluetooth("72.4");
        assertTrue("A leitura de peso via Bluetooth deveria ser válida", leituraValida);
    }

    @Test
    public void testBluetooth_ComDispositivosPareados() {

        ArrayList<String> dispositivos = new ArrayList<>(Arrays.asList("Balança Tech 01"));
        boolean temDispositivos = BluetoothValidador.temDispositivosPareados(dispositivos);
        assertTrue("Deveria reconhecer que existem dispositivos pareados", temDispositivos);
    }

    @Test
    public void testBluetooth_SimulacaoPesoValida() {

        boolean pesoValido = BluetoothValidador.validarPesoSimulacao("150");
        assertTrue("O peso de simulação informado deveria ser aceito", pesoValido);
    }
}