import { ChangeDetectionStrategy, Component, HostListener, inject, signal } from '@angular/core';
import { A11yModule } from '@angular/cdk/a11y';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../dashboard/services/auth.service';
import {
  SubscriptionApiService,
  type SubscriptionAccess,
} from '../profile/services/subscription-api.service';
import { PlusInterestApiService } from './services/plus-interest-api.service';
import { hasValidCpf } from './domain/cpf.rules';

@Component({
  selector: 'app-plus-page',
  standalone: true,
  imports: [A11yModule, FormsModule, RouterLink],
  templateUrl: './plus-page.component.html',
  styleUrl: './plus-page.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PlusPageComponent {
  @HostListener('document:keydown.escape')
  closeApplicationOnEscape(): void {
    this.closeApplication();
  }

  readonly auth = inject(AuthService);
  private readonly api = inject(SubscriptionApiService);
  private readonly interestApi = inject(PlusInterestApiService);
  readonly access = signal<SubscriptionAccess | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly submitting = signal(false);
  readonly submitted = signal(false);
  readonly applicationOpen = signal(false);
  readonly wantsToReceiveContract = signal(false);
  readonly submitError = signal('');
  fullName = '';
  contactEmail = '';
  cpf = '';

  isCpfValid(): boolean {
    return hasValidCpf(this.cpf);
  }

  closeApplication(): void {
    this.applicationOpen.set(false);
  }

  constructor() {
    void this.load();
  }

  async load(): Promise<void> {
    const readerId = this.auth.currentUser()?.id;
    if (!readerId) {
      this.loading.set(false);
      this.error.set('Entre na sua conta para consultar o plano.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    try {
      this.access.set(await this.api.getAccess(readerId));
      this.fullName = this.auth.currentUser()?.name ?? '';
      this.contactEmail = this.auth.currentUser()?.email ?? '';
    } catch {
      this.error.set('Não conseguimos consultar seu plano agora. Tente novamente.');
    } finally {
      this.loading.set(false);
    }
  }

  async submitInterest(): Promise<void> {
    if (!this.isCpfValid()) {
      this.submitError.set('Confira os números do CPF antes de continuar.');
      return;
    }

    this.submitting.set(true);
    this.submitError.set('');
    this.submitted.set(false);
    try {
      await this.interestApi.submit({
        fullName: this.fullName.trim(),
        contactEmail: this.contactEmail.trim(),
        cpf: this.cpf.replace(/\D/g, ''),
        wantsToReceiveContract: this.wantsToReceiveContract(),
      });
      this.submitted.set(true);
    } catch {
      this.submitError.set(
        'Não conseguimos enviar seu pedido agora. Tente novamente em alguns minutos.',
      );
    } finally {
      this.submitting.set(false);
    }
  }
}
