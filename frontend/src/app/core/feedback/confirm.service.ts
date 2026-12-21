import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  confirmar(_opcoes: { titulo: string; texto: string; rotuloConfirmar: string }): Promise<boolean> {
    return Promise.resolve(window.confirm(_opcoes.texto));
  }
}
