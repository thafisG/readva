import { Component, inject, signal } from '@angular/core';
import type { OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { GuestReadingService } from '../../core/guest-reading/guest-reading.service';
import { BookLoadingComponent } from './components/book-loading/book-loading.component';
import { AuthService } from '../dashboard/services/auth.service';
import { UtilsService } from '../dashboard/services/utils.service';

type AuthMode = 'login' | 'register' | 'forgot' | 'reset';

const SESSION_MESSAGES = [
  'Um momento… estamos preparando seu cantinho de leitura.',
  'Quase lá! Seu próximo capítulo está pertinho.',
  'A Moka já está preparando um lugar aconchegante.',
  'Estamos aquecendo as páginas para sua próxima leitura.',
];
const LOGIN_MESSAGES = [
  'Estamos conferindo seu acesso. Sua próxima leitura está pertinho.',
  'Quase lá! Logo você volta para seu cantinho de leitura.',
  'Um instante, e a próxima página é sua.',
];
const REGISTER_MESSAGES = [
  'Preparando seu espaço de leitura.',
  'Sua nova jornada começa com uma página.',
  'Quase tudo pronto para você ler com a gente.',
];
const RECOVERY_MESSAGES = [
  'Estamos preparando o link para você.',
  'Um instante e já cuidamos da recuperação.',
];
const RESET_MESSAGES = [
  'Estamos guardando sua nova senha com segurança.',
  'Mais um instante para concluir.',
];

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, BookLoadingComponent],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss'],
})
export class LoginComponent implements OnInit {
  readonly utilsService = inject(UtilsService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly guestReading = inject(GuestReadingService);

  mode: AuthMode = 'login';
  email = '';
  name = '';
  password = '';
  passwordConfirmation = '';
  errorMessage = '';
  feedbackMessage = '';
  readonly isSubmitting = signal(false);
  readonly isCheckingSession = signal(false);
  resetToken = '';
  resetRequestSent = false;

  async ngOnInit(): Promise<void> {
    const resetFragment = this.route.snapshot.fragment ?? '';
    const fragmentToken = resetFragment.startsWith('resetToken=')
      ? resetFragment.slice('resetToken='.length)
      : '';
    this.resetToken = fragmentToken || this.route.snapshot.queryParamMap.get('resetToken') || '';
    if (this.resetToken) {
      this.mode = 'reset';
      return;
    }
    if (this.route.snapshot.queryParamMap.get('flow') === 'register') this.mode = 'register';
    this.isCheckingSession.set(true);
    try {
      if (await this.authService.ensureInitialized()) {
        const user = this.authService.currentUser();
        if (user) this.guestReading.claimFor(user);
        await this.navigateAfterAuthentication();
      }
    } finally {
      this.isCheckingSession.set(false);
    }
  }

  setMode(mode: 'login' | 'register' | 'forgot'): void {
    this.mode = mode;
    this.errorMessage = '';
    this.feedbackMessage = '';
    this.password = '';
    this.passwordConfirmation = '';
    this.resetRequestSent = false;
  }

  async handleSubmit(): Promise<void> {
    if (this.isSubmitting() || this.isCheckingSession()) return;
    this.errorMessage = '';
    this.feedbackMessage = '';
    this.errorMessage = this.validate();
    if (this.errorMessage) return;

    this.isSubmitting.set(true);
    try {
      if (this.mode === 'forgot') {
        await this.authService.requestPasswordReset(this.email);
        this.resetRequestSent = true;
        this.feedbackMessage =
          'Se este e-mail estiver cadastrado, você receberá um link para redefinir sua senha.';
      } else if (this.mode === 'reset') {
        await this.authService.confirmPasswordReset(this.resetToken, this.password);
        this.mode = 'login';
        this.resetToken = '';
        this.password = '';
        this.passwordConfirmation = '';
        void this.router.navigate([], {
          relativeTo: this.route,
          queryParams: { resetToken: null },
          queryParamsHandling: 'merge',
          replaceUrl: true,
        });
        this.feedbackMessage = 'Senha atualizada! Entre com sua nova senha.';
      } else if (this.mode === 'register') {
        await this.authService.register(this.name, this.email, this.password);
      } else {
        await this.authService.login(this.email, this.password);
      }
      if (this.mode === 'login' || this.mode === 'register') {
        if (!this.feedbackMessage) {
          const user = this.authService.currentUser();
          if (user) this.guestReading.claimFor(user);
          await this.navigateAfterAuthentication();
        }
      }
    } catch (error) {
      this.errorMessage = this.getAuthErrorMessage(error);
    } finally {
      this.isSubmitting.set(false);
    }
  }

  private validate(): string {
    if (this.mode === 'forgot') {
      if (!this.email.trim()) return 'Informe seu e-mail para receber o link de recuperação.';
      if (!this.isValidEmail(this.email)) return 'Informe um e-mail válido.';
      return '';
    }
    if (this.mode !== 'reset' && !this.email.trim()) return 'Preencha o e-mail.';
    if (this.mode !== 'reset' && !this.isValidEmail(this.email)) return 'Informe um e-mail válido.';
    if (this.mode === 'reset' && !this.resetToken) return 'Este link de recuperação não é válido.';
    if (!this.password) return 'Preencha a senha.';
    if (this.password.length < 8) return 'A senha precisa ter pelo menos 8 caracteres.';
    if (this.mode === 'register' && this.name.trim().length < 2) {
      return 'Informe como você quer ser chamado.';
    }
    if (
      (this.mode === 'register' || this.mode === 'reset') &&
      this.password !== this.passwordConfirmation
    ) {
      return 'As senhas não coincidem.';
    }
    return '';
  }

  private isValidEmail(email: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
  }

  get isLoading(): boolean {
    return this.isSubmitting() || this.isCheckingSession();
  }

  get positiveMessages(): readonly string[] {
    if (this.isCheckingSession()) return SESSION_MESSAGES;
    switch (this.mode) {
      case 'register':
        return REGISTER_MESSAGES;
      case 'forgot':
        return RECOVERY_MESSAGES;
      case 'reset':
        return RESET_MESSAGES;
      default:
        return LOGIN_MESSAGES;
    }
  }

  private getAuthErrorMessage(error: unknown): string {
    const message = error instanceof Error ? error.message : '';
    if (message.includes("Unexpected token '<'") || message.includes('<!doctype')) {
      return 'A API respondeu uma página inesperada. Tente novamente em alguns instantes; se o erro continuar, o serviço precisa ser verificado.';
    }
    if (message.includes('500') || message.includes('502') || message.includes('504')) {
      return 'O serviço de leitura está demorando para acordar ou encontrou um erro. Aguarde um instante e tente novamente.';
    }
    return message || 'Não foi possível entrar.';
  }

  private async navigateAfterAuthentication(): Promise<void> {
    const requestedUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    const returnUrl =
      requestedUrl?.startsWith('/') && !requestedUrl.startsWith('//') ? requestedUrl : '/';
    await this.router.navigateByUrl(returnUrl);
  }
}
