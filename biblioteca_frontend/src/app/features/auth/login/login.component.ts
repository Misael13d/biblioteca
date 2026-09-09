import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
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

  constructor(private authService: AuthService, private router: Router) {}

  onLogin() {
    if (!this.login || !this.password) {
      this.errorMessage = 'Por favor ingrese usuario y contraseña.';
      return;
    }

    this.loading = true;
    this.authService.login(this.login, this.password).subscribe({
      next: (response) => {
        if (response.status) {
          // Guardar token en localStorage
          localStorage.setItem('token', response.jwt);
          localStorage.setItem('login', response.login);
          // Redirigir al layout principal (B-1)
          this.router.navigate(['/']);
        } else {
          this.errorMessage = response.message;
        }
      },
      error: (error) => {
        this.errorMessage = 'Usuario o contraseña incorrectos.';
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
    this.router.navigate(['/']);
  }
}