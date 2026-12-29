import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import type { ReadingPeriodSummary } from '../../../../core/models/profile-statistics.model';

@Component({
  selector: 'app-retrospective-plus-teaser',
  standalone: true,
  templateUrl: './retrospective-plus-teaser.component.html',
  styleUrl: './retrospective-plus-teaser.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RetrospectivePlusTeaserComponent {
  readonly summary = input.required<ReadingPeriodSummary>();
  readonly monthLabel = input.required<string>();
  readonly clicked = output<void>();
}
