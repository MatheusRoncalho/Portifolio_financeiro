import { Component, inject } from '@angular/core';
import { ToastService } from './toast.service';

@Component({
  selector: 'app-toast-host',
  template: `
    @if (toastService.toast(); as toast) {
      <div class="toast" [attr.role]="toast.variante === 'erro' ? 'alert' : 'status'" aria-live="polite">
        <strong>{{ toast.titulo }}</strong>
        <span>{{ toast.texto }}</span>
      </div>
    }
  `,
  styles: [`
    .toast { position: fixed; right: 16px; bottom: 16px; z-index: 1000; max-width: 360px;
      display: grid; gap: 4px; padding: 12px 16px; border: 1px solid var(--cor-borda);
      border-radius: var(--raio); background: var(--cor-superficie); box-shadow: var(--sombra); }
  `]
})
export class ToastHostComponent {
  readonly toastService = inject(ToastService);
}
