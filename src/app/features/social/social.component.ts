import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BookService } from '../dashboard/services/book.service';
import { AuthService } from '../dashboard/services/auth.service';
import { SocialApiService } from './services/social-api.service';
import type { SocialPost, SocialUser } from './models/social.model';

@Component({
  selector: 'app-social', standalone: true, imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './social.component.html', styleUrl: './social.component.scss',
})
export class SocialComponent {
  readonly auth = inject(AuthService);
  private readonly api = inject(SocialApiService);
  readonly books = inject(BookService);
  readonly readerId = this.auth.currentUser()?.id ?? '';
  readonly posts = signal<SocialPost[]>([]);
  readonly following = signal<SocialUser[]>([]);
  readonly results = signal<SocialUser[]>([]);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly showOnboarding = signal(true);
  readonly searchQuery = signal('');
  readonly selectedActivity = signal('');
  readonly shareCaption = signal('');
  readonly comments = signal<Record<string, string>>({});
  readonly availableActivities = computed(() => this.books.myActivities().filter(
    (activity) => !activity.sharedToFeed,
  ));

  constructor() {
    if (!this.readerId) { this.loading.set(false); return; }
    this.showOnboarding.set(localStorage.getItem(`readva-community-onboarding:${this.readerId}`) !== 'done');
    this.refresh();
  }

  dismissOnboarding(): void {
    localStorage.setItem(`readva-community-onboarding:${this.readerId}`, 'done');
    this.showOnboarding.set(false);
  }

  refresh(): void {
    this.loading.set(true);
    this.api.feed(this.readerId).subscribe({
      next: (posts) => { this.posts.set(posts); this.loading.set(false); },
      error: () => { this.error.set('Não foi possível carregar o feed. Tente novamente.'); this.loading.set(false); },
    });
    this.api.following(this.readerId).subscribe({ next: (users) => this.following.set(users) });
  }

  search(): void {
    const query = this.searchQuery().trim().replace(/^@/, '');
    if (query.length < 2) { this.results.set([]); return; }
    this.api.search(this.readerId, query).subscribe({
      next: (users) => this.results.set(users),
      error: () => this.error.set('A busca por leitores falhou. Tente novamente.'),
    });
  }

  toggleFollow(user: SocialUser): void {
    this.busy.set(true);
    const callbacks = {
      next: () => { this.busy.set(false); this.search(); this.refresh(); },
      error: () => { this.busy.set(false); this.error.set('Não foi possível atualizar quem você segue.'); },
    };
    if (user.following) this.api.unfollow(this.readerId, user.id).subscribe(callbacks);
    else this.api.follow(this.readerId, user.id).subscribe(callbacks);
  }

  shareSelected(): void {
    if (this.books.activitySyncing() || this.books.activitySyncError()) {
      this.error.set('Aguarde a sincronização das leituras antes de publicar.');
      return;
    }
    const activity = this.books.myActivities().find((item) => item.id === this.selectedActivity());
    if (!activity) return;
    this.busy.set(true);
    this.api.share(this.readerId, activity.id, true, this.shareCaption().trim()).subscribe({
      next: () => {
        this.books.setActivitySharedToFeed(activity.id, true);
        this.selectedActivity.set('');
        this.shareCaption.set('');
        this.notice.set('Sua leitura está no feed. Que bom dividir esse momento!');
        this.busy.set(false);
        this.refresh();
      },
      error: () => { this.busy.set(false); this.error.set('Não foi possível compartilhar esta leitura.'); },
    });
  }

  stopSharing(post: SocialPost): void {
    if (post.authorId !== this.readerId) return;
    this.api.share(this.readerId, post.id, false).subscribe({
      next: () => {
        this.posts.update((posts) => posts.filter((item) => item.id !== post.id));
        this.books.setActivitySharedToFeed(post.id, false);
        this.notice.set('Publicação removida do feed.');
      },
      error: () => this.error.set('Não foi possível remover a publicação.'),
    });
  }

  toggleLike(post: SocialPost): void {
    this.api.toggleLike(this.readerId, post.id).subscribe({
      next: (updated) => this.replacePost(updated),
      error: () => this.error.set('Não foi possível salvar sua curtida.'),
    });
  }

  sendComment(post: SocialPost): void {
    const content = (this.comments()[post.id] ?? '').trim();
    if (!content) return;
    this.api.comment(this.readerId, post.id, content).subscribe({
      next: (updated) => { this.replacePost(updated); this.comments.update((items) => ({ ...items, [post.id]: '' })); },
      error: () => this.error.set('Não foi possível publicar o comentário.'),
    });
  }

  commentFor(postId: string): string { return this.comments()[postId] ?? ''; }

  setComment(postId: string, value: string): void {
    this.comments.update((items) => ({ ...items, [postId]: value }));
  }

  async exportCard(post: SocialPost): Promise<void> {
    const element = [...document.querySelectorAll<HTMLElement>('[data-share-card]')]
      .find((candidate) => candidate.dataset['shareCard'] === post.id);
    if (!element) return;
    try {
      const { default: html2canvas } = await import('html2canvas');
      const canvas = await html2canvas(element, { scale: 2, backgroundColor: '#fbf8f4' });
      const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, 'image/png'));
      if (!blob) throw new Error('Não foi possível gerar a imagem.');
      const file = new File([blob], `readva-${post.username}-${post.id.slice(0, 8)}.png`, { type: 'image/png' });
      if (navigator.share && navigator.canShare?.({ files: [file] })) {
        await navigator.share({ title: 'Minha leitura na Readva', files: [file] });
      } else {
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a'); link.href = url; link.download = file.name; link.click();
        URL.revokeObjectURL(url);
        this.notice.set('Card salvo! Compartilhe no Instagram ou com sua turma.');
      }
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') return;
      this.error.set('Não foi possível criar o card agora.');
    }
  }

  private replacePost(updated: SocialPost): void {
    this.posts.update((posts) => posts.map((post) => post.id === updated.id ? updated : post));
  }
}
