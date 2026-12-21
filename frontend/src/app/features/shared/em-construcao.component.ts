import { Component, input } from '@angular/core';

@Component({
  selector: 'app-em-construcao',
  template: `
    <section class="vazio">
      <h1>{{ titulo() }}</h1>
      <p>Em construção.</p>
    </section>
  `,
  styles: [`
    .vazio { padding: 48px 16px; text-align: center; }
    h1 { margin: 0 0 8px; font-size: 24px; }
  `]
})
export class EmConstrucaoComponent {
  readonly titulo = input('Carteira Web');
}
