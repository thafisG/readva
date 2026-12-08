package com.readva.api.social.infrastructure;

import com.readva.api.social.domain.SocialFollow;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialFollowRepository extends JpaRepository<SocialFollow, UUID> {
    List<SocialFollow> findAllByFollower_Id(UUID readerId);
    Optional<SocialFollow> findByFollower_IdAndFollowed_Id(UUID followerId, UUID followedId);
    long countByFollowed_Id(UUID readerId);
    long countByFollower_Id(UUID readerId);
}
