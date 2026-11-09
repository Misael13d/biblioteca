import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EjemplaresDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-ejemplar-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './ejemplar-form.component.html',
  styleUrls: ['./ejemplar-form.component.css']
})
export class EjemplarFormComponent implements OnInit {
  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() ejemplar: EjemplaresDTO | null = null;
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  codinv: number | null = null;
  codinvNuevo: number | null = null;
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.ejemplar) {
      this.codinv = this.ejemplar.codinv;
      this.codinvNuevo = this.ejemplar.codinv;
    }
  }

  onGuardar() {
    if (this.modo === 'crear') {
      if (!this.codinv) { this.errorMessage = 'El número de inventario es obligatorio.'; return; }
      this.guardar.emit({ codinv: this.codinv });
    } else {
      if (!this.codinvNuevo) { this.errorMessage = 'El nuevo número de inventario es obligatorio.'; return; }
      this.guardar.emit({ codinvNuevo: this.codinvNuevo });
    }
  }

  onCancelar() { this.cancelar.emit(); }
}