package com.example.balancetech_tcc_equipe05.activites.classes;

import java.util.List;

public class BluetoothValidador {

    public static boolean isBluetoothDisponivel(boolean adaptadorExiste) {
        return adaptadorExiste;
    }

    public static boolean isBluetoothAtivado(boolean ligado) {
        return ligado;
    }

    public static boolean validarLeituraPesoBluetooth(String dadoBruto) {
        if (dadoBruto == null || dadoBruto.trim().isEmpty()) {
            return false;
        }
        try {
            double pesoLido = Double.parseDouble(dadoBruto.trim().replace(',', '.'));
            return pesoLido > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean temDispositivosPareados(List<?> listaDispositivos) {
        return listaDispositivos != null && !listaDispositivos.isEmpty();
    }

    public static boolean validarPesoSimulacao(String textoPeso) {
        if (textoPeso == null || textoPeso.trim().isEmpty()) {
            return false;
        }
        try {
            double peso = Double.parseDouble(textoPeso.trim().replace(',', '.'));
            return peso > 0 && peso <= 5000;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}