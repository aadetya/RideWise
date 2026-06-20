package com.airtribe.ridewise;

import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class MainConsoleTest {
    @Test
    void consoleFlowHandlesInvalidInputNoDriverCompletionAndRideHistory() {
        String input = String.join("\n",
                "abc",
                "1",
                "x",
                "2",
                "1",
                "",
                "Aadi",
                "bad",
                "0",
                "0",
                "4",
                "RIDER-1",
                "3",
                "2",
                "Driver A",
                "1",
                "1",
                "plane",
                "CAR",
                "4",
                "RIDER-1",
                "5",
                "5",
                "RIDE-2",
                "3",
                "6",
                "5",
                "RIDE-1",
                "99",
                "7",
                "");
        ByteArrayInputStream testInput = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        System.setIn(testInput);
        System.setOut(new PrintStream(testOutput, true, StandardCharsets.UTF_8));
        try {
            assertTimeout(Duration.ofSeconds(3), () -> Main.main(new String[0]));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        String output = testOutput.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Please enter a whole number."));
        assertTrue(output.contains("Please enter a non-empty value."));
        assertTrue(output.contains("Please enter a valid number."));
        assertTrue(output.contains("Please enter BIKE, AUTO, or CAR."));
        assertTrue(output.contains("No available driver could be assigned to ride RIDE-1."));
        assertTrue(output.contains("Ride completed."));
        assertTrue(output.contains("amount=195.00"));
        assertTrue(output.contains("status CANCELLED"));
        assertTrue(output.contains("Please choose a menu option from 1 to 7."));
    }
}
