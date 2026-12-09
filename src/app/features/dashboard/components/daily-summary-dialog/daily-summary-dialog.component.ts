import { A11yModule } from '@angular/cdk/a11y';
import { ChangeDetectionStrategy, Component, computed, inject, input, output, signal } from '@angular/core';
import { SummaryCardExportService } from '../../services/summary-card-export.service';

export interface DailySummaryViewModel {
  readerName: string;
  dateLabel: string;
  minutesRead: number;
  goalMinutes: number | null;
  coffeeCount: number;
  streakDays: number;
  bookTitle: string;
  bookAuthor: string;
  bookCoverUrl: string;
  pagesRead: number;
}

@Component({
  selector: 'app-daily-summary-dialog',
  standalone: true,
  imports: [A11yModule],
  templateUrl: './daily-summary-dialog.component.html',
  styleUrl: './daily-summary-dialog.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DailySummaryDialogComponent {
  readonly summary = input.required<DailySummaryViewModel>();
  readonly closed = output<void>();
  readonly shareText = signal('');
  readonly exportError = signal('');
  readonly exporting = signal(false);
  readonly coverFailed = signal(false);

  private readonly exporter = inject(SummaryCardExportService);

  readonly firstName = computed(() => this.summary().readerName.trim().split(/\s+/)[0] || 'Leitor');
  readonly initials = computed(
    () =>
      this.summary()
        .readerName.trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((part) => part[0]?.toUpperCase() ?? '')
        .join('') || 'L',
  );
  readonly progressPercentage = computed(() => {
    const { minutesRead, goalMinutes } = this.summary();
    if (!goalMinutes || goalMinutes <= 0) return 0;
    return Math.min(Math.max((minutesRead / goalMinutes) * 100, 0), 100);
  });

  exportImage(): void {
    void this.exportCard(false);
  }

  shareImage(): void {
    void this.exportCard(true);
  }

  onCoverError(): void {
    this.coverFailed.set(true);
  }

  private async exportCard(share: boolean): Promise<void> {
    this.exporting.set(true);
    this.exportError.set('');
    try {
      const ok = await this.exporter.export('daily-summary-card', 'minha-leitura-readva.png', share);
      if (!ok) this.exportError.set('Não foi possível preparar o card. Tente novamente.');
    } catch {
      this.exportError.set('Não foi possível preparar o card. A capa pode não permitir exportação.');
    } finally {
      this.exporting.set(false);
    }
  }
}
