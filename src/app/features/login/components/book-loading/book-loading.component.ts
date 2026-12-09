import {
  ChangeDetectionStrategy,
  Component,
  computed,
  input,
  signal,
} from '@angular/core';
import type { OnChanges, OnDestroy, OnInit } from '@angular/core';

const BOOK_FRAMES = [
  '/assets/loading-book/frame-closed-start.png',
  '/assets/loading-book/frame-closed-lift.png',
  '/assets/loading-book/frame-cover-opening.png',
  '/assets/loading-book/frame-cover-raised.png',
  '/assets/loading-book/frame-open.png',
  '/assets/loading-book/frame-page-turn.png',
  '/assets/loading-book/frame-reading.png',
  '/assets/loading-book/frame-cover-raised.png',
  '/assets/loading-book/frame-closed-lift.png',
  '/assets/loading-book/frame-closed-end.png',
] as const;

const FRAME_DURATIONS_MS = [300, 90, 90, 90, 300, 90, 90, 90, 90, 90] as const;

@Component({
  selector: 'app-book-loading',
  standalone: true,
  template: `
    <div class="book-loading" [class.is-playing]="isPlaying()">
      @if (isPlaying()) {
        <img [src]="frames[frameIndex()]" alt="" aria-hidden="true" width="320" height="320" />
        <p role="status" aria-live="polite">{{ caption() }}</p>
      } @else {
        <img src="/assets/ilustra1.jpg" alt="" aria-hidden="true" class="resting-image" />
      }
    </div>
  `,
  styleUrl: './book-loading.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BookLoadingComponent implements OnInit, OnChanges, OnDestroy {
  readonly isPlaying = input(false);
  readonly messages = input.required<readonly string[]>();
  readonly frames = BOOK_FRAMES;
  readonly frameIndex = signal(6);
  readonly messageIndex = signal(0);
  readonly caption = computed(() => this.messages()[this.messageIndex()] ?? '');
  private animationTimer: ReturnType<typeof setTimeout> | null = null;
  private messageTimer: ReturnType<typeof setTimeout> | null = null;
  private isInitialized = false;
  private prefersReducedMotion = false;

  ngOnInit(): void {
    this.prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    this.frames.forEach((frame) => {
      const image = new Image();
      image.src = frame;
    });
    this.isInitialized = true;
    this.syncAnimation();
  }

  ngOnChanges(): void {
    if (this.isInitialized) this.syncAnimation();
  }

  ngOnDestroy(): void {
    this.clearTimers();
  }

  private syncAnimation(): void {
    this.clearTimers();
    this.messageIndex.set(0);

    if (!this.isPlaying() || this.prefersReducedMotion) {
      this.frameIndex.set(6);
      return;
    }

    this.frameIndex.set(0);
    this.scheduleNextFrame();
    this.scheduleNextMessage();
  }

  private scheduleNextFrame(): void {
    const duration = FRAME_DURATIONS_MS[this.frameIndex()];
    this.animationTimer = setTimeout(() => {
      this.frameIndex.update((index) => (index + 1) % this.frames.length);
      this.scheduleNextFrame();
    }, duration);
  }

  private scheduleNextMessage(): void {
    this.messageTimer = setTimeout(() => {
      this.messageIndex.update((index) => (index + 1) % this.messages().length);
      this.scheduleNextMessage();
    }, 3_800);
  }

  private clearTimers(): void {
    if (this.animationTimer) clearTimeout(this.animationTimer);
    if (this.messageTimer) clearTimeout(this.messageTimer);
    this.animationTimer = null;
    this.messageTimer = null;
  }
}
