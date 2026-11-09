import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RolesDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-roles-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './roles-form.component.html',
  styleUrls: ['./roles-form.component.css']
})
export class RolesFormComponent implements OnInit {
  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() rol: RolesDTO | null = null;
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.rol) {
      this.nombre = this.rol.nombre;
    }
  }

  onGuardar() {
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre del rol es obligatorio.';
      return;
    }
    this.guardar.emit({ nombre: this.nombre.trim() });
  }

  onCancelar() { this.cancelar.emit(); }
}