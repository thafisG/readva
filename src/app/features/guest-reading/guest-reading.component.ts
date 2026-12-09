import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import type { OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import type { BookSearchResult } from '../../core/models/book.model';
import { AuthService } from '../dashboard/services/auth.service';
import {
  BookSearchComponent,
} from '../dashboard/components/book-search/book-search.component';
import {
  DailySummaryDialogComponent,
  type DailySummaryViewModel,
} from '../dashboard/components/daily-summary-dialog/daily-summary-dialog.component';
import { GuestReadingService, type GuestReadingCapture } from '../../core/guest-reading/guest-reading.service';

type GuestReadingStage = 'choose' | 'ready' | 'reading' | 'paused' | 'complete';

@Component({
  selector: 'app-guest-reading',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, BookSearchComponent, DailySummaryDialogComponent],
  templateUrl: './guest-reading.component.html',
  styleUrl: './guest-reading.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class GuestReadingComponent implements OnInit, OnDestroy {
  private readonly guestReading = inject(GuestReadingService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly stage = signal<GuestReadingStage>('choose');
  readonly selectedBook = signal<BookSearchResult | null>(null);
  readonly latestCapture = signal<GuestReadingCapture | null>(null);
  readonly summaryOpen = signal(false);
  readonly manualEntryOpen = signal(false);
  readonly manualTitle = signal('');
  readonly manualAuthor = signal('');
  readonly manualPages = signal<number | null>(null);
  readonly pagesRead = signal<number | null>(null);
  readonly elapsedSeconds = signal(0);
  readonly message = signal('');

  private startedAt: number | null = null;
  private interval: ReturnType<typeof setInterval> | null = null;
  private baseElapsedSeconds = 0;

  readonly formattedTime = computed(() => {
    const seconds = this.elapsedSeconds();
    const minutes = Math.floor(seconds / 60).toString().padStart(2, '0');
    const remainder = (seconds % 60).toString().padStart(2, '0');
    return `${minutes}:${remainder}`;
  });

  readonly summary = computed<DailySummaryViewModel | null>(() => {
    const capture = this.latestCapture();
    if (!capture) return null;
    return {
      readerName: 'Leitor',
      dateLabel: new Intl.DateTimeFormat('pt-BR', {
        weekday: 'long',
        day: 'numeric',
        month: 'long',
      }).format(new Date(capture.createdAt)),
      minutesRead: capture.minutesRead,
      goalMinutes: null,
      coffeeCount: 0,
      streakDays: 0,
      bookTitle: capture.book.title,
      bookAuthor: capture.book.author,
      bookCoverUrl: capture.book.coverUrl,
      pagesRead: capture.pagesRead,
    };
  });

  async ngOnInit(): Promise<void> {
    if (await this.auth.ensureInitialized()) {
      await this.router.navigateByUrl('/');
      return;
    }
    const previousCapture = this.guestReading.captures().at(-1) ?? null;
    if (previousCapture) {
      this.latestCapture.set(previousCapture);
      this.stage.set('complete');
      this.summaryOpen.set(true);
    }
  }

  ngOnDestroy(): void {
    this.clearInterval();
  }

  selectBook(book: BookSearchResult): void {
    this.selectedBook.set(book);
    this.stage.set('ready');
    this.message.set('');
  }

  addManualBook(): void {
    const title = this.manualTitle().trim();
    const author = this.manualAuthor().trim();
    if (!title || !author) {
      this.message.set('Informe o título e quem escreveu o livro.');
      return;
    }
    const totalPages = Math.max(0, Math.trunc(Number(this.manualPages()) || 0));
    this.selectBook({
      title,
      author,
      totalPages,
      coverUrl: 'assets/no-cover.png',
      category: 'Ficção',
    });
  }

  startReading(): void {
    if (!this.selectedBook()) return;
    this.stage.set('reading');
    this.baseElapsedSeconds = 0;
    this.elapsedSeconds.set(0);
    this.startedAt = Date.now();
    this.interval = setInterval(() => this.syncTimer(), 250);
  }

  pauseReading(): void {
    if (this.startedAt === null) return;
    this.syncTimer();
    this.baseElapsedSeconds = this.elapsedSeconds();
    this.startedAt = null;
    this.clearInterval();
    this.stage.set('paused');
  }

  resumeReading(): void {
    if (!this.selectedBook()) return;
    this.startedAt = Date.now();
    this.interval = setInterval(() => this.syncTimer(), 250);
    this.stage.set('reading');
  }

  finishReading(): void {
    const book = this.selectedBook();
    if (!book || this.stage() !== 'reading') return;
    this.syncTimer();
    this.clearInterval();
    this.startedAt = null;
    if (this.elapsedSeconds() === 0) this.elapsedSeconds.set(1);

    const capture: GuestReadingCapture = {
      id: this.createId(),
      bookId: this.createId(),
      book,
      pagesRead: Math.max(0, Math.trunc(Number(this.pagesRead()) || 0)),
      minutesRead: Math.max(1, Math.ceil(this.elapsedSeconds() / 60)),
      createdAt: new Date().toISOString(),
    };
    this.guestReading.save(capture);
    this.latestCapture.set(capture);
    this.stage.set('complete');
    this.summaryOpen.set(true);
  }

  openSummary(): void {
    if (this.latestCapture()) this.summaryOpen.set(true);
  }

  startAnotherReading(): void {
    this.selectedBook.set(null);
    this.pagesRead.set(null);
    this.elapsedSeconds.set(0);
    this.latestCapture.set(null);
    this.summaryOpen.set(false);
    this.baseElapsedSeconds = 0;
    this.message.set('');
    this.stage.set('choose');
  }

  private syncTimer(): void {
    if (this.startedAt === null) return;
    this.elapsedSeconds.set(
      this.baseElapsedSeconds + Math.floor((Date.now() - this.startedAt) / 1000),
    );
  }

  private clearInterval(): void {
    if (this.interval) clearInterval(this.interval);
    this.interval = null;
  }

  private createId(): string {
    return globalThis.crypto?.randomUUID?.() ?? `${Date.now()}-${Math.random().toString(36).slice(2)}`;
  }
}
