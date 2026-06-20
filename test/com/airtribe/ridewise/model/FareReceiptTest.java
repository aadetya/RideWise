package com.airtribe.ridewise.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class FareReceiptTest {
    @Test
    void storesImmutableReceiptValues() {
        LocalDateTime generatedAt = LocalDateTime.of(2026, 6, 19, 10, 30);
        FareReceipt receipt = new FareReceipt(" RIDE-1 ", 150.75, generatedAt);

        assertEquals("RIDE-1", receipt.getRideId());
        assertEquals(150.75, receipt.getAmount());
        assertEquals(generatedAt, receipt.getGeneratedAt());
    }

    @Test
    void validatesConstructorInputs() {
        LocalDateTime now = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () -> new FareReceipt("", 10, now));
        assertThrows(IllegalArgumentException.class, () -> new FareReceipt("RIDE-1", -1, now));
        assertThrows(IllegalArgumentException.class, () -> new FareReceipt("RIDE-1", Double.NaN, now));
        assertThrows(NullPointerException.class, () -> new FareReceipt("RIDE-1", 10, null));
    }

    @Test
    void toStringShowsReadableAmountAndTime() {
        FareReceipt receipt = new FareReceipt("RIDE-1", 10, LocalDateTime.of(2026, 6, 19, 10, 30));

        assertTrue(receipt.toString().contains("RIDE-1"));
        assertTrue(receipt.toString().contains("10.00"));
        assertTrue(receipt.toString().contains("2026-06-19 10:30:00"));
    }
}
