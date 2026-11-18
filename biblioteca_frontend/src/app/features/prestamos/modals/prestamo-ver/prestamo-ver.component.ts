import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PrestamoDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-prestamo-ver',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './prestamo-ver.component.html',
  styleUrls: ['./prestamo-ver.component.css']
})
export class PrestamoVerComponent {
  @Input() prestamo!: PrestamoDTO;
  @Output() cerrar = new EventEmitter<void>();

  onCerrar() {
    this.cerrar.emit();
  }

  onImprimir() {
    window.print();
  }
}