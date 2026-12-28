import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import type { ReadingActivity } from '../../../core/models/activity.model';
import { StorageService } from '../../../core/storage/storage.service';
import { AuthService } from './auth.service';
import { ReadingStreakService } from './reading-streak.service';

describe('ReadingStreakService synchronization', () => {
  it('rebuilds the streak from actual reading sessions and drops legacy manual days', () => {
    const existingActivity = {
      id: 'activity-1',
      userId: 'reader@example.com',
      userName: 'Leitor',
      userAvatar: '',
      actionType: 'progress',
      bookId: 'book-1',
      bookTitle: 'Livro',
      bookAuthor: 'Autora',
      detail: 'Leu mais 10 páginas',
      timestamp: '2026-08-23T14:00:00',
      pagesRead: 10,
      minutesRead: 0,
      likes: 0,
      commentsCount: 0,
      hasLiked: false,
    } satisfies ReadingActivity;
    const writeUser = vi.fn();

    TestBed.configureTestingModule({
      providers: [
        ReadingStreakService,
        {
          provide: AuthService,
          useValue: { currentUser: signal({ email: 'reader@example.com' }) },
        },
        {
          provide: StorageService,
          useValue: {
            readUser: vi.fn((key: string, _email: string, fallback: unknown) => {
              if (key === 'streak') return { markedDays: ['2026-08-22'] };
              if (key === 'activities') return [existingActivity];
              return fallback;
            }),
            writeUser,
          },
        },
      ],
    });

    const service = TestBed.inject(ReadingStreakService);
    TestBed.tick();

    expect(service.markedDays()).toEqual(['2026-08-23']);
    expect(writeUser).toHaveBeenCalledWith('streak', 'reader@example.com', {
      markedDays: ['2026-08-23'],
    });
  });

  it('does not count book events or zero-progress activity as reading days', () => {
    const activities = [
      {
        id: 'started',
        userId: 'reader@example.com',
        userName: 'Leitor',
        userAvatar: '',
        actionType: 'started',
        bookId: 'book-1',
        bookTitle: 'Livro',
        bookAuthor: 'Autora',
        detail: 'Começou um livro',
        timestamp: '2026-08-23T14:00:00',
        pagesRead: 0,
        minutesRead: 0,
        likes: 0,
        commentsCount: 0,
        hasLiked: false,
      },
    ] satisfies ReadingActivity[];
    TestBed.configureTestingModule({
      providers: [
        ReadingStreakService,
        {
          provide: AuthService,
          useValue: { currentUser: signal({ email: 'reader@example.com' }) },
        },
        {
          provide: StorageService,
          useValue: {
            readUser: vi.fn((key: string, _email: string, fallback: unknown) =>
              key === 'activities' ? activities : fallback,
            ),
            writeUser: vi.fn(),
          },
        },
      ],
    });
    const service = TestBed.inject(ReadingStreakService);
    TestBed.tick();

    expect(service.markedDays()).toEqual([]);
  });
});
