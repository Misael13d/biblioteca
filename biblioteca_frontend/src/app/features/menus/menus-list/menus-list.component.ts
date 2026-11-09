import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MenusService } from '../menus.service';
import { MenusDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { MenusFormComponent } from '../modals/menus-form/menus-form.component';

@Component({
  selector: 'app-menus-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, MenusFormComponent],
  templateUrl: './menus-list.component.html',
  styleUrls: ['./menus-list.component.css']
})
export class MenusListComponent implements OnInit {

  listaMenus: MenusDTO[] = [];
  loading: boolean = false;
  errorMessage: string = '';

  filtro: string = '';
  estado: number | null = null;

  page: number = 0;
  size: number = 10;
  paginas: number[] = [];
  totalPaginas: number = 0;
  totalRegistros: number = 0;

  mostrarConfirmModal: boolean = false;
  tituloModal: string = '';
  mensajeModal: string = '';
  textoConfirmarModal: string = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal: boolean = false;
  accionPendiente: (() => void) | null = null;

  mostrarFormModal: boolean = false;
  modoForm: 'crear' | 'modificar' = 'crear';
  menuSeleccionado: MenusDTO | null = null;

  codmResaltada: number | null = null;

  constructor(private menusService: MenusService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';
    this.menusService.listar(this.filtro || undefined, this.estado !== null ? this.estado : undefined, this.page, this.size).subscribe({
      next: (data) => {
        this.listaMenus = data;
        this.totalRegistros = data.length > 0 && data[0].totalRegistros !== undefined ? data[0].totalRegistros : 0;
        this.totalPaginas = Math.ceil(this.totalRegistros / this.size);
        this.actualizarPaginas();
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Error al cargar el listado.';
        this.loading = false;
      }
    });
  }

  aplicarFiltros() { this.page = 0; this.cargarListado(); }

  actualizarPaginas() {
    const inicio = Math.max(0, this.page - 2);
    const fin = Math.min(this.totalPaginas - 1, this.page + 2);
    this.paginas = [];
    for (let i = inicio; i <= fin; i++) { this.paginas.push(i); }
  }

  irAPagina(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginas) return;
    this.page = pagina;
    this.cargarListado();
  }

  abrirConfirmacion(titulo: string, mensaje: string, textoConfirmar: string, tipo: 'danger' | 'success' | 'warning' | 'info', accion: () => void, soloAceptar: boolean = false) {
    this.tituloModal = titulo;
    this.mensajeModal = mensaje;
    this.textoConfirmarModal = textoConfirmar;
    this.tipoModal = tipo;
    this.accionPendiente = accion;
    this.soloAceptarModal = soloAceptar;
    this.mostrarConfirmModal = true;
  }

  onConfirmarModal() {
    this.mostrarConfirmModal = false;
    if (this.accionPendiente) { this.accionPendiente(); this.accionPendiente = null; }
  }

  onCancelarModal() { this.mostrarConfirmModal = false; this.accionPendiente = null; }

  abrirCrear() { this.modoForm = 'crear'; this.menuSeleccionado = null; this.mostrarFormModal = true; }
  abrirModificar(menu: MenusDTO) { this.modoForm = 'modificar'; this.menuSeleccionado = menu; this.mostrarFormModal = true; }
  onCancelarForm() { this.mostrarFormModal = false; this.menuSeleccionado = null; }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.menusService.crear(datos).subscribe({
        next: (menuCreado) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarMenu(menuCreado.codm);
          this.cargarListado();
          this.mostrarMensajeExito('Menú registrado correctamente.');
        },
        error: (err) => { this.mostrarMensajeError(err?.error?.message || 'Error al crear el menú.'); }
      });
    } else {
      if (!this.menuSeleccionado) return;
      this.menusService.modificar(this.menuSeleccionado.codm, datos).subscribe({
        next: (menuActualizado) => {
          this.mostrarFormModal = false;
          const idx = this.encontrarIndice(menuActualizado.codm);
          if (idx !== -1) { this.listaMenus[idx] = menuActualizado; }
          this.resaltarMenu(menuActualizado.codm);
          this.mostrarMensajeExito('Menú modificado correctamente.');
        },
        error: (err) => { this.mostrarMensajeError(err?.error?.message || 'Error al modificar el menú.'); }
      });
    }
  }

  onEliminar(menu: MenusDTO) {
    this.abrirConfirmacion('Eliminar Menú', `Esta seguro de dar de baja el menú ${menu.nombre}?`, 'Aceptar', 'danger', () => {
      this.menusService.eliminar(menu.codm).subscribe({
        next: (menuActualizado) => {
          const idx = this.encontrarIndice(menuActualizado.codm);
          if (idx !== -1) { this.listaMenus[idx] = menuActualizado; }
          this.resaltarMenu(menuActualizado.codm);
          this.mostrarMensajeExito('Menú dado de baja correctamente.');
        },
        error: (err) => { this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.'); }
      });
    });
  }

  onHabilitar(menu: MenusDTO) {
    this.abrirConfirmacion('Habilitar Menú', `Esta seguro de habilitar el menú ${menu.nombre}?`, 'Aceptar', 'success', () => {
      this.menusService.habilitar(menu.codm).subscribe({
        next: (menuActualizado) => {
          const idx = this.encontrarIndice(menuActualizado.codm);
          if (idx !== -1) { this.listaMenus[idx] = menuActualizado; }
          this.resaltarMenu(menuActualizado.codm);
          this.mostrarMensajeExito('Menú habilitado correctamente.');
        },
        error: (err) => { this.mostrarMensajeError(err?.error?.message || 'Error al habilitar.'); }
      });
    });
  }

  mostrarMensajeExito(mensaje: string) { this.abrirConfirmacion('Exito', mensaje, 'Aceptar', 'success', () => {}, true); }
  mostrarMensajeError(mensaje: string) { this.abrirConfirmacion('Error', mensaje, 'Aceptar', 'danger', () => {}, true); }

  private encontrarIndice(codm: number): number { return this.listaMenus.findIndex(m => m.codm === codm); }
  
  private resaltarMenu(codm: number) {
    this.codmResaltada = codm;
    this.limpiarResaltadoDespuesDe(5000);
  }

  private limpiarResaltadoDespuesDe(ms: number) {
    const codmActual = this.codmResaltada;
    setTimeout(() => {
      if (this.codmResaltada === codmActual) { this.codmResaltada = null; }
    }, ms);
  }
}