package com.readva.api.community.infrastructure;

import com.readva.api.community.domain.ReadingClubMember;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingClubMemberRepository extends JpaRepository<ReadingClubMember, UUID> {
    List<ReadingClubMember> findAllByReader_IdOrderByJoinedAtDesc(UUID readerId);

    long countByReader_Id(UUID readerId);

    List<ReadingClubMember> findAllByClub_IdOrderByJoinedAtAsc(UUID clubId);

    Optional<ReadingClubMember> findByClub_IdAndReader_Id(UUID clubId, UUID readerId);
}
