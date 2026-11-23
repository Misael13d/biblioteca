import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PrestamosService } from '../prestamos.service';
import { PrestamoDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { PrestamoFormComponent } from '../modals/prestamo-form/prestamo-form.component';
import { PrestamoVerComponent } from '../modals/prestamo-ver/prestamo-ver.component';

@Component({
  selector: 'app-prestamos-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, PrestamoFormComponent, PrestamoVerComponent],
  templateUrl: './prestamos-list.component.html',
  styleUrls: ['./prestamos-list.component.css']
})
export class PrestamosListComponent implements OnInit {
  listaPrestamos: PrestamoDTO[] = [];
  prestamoSeleccionado: PrestamoDTO | null = null;
  
  loading = false;
  errorMessage = '';

  // Filtros
  filtro = '';
  fini = '';
  ffin = '';
  estado: number | null = 1;

  // Paginación
  page = 0;
  size = 10;
  paginas: number[] = [];
  totalPaginas = 0;

  // Modales
  mostrarConfirmModal = false;
  tituloModal = '';
  mensajeModal = '';
  textoConfirmarModal = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal = false;
  accionPendiente: (() => void) | null = null;

  mostrarFormModal = false;

  mostrarVerModal = false;
  prestamoVer: PrestamoDTO | null = null;

  constructor(private prestamosService: PrestamosService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.prestamosService.listar(
      this.filtro || undefined,
      undefined, // codp: la lista general no filtra por código de préstamo
      this.fini || undefined,
      this.ffin || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaPrestamos = data;
        const total = data.length > 0 && data[0].totalRegistros ? data[0].totalRegistros : 0;
        this.totalPaginas = Math.ceil(total / this.size);
        this.actualizarPaginas();
        this.loading = false;
        
        if (this.listaPrestamos.length > 0 && !this.prestamoSeleccionado) {
          this.seleccionarPrestamo(this.listaPrestamos[0]);
        }
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Error al cargar.';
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

  seleccionarPrestamo(prestamo: PrestamoDTO) {
    this.prestamoSeleccionado = prestamo;
  }

  abrirCrear() { this.mostrarFormModal = true; }
  onCancelarForm() { this.mostrarFormModal = false; }

  onGuardarForm(datos: any) {
    this.prestamosService.crear(datos).subscribe({
      next: () => {
        this.mostrarFormModal = false;
        this.page = 0;
        this.cargarListado();
        this.mostrarMensajeExito('Préstamo registrado correctamente.');
      },
      error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al crear.')
    });
  }

  onEliminar(prestamo: PrestamoDTO) {
    this.abrirConfirmacion('Eliminar Préstamo', `¿Dar de baja el préstamo #${prestamo.codp}?`, 'Aceptar', 'danger', () => {
      this.prestamosService.eliminar(prestamo.codp).subscribe({
        next: () => {
          this.cargarListado();
          this.mostrarMensajeExito('Préstamo dado de baja.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.')
      });
    });
  }

  abrirConfirmacion(titulo: string, mensaje: string, textoConfirmar: string, tipo: 'danger' | 'success' | 'warning' | 'info', accion: () => void, soloAceptar: boolean = false) {
    this.tituloModal = titulo; this.mensajeModal = mensaje; this.textoConfirmarModal = textoConfirmar;
    this.tipoModal = tipo; this.accionPendiente = accion; this.soloAceptarModal = soloAceptar;
    this.mostrarConfirmModal = true;
  }

    onVer(prestamo: PrestamoDTO) {
    this.prestamoVer = prestamo;
    this.mostrarVerModal = true;
  }

  onCerrarVer() {
    this.mostrarVerModal = false;
    this.prestamoVer = null;
  }

  onImprimir() {
    window.print();
  }

  onConfirmarModal() { this.mostrarConfirmModal = false; if (this.accionPendiente) { this.accionPendiente(); this.accionPendiente = null; } }
  onCancelarModal() { this.mostrarConfirmModal = false; this.accionPendiente = null; }
  mostrarMensajeExito(m: string) { this.abrirConfirmacion('Éxito', m, 'Aceptar', 'success', () => {}, true); }
  mostrarMensajeError(m: string) { this.abrirConfirmacion('Error', m, 'Aceptar', 'danger', () => {}, true); }
}