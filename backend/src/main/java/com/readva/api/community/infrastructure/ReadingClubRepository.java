package com.readva.api.community.infrastructure;

import com.readva.api.community.domain.ReadingClub;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingClubRepository extends JpaRepository<ReadingClub, UUID> {
    Optional<ReadingClub> findByInviteCodeIgnoreCase(String inviteCode);
}
