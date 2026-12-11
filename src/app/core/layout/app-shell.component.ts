import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../features/dashboard/services/auth.service';
import { ChallengesService } from '../../features/dashboard/services/challenges.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header class="site-header">
      <div class="header-inner">
        <a
          class="wordmark"
          routerLink="/"
          aria-label="Readva — voltar ao início"
          (click)="goToTop()"
        >
          <span class="wordmark-icon" aria-hidden="true">r</span>
          <span>readva</span>
        </a>

        <button
          class="menu-toggle"
          type="button"
          [attr.aria-expanded]="menuOpen()"
          aria-controls="primary-navigation"
          [attr.aria-label]="menuOpen() ? 'Fechar menu' : 'Abrir menu'"
          (click)="toggleMenu()"
        >
          <span aria-hidden="true">{{ menuOpen() ? '×' : '☰' }}</span>
        </button>

        <nav
          id="primary-navigation"
          class="primary-navigation"
          [class.is-open]="menuOpen()"
          aria-label="Navegação principal"
        >
          <a
            routerLink="/"
            routerLinkActive="active"
            [routerLinkActiveOptions]="{ exact: true }"
            (click)="closeMenu()"
            >Início</a
          >
          <a routerLink="/biblioteca" routerLinkActive="active" (click)="closeMenu()">Biblioteca</a>
          <a routerLink="/plus/recomendacoes" routerLinkActive="active" (click)="closeMenu()"
            >Descobrir livros</a
          >
          <a routerLink="/desafios" routerLinkActive="active" (click)="closeMenu()"
            >Metas
            @if (hasUnseenMissions()) {
              <span class="new-badge">Novo</span>
            }
          </a>
          <a routerLink="/clubes" routerLinkActive="active" (click)="closeMenu()">Clubes</a>
          <a routerLink="/comunidade" routerLinkActive="active" (click)="closeMenu()">Comunidade</a>
          <a routerLink="/perfil" routerLinkActive="active" (click)="closeMenu()">Perfil</a>
          <a class="plus-link" routerLink="/plus" routerLinkActive="active" (click)="closeMenu()"
            >Readva Plus <span>PLUS</span></a
          >
          <button class="logout-link" type="button" (click)="logout()">Sair</button>
        </nav>
      </div>
    </header>
    <router-outlet />
  `,
  styles: [
    `
      :host {
        display: block;
        min-height: 100vh;
        background: #faf7f4;
        color: #42372f;
      }
      .site-header {
        position: sticky;
        top: 0;
        z-index: 900;
        background: rgba(255, 253, 251, 0.96);
        border-bottom: 1px solid #eee5dc;
        box-shadow: 0 5px 20px rgba(57, 43, 31, 0.045);
        backdrop-filter: blur(14px);
      }
      .header-inner {
        width: min(100% - 40px, 1280px);
        min-height: 72px;
        margin: auto;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 26px;
      }
      .wordmark {
        display: inline-flex;
        align-items: center;
        gap: 9px;
        color: #49372c;
        text-decoration: none;
        font:
          700 1.55rem/1 Georgia,
          serif;
        letter-spacing: -0.055em;
        flex: none;
      }
      .wordmark-icon {
        display: grid;
        place-items: center;
        width: 30px;
        height: 30px;
        border-radius: 11px;
        background: #f0e5d9;
        color: #926746;
        font:
          700 italic 1.45rem Georgia,
          serif;
      }
      .primary-navigation {
        display: flex;
        align-items: center;
        justify-content: flex-end;
        gap: 4px;
      }
      .primary-navigation a,
      .logout-link {
        display: inline-flex;
        align-items: center;
        min-height: 40px;
        padding: 0 12px;
        border: 0;
        border-radius: 12px;
        background: transparent;
        color: #6d6259;
        text-decoration: none;
        font:
          600 0.86rem Inter,
          Arial,
          sans-serif;
        white-space: nowrap;
        cursor: pointer;
      }
      .primary-navigation a:hover,
      .logout-link:hover {
        background: #f6f0e9;
        color: #49372c;
      }
      .primary-navigation a.active {
        background: #f2e9df;
        color: #49372c;
      }
      .primary-navigation .plus-link {
        gap: 7px;
        color: #4e3bb1;
      }
      .plus-link span {
        padding: 3px 6px;
        border-radius: 99px;
        background: linear-gradient(100deg, #783ee2, #3471ed);
        box-shadow: 0 0 12px rgba(103, 77, 219, 0.32);
        color: white;
        font-size: 0.56rem;
        font-weight: 850;
        letter-spacing: 0.05em;
      }
      .new-badge {
        margin-left: 4px;
        padding: 3px 6px;
        border-radius: 99px;
        background: #e8f2ff;
        color: #3d71aa;
        font-size: 0.55rem;
        font-weight: 850;
        letter-spacing: 0.03em;
        text-transform: uppercase;
      }
      .menu-toggle {
        display: none;
        border: 1px solid #eadfd4;
        border-radius: 12px;
        background: #fff;
        color: #59483b;
        width: 42px;
        height: 42px;
        font-size: 1.4rem;
        cursor: pointer;
      }
      @media (max-width: 1100px) {
        .header-inner {
          width: min(100% - 28px, 1280px);
          min-height: 64px;
        }
        .menu-toggle {
          display: grid;
          place-items: center;
        }
        .primary-navigation {
          position: absolute;
          top: calc(100% + 1px);
          left: 0;
          right: 0;
          display: none;
          align-items: stretch;
          padding: 10px 14px 16px;
          border-bottom: 1px solid #eee5dc;
          background: #fffdfb;
          box-shadow: 0 12px 22px rgba(57, 43, 31, 0.08);
        }
        .primary-navigation.is-open {
          display: grid;
          grid-template-columns: repeat(2, minmax(0, 1fr));
          gap: 4px;
        }
        .primary-navigation a,
        .logout-link {
          justify-content: center;
          min-height: 44px;
        }
        .primary-navigation .plus-link {
          grid-column: 1/-1;
        }
        .logout-link {
          grid-column: 1/-1;
        }
      }
      @media (max-width: 420px) {
        .primary-navigation.is-open {
          grid-template-columns: 1fr 1fr;
        }
        .wordmark {
          font-size: 1.4rem;
        }
      }
      @media (prefers-reduced-motion: reduce) {
        *,
        *::before,
        *::after {
          scroll-behavior: auto !important;
          transition: none !important;
        }
      }
    `,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppShellComponent {
  private readonly auth = inject(AuthService);
  readonly hasUnseenMissions = inject(ChallengesService).hasUnseenMissions;
  readonly menuOpen = signal(false);

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  toggleMenu(): void {
    this.menuOpen.update((open) => !open);
  }

  goToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    this.closeMenu();
  }

  logout(): void {
    this.closeMenu();
    void this.auth.logout();
  }
}
