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
 * Tests the decision coverage cases in ISO2-2026-GrupoA05-Testing-P3.pdf, Table 12 (DC01-DC11).
 */
@DisplayName("IrrigationController - decision coverage suite of the P3 test design (Table 12)")
class IrrigationControllerDecisionCoverageTest {

    private final IrrigationController controller = new IrrigationController();

    @Test
    @DisplayName("DC01: evaluate(null) is rejected (D4 = T)")
    void rejectsNullReading() {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(null),
                "DC01");

        assertEquals("reading must not be null", exception.getMessage(), "DC01");
    }

    @ParameterizedTest(name = "{0}: action code")
    @CsvSource({
            "DC02, 20.0, 0.0, 09:00, false, false, DRAIN",
            "DC03, 5.0, 22.0, 14:00, false, false, CRIT",
            "DC04, 45.0, 22.0, 14:00, false, false, POSTPONE",
            "DC05, 20.0, 22.0, 09:00, true, false, SKIP",
            // rainForecastedWithin24Hours = true on purpose: the controller ignores that flag and still returns HEAVY
            "DC06, 20.0, 22.0, 20:00, false, true, HEAVY",
            "DC07, 45.0, 22.0, 09:00, false, false, LIGHT",
            "DC08, 80.0, 22.0, 09:00, false, false, IDLE"
    })
    void evaluatesDecisionCoverageReadings(
            String id,
            double moisture,
            double temperature,
            String time,
            boolean imminentRain,
            boolean rain24h,
            String expectedActionCode) {
        SensorReading reading = new SensorReading(
                moisture, temperature, rain24h, imminentRain, LocalTime.parse(time));

        assertEquals(expectedActionCode, controller.evaluate(reading).getActionCode(), id);
    }

    @ParameterizedTest(name = "{0}: rejects invalid reading")
    @CsvSource({
            "DC09, -0.01, 22.0, 09:00, soilMoisturePercentage",
            "DC10, 20.0, 60.01, 09:00, ambientTemperatureCelsius",
            "DC11, 20.0, 22.0, null, timeOfDay"
    })
    void rejectsInvalidReadings(
            String id,
            String moisture,
            String temperature,
            String time,
            String expectedMessagePrefix) {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> new SensorReading(
                        Double.parseDouble(moisture),
                        Double.parseDouble(temperature),
                        false,
                        false,
                        "null".equals(time) ? null : LocalTime.parse(time)),
                id);

        assertTrue(exception.getMessage().startsWith(expectedMessagePrefix), id);
    }
}
