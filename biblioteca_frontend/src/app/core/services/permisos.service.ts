import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class PermisosService {

  private readonly cambios = new Subject<void>();
  readonly cambios$ = this.cambios.asObservable();

  notificarCambio(): void {
    this.cambios.next();
  }
}
