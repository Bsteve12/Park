package trabajoFinal.modelo;

import trabajoFinal.enums.EstadoVehiculo;
import trabajoFinal.enums.TipoVehiculo;
import java.time.LocalDateTime;

public abstract class Vehiculo {

    private String placa;
    private String nombreConductor;
    private String identificacionConductor;
    private LocalDateTime horaIngreso;
    private String espacioAsignado;
    private EstadoVehiculo estado;

    public Vehiculo(String placa, String nombreConductor, String identificacionConductor, LocalDateTime horaIngreso, String espacioAsignado) {
        this.placa = placa.toUpperCase();
        this.nombreConductor = nombreConductor;
        this.identificacionConductor = identificacionConductor;
        this.horaIngreso = horaIngreso;
        this.espacioAsignado = espacioAsignado;
        this.estado = EstadoVehiculo.DENTRO;
    }

    public abstract TipoVehiculo getTipoVehiculo();

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa.toUpperCase();
    }

    public String getNombreConductor() {
        return nombreConductor;
    }

    public void setNombreConductor(String nombreConductor) {
        this.nombreConductor = nombreConductor;
    }

    public String getIdentificacionConductor() {
        return identificacionConductor;
    }

    public void setIdentificacionConductor(String identificacionConductor) {
        this.identificacionConductor = identificacionConductor;
    }

    public LocalDateTime getHoraIngreso() {
        return horaIngreso;
    }

    public void setHoraIngreso(LocalDateTime horaIngreso) {
        this.horaIngreso = horaIngreso;
    }

    public String getEspacioAsignado() {
        return espacioAsignado;
    }

    public void setEspacioAsignado(String espacioAsignado) {
        this.espacioAsignado = espacioAsignado;
    }

    public EstadoVehiculo getEstado() {
        return estado;
    }

    public void setEstado(EstadoVehiculo estado) {
        this.estado = estado;
    }

    // Método de soporte para la UI
    public String getTipoDescripcion() {
        return getTipoVehiculo().name();
    }
}
