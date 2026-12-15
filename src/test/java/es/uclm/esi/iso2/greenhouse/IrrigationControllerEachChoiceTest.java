package es.uclm.esi.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests the Each Choice suites of ISO2-2026-GrupoA05-Testing-P3.pdf, section 6 (Table 5 and Table 6).
 */
@DisplayName("IrrigationController - Each Choice suites of the P3 test design (Tables 5 and 6)")
class IrrigationControllerEachChoiceTest {

    private final IrrigationController controller = new IrrigationController();

    @ParameterizedTest(name = "{0}: action code and irrigation mode")
    // EV05 is already implemented in IrrigationControllerTest
    @CsvSource({
            "EC01, 5.0, 22.0, 14:00, false, false, CRIT, CRITICAL_WATERING",
            "EC02, 20.0, 22.0, 09:00, false, true, HEAVY, HEAVY_WATERING",
            "EC03, 45.0, 22.0, 20:00, true, false, SKIP, DO_NOT_WATER",
            "EC04, 80.0, 0.0, 09:00, false, true, DRAIN, EMERGENCY_DRAINAGE",
            "EV01, 0.0, 22.0, 12:00, false, false, CRIT, CRITICAL_WATERING",
            "EV02, 5.0, 5.0, 14:00, true, true, CRIT, CRITICAL_WATERING",
            "EV03, 9.99, 60.0, 16:00, false, true, CRIT, CRITICAL_WATERING",
            "EV04, 10.0, 22.0, 16:01, false, false, HEAVY, HEAVY_WATERING",
            "EV06, 29.99, 5.0, 09:00, true, true, SKIP, DO_NOT_WATER",
            "EV07, 30.0, 60.0, 11:59, false, false, LIGHT, LIGHT_WATERING",
            "EV08, 45.0, 0.0, 20:00, false, true, DRAIN, EMERGENCY_DRAINAGE",
            "EV09, 59.99, 22.0, 23:59, false, false, LIGHT, LIGHT_WATERING",
            "EV10, 60.0, 5.0, 09:00, false, true, IDLE, STANDBY",
            "EV11, 80.0, 4.99, 14:00, true, false, DRAIN, EMERGENCY_DRAINAGE",
            "EV12, 100.0, 60.0, 14:00, true, true, POSTPONE, POSTPONED_SOLAR_RADIATION"
    })
    void evaluatesValidReadings(
            String id,
            double moisture,
            double temperature,
            String time,
            boolean imminentRain,
            boolean rain24h,
            String expectedActionCode,
            IrrigationMode expectedMode) {
        IrrigationMode actual = controller.evaluate(
                new SensorReading(moisture, temperature, rain24h, imminentRain, LocalTime.parse(time)));

        assertEquals(expectedActionCode, actual.getActionCode(), id);
        assertEquals(expectedMode, actual, id);
    }

    @ParameterizedTest(name = "{0}: rejects invalid sensor values")
    @CsvSource({
            "EC05, -0.01, 22.0, 09:00, soilMoisturePercentage",
            "EC06, 100.01, 22.0, 09:00, soilMoisturePercentage",
            "EC07, NaN, 22.0, 09:00, soilMoisturePercentage",
            "EC08, 20.0, -40.01, 09:00, ambientTemperatureCelsius",
            "EC09, 20.0, 60.01, 09:00, ambientTemperatureCelsius",
            "EC10, 20.0, NaN, 09:00, ambientTemperatureCelsius",
            "EV13, -0.01, 22.0, 09:00, soilMoisturePercentage",
            "EV14, 100.01, 22.0, 09:00, soilMoisturePercentage",
            "EV15, NaN, 22.0, 09:00, soilMoisturePercentage",
            "EV16, Infinity, 22.0, 09:00, soilMoisturePercentage",
            "EV17, 20.0, -40.01, 09:00, ambientTemperatureCelsius",
            "EV18, 20.0, 60.01, 09:00, ambientTemperatureCelsius",
            "EV19, 20.0, NaN, 09:00, ambientTemperatureCelsius",
            "EV20, 20.0, -Infinity, 09:00, ambientTemperatureCelsius"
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

    @ParameterizedTest(name = "{0}: rejects null timeOfDay")
    @ValueSource(strings = {"EC11", "EV21"})
    void rejectsNullTimeOfDay(String id) {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(new SensorReading(20.0, 22.0, false, false, null)),
                id);

        assertEquals("timeOfDay must not be null", exception.getMessage(), id);
    }

    @ParameterizedTest(name = "{0}: rejects null reading")
    @ValueSource(strings = {"EC12", "EV22"})
    void rejectsNullReading(String id) {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(null),
                id);

        assertEquals("reading must not be null", exception.getMessage(), id);
    }
}
