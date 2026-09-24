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
    if (!this.login || !this.password) {
      this.errorMessage = 'Por favor ingrese usuario y contraseña.';
      return;
    }

    this.loading = true;
    this.authService.login(this.login, this.password).subscribe({
      next: (response) => {
        if (response.status) {
          localStorage.setItem('token', response.jwt);
          localStorage.setItem('login', response.login);
          this.loginSuccess.emit();
        } else {
          this.errorMessage = response.message;
        }
      },
      error: (error) => {
        // backend
        this.errorMessage = error?.error?.message || error?.message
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