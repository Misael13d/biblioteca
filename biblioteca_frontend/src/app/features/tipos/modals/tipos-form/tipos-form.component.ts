import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TiposDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-tipos-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tipos-form.component.html',
  styleUrls: ['./tipos-form.component.css']
})
export class TiposFormComponent implements OnInit {

  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() tipo: TiposDTO | null = null;

  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  conDocumento: boolean = false;
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.tipo) {
      this.nombre = this.tipo.nombre;
      this.conDocumento = this.tipo.sw === 1;
    }
  }

  onGuardar() {
    // nombre obligatorio
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre del tipo es obligatorio.';
      return;
    }

    this.guardar.emit({
      nombre: this.nombre.trim(),
      sw: this.conDocumento ? 1 : 0
    });
  }

  onCancelar() {
    this.cancelar.emit();
  }
}