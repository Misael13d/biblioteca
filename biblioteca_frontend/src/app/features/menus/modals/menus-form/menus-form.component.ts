import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MenusDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-menus-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './menus-form.component.html',
  styleUrls: ['./menus-form.component.css']
})
export class MenusFormComponent implements OnInit {
  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() menu: MenusDTO | null = null;
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  nombre: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.menu) {
      this.nombre = this.menu.nombre;
    }
  }

  onGuardar() {
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre del menú es obligatorio.';
      return;
    }
    this.guardar.emit({ nombre: this.nombre.trim() });
  }

  onCancelar() { this.cancelar.emit(); }
}