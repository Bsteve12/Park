package trabajoFinal.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import trabajoFinal.enums.TipoEspacio;
import trabajoFinal.enums.TipoVehiculo;
import trabajoFinal.modelo.Carro;
import trabajoFinal.modelo.Tarifa;
import trabajoFinal.servicio.Parqueadero;

import static org.junit.jupiter.api.Assertions.*;

public class ParqueaderoTest {

    private Parqueadero parqueadero;

    @BeforeEach
    public void setUp() {
        parqueadero = new Parqueadero("Test Park");
        parqueadero.agregarEspacio("C-01", TipoEspacio.CARRO);
        parqueadero.configurarTarifa(TipoVehiculo.CARRO, 3000, 0.2); // 20% descuento
        parqueadero.registrarUsuario("Juan", "123", "Estudiante");
    }

    @Test
    public void testIngresoSinEspacioLanzaExcepcion() {
        assertDoesNotThrow(() -> {
            parqueadero.registrarIngreso("AAA-111", TipoVehiculo.CARRO, "Piloto", "000");
        });

        Exception exception = assertThrows(Exception.class, () -> {
            parqueadero.registrarIngreso("BBB-222", TipoVehiculo.CARRO, "Otro", "999");
        });

        assertTrue(exception.getMessage().contains("no hay espacios disponibles"));
    }

    @Test
    public void testIngresoPlacaDuplicadaLanzaExcepcion() {
        parqueadero.agregarEspacio("C-02", TipoEspacio.CARRO);

        assertDoesNotThrow(() -> {
            parqueadero.registrarIngreso("AAA-111", TipoVehiculo.CARRO, "Piloto", "000");
        });

        Exception exception = assertThrows(Exception.class, () -> {
            parqueadero.registrarIngreso("AAA-111", TipoVehiculo.CARRO, "Otro", "999");
        });

        assertTrue(exception.getMessage().contains("placas duplicadas activas"));
    }

    @Test
    public void testSalidaSinIngresoLanzaExcepcion() {
        Exception exception = assertThrows(Exception.class, () -> {
            parqueadero.registrarSalida("ZZZ-999");
        });

        assertTrue(exception.getMessage().contains("vehículo que no ingresó"));
    }

    @Test
    public void testCalculoTarifaConDescuento() throws Exception {
        parqueadero.registrarIngreso("AAA-111", TipoVehiculo.CARRO, "Juan", "123");
        
        double total = parqueadero.registrarSalida("AAA-111");
        assertEquals(2400.0, total, 0.01);
    }
}
