import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface PlusInterestRequest {
  fullName: string;
  contactEmail: string;
  cpf: string;
  wantsToReceiveContract: boolean;
}

@Injectable({ providedIn: 'root' })
export class PlusInterestApiService {
  private readonly http = inject(HttpClient);

  submit(request: PlusInterestRequest): Promise<void> {
    return firstValueFrom(this.http.get('/api/auth/csrf')).then(() =>
      firstValueFrom(this.http.post<void>('/api/plus/requests', request)),
    );
  }
}
