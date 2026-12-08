import {
  ChangeDetectionStrategy,
  Component,
  OnDestroy,
  OnInit,
  input,
  signal,
} from '@angular/core';

const BOOK_FRAMES = [
  '/assets/loading-book/frame-closed-start.jpg',
  '/assets/loading-book/frame-closed-lift.jpg',
  '/assets/loading-book/frame-cover-opening.jpg',
  '/assets/loading-book/frame-cover-raised.jpg',
  '/assets/loading-book/frame-open.jpg',
  '/assets/loading-book/frame-page-turn.jpg',
  '/assets/loading-book/frame-reading.jpg',
  '/assets/loading-book/frame-cover-raised.jpg',
  '/assets/loading-book/frame-closed-lift.jpg',
  '/assets/loading-book/frame-closed-end.jpg',
] as const;

const FRAME_DURATIONS_MS = [300, 90, 90, 90, 300, 90, 90, 90, 90, 90] as const;

@Component({
  selector: 'app-book-loading',
  standalone: true,
  template: `
    <div class="book-loading" role="status" aria-live="polite">
      <img [src]="frames[frameIndex()]" alt="" aria-hidden="true" width="160" height="160" />
      <p>{{ message() }}</p>
    </div>
  `,
  styleUrl: './book-loading.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BookLoadingComponent implements OnInit, OnDestroy {
  readonly message = input.required<string>();
  readonly frames = BOOK_FRAMES;
  readonly frameIndex = signal(0);
  private animationTimer: ReturnType<typeof setTimeout> | null = null;

  ngOnInit(): void {
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reducedMotion) {
      this.frameIndex.set(6);
      return;
    }

    this.frames.forEach((frame) => {
      const image = new Image();
      image.src = frame;
    });
    this.scheduleNextFrame();
  }

  ngOnDestroy(): void {
    if (this.animationTimer) clearTimeout(this.animationTimer);
  }

  private scheduleNextFrame(): void {
    const duration = FRAME_DURATIONS_MS[this.frameIndex()];
    this.animationTimer = setTimeout(() => {
      this.frameIndex.update((index) => (index + 1) % this.frames.length);
      this.scheduleNextFrame();
    }, duration);
  }
}
