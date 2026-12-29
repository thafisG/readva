import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type { SocialPost, SocialUser, WeeklyBookRecommendation } from '../models/social.model';

@Injectable({ providedIn: 'root' })
export class SocialApiService {
  private readonly http = inject(HttpClient);

  search(readerId: string, username: string): Observable<SocialUser[]> {
    return this.http.get<SocialUser[]>(`${this.base(readerId)}/users`, {
      params: { query: username },
    });
  }
  following(readerId: string): Observable<SocialUser[]> {
    return this.http.get<SocialUser[]>(`${this.base(readerId)}/following`);
  }
  feed(readerId: string): Observable<SocialPost[]> {
    return this.http.get<SocialPost[]>(`${this.base(readerId)}/feed`);
  }
  weeklyRecommendations(readerId: string, limit = 30): Observable<WeeklyBookRecommendation[]> {
    return this.http.get<WeeklyBookRecommendation[]>(`${this.base(readerId)}/recommended-books`, {
      params: { limit },
    });
  }
  follow(readerId: string, targetId: string): Observable<SocialUser> {
    return this.http.post<SocialUser>(
      `${this.base(readerId)}/following/${encodeURIComponent(targetId)}`,
      {},
    );
  }
  unfollow(readerId: string, targetId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.base(readerId)}/following/${encodeURIComponent(targetId)}`,
    );
  }
  share(readerId: string, activityId: string, shared: boolean, caption = ''): Observable<void> {
    return this.http.put<void>(
      `${this.base(readerId)}/activities/${encodeURIComponent(activityId)}/sharing`,
      { shared, caption },
    );
  }
  toggleLike(readerId: string, activityId: string): Observable<SocialPost> {
    return this.http.post<SocialPost>(
      `${this.base(readerId)}/activities/${encodeURIComponent(activityId)}/likes`,
      {},
    );
  }
  comment(readerId: string, activityId: string, content: string): Observable<SocialPost> {
    return this.http.post<SocialPost>(
      `${this.base(readerId)}/activities/${encodeURIComponent(activityId)}/comments`,
      { content },
    );
  }
  private base(readerId: string): string {
    return `/api/readers/${encodeURIComponent(readerId)}/social`;
  }
}
