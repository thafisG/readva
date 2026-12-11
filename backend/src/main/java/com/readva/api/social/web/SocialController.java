package com.readva.api.social.web;

import com.readva.api.auth.application.ReaderAccessService;
import com.readva.api.social.application.SocialService;
import com.readva.api.social.application.SocialView;
import com.readva.api.social.application.PlusBookRecommendationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readers/{readerId}/social")
public class SocialController {
    private final ReaderAccessService access;
    private final SocialService social;
    private final PlusBookRecommendationService recommendations;
    public SocialController(ReaderAccessService access, SocialService social,
            PlusBookRecommendationService recommendations) {
        this.access = access; this.social = social; this.recommendations = recommendations;
    }

    @GetMapping("/users")
    public List<SocialView.User> search(@PathVariable UUID readerId, @RequestParam(defaultValue = "") @Size(max = 30) String query, Authentication auth) {
        access.requireOwner(readerId, auth); return social.search(readerId, query);
    }
    @GetMapping("/following")
    public List<SocialView.User> following(@PathVariable UUID readerId, Authentication auth) {
        access.requireOwner(readerId, auth); return social.following(readerId);
    }
    @PostMapping("/following/{targetId}")
    public SocialView.User follow(@PathVariable UUID readerId, @PathVariable UUID targetId, Authentication auth) {
        access.requireOwner(readerId, auth); return social.follow(readerId, targetId);
    }
    @DeleteMapping("/following/{targetId}")
    public void unfollow(@PathVariable UUID readerId, @PathVariable UUID targetId, Authentication auth) {
        access.requireOwner(readerId, auth); social.unfollow(readerId, targetId);
    }
    @GetMapping("/feed")
    public List<SocialView.Post> feed(@PathVariable UUID readerId, Authentication auth) {
        access.requireOwner(readerId, auth); return social.feed(readerId);
    }
    @GetMapping("/recommended-books")
    public List<PlusBookRecommendationService.WeeklyBookRecommendation> recommendations(
            @PathVariable UUID readerId,
            @RequestParam(defaultValue = "30") @Min(1) @Max(100) int limit,
            Authentication auth) {
        access.requireOwner(readerId, auth);
        return recommendations.weekly(readerId, limit);
    }
    @PutMapping("/activities/{activityId}/sharing")
    public void share(@PathVariable UUID readerId, @PathVariable @Size(max = 160) String activityId,
            @Valid @RequestBody ShareReadingRequest request, Authentication auth) {
        access.requireOwner(readerId, auth); social.setSharing(readerId, activityId, request.shared(), request.caption());
    }
    @PostMapping("/activities/{activityId}/likes")
    public SocialView.Post like(@PathVariable UUID readerId, @PathVariable @Size(max = 160) String activityId, Authentication auth) {
        access.requireOwner(readerId, auth); return social.toggleLike(readerId, activityId);
    }
    @PostMapping("/activities/{activityId}/comments")
    public SocialView.Post comment(@PathVariable UUID readerId, @PathVariable @Size(max = 160) String activityId,
            @Valid @RequestBody SocialCommentRequest request, Authentication auth) {
        access.requireOwner(readerId, auth); return social.comment(readerId, activityId, request.content());
    }
}
