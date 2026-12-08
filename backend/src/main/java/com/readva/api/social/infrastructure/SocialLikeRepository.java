package com.readva.api.social.infrastructure;

import com.readva.api.social.domain.SocialLike;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialLikeRepository extends JpaRepository<SocialLike, UUID> {
    long countByActivity_Id(UUID activityId);
    boolean existsByReader_IdAndActivity_Id(UUID readerId, UUID activityId);
    void deleteByReader_IdAndActivity_Id(UUID readerId, UUID activityId);
}
