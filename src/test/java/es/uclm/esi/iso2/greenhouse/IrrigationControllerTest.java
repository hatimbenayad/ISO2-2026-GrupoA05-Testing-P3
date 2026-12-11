package es.uclm.esi.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests the cases in ISO2-2026-GrupoA05-Testing-P3.pdf, Tables 16 and 6.
 */
@DisplayName("IrrigationController - MC/DC suite of the P3 test design (Table 16) + EV05")
class IrrigationControllerTest {

    private final IrrigationController controller = new IrrigationController();

    @ParameterizedTest(name = "{0}: action code and irrigation mode")
    @CsvSource({
            "MC02, 10.0, 4.99, 11:59, false, DRAIN, EMERGENCY_DRAINAGE",
            "MC03, 29.99, 5.0, 11:59, false, HEAVY, HEAVY_WATERING",
            "MC04, 10.0, 5.0, 12:00, false, POSTPONE, POSTPONED_SOLAR_RADIATION",
            "MC05, 10.0, 5.0, 16:01, false, HEAVY, HEAVY_WATERING",
            "MC06, 9.99, 5.0, 16:00, false, CRIT, CRITICAL_WATERING",
            "MC07, 100.0, 5.0, 11:59, true, SKIP, DO_NOT_WATER",
            "MC08, 30.0, 5.0, 11:59, false, LIGHT, LIGHT_WATERING",
            "MC09, 60.0, 5.0, 11:59, false, IDLE, STANDBY",
            "EV05, 20.0, -40.0, 00:00, true, DRAIN, EMERGENCY_DRAINAGE"
    })
    void evaluatesValidReadings(
            String id,
            double moisture,
            double temperature,
            String time,
            boolean imminentRain,
            String expectedActionCode,
            IrrigationMode expectedMode) {
        IrrigationMode actual = controller.evaluate(
                new SensorReading(moisture, temperature, false, imminentRain, LocalTime.parse(time)));

        assertEquals(expectedActionCode, actual.getActionCode(), id);
        assertEquals(expectedMode, actual, id);
    }

    @ParameterizedTest(name = "{0}: rejects invalid sensor values")
    @CsvSource({
            "MC10, NaN, 5.0, 11:59, soilMoisturePercentage",
            "MC11, -0.01, 5.0, 11:59, soilMoisturePercentage",
            "MC12, 100.01, 5.0, 11:59, soilMoisturePercentage",
            "MC13, 29.99, NaN, 11:59, ambientTemperatureCelsius",
            "MC14, 29.99, -40.01, 11:59, ambientTemperatureCelsius",
            "MC15, 29.99, 60.01, 11:59, ambientTemperatureCelsius"
    })
    void rejectsInvalidReadings(
            String id,
            String moisture,
            String temperature,
            String time,
            String expectedMessagePrefix) {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(new SensorReading(
                        Double.parseDouble(moisture),
                        Double.parseDouble(temperature),
                        false,
                        false,
                        LocalTime.parse(time))),
                id);

        assertTrue(exception.getMessage().startsWith(expectedMessagePrefix), id);
    }

    @Test
    @DisplayName("MC16: null timeOfDay is rejected")
    void rejectsNullTimeOfDay() {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(new SensorReading(29.99, 5.0, false, false, null)));

        assertEquals("timeOfDay must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("MC01: evaluate(null) is rejected")
    void rejectsNullReading() {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(null));

        assertEquals("reading must not be null", exception.getMessage());
    }
}
