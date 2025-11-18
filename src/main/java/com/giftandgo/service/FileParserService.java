package com.giftandgo.service;

import com.giftandgo.exception.FileParsingException;
import com.giftandgo.model.EntryRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FileParserService {

    /**
     * Parses the file content into a list of EntryRecord objects.
     *
     * @param content The raw file content as a string
     * @return List of EntryRecord objects
     * @throws FileParsingException If the file format is invalid
     */
    public List<EntryRecord> parse(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new FileParsingException("File content is empty");
        }

        String[] lines = content.trim().split("\\n");
        List<EntryRecord> records = new ArrayList<>();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }

            try {
                EntryRecord record = EntryRecord.fromString(line);
                records.add(record);
            } catch (FileParsingException e) {
                throw new FileParsingException(
                    String.format("Error parsing line %d: %s", i + 1, e.getMessage()), e
                );
            }
        }

        if (records.isEmpty()) {
            throw new FileParsingException("No valid records found in file");
        }

        return records;
    }
}

