import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AsignacionesService } from '../asignaciones.service';
import { MenusService } from '../../menus/menus.service';
import { ProcesoAsignacionDTO } from '../../../core/models/api-response.model';
import { PermisosService } from '../../../core/services/permisos.service';
import { ORDEN_MENUS, ORDEN_PROCESOS, ordenarPor } from '../../../core/constants/orden-menu';

type FiltroAsignacion = 'todos' | 'si' | 'no';

@Component({
  selector: 'app-asignar-procesos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asignar-procesos.component.html',
  styleUrls: ['./asignar-procesos.component.css']
})
export class AsignarProcesosComponent implements OnInit {

  // filas por pagina, igual que personal
  size: number = 10;

  // lista izquierda de menus
  listaMenus: any[] = [];
  menuSeleccionado: number | null = null;
  filtroMenu: string = '';
  pageMenus: number = 0;

  // lista derecha de procesos
  listaProcesos: ProcesoAsignacionDTO[] = [];
  filtroProceso: string = '';
  pageProcesos: number = 0;

  // filtro por estado de asignacion (Todos / SI / NO)
  filtroAsignacion: FiltroAsignacion = 'todos';

  loading: boolean = false;

  constructor(
    private asignacionesService: AsignacionesService,
    private menusService: MenusService,
    private permisosService: PermisosService
  ) {}

  ngOnInit(): void {
    // cargar menus activos
    this.menusService.listar(undefined, 1, 0, 100).subscribe(data => {
      this.listaMenus = ordenarPor(data, m => m.codm, ORDEN_MENUS);
      this.pageMenus = 0;
      // seleccionar el primero por defecto
      if (this.listaMenus.length > 0) {
        this.seleccionarMenu(this.listaMenus[0].codm);
      }
    });
  }

  seleccionarMenu(codm: number) {
    this.menuSeleccionado = codm;
    // al cambiar de menu, la lista derecha vuelve a la primera pagina
    this.pageProcesos = 0;
    this.cargarProcesos();
  }

  cargarProcesos() {
    if (!this.menuSeleccionado) return;
    this.loading = true;
    this.asignacionesService.listarProcesosDeMenu(this.menuSeleccionado).subscribe({
      next: (data) => {
        this.listaProcesos = ordenarPor(data, p => p.codp, ORDEN_PROCESOS);
        this.pageProcesos = 0;
        this.loading = false;
      },
      error: () => {
        this.listaProcesos = [];
        this.pageProcesos = 0;
        this.loading = false;
      }
    });
  }

  // guardar el cambio inmediato en la base de datos
  cambiarEstado(proceso: ProcesoAsignacionDTO) {
    if (!this.menuSeleccionado) return;

    proceso.asignado = !proceso.asignado;

    this.asignacionesService.toggleProcesoMenu(this.menuSeleccionado, proceso.codp, proceso.asignado).subscribe({
      next: () => {
        this.permisosService.notificarCambio();
        // si el filtro es "SI" o "NO", la fila sale de la lista: evitar pagina vacia
        this.ajustarPaginaProcesos();
      },
      error: () => {
        // revertir el checkbox si falla
        proceso.asignado = !proceso.asignado;
        this.ajustarPaginaProcesos();
      }
    });
  }

  // metodo vacio para el (keyup.enter) del HTML
  aplicarFiltro() { }

  // ================= FILTROS =================

  cambiarFiltroMenu(valor: string) {
    this.filtroMenu = valor;
    this.pageMenus = 0;
  }

  cambiarFiltroProceso(valor: string) {
    this.filtroProceso = valor;
    this.pageProcesos = 0;
  }

  cambiarFiltroAsignacion(valor: FiltroAsignacion) {
    this.filtroAsignacion = valor;
    this.pageProcesos = 0;
  }

  // filtro por nombre del menu
  get menusFiltrados(): any[] {
    const texto = this.filtroMenu.trim().toLowerCase();
    if (!texto) return this.listaMenus;
    return this.listaMenus.filter(m => (m.nombre || '').toLowerCase().includes(texto));
  }

  // filtro por nombre del proceso + estado de asignacion
  get procesosFiltrados(): ProcesoAsignacionDTO[] {
    const texto = this.filtroProceso.trim().toLowerCase();

    return this.listaProcesos.filter(p => {
      const coincideTexto = !texto || (p.nombre || '').toLowerCase().includes(texto);

      const coincideEstado =
        this.filtroAsignacion === 'todos' ? true :
        this.filtroAsignacion === 'si'  ? p.asignado === true :
                                          p.asignado === false;

      return coincideTexto && coincideEstado;
    });
  }

  // ================= PAGINACION (10 por lista, logica de personal) =================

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

  get menusPagina(): any[] {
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

  // ----- procesos -----
  get totalPaginasProcesos(): number {
    return Math.max(1, Math.ceil(this.procesosFiltrados.length / this.size));
  }

  get paginasProcesos(): number[] {
    const inicio = Math.max(0, this.pageProcesos - 2);
    const fin = Math.min(this.totalPaginasProcesos - 1, this.pageProcesos + 2);

    const paginas: number[] = [];
    for (let i = inicio; i <= fin; i++) {
      paginas.push(i);
    }
    return paginas;
  }

  get procesosPagina(): ProcesoAsignacionDTO[] {
    const inicio = this.pageProcesos * this.size;
    return this.procesosFiltrados.slice(inicio, inicio + this.size);
  }

  irAPaginaProcesos(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasProcesos) return;
    this.pageProcesos = pagina;
  }

  paginaAnteriorProcesos() {
    this.irAPaginaProcesos(this.pageProcesos - 1);
  }

  paginaSiguienteProcesos() {
    this.irAPaginaProcesos(this.pageProcesos + 1);
  }

  private ajustarPaginaProcesos() {
    const total = this.totalPaginasProcesos;
    if (this.pageProcesos > total - 1) {
      this.pageProcesos = total - 1;
    }
  }

  // contador de referencia para el usuario (sobre la lista completa, no la pagina)
  get totalAsignados(): number {
    return this.listaProcesos.filter(p => p.asignado).length;
  }
}