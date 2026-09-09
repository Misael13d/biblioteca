import { Component, OnInit, HostListener } from '@angular/core';
import { RouterOutlet, Router } from '@angular/router';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, CommonModule],
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.css']
})
export class MainLayoutComponent implements OnInit {
  fechaLiteral: string = '';
  mostrarModalB3: boolean = false;
  usuarioConectado: string = 'Invitado';
  sidebarAbierto: boolean = true; // Inicia ABIERTO

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.generarFechaLiteral();
    this.obtenerUsuarioConectado();

    // Verificar el tamaño inicial de la ventana
    this.sidebarAbierto = window.innerWidth > 768;
  }

  // Alterna entre abierto y colapsado
  toggleSidebar() {
    this.sidebarAbierto = !this.sidebarAbierto;
  }

  toggleUserMenu() {
    this.mostrarModalB3 = !this.mostrarModalB3;
  }

  abrirLogin() {
    if (this.usuarioConectado !== 'Invitado') {
      localStorage.removeItem('token');
      localStorage.removeItem('login');
      this.usuarioConectado = 'Invitado';
    }
    this.mostrarModalB3 = false;
    this.router.navigate(['/login']);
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