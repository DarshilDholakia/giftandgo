package com.giftandgo.service;

import com.giftandgo.exception.FileParsingException;
import com.giftandgo.exception.ValidationException;
import com.giftandgo.mapper.EntryToOutcomeMapper;
import com.giftandgo.model.EntryRecord;
import com.giftandgo.model.OutcomeRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileProcessingServiceTest {

    @Mock
    private FileParserService fileParserService;

    @Mock
    private EntryToOutcomeMapper entryToOutcomeMapper;

    @Mock
    private ValidationService validationService;

    @InjectMocks
    private FileProcessingService fileProcessingService;

    private String validFileContent;
    private List<EntryRecord> entryRecords;
    private List<OutcomeRecord> outcomeRecords;

    @BeforeEach
    void setUp() {
        validFileContent = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";

        EntryRecord entryRecord = new EntryRecord(
                "18148426-89e1-11ee-b9d1-0242ac120002",
                "1X1D14",
                "John Smith",
                "Likes Apricots",
                "Rides A Bike",
                6.2,
                12.1
        );
        entryRecords = List.of(entryRecord);

        OutcomeRecord outcomeRecord = new OutcomeRecord(
                "John Smith",
                "Rides A Bike",
                12.1
        );
        outcomeRecords = List.of(outcomeRecord);
    }

    @Test
    void testProcessFile_ValidContent_ReturnsOutcomeRecords() {
        // Given
        when(fileParserService.parse(validFileContent)).thenReturn(entryRecords);
        when(validationService.validate(entryRecords)).thenReturn(Collections.emptyList());
        when(entryToOutcomeMapper.toOutcomeRecords(entryRecords)).thenReturn(outcomeRecords);

        // When
        List<OutcomeRecord> result = fileProcessingService.processFile(validFileContent);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());
        assertEquals("Rides A Bike", result.get(0).getTransport());
        assertEquals(12.1, result.get(0).getTopSpeed());

        verify(fileParserService, times(1)).parse(validFileContent);
        verify(validationService, times(1)).validate(entryRecords);
        verify(entryToOutcomeMapper, times(1)).toOutcomeRecords(entryRecords);
    }

    @Test
    void testProcessFile_MultipleRecords_ReturnsAllOutcomeRecords() {
        // Given
        EntryRecord entry1 = new EntryRecord("uuid1", "id1", "John", "likes1", "transport1", 5.0, 10.0);
        EntryRecord entry2 = new EntryRecord("uuid2", "id2", "Jane", "likes2", "transport2", 8.0, 15.0);
        List<EntryRecord> entries = Arrays.asList(entry1, entry2);

        OutcomeRecord outcome1 = new OutcomeRecord("John", "transport1", 10.0);
        OutcomeRecord outcome2 = new OutcomeRecord("Jane", "transport2", 15.0);
        List<OutcomeRecord> outcomes = Arrays.asList(outcome1, outcome2);

        when(fileParserService.parse(validFileContent)).thenReturn(entries);
        when(validationService.validate(entries)).thenReturn(Collections.emptyList());
        when(entryToOutcomeMapper.toOutcomeRecords(entries)).thenReturn(outcomes);

        // When
        List<OutcomeRecord> result = fileProcessingService.processFile(validFileContent);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(validationService, times(1)).validate(entries);
        verify(entryToOutcomeMapper, times(1)).toOutcomeRecords(entries);
    }

    @Test
    void testProcessFile_ParsingFails_ThrowsFileParsingException() {
        // Given
        when(fileParserService.parse(validFileContent))
                .thenThrow(new FileParsingException("File content is empty"));

        // When/Then
        FileParsingException exception = assertThrows(FileParsingException.class, () -> {
            fileProcessingService.processFile(validFileContent);
        });

        assertEquals("File content is empty", exception.getMessage());
        verify(fileParserService, times(1)).parse(validFileContent);
        verify(validationService, never()).validate(any());
        verify(entryToOutcomeMapper, never()).toOutcomeRecords(any());
    }

    @Test
    void testProcessFile_ValidationFails_ThrowsValidationException() {
        // Given
        List<String> validationErrors = List.of(
                "Record 1: name - Name cannot be blank",
                "Record 1: topSpeed - Top speed must be non-negative"
        );

        when(fileParserService.parse(validFileContent)).thenReturn(entryRecords);
        when(validationService.validate(entryRecords)).thenReturn(validationErrors);

        // When/Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            fileProcessingService.processFile(validFileContent);
        });

        assertTrue(exception.getMessage().contains("Validation failed"));
        assertTrue(exception.getMessage().contains("Name cannot be blank"));
        assertTrue(exception.getMessage().contains("Top speed must be non-negative"));

        verify(fileParserService, times(1)).parse(validFileContent);
        verify(validationService, times(1)).validate(entryRecords);
        verify(entryToOutcomeMapper, never()).toOutcomeRecords(any());
    }

    @Test
    void testProcessFile_ValidationSkipped_StillMapsToOutcome() {
        // Given
        when(fileParserService.parse(validFileContent)).thenReturn(entryRecords);
        when(validationService.validate(entryRecords)).thenReturn(Collections.emptyList());
        when(entryToOutcomeMapper.toOutcomeRecords(entryRecords)).thenReturn(outcomeRecords);

        // When
        List<OutcomeRecord> result = fileProcessingService.processFile(validFileContent);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(validationService, times(1)).validate(entryRecords);
    }

    @Test
    void testProcessFile_ProcessingPipelineOrder_ExecutesInCorrectOrder() {
        // Given
        when(fileParserService.parse(validFileContent)).thenReturn(entryRecords);
        when(validationService.validate(entryRecords)).thenReturn(Collections.emptyList());
        when(entryToOutcomeMapper.toOutcomeRecords(entryRecords)).thenReturn(outcomeRecords);

        // When
        fileProcessingService.processFile(validFileContent);

        // Then - verify order of execution
        var inOrder = inOrder(fileParserService, validationService, entryToOutcomeMapper);
        inOrder.verify(fileParserService).parse(validFileContent);
        inOrder.verify(validationService).validate(entryRecords);
        inOrder.verify(entryToOutcomeMapper).toOutcomeRecords(entryRecords);
    }
}

