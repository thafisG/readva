package com.readva.api.community.infrastructure;

import com.readva.api.community.domain.ReadingClubMessage;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingClubMessageRepository extends JpaRepository<ReadingClubMessage, UUID> {
    List<ReadingClubMessage> findTop100ByClub_IdAndPageNumberLessThanEqualOrderByCreatedAtDesc(
            UUID clubId, int pageNumber);
}
