import { Component, HostListener, computed, inject, signal } from '@angular/core';
import type { AvatarConfig } from '../../core/models/avatar.model';
import { AuthService } from '../dashboard/services/auth.service';
import { MokaComponent, type MokaMood } from '../moka/moka.component';
import { AvatarBuilderComponent } from './components/avatar-builder/avatar-builder.component';
import { CategoryBreakdownComponent } from './components/category-breakdown/category-breakdown.component';
import {
  ProfileIdentityEditorComponent,
  type ProfileIdentityChanges,
} from './components/profile-identity-editor/profile-identity-editor.component';
import { ProfileHeaderComponent } from './components/profile-header/profile-header.component';
import { ReadingGoalsComponent } from './components/reading-goals/reading-goals.component';
import { RecentAchievementsComponent } from './components/recent-achievements/recent-achievements.component';
import { StatsOverviewComponent } from './components/stats-overview/stats-overview.component';
import { WeeklyReadingChartComponent } from './components/weekly-reading-chart/weekly-reading-chart.component';
import { ProfileGoalsService } from './services/profile-goals.service';
import { ProfileStatisticsService } from './services/profile-statistics.service';
import { MonthlyRetrospectiveComponent } from './components/monthly-retrospective/monthly-retrospective.component';
import { SubscriptionCardComponent } from './components/subscription-card/subscription-card.component';
import type { SubscriptionAccess } from './services/subscription-api.service';
import { PlusGateDialogComponent } from '../plus/plus-gate-dialog.component';
import { RetrospectivePlusTeaserComponent } from './components/retrospective-plus-teaser/retrospective-plus-teaser.component';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    ProfileHeaderComponent,
    StatsOverviewComponent,
    WeeklyReadingChartComponent,
    ReadingGoalsComponent,
    CategoryBreakdownComponent,
    RecentAchievementsComponent,
    AvatarBuilderComponent,
    ProfileIdentityEditorComponent,
    MokaComponent,
    MonthlyRetrospectiveComponent,
    SubscriptionCardComponent,
    PlusGateDialogComponent,
    RetrospectivePlusTeaserComponent,
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
  providers: [ProfileGoalsService],
})
export class ProfileComponent {
  readonly auth = inject(AuthService);
  readonly profileStatistics = inject(ProfileStatisticsService);
  readonly avatarBuilderOpen = signal(false);
  readonly identityEditorOpen = signal(false);
  readonly subscriptionAccess = signal<SubscriptionAccess | null>(null);
  readonly plusGateOpen = signal(false);
  readonly plusGateReason = signal('');
  readonly profileError = signal('');
  readonly monthLabel = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric' }).format(
    new Date(),
  );
  readonly mokaMood = computed<MokaMood>(() => {
    const statistics = this.profileStatistics.statistics();
    if (statistics.currentStreak >= 7) return 'streak';
    if (statistics.completedBooks > 0) return 'love';
    return 'welcome';
  });

  @HostListener('document:keydown.escape')
  closeEditors(): void {
    this.avatarBuilderOpen.set(false);
    this.identityEditorOpen.set(false);
    this.profileError.set('');
  }

  async saveAvatar(config: AvatarConfig): Promise<void> {
    this.profileError.set('');
    if (!this.subscriptionAccess()?.premium) {
      this.profileError.set('A personalização do avatar faz parte do Readva Plus.');
      return;
    }
    if (await this.auth.updateAvatar(config)) {
      this.avatarBuilderOpen.set(false);
      return;
    }
    this.profileError.set('Não foi possível salvar o avatar. Verifique se o backend está ativo.');
  }

  requestAvatarCustomization(): void {
    if (this.subscriptionAccess()?.premium) {
      this.avatarBuilderOpen.set(true);
      return;
    }
    this.openPlusGate('A personalização do avatar é um benefício do Readva Plus.');
  }

  requestRetrospective(): void {
    this.openPlusGate('Sua retrospectiva completa do mês faz parte do Readva Plus.');
  }

  private openPlusGate(reason: string): void {
    this.plusGateReason.set(reason);
    this.plusGateOpen.set(true);
  }

  async saveIdentity(changes: ProfileIdentityChanges): Promise<void> {
    this.profileError.set('');
    if (await this.auth.updateProfile(changes.displayName, changes.bio, changes.username)) {
      this.identityEditorOpen.set(false);
      return;
    }
    this.profileError.set('Não foi possível salvar o perfil. Tente novamente.');
  }
}
