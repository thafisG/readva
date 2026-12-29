import { Component, inject, input, output, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../../dashboard/services/auth.service';
import { ChallengesService } from '../../../dashboard/services/challenges.service';

@Component({
  selector: 'app-profile-header',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.scss',
})
export class ProfileHeaderComponent {
  readonly premium = input(false);
  readonly customizeAvatar = output<void>();
  readonly editProfile = output<void>();
  readonly auth = inject(AuthService);
  readonly challenges = inject(ChallengesService);
  readonly copyFeedback = signal('');

  async copyUsername(): Promise<void> {
    const username = this.auth.currentUser()?.username;
    if (!username) return;
    try {
      await navigator.clipboard.writeText(`@${username}`);
      this.copyFeedback.set('Identificador copiado! Envie para seus amigos.');
    } catch {
      this.copyFeedback.set(`Seu identificador é @${username}`);
    }
  }
}
