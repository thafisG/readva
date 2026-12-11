import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface SubscriptionAccess {
  plan: 'FREE' | 'PLUS';
  premium: boolean;
  validUntil: string | null;
  checkoutAvailable: boolean;
  monthlyAmount: number;
  currency: string;
  billingCycles: BillingCycleOffer[];
  annualPrice: number;
  regularAnnualPrice: number;
}

export type BillingCycleCode = 'MONTHLY' | 'QUARTERLY' | 'SEMIANNUAL' | 'ANNUAL';

export interface BillingCycleOffer {
  code: BillingCycleCode;
  months: number;
  label: string;
  totalAmount: number;
}

@Injectable({ providedIn: 'root' })
export class SubscriptionApiService {
  private readonly http = inject(HttpClient);

  getAccess(readerId: string): Promise<SubscriptionAccess> {
    return firstValueFrom(this.http.get<SubscriptionAccess>(this.url(readerId)));
  }

  async startCheckout(readerId: string, billingCycle: BillingCycleCode): Promise<string> {
    await firstValueFrom(this.http.get('/api/auth/csrf'));
    const response = await firstValueFrom(
      this.http.post<{ checkoutUrl: string }>(`${this.url(readerId)}/checkout`, { billingCycle }),
    );
    return response.checkoutUrl;
  }

  private url(readerId: string): string {
    return `/api/readers/${encodeURIComponent(readerId)}/subscription`;
  }
}
