import { Component, OnInit, HostListener } from '@angular/core';
import { RouterOutlet, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { LoginComponent } from '../../features/auth/login/login.component';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, CommonModule, LoginComponent],
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.css']
})
export class MainLayoutComponent implements OnInit {
  fechaLiteral: string = '';
  mostrarModalB3: boolean = false;
  mostrarModalLogin: boolean = false;
  usuarioConectado: string = 'Invitado';
  sidebarAbierto: boolean = true;
  mostrarModalDesconectar: boolean = false;

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.generarFechaLiteral();
    this.obtenerUsuarioConectado();
    this.sidebarAbierto = window.innerWidth > 768;
  }

  toggleSidebar() {
    this.sidebarAbierto = !this.sidebarAbierto;
  }

  toggleUserMenu() {
    this.mostrarModalB3 = !this.mostrarModalB3;
  }

  // Abre el modal de login desde B-3
  onBotonConectar() {
    if (this.usuarioConectado !== 'Invitado') {
      this.mostrarModalB3 = false;
      this.mostrarModalDesconectar = true;
    } else {
      this.mostrarModalB3 = false;
      this.mostrarModalLogin = true;
    }
  }

  // Abre el modal de login
  abrirLogin() {
    this.mostrarModalB3 = false;
    this.mostrarModalLogin = true;
  }

  // Cierra el modal de confirmación 
  cerrarModalDesconectar() {
    this.mostrarModalDesconectar = false;
  }

  // Confirma y ejecuta la desconexión
  confirmarDesconexion() {
    localStorage.removeItem('token');
    localStorage.removeItem('login');
    this.usuarioConectado = 'Invitado';
    this.mostrarModalDesconectar = false;
  }

  cerrarModalLogin() {
    this.mostrarModalLogin = false;
  }

  onLoginSuccess() {
    this.mostrarModalLogin = false;
    this.obtenerUsuarioConectado();
  }

  obtenerUsuarioConectado() {
    const login = localStorage.getItem('login');
    if (login) {
      this.usuarioConectado = login;
    }
  }

  generarFechaLiteral() {
    const meses = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
                   'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'];
    const dias = ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado'];
    const fecha = new Date();
    this.fechaLiteral = `${dias[fecha.getDay()]}, ${fecha.getDate()} de ${meses[fecha.getMonth()]} de ${fecha.getFullYear()}`;
  }

  @HostListener('window:resize')
  onResize() {
    this.sidebarAbierto = window.innerWidth > 768;
  }
}