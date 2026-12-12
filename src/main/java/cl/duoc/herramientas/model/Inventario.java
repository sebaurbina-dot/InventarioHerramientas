package cl.duoc.herramientas.model;

import java.math.BigDecimal;

public class Inventario {

    public void validar(String codigo, String nombre) {
        if (codigo.isBlank() || nombre.isBlank()) {
            throw new IllegalArgumentException("Complete los campos");
        }
    }

    public void validar(String codigo, String nombre, BigDecimal monto) {
        validar(codigo, nombre);

        if (monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser positivo");
        }
    }
}