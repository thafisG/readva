import { ChangeDetectionStrategy, Component, inject, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import {
  SubscriptionApiService,
  type SubscriptionAccess,
} from '../../services/subscription-api.service';

@Component({
  selector: 'app-subscription-card',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './subscription-card.component.html',
  styleUrl: './subscription-card.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SubscriptionCardComponent {
  readonly readerId = input.required<string>();
  readonly access = signal<SubscriptionAccess | null>(null);
  readonly planLoaded = output<SubscriptionAccess | null>();
  readonly error = signal('');
  private readonly api = inject(SubscriptionApiService);

  constructor() {
    queueMicrotask(() => void this.load());
  }

  async load(): Promise<void> {
    try {
      const access = await this.api.getAccess(this.readerId());
      this.access.set(access);
      this.planLoaded.emit(access);
      this.error.set('');
    } catch {
      this.access.set(null);
      this.planLoaded.emit(null);
      this.error.set('Não foi possível consultar seu plano agora.');
    }
  }
}
