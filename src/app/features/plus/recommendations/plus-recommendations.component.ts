import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../dashboard/services/auth.service';
import { BookCatalogService } from '../../dashboard/services/book-catalog.service';
import { BookService } from '../../dashboard/services/book.service';
import { RecommendationService } from '../../dashboard/services/recommendation.service';
import { SubscriptionApiService } from '../../profile/services/subscription-api.service';
import { SocialApiService } from '../../social/services/social-api.service';
import type { WeeklyBookRecommendation } from '../../social/models/social.model';
import { PlusGateDialogComponent } from '../plus-gate-dialog.component';

interface RecommendationCard extends WeeklyBookRecommendation {
  coverUrl: string;
  source: 'community' | 'personalized';
  reason?: string;
}

@Component({
  selector: 'app-plus-recommendations',
  standalone: true,
  imports: [PlusGateDialogComponent, RouterLink],
  templateUrl: './plus-recommendations.component.html',
  styleUrl: './plus-recommendations.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PlusRecommendationsComponent {
  private readonly auth = inject(AuthService);
  private readonly subscriptionApi = inject(SubscriptionApiService);
  private readonly socialApi = inject(SocialApiService);
  private readonly bookCatalog = inject(BookCatalogService);
  private readonly bookService = inject(BookService);
  private readonly recommendationService = inject(RecommendationService);
  readonly recommendations = signal<RecommendationCard[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly visibleCount = signal(6);
  readonly gateOpen = signal(false);
  readonly gateReason = signal('');

  constructor() {
    void this.load();
  }

  async load(): Promise<void> {
    const readerId = this.auth.currentUser()?.id;
    if (!readerId) {
      this.loading.set(false);
      this.error.set('Entre na sua conta para ver suas recomendações.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    this.recommendations.set([]);
    this.visibleCount.set(6);
    try {
      const access = await this.subscriptionApi.getAccess(readerId);
      if (!access.premium) {
        this.openGate('As recomendações da semana são um espaço exclusivo do Readva Plus.');
        return;
      }
      const following = await firstValueFrom(this.socialApi.following(readerId));
      if (following.length > 0) {
        const sharedBooks = await firstValueFrom(
          this.socialApi.weeklyRecommendations(readerId, 100),
        );
        if (sharedBooks.length > 0) {
          this.recommendations.set(
            sharedBooks.map((book) => ({
              ...book,
              coverUrl: this.bookCatalog.generateCoverFallback(book.title, book.author),
              source: 'community' as const,
            })),
          );
        } else {
          await this.loadPersonalizedRecommendations();
        }
      } else {
        await this.loadPersonalizedRecommendations();
      }
      this.visibleCount.set(Math.min(6, this.recommendations().length));
    } catch (error) {
      if (this.isForbidden(error)) {
        this.openGate('As recomendações da semana são um espaço exclusivo do Readva Plus.');
      } else {
        this.error.set('Não foi possível carregar as recomendações. Tente novamente.');
      }
    } finally {
      this.loading.set(false);
    }
  }

  private async loadPersonalizedRecommendations(): Promise<void> {
    const catalog = await firstValueFrom(this.bookCatalog.getBooks());
    const activities = this.bookService.myActivities();
    const suggestions = this.recommendationService.recommend(
      catalog,
      activities.map((activity) => ({
        category: activity.bookCategory || activity.category,
        completed: activity.completed,
        progress: activity.progress,
        totalPages: activity.totalPages,
        likes: activity.likes,
      })),
      this.bookService.myBooks().map((book) => book.title),
      100,
    );
    const strongestMatch = suggestions[0]?.matchPercentage ?? 0;
    const relevantSuggestions =
      strongestMatch > 0
        ? suggestions.filter((book) => (book.matchPercentage ?? 0) >= strongestMatch * 0.5)
        : suggestions;
    const pool = relevantSuggestions.length > 0 ? relevantSuggestions : suggestions;
    this.recommendations.set(
      this.shuffle(pool).map((book) => ({
        title: book.title,
        author: book.author,
        readersThisWeek: 0,
        likes: 0,
        coverUrl: book.coverUrl,
        source: 'personalized',
        reason: book.explanation,
      })),
    );
  }

  private shuffle<T>(items: readonly T[]): T[] {
    const shuffled = [...items];
    for (let index = shuffled.length - 1; index > 0; index--) {
      const swapIndex = Math.floor(Math.random() * (index + 1));
      [shuffled[index], shuffled[swapIndex]] = [shuffled[swapIndex], shuffled[index]];
    }
    return shuffled;
  }

  showMore(): void {
    this.visibleCount.update((count) => Math.min(count + 6, this.recommendations().length));
  }

  closeGate(): void {
    this.gateOpen.set(false);
  }

  private openGate(reason: string): void {
    this.gateReason.set(reason);
    this.gateOpen.set(true);
  }

  private isForbidden(error: unknown): boolean {
    return typeof error === 'object' && error !== null && 'status' in error && error.status === 403;
  }
}
