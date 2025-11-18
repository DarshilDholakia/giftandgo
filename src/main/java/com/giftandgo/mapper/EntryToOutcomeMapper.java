package com.giftandgo.mapper;

import com.giftandgo.model.EntryRecord;
import com.giftandgo.model.OutcomeRecord;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for transforming EntryRecord to OutcomeRecord.
 */
@Mapper(componentModel = "spring")
public interface EntryToOutcomeMapper {

    /**
     * Maps a single EntryRecord to OutcomeRecord.
     * Extracts only Name, Transport, and Top Speed as required.
     *
     * @param entryRecord The entry record to map
     * @return The outcome record
     */
    OutcomeRecord toOutcomeRecord(EntryRecord entryRecord);

    /**
     * Maps a list of EntryRecord objects to OutcomeRecord objects.
     *
     * @param entryRecords List of EntryRecord objects
     * @return List of OutcomeRecord objects
     */
    List<OutcomeRecord> toOutcomeRecords(List<EntryRecord> entryRecords);
}

