import type { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { AppShellComponent } from './core/layout/app-shell.component';

export const routes: Routes = [
  {
    path: '',
    canActivate: [authGuard],
    component: AppShellComponent,
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent),
      },
      {
        path: 'biblioteca',
        loadComponent: () =>
          import('./features/dashboard/components/minha-biblioteca/library-shelf.component').then(
            (m) => m.LibraryShelfComponent,
          ),
      },
      {
        path: 'desafios',
        loadComponent: () =>
          import('./features/dashboard/components/challenges/challenges.component').then(
            (m) => m.ChallengesComponent,
          ),
      },
      {
        path: 'perfil',
        loadComponent: () =>
          import('./features/profile/profile.component').then((m) => m.ProfileComponent),
      },
      {
        path: 'plus/recomendacoes',
        loadComponent: () =>
          import('./features/plus/recommendations/plus-recommendations.component').then(
            (m) => m.PlusRecommendationsComponent,
          ),
      },
      {
        path: 'plus',
        loadComponent: () =>
          import('./features/plus/plus-page.component').then((m) => m.PlusPageComponent),
      },
      {
        path: 'clubes',
        loadComponent: () =>
          import('./features/community/reading-clubs.component').then(
            (m) => m.ReadingClubsComponent,
          ),
      },
      {
        path: 'comunidade',
        loadComponent: () =>
          import('./features/social/social.component').then((m) => m.SocialComponent),
      },
    ],
  },
  {
    path: 'login',
    loadComponent: () => import('./features/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'experimentar',
    loadComponent: () =>
      import('./features/guest-reading/guest-reading.component').then(
        (m) => m.GuestReadingComponent,
      ),
  },
  {
    path: '**',
    redirectTo: '',
  },
];
