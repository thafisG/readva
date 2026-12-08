import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type { CreateReadingClub, ReadingClub } from '../models/reading-club.model';

@Injectable({ providedIn: 'root' })
export class ReadingClubApiService {
  private readonly http = inject(HttpClient);

  list(readerId: string): Observable<ReadingClub[]> {
    return this.http.get<ReadingClub[]>(this.collectionUrl(readerId));
  }

  create(readerId: string, request: CreateReadingClub): Observable<ReadingClub> {
    return this.http.post<ReadingClub>(this.collectionUrl(readerId), request);
  }

  join(readerId: string, inviteCode: string): Observable<ReadingClub> {
    return this.http.post<ReadingClub>(`${this.collectionUrl(readerId)}/join`, { inviteCode });
  }

  updateProgress(
    readerId: string,
    clubId: string,
    currentPage: number,
    shareProgress: boolean,
  ): Observable<ReadingClub> {
    return this.http.put<ReadingClub>(`${this.clubUrl(readerId, clubId)}/progress`, {
      currentPage,
      shareProgress,
    });
  }

  postMessage(
    readerId: string,
    clubId: string,
    pageNumber: number,
    content: string,
  ): Observable<ReadingClub> {
    return this.http.post<ReadingClub>(`${this.clubUrl(readerId, clubId)}/messages`, {
      pageNumber,
      content,
    });
  }

  leave(readerId: string, clubId: string): Observable<void> {
    return this.http.delete<void>(`${this.clubUrl(readerId, clubId)}/membership`);
  }

  close(readerId: string, clubId: string): Observable<void> {
    return this.http.delete<void>(this.clubUrl(readerId, clubId));
  }

  private collectionUrl(readerId: string): string {
    return `/api/readers/${encodeURIComponent(readerId)}/clubs`;
  }

  private clubUrl(readerId: string, clubId: string): string {
    return `${this.collectionUrl(readerId)}/${encodeURIComponent(clubId)}`;
  }
}
