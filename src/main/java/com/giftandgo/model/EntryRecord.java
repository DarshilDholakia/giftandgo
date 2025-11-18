package com.giftandgo.model;

import com.giftandgo.exception.FileParsingException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a single record from EntryFile.txt.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntryRecord {

    @NotBlank(message = "UUID cannot be blank")
    private String uuid;

    @NotBlank(message = "ID cannot be blank")
    private String id;

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotBlank(message = "Likes cannot be blank")
    private String likes;

    @NotBlank(message = "Transport cannot be blank")
    private String transport;

    @NotNull(message = "Average speed cannot be null")
    @PositiveOrZero(message = "Average speed must be non-negative")
    private Double avgSpeed;

    @NotNull(message = "Top speed cannot be null")
    @PositiveOrZero(message = "Top speed must be non-negative")
    private Double topSpeed;

    /**
     * Factory method to create EntryRecord from a pipe-delimited line.
     */
    public static EntryRecord fromString(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new FileParsingException("Line cannot be null or empty");
        }

        String[] parts = line.split("\\|");
        if (parts.length != 7) {
            throw new FileParsingException(
                String.format("Expected 7 fields, got %d. Line: %s", parts.length, line)
            );
        }

        try {
            return new EntryRecord(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                Double.valueOf(parts[5].trim()),
                Double.valueOf(parts[6].trim())
            );
        } catch (NumberFormatException e) {
            throw new FileParsingException(
                String.format("Invalid number format in line: %s", line), e
            );
        }
    }

}

