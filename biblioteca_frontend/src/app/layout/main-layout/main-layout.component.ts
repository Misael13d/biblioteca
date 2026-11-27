import { Component, OnInit, HostListener } from '@angular/core';
import { RouterOutlet, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LoginComponent } from '../../features/auth/login/login.component';
import { AuthService } from '../../features/auth/auth.service';
import { RolDTO, MenuDTO } from '../../core/models/api-response.model';
import { AuthImageDirective } from '../../shared/directives/auth-image.directive';   // ← NUEVO
import { PermisosService } from '../../core/services/permisos.service';
import { ORDEN_MENUS, ORDEN_PROCESOS, ORDEN_ROLES, ordenarPor } from '../../core/constants/orden-menu';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet, 
    CommonModule, 
    FormsModule, 
    LoginComponent, 
    RouterLink, 
    RouterLinkActive,
    AuthImageDirective               // ← NUEVO
  ],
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
  //varUsuario: string = ''; // ← NUEVO: propiedad para almacenar el valor de "var" del usuario

  // ← CAMBIO: ahora guarda solo el NOMBRE del archivo, no la URL
  fotoUsuarioNombre: string = '';

  mostrarMensaje: boolean = false;
  tituloMensaje: string = '';
  textoMensaje: string = '';
  tipoMensaje: 'danger' | 'success' | 'warning' | 'info' = 'success';
  soloAceptarMensaje: boolean = true;

  constructor(
    private router: Router,
    private authService: AuthService,
    private permisosService: PermisosService
  ) {}

  ngOnInit(): void {
    this.generarFechaLiteral();
    this.obtenerUsuarioConectado();
    this.sidebarAbierto = window.innerWidth > 768;

    if (this.usuarioConectado !== 'Invitado') {
      this.cargarRoles();
    }

    // Recargar roles y menús cuando cambian las asignaciones, sin recargar la página
    this.permisosService.cambios$.subscribe(() => this.recargarPermisos());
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
    this.fotoUsuarioNombre = '';    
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
    //const varStorage = localStorage.getItem('var'); // ← NUEVO: obtener el valor de "var" desde localStorage

    if (user) {
      this.usuarioConectado = user;
    } else {
      this.usuarioConectado = 'Invitado';
    }

    // ← CAMBIO: guardar solo el nombre, sin construir la URL
    if (foto && foto.trim() !== '') {
      this.fotoUsuarioNombre = foto;
    } else {
      this.fotoUsuarioNombre = '';
    }

    //this.varUsuario = varStorage || ''; // ← NUEVO: asignar el valor de "var" a la propiedad
  }

  // Recarga roles y menús del usuario logueado al cambiar una asignación
  private recargarPermisos(): void {
    if (this.usuarioConectado === 'Invitado') return;

    this.authService.obtenerRoles().subscribe({
      next: (roles) => {
        this.roles = ordenarPor(roles, r => r.codr, ORDEN_ROLES);
        const codr = this.rolSeleccionado !== null &&
          roles.some(r => r.codr === this.rolSeleccionado)
          ? this.rolSeleccionado
          : roles.length > 0 ? roles[0].codr : null;

        if (codr !== null) this.cambiarRol(codr);
      }
    });
  }

  cargarRoles() {
    this.authService.obtenerRoles().subscribe({
      next: (data) => {
        this.roles = ordenarPor(data, r => r.codr, ORDEN_ROLES);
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
        this.menus = ordenarPor(data, m => m.codm, ORDEN_MENUS);
        this.menus.forEach(m => {
          m.procesos = ordenarPor(m.procesos, p => p.codp, ORDEN_PROCESOS);
        });

        const rutasPermitidas = this.menus.flatMap(m => m.procesos.map(p => p.enlace));
        localStorage.setItem('rutasPermitidas', JSON.stringify(rutasPermitidas));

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
    this.sidebarAbierto = window.innerWidth > 910;
  }

  menuAbierto: { [key: number]: boolean } = {};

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

    const nombre = archivo.name.toLowerCase();
    if (!nombre.endsWith('.jpg') && !nombre.endsWith('.jpeg') && !nombre.endsWith('.png')) {
      this.mostrarMensajeModal('Error', 'Solo se permiten archivos .jpg, .jpeg o .png.', 'danger');
      return;
    }

    this.authService.cambiarFoto(archivo).subscribe({
      next: (respuesta: any) => {
        localStorage.setItem('foto', respuesta.foto);

        // ← CAMBIO: guardar solo el nombre del archivo
        this.fotoUsuarioNombre = respuesta.foto;

        this.mostrarMensajeModal('Exito', 'Foto actualizada correctamente.', 'success');
      },
      error: (err) => {
        this.mostrarMensajeModal('Error', err?.error?.message || 'Error al cambiar la foto.', 'danger');
      }
    });
  }

  // Mostrar mensaje usando el modal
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