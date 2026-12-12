package cl.duoc.herramientas.model;

import java.math.BigDecimal;

public class Electrica extends Herramienta {

    private BigDecimal valorReposicion;

    public Electrica(long id, String codigo, String nombre, BigDecimal valorReposicion) {
        super(id, codigo, nombre);
        this.valorReposicion = valorReposicion;
    }

    public BigDecimal getValorReposicion() {
        return valorReposicion;
    }

    public void setValorReposicion(BigDecimal valorReposicion) {
        this.valorReposicion = valorReposicion;
    }

    @Override
    public BigDecimal calcularGarantia() {
        return valorReposicion.multiply(new BigDecimal("0.20"));
    }
}