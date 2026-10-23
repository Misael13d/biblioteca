import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {

  login: string = '';
  password: string = '';
  errorMessage: string = '';
  loading: boolean = false;

  @Output() loginSuccess = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();

  constructor(private authService: AuthService) {}

  onLogin() {
    const loginLimpio = this.login?.trim();
    const passwordLimpio = this.password?.trim();

    if (!loginLimpio) {
      this.errorMessage = 'El campo Usuario es obligatorio.';
      return;
    }

    if (!passwordLimpio) {
      this.errorMessage = 'El campo Password es obligatorio.';
      return;
    }

    this.errorMessage = '';
    this.loading = true;

    this.authService.login(loginLimpio, passwordLimpio).subscribe({
      next: (response) => {
        // guardar los nuevos campos en localstorage
        localStorage.setItem('token', response.token);
        localStorage.setItem('username', response.username);
        localStorage.setItem('user', response.user);
        localStorage.setItem('cedula', response.cedula);
        localStorage.setItem('fecha', response.fecha);
        localStorage.setItem('foto', response.foto || '');
        localStorage.setItem('codper', response.codper.toString());
      //  localStorage.setItem('var', response.var); // Guardar el valor de "var" en localStorage

        this.loginSuccess.emit();
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || error?.error?.error
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  onCancel() {
    this.login = '';
    this.password = '';
    this.errorMessage = '';
    this.cancel.emit();
  }
}