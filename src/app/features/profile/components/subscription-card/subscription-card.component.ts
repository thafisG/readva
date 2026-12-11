import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import {
  SubscriptionApiService,
  type BillingCycleCode,
  type BillingCycleOffer,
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
  readonly selectedBillingCycle = signal<BillingCycleCode>('MONTHLY');
  readonly selectedOffer = computed<BillingCycleOffer | null>(
    () =>
      this.access()?.billingCycles.find((cycle) => cycle.code === this.selectedBillingCycle()) ??
      this.access()?.billingCycles[0] ??
      null,
  );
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
      if (!access.billingCycles.some((cycle) => cycle.code === this.selectedBillingCycle())) {
        this.selectedBillingCycle.set('MONTHLY');
      }
    } catch {
      this.access.set(null);
    }
  }

  onBillingCycleChange(event: Event): void {
    const selectedCode = (event.target as HTMLSelectElement).value as BillingCycleCode;
    if (this.access()?.billingCycles.some((cycle) => cycle.code === selectedCode)) {
      this.selectedBillingCycle.set(selectedCode);
    }
  }

  formatPrice(amount: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: this.access()?.currency || 'BRL',
    }).format(amount);
  }

  async checkout(): Promise<void> {
    this.busy.set(true);
    this.error.set('');
    try {
      const offer = this.selectedOffer();
      if (!offer) {
        throw new Error('Escolha um ciclo para continuar.');
      }
      const checkoutUrl = await this.api.startCheckout(this.readerId(), offer.code);
      window.location.assign(checkoutUrl);
    } catch {
      this.error.set('Não foi possível iniciar o checkout agora. Tente novamente mais tarde.');
      this.busy.set(false);
    }
  }
}
