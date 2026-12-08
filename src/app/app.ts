import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MokaHelpComponent } from './features/moka-help/moka-help.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, MokaHelpComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly title = signal('readva');
}
