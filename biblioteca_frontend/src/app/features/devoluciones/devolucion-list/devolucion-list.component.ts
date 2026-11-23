import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DevolucionesService } from '../devoluciones.service';
import { PrestamosService } from '../../prestamos/prestamos.service';
import { PrestamoDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';

@Component({
  selector: 'app-devolucion-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent],
  templateUrl: './devolucion-list.component.html',
  styleUrls: ['./devolucion-list.component.css']
})
export class DevolucionListComponent implements OnInit {

  listaPrestamos: PrestamoDTO[] = [];
  prestamoSeleccionado: PrestamoDTO | null = null;
  librosSeleccionados: { [key: number]: boolean } = {};

  loading: boolean = false;

  // filtros exactos del pdf
  fini: string = '';
  ffin: string = '';
  filtro: string = '';
  nroPrestamo: number | null = null;
  estadoFiltro: number = 1; // 1 = prestados, 0 = devueltos

  // modal
  mostrarConfirmModal = false;
  tituloModal = '';
  mensajeModal = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal = false;
  accionPendiente: (() => void) | null = null;

  constructor(
    private prestamosService: PrestamosService,
    private devolucionesService: DevolucionesService
  ) {}

  ngOnInit(): void {
    this.cargarPrestamos();
  }

  cargarPrestamos() {
    this.loading = true;
    // se asume que el backend ahora acepta el parametro nroPrestamo
    this.prestamosService.listar(
      this.filtro || undefined,
      this.nroPrestamo || undefined,
      this.fini || undefined,
      this.ffin || undefined,
      this.estadoFiltro,
      0,
      50
    ).subscribe({
      next: (data) => {
        this.listaPrestamos = data;
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  seleccionarPrestamo(p: PrestamoDTO) {
    this.prestamoSeleccionado = p;
    this.librosSeleccionados = {};
    // marcar por defecto los que aun estan prestados
    p.detalles.forEach(det => {
      if (det.estado === 1) this.librosSeleccionados[det.codinv] = true;
    });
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

  onGuardarDevolucion() {
    if (!this.prestamoSeleccionado) return;

    const codinvs = Object.keys(this.librosSeleccionados)
      .filter(key => this.librosSeleccionados[Number(key)])
      .map(Number);

    if (codinvs.length === 0) {
      this.abrirConfirmacion('Aviso', 'Debe seleccionar al menos un ejemplar para devolver.', 'warning', () => {}, true);
      return;
    }

    const hoy = new Date();
    const fechaStr = `${String(hoy.getDate()).padStart(2, '0')}/${String(hoy.getMonth() + 1).padStart(2, '0')}/${hoy.getFullYear()}`;

    const dto = {
      fecha: fechaStr,
      codp: this.prestamoSeleccionado.codp,
      listaCodinv: codinvs
    };

    this.devolucionesService.crear(dto).subscribe({
      next: () => {
        this.prestamoSeleccionado = null;
        this.cargarPrestamos();
        this.abrirConfirmacion('Éxito', 'Devolución registrada exitosamente.', 'success', () => {}, true);
      },
      error: (err) => {
        this.abrirConfirmacion('Error', err.error?.message || 'Error al guardar.', 'danger', () => {}, true);
      }
    });
  }

  // solo mostramos en el detalle los que aun no han sido devueltos
  get librosParaDevolver() {
    return this.prestamoSeleccionado?.detalles || [];
  }
}