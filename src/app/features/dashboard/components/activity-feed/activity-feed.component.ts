import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import type { ReadingActivity } from '../../../../core/models/activity.model';

@Component({
  selector: 'app-activity-feed',
  standalone: true,
  templateUrl: './activity-feed.component.html',
  styleUrl: './activity-feed.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ActivityFeedComponent {
  readonly ownActivities = input.required<readonly ReadingActivity[]>();
  readonly editRequested = output<ReadingActivity>();
  readonly deleteRequested = output<ReadingActivity>();
}
