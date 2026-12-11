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
}

@Injectable({ providedIn: 'root' })
export class SubscriptionApiService {
  private readonly http = inject(HttpClient);

  getAccess(readerId: string): Promise<SubscriptionAccess> {
    return firstValueFrom(this.http.get<SubscriptionAccess>(this.url(readerId)));
  }

  async startCheckout(readerId: string): Promise<string> {
    await firstValueFrom(this.http.get('/api/auth/csrf'));
    const response = await firstValueFrom(
      this.http.post<{ checkoutUrl: string }>(`${this.url(readerId)}/checkout`, {}),
    );
    return response.checkoutUrl;
  }

  private url(readerId: string): string {
    return `/api/readers/${encodeURIComponent(readerId)}/subscription`;
  }
}
