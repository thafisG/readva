import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import {
  SubscriptionApiService,
  type SubscriptionAccess,
} from '../../services/subscription-api.service';

@Component({
  selector: 'app-subscription-card',
  standalone: true,
  templateUrl: './subscription-card.component.html',
  styleUrl: './subscription-card.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SubscriptionCardComponent {
  readonly readerId = input.required<string>();
  readonly access = signal<SubscriptionAccess | null>(null);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly checkingPayment = signal(false);
  readonly monthlyPrice = signal('');
  private readonly api = inject(SubscriptionApiService);
  private readonly route = inject(ActivatedRoute);

  constructor() {
    queueMicrotask(() => {
      if (this.route.snapshot.queryParamMap.get('checkout') === 'return') {
        void this.pollForPayment();
      } else {
        void this.load();
      }
    });
  }

  private async pollForPayment(): Promise<void> {
    this.checkingPayment.set(true);
    for (let attempt = 0; attempt < 15; attempt++) {
      await this.load();
      if (this.access()?.premium) break;
      await new Promise((resolve) => setTimeout(resolve, 2000));
    }
    this.checkingPayment.set(false);
  }

  async load(): Promise<void> {
    try {
      const access = await this.api.getAccess(this.readerId());
      this.access.set(access);
      this.monthlyPrice.set(
        new Intl.NumberFormat('pt-BR', {
          style: 'currency',
          currency: access.currency || 'BRL',
        }).format(access.monthlyAmount),
      );
    } catch {
      this.access.set(null);
    }
  }

  async checkout(): Promise<void> {
    this.busy.set(true);
    this.error.set('');
    try {
      const checkoutUrl = await this.api.startCheckout(this.readerId());
      window.location.assign(checkoutUrl);
    } catch {
      this.error.set('Não foi possível iniciar o checkout agora. Tente novamente mais tarde.');
      this.busy.set(false);
    }
  }
}
