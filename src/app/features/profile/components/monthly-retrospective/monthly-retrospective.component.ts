import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import type { ReadingPeriodSummary } from '../../../../core/models/profile-statistics.model';
import { SummaryCardExportService } from '../../../dashboard/services/summary-card-export.service';

@Component({
  selector: 'app-monthly-retrospective',
  standalone: true,
  templateUrl: './monthly-retrospective.component.html',
  styleUrl: './monthly-retrospective.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MonthlyRetrospectiveComponent {
  readonly summary = input.required<ReadingPeriodSummary>();
  readonly monthLabel = input.required<string>();
  readonly readerName = input('Leitor');
  readonly streak = input(0);
  readonly exporting = signal(false);
  readonly error = signal('');
  readonly expanded = signal(false);
  private readonly exporter = inject(SummaryCardExportService);

  toggle(): void {
    this.expanded.update((value) => !value);
  }

  async share(): Promise<void> {
    this.exporting.set(true);
    this.error.set('');
    try {
      const ok = await this.exporter.export(
        'monthly-retrospective-card',
        'retrospectiva-readva.png',
        true,
      );
      if (!ok) this.error.set('Não foi possível preparar seu card. Tente novamente.');
    } catch {
      this.error.set('Não foi possível compartilhar agora. Tente baixar o card.');
    } finally {
      this.exporting.set(false);
    }
  }

  async download(): Promise<void> {
    this.exporting.set(true);
    this.error.set('');
    try {
      const ok = await this.exporter.export(
        'monthly-retrospective-card',
        'retrospectiva-readva.png',
      );
      if (!ok) this.error.set('Não foi possível baixar seu card. Tente novamente.');
    } catch {
      this.error.set('Não foi possível baixar seu card. Tente novamente.');
    } finally {
      this.exporting.set(false);
    }
  }
}
