import { TestBed } from '@angular/core/testing';
import type { Book } from '../models/book.model';
import type { ReadingActivity } from '../models/activity.model';
import type { StoragePort } from '../storage/storage.port';
import { STORAGE_PORT } from '../storage/storage.port';
import { STORAGE_KEYS } from '../storage/storage.keys';
import { StorageService } from '../storage/storage.service';
import { GuestReadingService } from './guest-reading.service';

class MemoryStorage implements StoragePort {
  private readonly values = new Map<string, string>();

  getItem(key: string): string | null {
    return this.values.get(key) ?? null;
  }

  setItem(key: string, value: string): void {
    this.values.set(key, value);
  }

  removeItem(key: string): void {
    this.values.delete(key);
  }
}

describe('GuestReadingService', () => {
  let service: GuestReadingService;
  let storage: StorageService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [StorageService, GuestReadingService, { provide: STORAGE_PORT, useClass: MemoryStorage }],
    });
    service = TestBed.inject(GuestReadingService);
    storage = TestBed.inject(StorageService);
  });

  it('moves private guest reading into a new account without losing the reading record', () => {
    service.save({
      id: 'activity-1',
      bookId: 'book-1',
      book: {
        title: 'O Jardim Secreto',
        author: 'Frances Hodgson Burnett',
        totalPages: 240,
        coverUrl: 'cover.jpg',
        category: 'Ficção',
      },
      pagesRead: 14,
      minutesRead: 18,
      createdAt: '2026-12-09T12:00:00.000Z',
    });

    expect(
      service.claimFor({
        id: 'reader-1',
        email: 'Reader@Example.com',
        name: 'Maria Leitor',
        avatar: 'avatar.svg',
      }),
    ).toBe(1);

    const activities = storage.readUser<ReadingActivity[]>(
      STORAGE_KEYS.activities,
      'reader@example.com',
      [],
    );
    const books = storage.readUser<Book[]>(STORAGE_KEYS.history, 'reader@example.com', []);
    expect(activities).toHaveLength(1);
    expect(activities[0]).toMatchObject({
      id: 'activity-1',
      userId: 'reader@example.com',
      userName: 'Maria Leitor',
      bookId: 'book-1',
      minutesRead: 18,
      pagesRead: 14,
      sharedToFeed: false,
    });
    expect(books).toHaveLength(1);
    expect(books[0]).toMatchObject({ id: 'book-1', title: 'O Jardim Secreto', currentPage: 14 });
    expect(service.captures()).toEqual([]);
  });

  it('does not remove guest progress before a valid account is available', () => {
    service.save({
      id: 'activity-1',
      bookId: 'book-1',
      book: {
        title: 'Livro',
        author: 'Autoria',
        totalPages: 100,
        coverUrl: 'cover.jpg',
        category: 'Ficção',
      },
      pagesRead: 2,
      minutesRead: 1,
      createdAt: '2026-12-09T12:00:00.000Z',
    });

    expect(service.claimFor({ email: '', name: '', avatar: '' })).toBe(0);
    expect(service.captures()).toHaveLength(1);
  });
});
