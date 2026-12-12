package com.tdm.tdm2.service;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataMaskingServiceTest {
    private DataMaskingService maskingService;

    @BeforeEach
    void setUp(){
        maskingService = new DataMaskingService();
    }

    @Test
    void maskSsn_shouldMaskFirstFiveDigitsAndKeepLastFour(){
        // Arrange
        String rawSsn = "912-45-6789";

        // Act
        String masked = maskingService.maskSsn(rawSsn);

        // Assert
        assertEquals("***-**-6789", masked);
    }

    @Test
    void maskSsn_whenNullOrTooShort_shouldReturnDefaultMask(){
        assertEquals("***-**-****", maskingService.maskSsn(null));
        assertEquals("***-**-****", maskingService.maskSsn("12"));
    }

    @Test
    void maskAccountNumber_shouldMaskAllExceptLastFourDigits(){
        // Arrange
        String rawAccount = "809603956054";

        // Act
        String masked = maskingService.maskAccountNumber(rawAccount);

        // Assert
        assertEquals("********6054", masked);
    }

    @Test
    void maskAccountNumber_whenNullOrShort_shouldReturnFourStars(){
        assertEquals("****", maskingService.maskAccountNumber(null));
        assertEquals("****", maskingService.maskAccountNumber("1234"));
    }
}
