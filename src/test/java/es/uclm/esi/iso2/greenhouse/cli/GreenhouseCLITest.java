package es.uclm.esi.iso2.greenhouse.cli;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.greenhouse.IrrigationMode;

/**
 * Tests the CLI cases in ISO2-2026-GrupoA05-Testing-P3.pdf, Table 13, and the end-of-input defect in Section 10.3.1.
 */
@DisplayName("GreenhouseCLI - test design suite (Table 13 and Section 10.3.1)")
class GreenhouseCLITest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private PrintStream originalErr;
    private ByteArrayOutputStream outContent;
    private ByteArrayOutputStream errContent;

    @BeforeEach
    void setUpStreams() throws Exception {
        originalIn = System.in;
        originalOut = System.out;
        originalErr = System.err;
        outContent = new ByteArrayOutputStream();
        errContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(errContent, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    @DisplayName("CL1: valid input prints the heavy watering recommendation")
    void validInputPrintsHeavyRecommendation() throws Exception {
        runCli("20", "22", "true", "false", "09:00");

        assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Recommendation: HEAVY"), "CL1");
        assertTrue(
                outContent.toString(StandardCharsets.UTF_8)
                        .contains(IrrigationMode.HEAVY_WATERING.getDescription()),
                "CL1");
        assertTrue(errContent.toString(StandardCharsets.UTF_8).isEmpty(), "CL1");
    }

    @Test
    @DisplayName("CL2: non-numeric sensor input prints a validation error")
    void nonNumericInputPrintsValidationError() throws Exception {
        runCli("abc");

        assertTrue(
                errContent.toString(StandardCharsets.UTF_8)
                        .contains("Invalid sensor input: Enter a numeric value."),
                "CL2");
    }

    @Test
    @DisplayName("CL3: invalid boolean input prints a validation error")
    void invalidBooleanPrintsValidationError() throws Exception {
        runCli("20", "22", "yes");

        assertTrue(
                errContent.toString(StandardCharsets.UTF_8)
                        .contains("Invalid sensor input: Enter true or false."),
                "CL3");
    }

    @Test
    @DisplayName("CL4: invalid time input prints a validation error")
    void invalidTimePrintsValidationError() throws Exception {
        runCli("20", "22", "false", "false", "9:00");

        assertTrue(
                errContent.toString(StandardCharsets.UTF_8)
                        .contains("Invalid sensor input: Enter time in HH:mm format."),
                "CL4");
    }

    @Test
    @DisplayName("CL5: out-of-range moisture input prints a validation error")
    void outOfRangeMoisturePrintsValidationError() throws Exception {
        runCli("150", "22", "false", "false", "09:00");

        assertTrue(
                errContent.toString(StandardCharsets.UTF_8)
                        .contains("Invalid sensor input: soilMoisturePercentage must be finite and in [0.0, 100.0]: 150.0"),
                "CL5");
    }

    @Test
    @DisplayName("EOF1: end-of-input currently propagates NoSuchElementException")
    void endOfInputPropagatesNoSuchElementException() {
        // Known defect: Scanner.nextLine throws NoSuchElementException, which main does not catch because it only
        // catches IllegalArgumentException, so the program ends with a stack trace instead of the "Invalid sensor
        // input" message.
        assertThrows(NoSuchElementException.class, () -> runCli("20"), "EOF1");
    }

    private void runCli(String... lines) throws Exception {
        String input = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        GreenhouseCLI.main(new String[0]);
    }
}
