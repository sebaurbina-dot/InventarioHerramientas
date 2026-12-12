package cl.duoc.herramientas.model;

import java.math.BigDecimal;
import java.util.ArrayList;

public class PruebaHerramientas {

    public static void main(String[] args) {

        ArrayList<Herramienta> lista = new ArrayList<>();

        lista.add(new Manual(1, "A-01", "Martillo", new BigDecimal("5000")));
        lista.add(new Electrica(2, "B-02", "Taladro", new BigDecimal("100000")));

        for (Herramienta h : lista) {
            System.out.println(h.getNombre() + ": $" + h.calcularGarantia());
        }

        Inventario inventario = new Inventario();

        try {
            inventario.validar("A-01", "Martillo", new BigDecimal("-5000"));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}