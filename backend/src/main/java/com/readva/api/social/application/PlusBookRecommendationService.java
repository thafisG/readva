package com.readva.api.social.application;

import com.readva.api.billing.application.SubscriptionAccessService;
import com.readva.api.shared.domain.ForbiddenException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PlusBookRecommendationService {
    private final SocialService socialService;
    private final SubscriptionAccessService subscriptionAccessService;

    public PlusBookRecommendationService(
            SocialService socialService,
            SubscriptionAccessService subscriptionAccessService) {
        this.socialService = socialService;
        this.subscriptionAccessService = subscriptionAccessService;
    }

    public List<WeeklyBookRecommendation> weekly(UUID readerId, int limit) {
        if (!subscriptionAccessService.hasPlusAccess(readerId)) {
            throw new ForbiddenException("As recomendações da semana fazem parte do Readva Plus.");
        }

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);
        Map<BookKey, List<SocialView.Post>> recentBooks = socialService
                .followedReadersWeeklyFeed(readerId, weekStart, today).stream()
                .collect(Collectors.groupingBy(post -> new BookKey(
                        post.bookTitle().trim().toLowerCase(Locale.ROOT),
                        post.bookAuthor().trim().toLowerCase(Locale.ROOT))));

        return recentBooks.entrySet().stream()
                .map(entry -> toRecommendation(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(WeeklyBookRecommendation::readersThisWeek).reversed()
                        .thenComparing(Comparator.comparingLong(WeeklyBookRecommendation::likes).reversed())
                        .thenComparing(WeeklyBookRecommendation::title))
                .limit(limit)
                .toList();
    }

    private WeeklyBookRecommendation toRecommendation(BookKey key, List<SocialView.Post> posts) {
        SocialView.Post sample = posts.getFirst();
        long readers = posts.stream().map(SocialView.Post::authorId).distinct().count();
        long likes = posts.stream().mapToLong(SocialView.Post::likes).sum();
        return new WeeklyBookRecommendation(sample.bookTitle(), sample.bookAuthor(), readers, likes);
    }

    private record BookKey(String title, String author) {}

    public record WeeklyBookRecommendation(
            String title, String author, long readersThisWeek, long likes) {}
}
