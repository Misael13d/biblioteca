import { Component, OnInit, HostListener } from '@angular/core';
import { RouterOutlet, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LoginComponent } from '../../features/auth/login/login.component';
import { AuthService } from '../../features/auth/auth.service';
import { RolDTO, MenuDTO } from '../../core/models/api-response.model';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, CommonModule, FormsModule, LoginComponent, RouterLink, RouterLinkActive],
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.css']
})
export class MainLayoutComponent implements OnInit {
  fechaLiteral: string = '';
  mostrarModalB3: boolean = false;
  mostrarModalLogin: boolean = false;
  mostrarModalDesconectar: boolean = false;
  usuarioConectado: string = 'Invitado';
  sidebarAbierto: boolean = true;
  roles: RolDTO[] = [];
  rolSeleccionado: number | null = null;
  menus: MenuDTO[] = [];
  rolesAbierto: boolean = false;
  fotoUsuario: string = 'usuario.png';

  mostrarMensaje: boolean = false;
  tituloMensaje: string = '';
  textoMensaje: string = '';
  tipoMensaje: 'danger' | 'success' | 'warning' | 'info' = 'success';
  soloAceptarMensaje: boolean = true;
  

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.generarFechaLiteral();
    this.obtenerUsuarioConectado();
    this.sidebarAbierto = window.innerWidth > 768;

    // Si el usuario ya estaba logueado, cargar sus roles
    if (this.usuarioConectado !== 'Invitado') {
      this.cargarRoles();
    }
  }

  // ============================
  // SIDEBAR
  // ============================
  toggleSidebar() {
    this.sidebarAbierto = !this.sidebarAbierto;
  }

  // ============================
  // DROPDOWN DE USUARIO (B-3)
  // ============================
  toggleUserMenu() {
    this.mostrarModalB3 = !this.mostrarModalB3;
  }

  onBotonConectar() {
    if (this.usuarioConectado !== 'Invitado') {
      this.mostrarModalB3 = false;
      this.mostrarModalDesconectar = true;
    } else {
      this.mostrarModalB3 = false;
      this.mostrarModalLogin = true;
    }
  }

  abrirLogin() {
    this.mostrarModalB3 = false;
    this.mostrarModalLogin = true;
  }

  cerrarModalLogin() {
    this.mostrarModalLogin = false;
  }

  cerrarModalDesconectar() {
    this.mostrarModalDesconectar = false;
  }

  confirmarDesconexion() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('user');
    localStorage.removeItem('cedula');
    localStorage.removeItem('fecha');
    localStorage.removeItem('foto');
    localStorage.removeItem('rutasPermitidas');
    localStorage.removeItem('codper');  
    
    
    this.usuarioConectado = 'Invitado';
    this.fotoUsuario = 'usuario.png';
    this.roles = [];
    this.menus = [];
    this.rolSeleccionado = null;
    this.mostrarModalDesconectar = false;
    this.mostrarMensaje = false;
    this.router.navigate(['/']);
  }

  // ============================
  // LOGIN / ROLES / MENUS
  // ============================
  onLoginSuccess() {
    this.mostrarModalLogin = false;
    this.obtenerUsuarioConectado();
    this.cargarRoles();
  }

  obtenerUsuarioConectado() {
    const user = localStorage.getItem('user');
    const foto = localStorage.getItem('foto');

    if (user) {
      this.usuarioConectado = user;
    } else {
      this.usuarioConectado = 'Invitado';
    }

    if (foto && foto.trim() !== '') {
      this.fotoUsuario = `http://localhost:8080/uploads/${foto}?_=${Date.now()}`;
    } else {
      this.fotoUsuario = 'usuario.png';
    }
  }

  cargarRoles() {
    this.authService.obtenerRoles().subscribe({
      next: (data) => {
        this.roles = data;
        // Seleccionar automáticamente el primer rol
        if (this.roles.length > 0) {
          this.cambiarRol(this.roles[0].codr);
        }
      },
      error: (err) => {
        console.error('Error al cargar roles:', err);
      }
    });
  }

  cambiarRol(codr: number) {
    this.rolSeleccionado = codr;
    this.authService.obtenerMenus(codr).subscribe({
      next: (data) => {
        this.menus = data;

        // Extraer todas las rutas permitidas
        const rutasPermitidas = this.menus.flatMap(m => m.procesos.map(p => p.enlace));
        
        // Guardar en localStorage para que el guard lo use
        localStorage.setItem('rutasPermitidas', JSON.stringify(rutasPermitidas));

        // Verificar si la URL actual sigue permitida con el nuevo rol
        const urlActual = this.router.url;
        if (urlActual !== '/' && !rutasPermitidas.includes(urlActual)) {
          this.router.navigate(['/']);
        }
      },
      error: (err) => {
        console.error('Error al cargar menús:', err);
      }
    });
  }

  // ============================
  // FECHA LITERAL
  // ============================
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

    // Propiedad para controlar el estado de cada submenú
    menuAbierto: { [key: number]: boolean } = {};

  // Método para alternar cada submenú
  toggleMenu(codm: number): void {
    if (!this.sidebarAbierto) {
      this.sidebarAbierto = true;
    }
    this.menuAbierto[codm] = !this.menuAbierto[codm];
  }

  obtenerIconoMenu(nombre: string): string {
    const iconos: { [key: string]: string } = {
      'Sistema':   'fa-cogs',
      'Cliente':   'fa-user-friends',
      'Prestamos':    'fa-hand-holding',
      'Reportes':  'fa-chart-bar',
      'Almacen':   'fa-boxes'
    };
    return iconos[nombre] || 'fa-folder'; 
  }

  get rolSeleccionadoNombre(): string {
    const rol = this.roles.find(r => r.codr === this.rolSeleccionado);
    return rol ? rol.nombre : '';
  }

  toggleRoles() {
    this.rolesAbierto = !this.rolesAbierto;
  }

  seleccionarRol(codr: number) {
    this.cambiarRol(codr);
    this.rolesAbierto = false;
  }

  @HostListener('document:click', ['$event'])
    onDocumentClick(event: MouseEvent) {
      const target = event.target as HTMLElement;
      if (!target.closest('.roles-dropdown')) {
        this.rolesAbierto = false;
      }
      if (!target.closest('.user-menu-container')) {
        this.mostrarModalB3 = false;
      }
    }

  // cambio de foto del usuario logueado
  onCambiarFoto(event: any) {
    const archivo: File = event.target.files[0];
    if (!archivo) return;

    // Validar extensión
    const nombre = archivo.name.toLowerCase();
    if (!nombre.endsWith('.jpg') && !nombre.endsWith('.jpeg') && !nombre.endsWith('.png')) {
      this.mostrarMensajeModal('Error', 'Solo se permiten archivos .jpg, .jpeg o .png.', 'danger');
      return;
    }

    this.authService.cambiarFoto(archivo).subscribe({
      next: (respuesta: any) => {
        localStorage.setItem('foto', respuesta.foto);
        this.fotoUsuario = `http://localhost:8080/uploads/${respuesta.foto}?_=${Date.now()}`;
        this.mostrarMensajeModal('Éxito', 'Foto actualizada correctamente.', 'success');
      },
      error: (err) => {
        this.mostrarMensajeModal('Error', err?.error?.message || 'Error al cambiar la foto.', 'danger');
      }
    });
  }

  // Mostrar mensaje (éxito, error o info) usando el modal
  mostrarMensajeModal(titulo: string, texto: string, tipo: 'danger' | 'success' | 'warning' | 'info') {
    this.tituloMensaje = titulo;
    this.textoMensaje = texto;
    this.tipoMensaje = tipo;
    this.mostrarMensaje = true;
  }

  cerrarMensajeModal() {
    this.mostrarMensaje = false;
  }
}