import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import type { BookSearchResult } from '../../core/models/book.model';
import { AuthService } from '../dashboard/services/auth.service';
import { BookSearchComponent } from '../dashboard/components/book-search/book-search.component';
import { ReadingClubApiService } from './services/reading-club-api.service';
import type { CreateReadingClub, ReadingClub } from './models/reading-club.model';
import {
  SubscriptionApiService,
  type SubscriptionAccess,
} from '../profile/services/subscription-api.service';
import { PlusGateDialogComponent } from '../plus/plus-gate-dialog.component';

@Component({
  selector: 'app-reading-clubs',
  standalone: true,
  imports: [DatePipe, FormsModule, BookSearchComponent, PlusGateDialogComponent],
  templateUrl: './reading-clubs.component.html',
  styleUrl: './reading-clubs.component.scss',
})
export class ReadingClubsComponent {
  private readonly auth = inject(AuthService);
  private readonly api = inject(ReadingClubApiService);
  private readonly subscriptionApi = inject(SubscriptionApiService);
  private readonly readerId = this.auth.currentUser()?.id ?? '';

  readonly clubs = signal<ReadingClub[]>([]);
  readonly selectedClubId = signal<string | null>(null);
  readonly selectedClub = computed(
    () => this.clubs().find((club) => club.id === this.selectedClubId()) ?? null,
  );
  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly showCreateForm = signal(false);
  readonly confirmExit = signal(false);
  readonly errorMessage = signal('');
  readonly feedbackMessage = signal('');
  readonly subscriptionAccess = signal<SubscriptionAccess | null>(null);
  readonly accessLoading = signal(true);
  readonly accessError = signal('');
  readonly freeClubLimitReached = computed(
    () => !this.subscriptionAccess()?.premium && this.clubs().length >= 3,
  );
  readonly plusGateOpen = signal(false);
  readonly plusGateReason = signal('');

  clubName = '';
  bookTitle = '';
  bookAuthor = '';
  totalPages = 300;
  finishBy = this.defaultFinishDate();
  inviteCode = '';
  currentPage = 0;
  shareProgress = false;
  discussionPage = 0;
  messageContent = '';

  constructor() {
    if (!this.readerId) {
      this.loading.set(false);
      this.errorMessage.set('Entre na sua conta para acessar os clubes.');
      return;
    }
    this.loadClubs();
    void this.loadSubscriptionAccess();
  }

  async loadSubscriptionAccess(): Promise<void> {
    this.accessLoading.set(true);
    this.accessError.set('');
    try {
      this.subscriptionAccess.set(await this.subscriptionApi.getAccess(this.readerId));
    } catch {
      this.subscriptionAccess.set(null);
      this.accessError.set(
        'Não conseguimos conferir seu plano. Tente novamente antes de criar ou entrar em um clube.',
      );
    } finally {
      this.accessLoading.set(false);
    }
  }

  loadClubs(): void {
    this.api.list(this.readerId).subscribe({
      next: (clubs) => {
        this.clubs.set(clubs);
        if (!this.selectedClubId() && clubs.length) this.selectClub(clubs[0]);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.errorMessage.set('Não conseguimos carregar seus clubes. Tente novamente.');
      },
    });
  }

  selectClub(club: ReadingClub): void {
    this.selectedClubId.set(club.id);
    this.currentPage = club.myCurrentPage;
    this.discussionPage = club.myCurrentPage;
    this.shareProgress = club.members.find((member) => member.me)?.sharingProgress ?? false;
    this.confirmExit.set(false);
    this.errorMessage.set('');
    this.feedbackMessage.set('');
  }

  createClub(): void {
    if (!this.canAddClub()) return;
    const request: CreateReadingClub = {
      name: this.clubName,
      bookTitle: this.bookTitle,
      bookAuthor: this.bookAuthor,
      totalPages: this.totalPages,
      finishBy: this.finishBy,
    };
    this.submit(
      () => this.api.create(this.readerId, request),
      undefined,
      () => {
        this.showCreateForm.set(false);
      },
    );
  }

  selectBook(book: BookSearchResult): void {
    this.bookTitle = book.title;
    this.bookAuthor = book.author;
    if (book.totalPages > 0) this.totalPages = book.totalPages;
  }

  joinClub(): void {
    if (!this.inviteCode.trim()) return;
    if (!this.canAddClub()) return;
    this.submit(() => this.api.join(this.readerId, this.inviteCode));
  }

  toggleCreateForm(): void {
    if (!this.showCreateForm() && !this.canAddClub()) return;
    this.showCreateForm.update((visible) => !visible);
  }

  saveProgress(): void {
    const club = this.selectedClub();
    if (!club) return;
    if (this.currentPage < 0 || this.currentPage > club.totalPages) {
      this.errorMessage.set(`Escolha uma página entre 0 e ${club.totalPages}.`);
      return;
    }
    this.submit(
      () => this.api.updateProgress(this.readerId, club.id, this.currentPage, this.shareProgress),
      'Seu plano foi atualizado ao seu ritmo.',
    );
  }

  postMessage(): void {
    const club = this.selectedClub();
    const content = this.messageContent.trim();
    if (!club || !content) return;
    this.submit(
      () => this.api.postMessage(this.readerId, club.id, this.discussionPage, content),
      'Seu comentário ficou protegido para quem ainda não chegou nessa página.',
    );
  }

  copyInviteCode(club: ReadingClub): void {
    if (!navigator.clipboard?.writeText) {
      this.feedbackMessage.set(`Código do convite: ${club.inviteCode}`);
      return;
    }
    void navigator.clipboard
      .writeText(club.inviteCode)
      .then(() => this.feedbackMessage.set('Código copiado. Convide alguém para ler com você!'))
      .catch(() => this.feedbackMessage.set(`Código do convite: ${club.inviteCode}`));
  }

  exitSelectedClub(): void {
    const club = this.selectedClub();
    if (!club || this.submitting()) return;
    this.submitting.set(true);
    this.errorMessage.set('');
    const request = club.owner
      ? this.api.close(this.readerId, club.id)
      : this.api.leave(this.readerId, club.id);
    request.subscribe({
      next: () => {
        const remainingClubs = this.clubs().filter((item) => item.id !== club.id);
        this.clubs.set(remainingClubs);
        this.selectedClubId.set(remainingClubs[0]?.id ?? null);
        if (remainingClubs[0]) this.selectClub(remainingClubs[0]);
        this.confirmExit.set(false);
        this.feedbackMessage.set(club.owner ? 'Clube encerrado.' : 'Você saiu do clube.');
        this.submitting.set(false);
      },
      error: () => {
        this.errorMessage.set('Não foi possível sair do clube. Tente novamente.');
        this.submitting.set(false);
      },
    });
  }

  progressPercent(club: ReadingClub): number {
    return Math.min(100, Math.round((club.myCurrentPage / club.totalPages) * 100));
  }

  private submit(
    request: () => ReturnType<ReadingClubApiService['create']>,
    success?: string,
    onSuccess?: () => void,
  ): void {
    if (this.submitting()) return;
    this.submitting.set(true);
    this.errorMessage.set('');
    this.feedbackMessage.set('');
    request().subscribe({
      next: (club) => {
        this.clubs.update((clubs) => [club, ...clubs.filter((item) => item.id !== club.id)]);
        this.selectClub(club);
        this.feedbackMessage.set(success ?? 'Clube pronto! Compartilhe o código do convite.');
        this.clubName = '';
        this.bookTitle = '';
        this.bookAuthor = '';
        this.inviteCode = '';
        this.messageContent = '';
        this.submitting.set(false);
        onSuccess?.();
      },
      error: (error: unknown) => {
        const message =
          typeof error === 'object' && error !== null && 'error' in error
            ? (error as { error?: { message?: string } }).error?.message
            : undefined;
        if (message?.includes('até 3 clubes') || message?.includes('Readva Plus')) {
          this.errorMessage.set('');
          this.openPlusGate('O plano gratuito permite criar ou participar de até 3 clubes.');
          this.submitting.set(false);
          return;
        }
        this.errorMessage.set(
          message || 'Não foi possível salvar. Confira os dados e tente novamente.',
        );
        this.submitting.set(false);
      },
    });
  }

  private defaultFinishDate(): string {
    const date = new Date();
    date.setDate(date.getDate() + 30);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private canAddClub(): boolean {
    if (this.accessLoading() || this.accessError()) {
      this.errorMessage.set(this.accessError() || 'Aguarde enquanto conferimos seu plano.');
      return false;
    }
    if (this.freeClubLimitReached()) {
      this.openPlusGate(
        'O plano gratuito permite criar ou participar de até 3 clubes. O Plus libera novos clubes; os atuais continuam acessíveis.',
      );
      return false;
    }
    return true;
  }

  private openPlusGate(reason: string): void {
    this.plusGateReason.set(reason);
    this.plusGateOpen.set(true);
  }
}
