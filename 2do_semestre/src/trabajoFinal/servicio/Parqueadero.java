package trabajoFinal.servicio;

import trabajoFinal.enums.EstadoEspacio;
import trabajoFinal.enums.EstadoVehiculo;
import trabajoFinal.enums.TipoEspacio;
import trabajoFinal.enums.TipoVehiculo;
import trabajoFinal.modelo.Bicicleta;
import trabajoFinal.modelo.Carro;
import trabajoFinal.modelo.EspacioParqueadero;
import trabajoFinal.modelo.Moto;
import trabajoFinal.modelo.RegistroSalida;
import trabajoFinal.modelo.Tarifa;
import trabajoFinal.modelo.Usuario;
import trabajoFinal.modelo.Administrativo;
import trabajoFinal.modelo.Docente;
import trabajoFinal.modelo.Estudiante;
import trabajoFinal.modelo.Visitante;
import trabajoFinal.modelo.UsuarioSistema;
import trabajoFinal.modelo.Vehiculo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class Parqueadero {

    private String nombre;
    private ArrayList<EspacioParqueadero> espacios;
    private ArrayList<Vehiculo> vehiculos;
    private ArrayList<Usuario> usuarios;
    private ArrayList<Tarifa> tarifas;

    // Colecciones paralelas necesarias para UI / Login
    private ArrayList<RegistroSalida> historialDia;
    private ArrayList<UsuarioSistema> usuariosSistema;

    public Parqueadero(String nombre) {
        this.nombre = nombre;
        this.espacios = new ArrayList<>();
        this.vehiculos = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.tarifas = new ArrayList<>();
        this.historialDia = new ArrayList<>();
        this.usuariosSistema = new ArrayList<>();
    }

    public void registrarIngreso(String placa, TipoVehiculo tipo, String conductor, String id) throws Exception {
        // Validación 1: Placa duplicada
        for (Vehiculo v : vehiculos) {
            if (v.getPlaca().equalsIgnoreCase(placa) && v.getEstado() == EstadoVehiculo.DENTRO) {
                throw new Exception("Error: Registro de placas duplicadas activas dentro del parqueadero.");
            }
        }

        // Validación 2: Espacio disponible
        TipoEspacio tipoEspacio = TipoEspacio.valueOf(tipo.name());
        EspacioParqueadero espacio = buscarEspacioDisponible(tipoEspacio);
        if (espacio == null) {
            throw new Exception("Error: Ingresar vehículo cuando no hay espacios disponibles.");
        }

        Vehiculo vehiculo;
        LocalDateTime ahora = LocalDateTime.now();
        if (tipo == TipoVehiculo.MOTO) {
            vehiculo = new Moto(placa, conductor, id, ahora, espacio.getCodigo(), 0);
        } else if (tipo == TipoVehiculo.BICICLETA) {
            vehiculo = new Bicicleta(placa, conductor, id, ahora, espacio.getCodigo());
        } else {
            vehiculo = new Carro(placa, conductor, id, ahora, espacio.getCodigo());
        }

        espacio.setEstado(EstadoEspacio.OCUPADO);
        espacio.setVehiculoAsignado(vehiculo);
        vehiculos.add(vehiculo);
    }

    public double registrarSalida(String placa) throws Exception {
        // Validación 3: Vehículo no existe o no está dentro
        Vehiculo vehiculo = buscarVehiculo(placa);
        if (vehiculo == null || vehiculo.getEstado() != EstadoVehiculo.DENTRO) {
            throw new Exception("Error: Intentar registrar salida de un vehículo que no ingresó.");
        }

        double horas = calcularHoras(vehiculo.getHoraIngreso());

        boolean tieneDescuento = false;
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(vehiculo.getIdentificacionConductor())) {
                tieneDescuento = u.tieneDescuento();
                break;
            }
        }

        Tarifa tarifaAplicar = null;
        for (Tarifa t : tarifas) {
            if (t.getTipoVehiculo() == vehiculo.getTipoVehiculo()) {
                tarifaAplicar = t;
                break;
            }
        }

        if (tarifaAplicar == null) {
            tarifaAplicar = new Tarifa(vehiculo.getTipoVehiculo(), 0, 0); // fallback
        }

        double total = tarifaAplicar.calcularValor(horas, tieneDescuento);

        // Actualizar estados
        for (EspacioParqueadero e : espacios) {
            if (e.getCodigo().equalsIgnoreCase(vehiculo.getEspacioAsignado())) {
                e.setEstado(EstadoEspacio.DISPONIBLE);
                e.setVehiculoAsignado(null);
                break;
            }
        }
        vehiculo.setEstado(EstadoVehiculo.SALIO);

        // Registrar en historial para la UI
        historialDia.add(new RegistroSalida(vehiculo, vehiculo.getHoraIngreso(), LocalDateTime.now(), 
            (long)(horas * 60), tarifaAplicar.getValorPorHora() * horas, tarifaAplicar.getDescuento(), total));

        return total;
    }

    public void consultarVehiculosDentro() {
        for (Vehiculo v : vehiculos) {
            if (v.getEstado() == EstadoVehiculo.DENTRO) {
                System.out.println(v.getPlaca() + " - " + v.getTipoVehiculo());
            }
        }
    }

    public void consultarEspaciosDisponibles() {
        for (EspacioParqueadero e : espacios) {
            if (e.estaDisponible()) {
                System.out.println("Espacio: " + e.getCodigo() + " - Tipo: " + e.getTipoEspacio());
            }
        }
    }

    public void generarReporte() {
        System.out.println("=== Reporte de Parqueadero ===");
        System.out.println("Vehículos históricos: " + historialDia.size());
    }

    public void agregarEspacio(String codigo, TipoEspacio tipo) {
        espacios.add(new EspacioParqueadero(codigo, tipo));
    }

    public void deshabilitarEspacio(String codigo) {
        for (EspacioParqueadero e : espacios) {
            if (e.getCodigo().equalsIgnoreCase(codigo)) {
                e.setEstado(EstadoEspacio.FUERA_DE_SERVICIO);
            }
        }
    }

    public void configurarTarifa(TipoVehiculo tipo, double valor, double descuento) {
        for (Tarifa t : tarifas) {
            if (t.getTipoVehiculo() == tipo) {
                tarifas.remove(t);
                break;
            }
        }
        tarifas.add(new Tarifa(tipo, valor, descuento));
    }

    public void registrarUsuario(String nombre, String id, String tipo) {
        Usuario nuevoUsuario = null;
        if ("Estudiante".equalsIgnoreCase(tipo)) {
            nuevoUsuario = new Estudiante(nombre, id);
        } else if ("Docente".equalsIgnoreCase(tipo)) {
            nuevoUsuario = new Docente(nombre, id);
        } else if ("Administrativo".equalsIgnoreCase(tipo)) {
            nuevoUsuario = new Administrativo(nombre, id);
        } else {
            nuevoUsuario = new Visitante(nombre, id);
        }
        usuarios.add(nuevoUsuario);
    }

    private EspacioParqueadero buscarEspacioDisponible(TipoEspacio tipo) {
        for (EspacioParqueadero e : espacios) {
            if (e.getTipoEspacio() == tipo && e.estaDisponible()) {
                return e;
            }
        }
        return null;
    }

    private Vehiculo buscarVehiculo(String placa) {
        for (Vehiculo v : vehiculos) {
            if (v.getPlaca().equalsIgnoreCase(placa)) {
                return v;
            }
        }
        return null;
    }

    private double calcularHoras(LocalDateTime horaIngreso) {
        long minutos = ChronoUnit.MINUTES.between(horaIngreso, LocalDateTime.now());
        if (minutos == 0) return 1.0; 
        return minutos / 60.0;
    }

    // GETTERS PARA UI Y AUTH

    public String getNombre() {
        return nombre;
    }

    public ArrayList<EspacioParqueadero> getEspacios() {
        return espacios;
    }

    public ArrayList<Vehiculo> getVehiculos() {
        return vehiculos;
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public ArrayList<Tarifa> getTarifas() {
        return tarifas;
    }

    public ArrayList<RegistroSalida> getHistorialDia() {
        return historialDia;
    }

    public ArrayList<UsuarioSistema> getUsuariosSistema() {
        return usuariosSistema;
    }

    public void agregarUsuarioSistema(UsuarioSistema us) {
        usuariosSistema.add(us);
    }

    public UsuarioSistema autenticarUsuarioSistema(String user, String pass) {
        for (UsuarioSistema u : usuariosSistema) {
            if (u.autenticar(user, pass)) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<Vehiculo> consultarVehiculosActivos() {
        ArrayList<Vehiculo> activos = new ArrayList<>();
        for (Vehiculo v : vehiculos) {
            if (v.getEstado() == EstadoVehiculo.DENTRO) {
                activos.add(v);
            }
        }
        return activos;
    }

    public ArrayList<EspacioParqueadero> obtenerEspaciosDisponiblesList() {
        ArrayList<EspacioParqueadero> disponibles = new ArrayList<>();
        for (EspacioParqueadero e : espacios) {
            if (e.estaDisponible()) {
                disponibles.add(e);
            }
        }
        return disponibles;
    }
}
