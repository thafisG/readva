package com.readva.api.social.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.readva.api.billing.application.SubscriptionAccessService;
import com.readva.api.shared.domain.ForbiddenException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlusBookRecommendationServiceTest {
    @Mock private SocialService socialService;
    @Mock private SubscriptionAccessService subscriptionAccessService;

    @Test
    void aggregatesBooksReadByFollowedReadersAndRanksSharedReading() {
        UUID readerId = UUID.randomUUID();
        UUID firstFriend = UUID.randomUUID();
        UUID secondFriend = UUID.randomUUID();
        when(subscriptionAccessService.hasPlusAccess(readerId)).thenReturn(true);
        when(socialService.followedReadersWeeklyFeed(org.mockito.ArgumentMatchers.eq(readerId),
                org.mockito.ArgumentMatchers.any(LocalDate.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class)))
                .thenReturn(List.of(
                        post(firstFriend, "Duna", "Frank Herbert", 2),
                        post(secondFriend, " duna ", "frank herbert", 1),
                        post(firstFriend, "O Hobbit", "J. R. R. Tolkien", 20)));

        List<PlusBookRecommendationService.WeeklyBookRecommendation> result =
                new PlusBookRecommendationService(socialService, subscriptionAccessService).weekly(readerId, 10);

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().title()).isEqualTo("Duna");
        assertThat(result.getFirst().readersThisWeek()).isEqualTo(2);
        assertThat(result.getFirst().likes()).isEqualTo(3);
        assertThat(result.get(1).title()).isEqualTo("O Hobbit");
    }

    @Test
    void blocksWeeklyRecommendationsForFreePlan() {
        UUID readerId = UUID.randomUUID();
        when(subscriptionAccessService.hasPlusAccess(readerId)).thenReturn(false);

        assertThatThrownBy(() -> new PlusBookRecommendationService(socialService, subscriptionAccessService)
                        .weekly(readerId, 10))
                .isInstanceOf(ForbiddenException.class);
    }

    private SocialView.Post post(UUID authorId, String title, String author, long likes) {
        return new SocialView.Post(UUID.randomUUID().toString(), authorId, "reader", "Reader", title,
                author, 10, 20, null, LocalDate.now(), java.time.Instant.now(), likes, false, List.of());
    }
}
