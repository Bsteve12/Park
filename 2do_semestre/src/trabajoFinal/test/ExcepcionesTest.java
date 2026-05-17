package trabajoFinal.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import trabajoFinal.enums.EstadoEspacio;
import trabajoFinal.enums.TipoEspacio;
import trabajoFinal.enums.TipoVehiculo;
import trabajoFinal.modelo.Carro;
import trabajoFinal.modelo.EspacioParqueadero;
import trabajoFinal.modelo.Tarifa;
import trabajoFinal.servicio.Parqueadero;

import static org.junit.jupiter.api.Assertions.*;

public class ExcepcionesTest {

    private Parqueadero parqueadero;

    @BeforeEach
    public void setUp() {
        parqueadero = new Parqueadero("ParkUQ Test");
        parqueadero.agregarEspacio("C-01", TipoEspacio.CARRO);
        parqueadero.configurarTarifa(TipoVehiculo.CARRO, 3000.0, 0.0);
    }

    @Test
    public void registrarIngreso_placaDuplicada_debeLanzarExcepcion() throws Exception {
        parqueadero.registrarIngreso("AAA111", TipoVehiculo.CARRO, "Juan Pérez", "111");

        Exception excepcion = assertThrows(
                Exception.class,
                () -> parqueadero.registrarIngreso("AAA111", TipoVehiculo.CARRO, "Ana López", "222")
        );
        assertTrue(excepcion.getMessage().toLowerCase().contains("duplicada"));
    }

    @Test
    public void registrarIngreso_sinEspacios_debeLanzarExcepcion() throws Exception {
        // Llenar el único espacio disponible
        parqueadero.registrarIngreso("BBB222", TipoVehiculo.CARRO, "Luis Torres", "333");

        Exception excepcion = assertThrows(
                Exception.class,
                () -> parqueadero.registrarIngreso("CCC333", TipoVehiculo.CARRO, "María Gil", "444")
        );
        assertTrue(excepcion.getMessage().toLowerCase().contains("no hay espacio"));
    }

    @Test
    public void registrarSalida_placaNoExiste_debeLanzarExcepcion() {
        Exception excepcion = assertThrows(
                Exception.class,
                () -> parqueadero.registrarSalida("XYZ999")
        );
        assertTrue(excepcion.getMessage().toLowerCase().contains("no ingres"));
    }

    @Test
    public void excepcion_espacioFueraDeServicio_noPermiteIngreso() {
        // Poner el único espacio fuera de servicio
        parqueadero.deshabilitarEspacio("C-01");

        assertThrows(
                Exception.class,
                () -> parqueadero.registrarIngreso("DDD444", TipoVehiculo.CARRO, "Rosa Mora", "555")
        );
    }
}
