package trabajoFinal.modelo;

import trabajoFinal.enums.TipoVehiculo;

public class Tarifa {

    private TipoVehiculo tipoVehiculo;
    private double valorPorHora;
    private double descuento;

    public Tarifa(TipoVehiculo tipoVehiculo, double valorPorHora, double descuento) {
        this.tipoVehiculo = tipoVehiculo;
        this.valorPorHora = valorPorHora;
        this.descuento = descuento;
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public double getValorPorHora() {
        return valorPorHora;
    }

    public double getDescuento() {
        return descuento;
    }

    public double calcularValor(double horas, boolean tieneDescuento) {
        double subtotal = horas * valorPorHora;
        if (tieneDescuento) {
            return subtotal * (1 - descuento);
        }
        return subtotal;
    }
}
