import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PersonalDTO } from '../../../../core/models/api-response.model';
import { PersonalService } from '../../personal.service';
import { AuthImageDirective } from '../../../../shared/directives/auth-image.directive';

@Component({
  selector: 'app-personal-ver',
  standalone: true,
  imports: [CommonModule, AuthImageDirective],
  templateUrl: './personal-ver.component.html',
  styleUrls: ['./personal-ver.component.css']
})
export class PersonalVerComponent {

  @Input() personal!: PersonalDTO;
  @Output() cerrar = new EventEmitter<void>();

  constructor(private personalService: PersonalService) {}

  getFotoUrl(foto: string | null): string {
    return this.personalService.getFotoUrl(foto);
  }

  onCerrar() {
    this.cerrar.emit();
  }

  onImprimir() {
    // Abrir el diálogo de impresión del navegador
    window.print();
  }
}