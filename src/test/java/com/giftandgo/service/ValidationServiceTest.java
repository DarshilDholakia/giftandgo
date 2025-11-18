package com.giftandgo.service;

import com.giftandgo.model.EntryRecord;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock
    private Validator validator;

    @Mock
    private com.giftandgo.config.FileProcessingConfig fileProcessingConfig;

    @InjectMocks
    private ValidationService validationService;

    private EntryRecord validRecord;

    @BeforeEach
    void setUp() {
        validRecord = new EntryRecord(
                "18148426-89e1-11ee-b9d1-0242ac120002",
                "1X1D14",
                "John Smith",
                "Likes Apricots",
                "Rides A Bike",
                6.2,
                12.1
        );
    }

    @Test
    void testValidate_ValidRecords_ReturnsEmptyList() {
        // Given
        List<EntryRecord> records = List.of(validRecord);
        when(fileProcessingConfig.isSkipValidation()).thenReturn(false);
        when(validator.validate(any(EntryRecord.class))).thenReturn(Collections.emptySet());

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(validator, times(1)).validate(validRecord);
    }

    @Test
    void testValidate_InvalidRecords_ReturnsErrorMessages() {
        // Given
        List<EntryRecord> records = List.of(validRecord);
        when(fileProcessingConfig.isSkipValidation()).thenReturn(false);

        ConstraintViolation<EntryRecord> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation.getPropertyPath().toString()).thenReturn("name");
        when(violation.getMessage()).thenReturn("Name cannot be blank");

        Set<ConstraintViolation<EntryRecord>> violations = Set.of(violation);
        when(validator.validate(any(EntryRecord.class))).thenReturn(violations);

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("Record 1"));
        assertTrue(result.get(0).contains("name"));
        assertTrue(result.get(0).contains("Name cannot be blank"));
    }

    @Test
    void testValidate_MultipleInvalidRecords_ReturnsAllErrorMessages() {
        // Given
        EntryRecord record2 = new EntryRecord(
                "uuid2", "id2", "", "likes2", "transport2", 5.0, 10.0
        );
        List<EntryRecord> records = List.of(validRecord, record2);
        when(fileProcessingConfig.isSkipValidation()).thenReturn(false);

        ConstraintViolation<EntryRecord> violation1 = mock(ConstraintViolation.class);
        when(violation1.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation1.getPropertyPath().toString()).thenReturn("name");
        when(violation1.getMessage()).thenReturn("Name cannot be blank");

        ConstraintViolation<EntryRecord> violation2 = mock(ConstraintViolation.class);
        when(violation2.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation2.getPropertyPath().toString()).thenReturn("topSpeed");
        when(violation2.getMessage()).thenReturn("Top speed must be non-negative");

        when(validator.validate(validRecord)).thenReturn(Collections.emptySet());
        when(validator.validate(record2)).thenReturn(Set.of(violation1, violation2));

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(validator, times(1)).validate(validRecord);
        verify(validator, times(1)).validate(record2);
    }

    @Test
    void testValidate_SkipValidationEnabled_ReturnsEmptyList() {
        // Given
        List<EntryRecord> records = List.of(validRecord);
        when(fileProcessingConfig.isSkipValidation()).thenReturn(true);

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(validator, never()).validate(any(EntryRecord.class));
    }

    @Test
    void testValidate_EmptyList_ReturnsEmptyList() {
        // Given
        List<EntryRecord> records = Collections.emptyList();
        when(fileProcessingConfig.isSkipValidation()).thenReturn(false);

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(validator, never()).validate(any(EntryRecord.class));
    }

    @Test
    void testValidate_NullFields_ReturnsValidationErrors() {
        // Given
        EntryRecord invalidRecord = new EntryRecord();
        invalidRecord.setUuid("uuid");
        invalidRecord.setId("id");
        // name, likes, transport are null
        invalidRecord.setAvgSpeed(-5.0); // negative speed
        invalidRecord.setTopSpeed(null); // null speed

        List<EntryRecord> records = List.of(invalidRecord);
        when(fileProcessingConfig.isSkipValidation()).thenReturn(false);

        ConstraintViolation<EntryRecord> violation1 = mock(ConstraintViolation.class);
        when(violation1.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation1.getPropertyPath().toString()).thenReturn("name");
        when(violation1.getMessage()).thenReturn("Name cannot be blank");

        ConstraintViolation<EntryRecord> violation2 = mock(ConstraintViolation.class);
        when(violation2.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation2.getPropertyPath().toString()).thenReturn("avgSpeed");
        when(violation2.getMessage()).thenReturn("Average speed must be non-negative");

        when(validator.validate(invalidRecord)).thenReturn(Set.of(violation1, violation2));

        // When
        List<String> result = validationService.validate(records);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }
}

