package com.giftandgo.controller;

import com.giftandgo.exception.FileParsingException;
import com.giftandgo.model.OutcomeRecord;
import com.giftandgo.service.FileProcessingService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for file processing operations.
 */
@RestController
@RequestMapping("/api/v1")
public class FileProcessorController {

    private final FileProcessingService fileProcessingService;

    public FileProcessorController(FileProcessingService fileProcessingService) {
        this.fileProcessingService = fileProcessingService;
    }

    /**
     * POST endpoint to process EntryFile.txt and return OutcomeFile.json.
     * Accepts file upload via multipart/form-data.
     *
     * @param file The uploaded file
     * @return JSON response containing the outcome records
     */
    @PostMapping(value = "/process", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> processFile(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileParsingException("File is required");
        }

        // Extract file content
        String fileContent;
        try {
            fileContent = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileParsingException("Failed to read file content", e);
        }

        // Process the file
        List<OutcomeRecord> outcomeRecords = fileProcessingService.processFile(fileContent);

        // Build response
        Map<String, Object> response = new HashMap<>();
        response.put("outcome", outcomeRecords);
        response.put("recordCount", outcomeRecords.size());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

}

