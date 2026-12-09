import { Injectable, inject } from '@angular/core';
import type { ReadingActivity } from '../models/activity.model';
import type { Book, BookSearchResult } from '../models/book.model';
import type { UserSession } from '../models/user.model';
import { STORAGE_KEYS } from '../storage/storage.keys';
import { StorageService } from '../storage/storage.service';

export interface GuestReadingCapture {
  id: string;
  bookId: string;
  book: BookSearchResult;
  pagesRead: number;
  minutesRead: number;
  createdAt: string;
}

const GUEST_READINGS_KEY = '@readva:guest-reading-captures';

@Injectable({ providedIn: 'root' })
export class GuestReadingService {
  private readonly storage = inject(StorageService);

  captures(): GuestReadingCapture[] {
    const captures = this.storage.read<unknown>(GUEST_READINGS_KEY, []);
    return Array.isArray(captures) ? captures.filter(this.isCapture) : [];
  }

  save(capture: GuestReadingCapture): void {
    this.storage.write(GUEST_READINGS_KEY, [...this.captures(), capture]);
  }

  claimFor(user: UserSession): number {
    if (!user.id || !user.email) return 0;
    const captures = this.captures();
    if (captures.length === 0) return 0;

    const email = user.email.trim().toLowerCase();
    const history = this.storage.readUser<Book[]>(STORAGE_KEYS.history, email, []);
    const currentBooks = this.storage.readUser<Book[]>(STORAGE_KEYS.books, email, []);
    const activities = this.storage.readUser<ReadingActivity[]>(STORAGE_KEYS.activities, email, []);
    const booksById = new Map(history.map((book) => [book.id, book]));
    const currentById = new Map(currentBooks.map((book) => [book.id, book]));
    const activitiesById = new Map(activities.map((activity) => [activity.id, activity]));

    for (const capture of captures) {
      const previousBook = booksById.get(capture.bookId);
      const now = capture.createdAt;
      const totalPages = Math.max(
        1,
        capture.book.totalPages,
        previousBook?.totalPages ?? 0,
        capture.pagesRead,
      );
      const currentPage = Math.min(
        totalPages,
        (previousBook?.currentPage ?? 0) + capture.pagesRead,
      );
      const book: Book = {
        id: capture.bookId,
        title: capture.book.title,
        author: capture.book.author,
        coverUrl: capture.book.coverUrl,
        category: capture.book.category || 'Ficção',
        totalPages,
        currentPage,
        status: 'reading',
        createdAt: previousBook?.createdAt ?? now,
        updatedAt: now,
      };
      const activity: ReadingActivity = {
        id: capture.id,
        userId: email,
        userName: user.name,
        userAvatar: user.avatar,
        actionType: 'progress',
        bookTitle: book.title,
        bookAuthor: book.author,
        bookId: book.id,
        bookCategory: book.category,
        detail: this.activityDetail(capture.pagesRead, capture.minutesRead),
        occurredOn: this.localDateKey(now),
        createdAt: now,
        updatedAt: now,
        timestamp: now,
        likes: 0,
        commentsCount: 0,
        hasLiked: false,
        comment: '',
        pagesRead: capture.pagesRead,
        minutesRead: capture.minutesRead,
        isOwner: true,
        sharedToFeed: false,
      };

      booksById.set(book.id, book);
      currentById.set(book.id, book);
      activitiesById.set(activity.id, activity);
    }

    this.storage.writeUser(STORAGE_KEYS.history, email, [...booksById.values()]);
    this.storage.writeUser(STORAGE_KEYS.books, email, [...currentById.values()]);
    this.storage.writeUser(STORAGE_KEYS.activities, email, [...activitiesById.values()]);
    this.storage.remove(GUEST_READINGS_KEY);
    return captures.length;
  }

  private readonly isCapture = (value: unknown): value is GuestReadingCapture => {
    if (typeof value !== 'object' || value === null) return false;
    const candidate = value as Record<string, unknown>;
    const book = candidate['book'] as Record<string, unknown> | null;
    return (
      typeof candidate['id'] === 'string' &&
      typeof candidate['bookId'] === 'string' &&
      typeof candidate['createdAt'] === 'string' &&
      typeof candidate['pagesRead'] === 'number' &&
      typeof candidate['minutesRead'] === 'number' &&
      typeof book?.['title'] === 'string' &&
      typeof book?.['author'] === 'string' &&
      typeof book?.['coverUrl'] === 'string' &&
      typeof book?.['category'] === 'string' &&
      typeof book?.['totalPages'] === 'number'
    );
  };

  private activityDetail(pagesRead: number, minutesRead: number): string {
    const details = [
      pagesRead > 0 ? `${pagesRead} ${pagesRead === 1 ? 'página' : 'páginas'}` : '',
      minutesRead > 0 ? `${minutesRead} min de leitura` : '',
    ].filter(Boolean);
    return details.join(' · ');
  }

  private localDateKey(value: string): string {
    const date = new Date(value);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
