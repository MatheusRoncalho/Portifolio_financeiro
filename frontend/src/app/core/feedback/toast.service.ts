import { Injectable, signal } from '@angular/core';

export interface Toast {
  titulo: string;
  texto: string;
  variante: 'sucesso' | 'erro' | 'info';
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toast = signal<Toast | null>(null);

  sucesso(titulo: string, texto: string): void {
    this.mostrar({ titulo, texto, variante: 'sucesso' });
  }

  erro(titulo: string, texto: string): void {
    this.mostrar({ titulo, texto, variante: 'erro' });
  }

  info(titulo: string, texto: string): void {
    this.mostrar({ titulo, texto, variante: 'info' });
  }

  private mostrar(valor: Toast): void {
    this.toast.set(valor);
    window.setTimeout(() => this.toast.set(null), 5000);
  }
}
