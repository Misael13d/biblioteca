import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AutoresDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-autores-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './autores-form.component.html',
  styleUrls: ['./autores-form.component.css']
})
export class AutoresFormComponent implements OnInit {

  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() autor: AutoresDTO | null = null;

  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  ap: string = '';
  am: string = '';
  genero: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.autor) {
      this.nombre = this.autor.nombre;
      this.ap = this.autor.ap || '';
      this.am = this.autor.am || '';
      this.genero = this.autor.genero || '';
    }
  }

  onGuardar() {
    // nombre obligatorio
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre del autor es obligatorio.';
      return;
    }

    //genero obligatorio
    if (!this.genero) {
      this.errorMessage = 'Debe seleccionar el género.';
      return;
    }

    //al menos uno de los dos apellidos
    const tieneAp = this.ap && this.ap.trim() !== '';
    const tieneAm = this.am && this.am.trim() !== '';
    if (!tieneAp && !tieneAm) {
      this.errorMessage = 'Debe ingresar al menos un apellido';
      return;
    }


    this.guardar.emit({
      nombre: this.nombre.trim(),
      ap: this.ap && this.ap.trim() !== '' ? this.ap.trim() : null,
      am: this.am && this.am.trim() !== '' ? this.am.trim() : null,
      genero: this.genero !== '' ? this.genero : null
    });
  }

  onCancelar() {
    this.cancelar.emit();
  }
}