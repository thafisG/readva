import { A11yModule } from '@angular/cdk/a11y';
import { Component, effect, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';

export interface ProfileIdentityChanges {
  displayName: string;
  username: string;
  bio: string;
}

@Component({
  selector: 'app-profile-identity-editor',
  standalone: true,
  imports: [A11yModule, FormsModule, MatIconModule],
  templateUrl: './profile-identity-editor.component.html',
  styleUrl: './profile-identity-editor.component.scss',
})
export class ProfileIdentityEditorComponent {
  readonly initialName = input.required<string>();
  readonly initialUsername = input.required<string>();
  readonly initialBio = input<string>('');
  readonly saved = output<ProfileIdentityChanges>();
  readonly cancelled = output<void>();

  displayName = '';
  username = '';
  bio = '';

  constructor() {
    effect(() => {
      this.displayName = this.initialName();
      this.username = this.initialUsername();
      this.bio = this.initialBio();
    });
  }

  save(): void {
    const displayName = this.displayName.trim().replace(/\s+/g, ' ');
    const username = this.username.trim().replace(/^@/, '').toLowerCase();
    const bio = this.bio.trim().replace(/\s+/g, ' ');
    if (displayName.length < 2 || displayName.length > 100 || bio.length > 280 || !/^[a-z0-9_]{3,30}$/.test(username)) return;
    this.saved.emit({ displayName, username, bio });
  }
}
