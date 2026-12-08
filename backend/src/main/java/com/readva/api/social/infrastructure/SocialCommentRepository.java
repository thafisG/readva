package com.readva.api.social.infrastructure;

import com.readva.api.social.domain.SocialComment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialCommentRepository extends JpaRepository<SocialComment, UUID> {
    List<SocialComment> findTop20ByActivity_IdOrderByCreatedAtAsc(UUID activityId);
}
