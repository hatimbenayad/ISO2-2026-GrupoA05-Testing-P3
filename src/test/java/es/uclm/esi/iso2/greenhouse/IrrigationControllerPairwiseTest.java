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
 * Tests the pairwise cases in ISO2-2026-GrupoA05-Testing-P3.pdf, Table 9 and section 7.4.
 */
@DisplayName("IrrigationController - pairwise suite of the P3 test design (Table 9 and section 7.4)")
class IrrigationControllerPairwiseTest {

    private final IrrigationController controller = new IrrigationController();

    @ParameterizedTest(name = "{0}: action code")
    @CsvSource({
            "PA01, 5.0, 22.0, 09:00, false, false, HEAVY",
            "PA02, 5.0, 0.0, 14:00, true, true, DRAIN",
            "PA03, 5.0, 22.0, 20:00, true, false, SKIP",
            "PA04, 20.0, 0.0, 09:00, false, true, DRAIN",
            "PA05, 20.0, 22.0, 14:00, false, false, POSTPONE",
            "PA06, 20.0, 0.0, 20:00, true, true, DRAIN",
            "PA07, 45.0, 22.0, 09:00, true, true, SKIP",
            "PA08, 45.0, 0.0, 14:00, false, false, DRAIN",
            "PA09, 45.0, 22.0, 20:00, false, false, LIGHT",
            "PA10, 80.0, 22.0, 09:00, true, true, SKIP",
            "PA11, 80.0, 0.0, 14:00, false, false, DRAIN",
            "PA12, 80.0, 22.0, 20:00, true, true, SKIP"
    })
    void evaluatesPairwiseReadings(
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
            "PA13, -0.01, 22.0, 09:00, soilMoisturePercentage",
            "PA14, 100.01, 22.0, 09:00, soilMoisturePercentage",
            "PA15, NaN, 22.0, 09:00, soilMoisturePercentage",
            "PA16, 20.0, -40.01, 09:00, ambientTemperatureCelsius",
            "PA17, 20.0, 60.01, 09:00, ambientTemperatureCelsius",
            "PA18, 20.0, NaN, 09:00, ambientTemperatureCelsius",
            "PA19, 20.0, 22.0, null, timeOfDay"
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

    @Test
    @DisplayName("PA20: evaluate(null) is rejected")
    void rejectsNullReading() {
        InvalidSensorReadingException exception = assertThrows(
                InvalidSensorReadingException.class,
                () -> controller.evaluate(null),
                "PA20");

        assertEquals("reading must not be null", exception.getMessage(), "PA20");
    }
}
