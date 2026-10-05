import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-confirm-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './confirm-modal.component.html',
  styleUrls: ['./confirm-modal.component.css']
})
export class ConfirmModalComponent {

  @Input() titulo: string = 'Confirmación';
  @Input() mensaje: string = '¿Está seguro?';
  @Input() textoConfirmar: string = 'Aceptar';
  @Input() textoCancelar: string = 'Cancelar';
  @Input() tipo: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  @Input() soloAceptar: boolean = false; 

  @Output() confirmar = new EventEmitter<void>();
  @Output() cancelar = new EventEmitter<void>();

  onConfirmar() {
    this.confirmar.emit();
  }

  onCancelar() {
    this.cancelar.emit();
  }
}