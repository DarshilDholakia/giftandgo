package com.giftandgo.service;

import com.giftandgo.exception.FileParsingException;
import com.giftandgo.model.EntryRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileParserServiceTest {

    private FileParserService fileParserService;

    @BeforeEach
    void setUp() {
        fileParserService = new FileParserService();
    }

    @Test
    void testParse_ValidContent_ReturnsListOfEntryRecords() {
        // Given
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1\n" +
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5";

        // When
        List<EntryRecord> result = fileParserService.parse(content);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Smith", result.get(0).getName());
        assertEquals("Rides A Bike", result.get(0).getTransport());
        assertEquals(12.1, result.get(0).getTopSpeed());
        assertEquals("Mike Smith", result.get(1).getName());
        assertEquals("Drives an SUV", result.get(1).getTransport());
        assertEquals(95.5, result.get(1).getTopSpeed());
    }

    @Test
    void testParse_SingleRecord_ReturnsSingleEntryRecord() {
        // Given
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";

        // When
        List<EntryRecord> result = fileParserService.parse(content);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());
    }

    @Test
    void testParse_EmptyContent_ThrowsFileParsingException() {
        // Given
        String content = "";

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertEquals("File content is empty", exception.getMessage());
    }

    @Test
    void testParse_NullContent_ThrowsFileParsingException() {
        // Given
        String content = null;

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertEquals("File content is empty", exception.getMessage());
    }

    @Test
    void testParse_WhitespaceOnlyContent_ThrowsFileParsingException() {
        // Given
        String content = "   \n\t  ";

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertEquals("File content is empty", exception.getMessage());
    }

    @Test
    void testParse_InvalidFieldCount_ThrowsFileParsingException() {
        // Given
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike";

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertTrue(exception.getMessage().contains("Error parsing line 1"));
        assertTrue(exception.getMessage().contains("Expected 7 fields"));
    }

    @Test
    void testParse_InvalidNumberFormat_ThrowsFileParsingException() {
        // Given
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|invalid|12.1";

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertTrue(exception.getMessage().contains("Error parsing line 1"));
        assertTrue(exception.getMessage().contains("Invalid number format"));
    }

    @Test
    void testParse_EmptyLines_IgnoresEmptyLines() {
        // Given
        String content = "\n18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1\n\n";

        // When
        List<EntryRecord> result = fileParserService.parse(content);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());
    }

    @Test
    void testParse_MultipleRecordsWithEmptyLines_ProcessesOnlyValidLines() {
        // Given
        String content = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1\n" +
                "\n" +
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5\n" +
                "\n";

        // When
        List<EntryRecord> result = fileParserService.parse(content);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testParse_AllEmptyLines_ThrowsFileParsingException() {
        // Given
        String content = "\n\n\n";

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileParserService.parse(content);
        });

        assertEquals("File content is empty", exception.getMessage());
    }

    @Test
    void testParse_WhitespaceInFields_TrimsWhitespace() {
        // Given
        String content = "  18148426-89e1-11ee-b9d1-0242ac120002  |  1X1D14  |  John Smith  |  Likes Apricots  |  Rides A Bike  |  6.2  |  12.1  ";

        // When
        List<EntryRecord> result = fileParserService.parse(content);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());
        assertEquals("1X1D14", result.get(0).getId());
    }
}

