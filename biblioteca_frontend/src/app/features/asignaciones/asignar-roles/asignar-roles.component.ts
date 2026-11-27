import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AsignacionesService } from '../asignaciones.service';
import { PersonalService } from '../../personal/personal.service';
import { RolAsignacionDTO } from '../../../core/models/api-response.model';
import { PermisosService } from '../../../core/services/permisos.service';
import { ORDEN_ROLES, ordenarPor } from '../../../core/constants/orden-menu';

type FiltroAsignacion = 'todos' | 'si' | 'no';

@Component({
  selector: 'app-asignar-roles',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asignar-roles.component.html',
  styleUrls: ['./asignar-roles.component.css']
})
export class AsignarRolesComponent implements OnInit {

  // filas por pagina, igual que personal
  size: number = 10;

  // lista izquierda de usuarios (personal con credenciales)
  listaUsuarios: any[] = [];
  usuarioSeleccionado: string | null = null;
  filtroUsuario: string = '';
  pageUsuarios: number = 0;

  // lista derecha de roles
  listaRoles: RolAsignacionDTO[] = [];
  filtroRol: string = '';
  pageRoles: number = 0;

  // filtro por estado de asignacion (Todos / SI / NO)
  filtroAsignacion: FiltroAsignacion = 'todos';

  loading: boolean = false;

  constructor(
    private asignacionesService: AsignacionesService,
    private personalService: PersonalService,
    private permisosService: PermisosService
  ) {}

  ngOnInit(): void {
    // listar personal y quedarse solo con los que tienen credenciales de acceso
    this.personalService.listar(undefined, undefined, 1, 0, 1000).subscribe(data => {
      this.listaUsuarios = data.filter(p => p.tieneAcceso);
      this.pageUsuarios = 0;
      if (this.listaUsuarios.length > 0) {
        this.seleccionarUsuario(this.listaUsuarios[0].login);
      }
    });
  }

  seleccionarUsuario(login: string) {
    this.usuarioSeleccionado = login;
    // al cambiar de usuario, la lista derecha vuelve a la primera pagina
    this.pageRoles = 0;
    this.cargarRoles();
  }

  cargarRoles() {
    if (!this.usuarioSeleccionado) return;
    this.loading = true;
    this.asignacionesService.listarRolesDeUsuario(this.usuarioSeleccionado).subscribe({
      next: (data) => {
        this.listaRoles = ordenarPor(data, r => r.codr, ORDEN_ROLES);
        this.pageRoles = 0;
        this.loading = false;
      },
      error: () => {
        this.listaRoles = [];
        this.pageRoles = 0;
        this.loading = false;
      }
    });
  }

  // guardado inmediato (sin modal), igual que B-17
  cambiarEstado(rol: RolAsignacionDTO) {
    if (!this.usuarioSeleccionado) return;

    rol.asignado = !rol.asignado;

    this.asignacionesService.toggleRolUsuario(this.usuarioSeleccionado, rol.codr, rol.asignado).subscribe({
      next: () => {
        this.permisosService.notificarCambio();
        this.ajustarPaginaRoles();
      },
      error: () => {
        // revertir el checkbox si falla el backend
        rol.asignado = !rol.asignado;
        this.ajustarPaginaRoles();
      }
    });
  }

  // metodo vacio para el (keyup.enter) del HTML
  aplicarFiltro() { }

  // ================= FILTROS =================

  cambiarFiltroUsuario(valor: string) {
    this.filtroUsuario = valor;
    this.pageUsuarios = 0;
  }

  cambiarFiltroRol(valor: string) {
    this.filtroRol = valor;
    this.pageRoles = 0;
  }

  cambiarFiltroAsignacion(valor: FiltroAsignacion) {
    this.filtroAsignacion = valor;
    this.pageRoles = 0;
  }

  // filtro por nombre, apellido o login del usuario
  get usuariosFiltrados(): any[] {
    const texto = this.filtroUsuario.trim().toLowerCase();
    if (!texto) return this.listaUsuarios;

    return this.listaUsuarios.filter(u =>
      (u.nombre || '').toLowerCase().includes(texto) ||
      (u.ap || '').toLowerCase().includes(texto) ||
      (u.login || '').toLowerCase().includes(texto)
    );
  }

  // filtro por nombre del rol + estado de asignacion
  get rolesFiltrados(): RolAsignacionDTO[] {
    const texto = this.filtroRol.trim().toLowerCase();

    return this.listaRoles.filter(r => {
      const coincideTexto = !texto || (r.nombre || '').toLowerCase().includes(texto);

      const coincideEstado =
        this.filtroAsignacion === 'todos' ? true :
        this.filtroAsignacion === 'si'  ? r.asignado === true :
                                          r.asignado === false;

      return coincideTexto && coincideEstado;
    });
  }

  // ================= PAGINACION (10 por lista, logica de personal) =================

  // ----- usuarios -----
  get totalPaginasUsuarios(): number {
    return Math.max(1, Math.ceil(this.usuariosFiltrados.length / this.size));
  }

  get paginasUsuarios(): number[] {
    const inicio = Math.max(0, this.pageUsuarios - 2);
    const fin = Math.min(this.totalPaginasUsuarios - 1, this.pageUsuarios + 2);

    const paginas: number[] = [];
    for (let i = inicio; i <= fin; i++) {
      paginas.push(i);
    }
    return paginas;
  }

  get usuariosPagina(): any[] {
    const inicio = this.pageUsuarios * this.size;
    return this.usuariosFiltrados.slice(inicio, inicio + this.size);
  }

  irAPaginaUsuarios(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasUsuarios) return;
    this.pageUsuarios = pagina;
  }

  paginaAnteriorUsuarios() {
    this.irAPaginaUsuarios(this.pageUsuarios - 1);
  }

  paginaSiguienteUsuarios() {
    this.irAPaginaUsuarios(this.pageUsuarios + 1);
  }

  // ----- roles -----
  get totalPaginasRoles(): number {
    return Math.max(1, Math.ceil(this.rolesFiltrados.length / this.size));
  }

  get paginasRoles(): number[] {
    const inicio = Math.max(0, this.pageRoles - 2);
    const fin = Math.min(this.totalPaginasRoles - 1, this.pageRoles + 2);

    const paginas: number[] = [];
    for (let i = inicio; i <= fin; i++) {
      paginas.push(i);
    }
    return paginas;
  }

  get rolesPagina(): RolAsignacionDTO[] {
    const inicio = this.pageRoles * this.size;
    return this.rolesFiltrados.slice(inicio, inicio + this.size);
  }

  irAPaginaRoles(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasRoles) return;
    this.pageRoles = pagina;
  }

  paginaAnteriorRoles() {
    this.irAPaginaRoles(this.pageRoles - 1);
  }

  paginaSiguienteRoles() {
    this.irAPaginaRoles(this.pageRoles + 1);
  }

  private ajustarPaginaRoles() {
    const total = this.totalPaginasRoles;
    if (this.pageRoles > total - 1) {
      this.pageRoles = total - 1;
    }
  }

  // contador sobre la lista completa
  get totalAsignados(): number {
    return this.listaRoles.filter(r => r.asignado).length;
  }
}