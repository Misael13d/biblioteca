import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AsignacionesService } from '../asignaciones.service';
import { RolesService } from '../../roles/roles.service';
import { MenuAsignacionDTO } from '../../../core/models/api-response.model';
import { PermisosService } from '../../../core/services/permisos.service';
import { ORDEN_MENUS, ORDEN_ROLES, ordenarPor } from '../../../core/constants/orden-menu';

type FiltroAsignacion = 'todos' | 'si' | 'no';

@Component({
  selector: 'app-asignar-menus',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asignar-menus.component.html',
  styleUrls: ['./asignar-menus.component.css']
})
export class AsignarMenusComponent implements OnInit {

  // filas por pagina, igual que personal
  size: number = 10;

  // lista izquierda de roles
  listaRoles: any[] = [];
  rolSeleccionado: number | null = null;
  filtroRol: string = '';
  pageRoles: number = 0;

  // lista derecha de menus
  listaMenus: MenuAsignacionDTO[] = [];
  filtroMenu: string = '';
  pageMenus: number = 0;

  // filtro por estado de asignacion (Todos / SI / NO)
  filtroAsignacion: FiltroAsignacion = 'todos';

  loading: boolean = false;

  constructor(
    private asignacionesService: AsignacionesService,
    private rolesService: RolesService,
    private permisosService: PermisosService
  ) {}

  ngOnInit(): void {
    this.rolesService.listar(undefined, 1, 0, 100).subscribe(data => {
      this.listaRoles = ordenarPor(data, r => r.codr, ORDEN_ROLES);
      this.pageRoles = 0;
      if (this.listaRoles.length > 0) {
        this.seleccionarRol(this.listaRoles[0].codr);
      }
    });
  }

  seleccionarRol(codr: number) {
    this.rolSeleccionado = codr;
    // al cambiar de rol, la lista derecha vuelve a la primera pagina
    this.pageMenus = 0;
    this.cargarMenus();
  }

  cargarMenus() {
    if (!this.rolSeleccionado) return;
    this.loading = true;
    this.asignacionesService.listarMenusDeRol(this.rolSeleccionado).subscribe({
      next: (data) => {
        this.listaMenus = ordenarPor(data, m => m.codm, ORDEN_MENUS);
        this.pageMenus = 0;
        this.loading = false;
      },
      error: () => {
        this.listaMenus = [];
        this.pageMenus = 0;
        this.loading = false;
      }
    });
  }

  // guardado inmediato (sin modal), igual que B-17
  cambiarEstado(menu: MenuAsignacionDTO) {
    if (!this.rolSeleccionado) return;

    menu.asignado = !menu.asignado;

    this.asignacionesService.toggleMenuRol(this.rolSeleccionado, menu.codm, menu.asignado).subscribe({
      next: () => {
        this.permisosService.notificarCambio();
        this.ajustarPaginaMenus();
      },
      error: () => {
        // revertir el checkbox si falla el backend
        menu.asignado = !menu.asignado;
        this.ajustarPaginaMenus();
      }
    });
  }

  // metodo vacio para el (keyup.enter) del HTML
  aplicarFiltro() { }

  // ================= FILTROS =================

  cambiarFiltroRol(valor: string) {
    this.filtroRol = valor;
    this.pageRoles = 0;
  }

  cambiarFiltroMenu(valor: string) {
    this.filtroMenu = valor;
    this.pageMenus = 0;
  }

  cambiarFiltroAsignacion(valor: FiltroAsignacion) {
    this.filtroAsignacion = valor;
    this.pageMenus = 0;
  }

  // filtro por nombre del rol
  get rolesFiltrados(): any[] {
    const texto = this.filtroRol.trim().toLowerCase();
    if (!texto) return this.listaRoles;
    return this.listaRoles.filter(r => (r.nombre || '').toLowerCase().includes(texto));
  }

  // filtro por nombre del menu + estado de asignacion
  get menusFiltrados(): MenuAsignacionDTO[] {
    const texto = this.filtroMenu.trim().toLowerCase();

    return this.listaMenus.filter(m => {
      const coincideTexto = !texto || (m.nombre || '').toLowerCase().includes(texto);

      const coincideEstado =
        this.filtroAsignacion === 'todos' ? true :
        this.filtroAsignacion === 'si'  ? m.asignado === true :
                                          m.asignado === false;

      return coincideTexto && coincideEstado;
    });
  }

  // ================= PAGINACION =================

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

  get rolesPagina(): any[] {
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

  // ----- menus -----
  get totalPaginasMenus(): number {
    return Math.max(1, Math.ceil(this.menusFiltrados.length / this.size));
  }

  get paginasMenus(): number[] {
    const inicio = Math.max(0, this.pageMenus - 2);
    const fin = Math.min(this.totalPaginasMenus - 1, this.pageMenus + 2);

    const paginas: number[] = [];
    for (let i = inicio; i <= fin; i++) {
      paginas.push(i);
    }
    return paginas;
  }

  get menusPagina(): MenuAsignacionDTO[] {
    const inicio = this.pageMenus * this.size;
    return this.menusFiltrados.slice(inicio, inicio + this.size);
  }

  irAPaginaMenus(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasMenus) return;
    this.pageMenus = pagina;
  }

  paginaAnteriorMenus() {
    this.irAPaginaMenus(this.pageMenus - 1);
  }

  paginaSiguienteMenus() {
    this.irAPaginaMenus(this.pageMenus + 1);
  }

  private ajustarPaginaMenus() {
    const total = this.totalPaginasMenus;
    if (this.pageMenus > total - 1) {
      this.pageMenus = total - 1;
    }
  }

  // contador sobre la lista completa
  get totalAsignados(): number {
    return this.listaMenus.filter(m => m.asignado).length;
  }
}