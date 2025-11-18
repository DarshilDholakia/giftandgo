package com.giftandgo.service;

import com.giftandgo.exception.ValidationException;
import com.giftandgo.mapper.EntryToOutcomeMapper;
import com.giftandgo.model.EntryRecord;
import com.giftandgo.model.OutcomeRecord;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates the file processing workflow.
 */
@Service
public class FileProcessingService {

    private final FileParserService fileParserService;
    private final EntryToOutcomeMapper entryToOutcomeMapper;
    private final ValidationService validationService;

    public FileProcessingService(
            FileParserService fileParserService,
            EntryToOutcomeMapper entryToOutcomeMapper,
            ValidationService validationService) {
        this.fileParserService = fileParserService;
        this.entryToOutcomeMapper = entryToOutcomeMapper;
        this.validationService = validationService;
    }

    /**
     * Processes the file content through the complete pipeline:
     * 1. Parse the file
     * 2. Validate the records (if feature flag allows)
     * 3. Map to outcome format
     *
     * @param fileContent The raw file content
     * @return List of OutcomeRecord objects
     * @throws FileParsingException If parsing fails
     * @throws ValidationException If validation fails
     */
    public List<OutcomeRecord> processFile(String fileContent) {
        // Step 1: Parse
        List<EntryRecord> entryRecords = fileParserService.parse(fileContent);

        // Step 2: Validate
        List<String> validationErrors = validationService.validate(entryRecords);
        if (!validationErrors.isEmpty()) {
            throw new ValidationException(
                "Validation failed: " + String.join("; ", validationErrors)
            );
        }

        // Step 3: Map
        return entryToOutcomeMapper.toOutcomeRecords(entryRecords);
    }
}

