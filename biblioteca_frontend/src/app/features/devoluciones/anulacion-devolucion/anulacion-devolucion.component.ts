import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DevolucionesService } from '../devoluciones.service';
import { DevolucionDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';

@Component({
  selector: 'app-anulacion-devolucion',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent],
  templateUrl: './anulacion-devolucion.component.html',
  styleUrls: ['./anulacion-devolucion.component.css']
})
export class AnulacionDevolucionComponent implements OnInit {

  listaDevoluciones: DevolucionDTO[] = [];
  devolucionSeleccionada: DevolucionDTO | null = null;

  loading: boolean = false;

  // filtros
  fini: string = '';
  ffin: string = '';
  filtro: string = '';
  estado: number | null = 1; // 1 = activas, 0 = bajas, null = todas

  // paginación
  page = 0;
  size = 10;
  paginas: number[] = [];
  totalPaginas = 0;

  // modal
  mostrarConfirmModal = false;
  tituloModal = '';
  mensajeModal = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal = false;
  accionPendiente: (() => void) | null = null;

  constructor(private devolucionesService: DevolucionesService) {}

  ngOnInit(): void {
    this.cargarDevoluciones();
  }

  cargarDevoluciones() {
    this.loading = true;
    this.devolucionesService.listar(
      this.filtro || undefined,
      this.formatearFecha(this.fini),
      this.formatearFecha(this.ffin),
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaDevoluciones = data;
        const total = data.length > 0 && data[0].totalRegistros ? data[0].totalRegistros : 0;
        this.totalPaginas = Math.ceil(total / this.size);
        this.actualizarPaginas();
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  aplicarFiltros() {
    this.page = 0;
    this.cargarDevoluciones();
  }

  actualizarPaginas() {
    const inicio = Math.max(0, this.page - 2);
    const fin = Math.min(this.totalPaginas - 1, this.page + 2);
    this.paginas = [];
    for (let i = inicio; i <= fin; i++) {
      this.paginas.push(i);
    }
  }

  irAPagina(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginas) return;
    this.page = pagina;
    this.cargarDevoluciones();
  }

  // El input type="date" entrega yyyy-MM-dd; el backend espera dd/MM/yyyy
  private formatearFecha(fecha: string): string | undefined {
    if (!fecha) return undefined;
    if (fecha.includes('/')) return fecha;
    const [anio, mes, dia] = fecha.split('-');
    return `${dia}/${mes}/${anio}`;
  }

  seleccionarDevolucion(d: DevolucionDTO) {
    this.devolucionSeleccionada = d;
  }

  abrirConfirmacion(titulo: string, mensaje: string, tipo: 'danger' | 'success' | 'warning' | 'info', accion: () => void, soloAceptar: boolean = false) {
    this.tituloModal = titulo;
    this.mensajeModal = mensaje;
    this.tipoModal = tipo;
    this.accionPendiente = accion;
    this.soloAceptarModal = soloAceptar;
    this.mostrarConfirmModal = true;
  }

  onConfirmarModal() {
    this.mostrarConfirmModal = false;
    if (this.accionPendiente) {
      this.accionPendiente();
      this.accionPendiente = null;
    }
  }

  onCancelarModal() {
    this.mostrarConfirmModal = false;
    this.accionPendiente = null;
  }

  anularDevolucion() {
    if (!this.devolucionSeleccionada) return;

    if (this.devolucionSeleccionada.estado === 0) {
      this.abrirConfirmacion('Aviso', 'Esta devolución ya está anulada.', 'warning', () => {}, true);
      return;
    }

    this.abrirConfirmacion(
      'Anular Devolución',
      '¿Está seguro de anular esta devolución? Los libros volverán a estado Prestado.',
      'danger',
      () => {
        this.devolucionesService.anular(this.devolucionSeleccionada!.codd).subscribe({
          next: () => {
            this.devolucionSeleccionada = null;
            this.cargarDevoluciones();
            this.abrirConfirmacion('Éxito', 'Devolución anulada correctamente.', 'success', () => {}, true);
          },
          error: (err) => {
            this.abrirConfirmacion('Error', err.error?.message || 'Error al anular.', 'danger', () => {}, true);
          }
        });
      }
    );
  }
}