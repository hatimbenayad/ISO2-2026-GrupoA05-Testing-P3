package es.uclm.esi.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests the SensorReading.equals cases in ISO2-2026-GrupoA05-Testing-P3.pdf, Tables 13 and 18.
 */
@DisplayName("SensorReading - equals suite of the P3 test design (Tables 13 and 18)")
class SensorReadingTest {

    @Test
    @DisplayName("EQ01: a reading equals itself")
    void equalsSameReference() {
        SensorReading base = new SensorReading(20.0, 22.0, false, false, LocalTime.of(9, 0));

        assertTrue(base.equals(base), "EQ01");
    }

    @Test
    @DisplayName("EQ02: a reading is not equal to an object of another type")
    void equalsDifferentType() {
        SensorReading base = new SensorReading(20.0, 22.0, false, false, LocalTime.of(9, 0));

        assertFalse(base.equals("text"), "EQ02");
    }

    @Test
    @DisplayName("EQ04: readings with the same five values are equal and have the same hashCode")
    void equalsSameValuesAndHashCode() {
        SensorReading base = new SensorReading(20.0, 22.0, false, false, LocalTime.of(9, 0));
        SensorReading other = new SensorReading(20.0, 22.0, false, false, LocalTime.of(9, 0));

        assertTrue(base.equals(other), "EQ04");
        assertEquals(base.hashCode(), other.hashCode(), "EQ04");
    }

    @ParameterizedTest(name = "{0}: equals detects a difference in one field")
    @CsvSource({
            "EQ05, 25.0, 22.0, false, false, 09:00",
            "EQ06, 20.0, 23.0, false, false, 09:00",
            // Differs only in rainForecastedWithin24Hours, which IrrigationController.evaluate ignores (PDF, Question 3).
            "EQ07, 20.0, 22.0, true, false, 09:00",
            "EQ08, 20.0, 22.0, false, true, 09:00",
            "EQ09, 20.0, 22.0, false, false, 09:01"
    })
    void equalsDetectsDifferenceInEachField(
            String id,
            double moisture,
            double temperature,
            boolean rainForecastedWithin24Hours,
            boolean imminentRainForecasted,
            String time) {
        SensorReading base = new SensorReading(20.0, 22.0, false, false, LocalTime.of(9, 0));
        SensorReading other = new SensorReading(
                moisture,
                temperature,
                rainForecastedWithin24Hours,
                imminentRainForecasted,
                LocalTime.parse(time));

        assertFalse(base.equals(other), id);
    }
}
