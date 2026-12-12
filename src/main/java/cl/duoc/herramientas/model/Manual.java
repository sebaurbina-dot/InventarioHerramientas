package cl.duoc.herramientas.model;

import java.math.BigDecimal;

public class Manual extends Herramienta {

    private BigDecimal garantiaFija;

    public Manual(long id, String codigo, String nombre, BigDecimal garantiaFija) {
        super(id, codigo, nombre);
        this.garantiaFija = garantiaFija;
    }

    public BigDecimal getGarantiaFija() {
        return garantiaFija;
    }

    public void setGarantiaFija(BigDecimal garantiaFija) {
        this.garantiaFija = garantiaFija;
    }

    @Override
    public BigDecimal calcularGarantia() {
        return garantiaFija;
    }
}