import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AreasDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-areas-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './areas-form.component.html',
  styleUrls: ['./areas-form.component.css']
})
export class AreasFormComponent implements OnInit {

  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() area: AreasDTO | null = null;

  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.area) {
      this.nombre = this.area.nombre;
    }
  }

  onGuardar() {
    // nombre obligatorio
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre del area es obligatorio.';
      return;
    }

    this.guardar.emit({
      nombre: this.nombre.trim()
    });
  }

  onCancelar() {
    this.cancelar.emit();
  }
}