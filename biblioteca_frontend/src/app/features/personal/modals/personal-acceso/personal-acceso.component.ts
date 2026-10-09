import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PersonalDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-personal-acceso',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './personal-acceso.component.html',
  styleUrls: ['./personal-acceso.component.css']
})
export class PersonalAccesoComponent implements OnInit {

  @Input() personal!: PersonalDTO;
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  // Campos del formulario
  login: string = '';
  password: string = '';
  repetirPassword: string = '';

  // Nombre completo de la persona (solo lectura)
  nombreCompleto: string = '';

  errorMessage: string = '';

  // true = B-4.5 (asignar), false = B-4.6 (modificar password)
  get esAsignar(): boolean {
    return !this.personal.tieneAcceso;
  }

    ngOnInit(): void {
    this.nombreCompleto = `${this.personal.nombre} ${this.personal.ap || ''} ${this.personal.am || ''}`.trim();

    //cargar el login y bloquearlo
    if (this.personal.tieneAcceso) {
        this.login = this.personal.login || '';
    }
    }

  onGuardar() {
    // Validaciones
    if (this.esAsignar && !this.login.trim()) {
      this.errorMessage = 'El nombre de usuario es obligatorio.';
      return;
    }

    // Login sin espacios
    if (this.esAsignar && this.login.includes(' ')) {
      this.errorMessage = 'El nombre de usuario no puede contener espacios.';
      return;
    }

    // Password obligatoria
    if (!this.password.trim()) {
      this.errorMessage = 'La contraseña es obligatoria.';
      return;
    }

    // Password sin espacios
    if (this.password.includes(' ')) {
      this.errorMessage = 'No se admiten espacios en la contraseña.';
      return;
    }

    // Password mínimo 6 caracteres
    if (this.password.length < 6) {
      this.errorMessage = 'La contraseña debe tener al menos 6 caracteres.';
      return;
    }

    // Repetir password obligatorio
    if (!this.repetirPassword.trim()) {
      this.errorMessage = 'Debe repetir la contraseña.';
      return;
    }

    // Repetir password sin espacios
    if (this.repetirPassword.includes(' ')) {
      this.errorMessage = 'No se admiten espacios en la contraseña.';
      return;
    }

    // Contraseñas coinciden
    if (this.password !== this.repetirPassword) {
      this.errorMessage = 'Las contraseñas no coinciden.';
      return;
    }

    // Emitir datos al padre
    this.guardar.emit({
      login: this.login,
      password: this.password,
      repetirPassword: this.repetirPassword
    });
  }
  // sin espacio al escribir
  sinEspacios(event: KeyboardEvent) {
    if (event.key === ' ') {
      event.preventDefault();
    }
  }

  onCancelar() {
    this.cancelar.emit();
  }
}