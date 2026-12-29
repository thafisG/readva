import { ChangeDetectionStrategy, Component, HostListener, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-plus-gate-dialog',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './plus-gate-dialog.component.html',
  styleUrl: './plus-gate-dialog.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PlusGateDialogComponent {
  readonly open = input(false);
  readonly reason = input('Este recurso faz parte do Readva Plus.');
  readonly closed = output<void>();

  @HostListener('document:keydown.escape')
  closeOnEscape(): void {
    if (this.open()) this.closed.emit();
  }
}
