package com.giftandgo.service;

import com.giftandgo.model.EntryRecord;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Service responsible for validating EntryRecord objects.
 */
@Service
public class ValidationService {

    private final Validator validator;
    private final com.giftandgo.config.FileProcessingConfig fileProcessingConfig;

    public ValidationService(Validator validator, com.giftandgo.config.FileProcessingConfig fileProcessingConfig) {
        this.validator = validator;
        this.fileProcessingConfig = fileProcessingConfig;
    }

    /**
     * Validates a list of EntryRecord objects.
     *
     * @param entryRecords List of EntryRecord objects to validate
     * @return List of validation error messages (empty if all valid or validation skipped)
     */
    public List<String> validate(List<EntryRecord> entryRecords) {
        if (fileProcessingConfig.isSkipValidation()) {
            return new ArrayList<>();
        }

        List<String> errors = new ArrayList<>();

        for (int i = 0; i < entryRecords.size(); i++) {
            EntryRecord record = entryRecords.get(i);
            Set<ConstraintViolation<EntryRecord>> violations = validator.validate(record);

            for (ConstraintViolation<EntryRecord> violation : violations) {
                errors.add(String.format(
                    "Record %d: %s - %s",
                    i + 1,
                    violation.getPropertyPath(),
                    violation.getMessage()
                ));
            }
        }

        return errors;
    }
}

