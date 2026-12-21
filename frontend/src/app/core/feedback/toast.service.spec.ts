import { TestBed } from '@angular/core/testing';
import { ToastService } from './toast.service';

describe('ToastService', () => {
  it('mostra uma mensagem de sucesso', () => {
    TestBed.configureTestingModule({});
    const service = TestBed.inject(ToastService);
    service.sucesso('Salvo', 'Lançamento salvo.');
    expect(service.toast()?.titulo).toBe('Salvo');
  });
});
