import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EditorialesDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-editoriales-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './editoriales-form.component.html',
  styleUrls: ['./editoriales-form.component.css']
})
export class EditorialesFormComponent implements OnInit {

  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() editorial: EditorialesDTO | null = null;

  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.editorial) {
      this.nombre = this.editorial.nombre;
    }
  }

  onGuardar() {
    // nombre obligatorio
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre de la editorial es obligatorio.';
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