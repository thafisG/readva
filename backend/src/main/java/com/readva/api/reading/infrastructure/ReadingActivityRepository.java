package com.readva.api.reading.infrastructure;

import com.readva.api.reading.domain.ReadingActivity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingActivityRepository extends JpaRepository<ReadingActivity, UUID> {
    List<ReadingActivity> findAllByReader_IdOrderByOccurredOnDescCreatedAtDesc(UUID readerId);
    Optional<ReadingActivity> findByReader_IdAndClientId(UUID readerId, String clientId);
    Optional<ReadingActivity> findByReader_IdInAndClientId(List<UUID> readerIds, String clientId);
    List<ReadingActivity> findTop100ByReader_IdInAndSharedToFeedTrueOrderByCreatedAtDesc(List<UUID> readerIds);
    List<ReadingActivity> findTop500ByReader_IdInAndSharedToFeedTrueAndOccurredOnBetweenOrderByCreatedAtDesc(
            List<UUID> readerIds, LocalDate from, LocalDate to);
}
