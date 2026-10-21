import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AreasService } from '../areas.service';
import { AreasDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { AreasFormComponent } from '../modals/areas-form/areas-form.component';

@Component({
  selector: 'app-areas-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, AreasFormComponent],
  templateUrl: './areas-list.component.html',
  styleUrls: ['./areas-list.component.css']
})
export class AreasListComponent implements OnInit {

  listaAreas: AreasDTO[] = [];
  loading: boolean = false;
  errorMessage: string = '';

  // filtros
  filtro: string = '';
  estado: number | null = null;

  // paginacion
  page: number = 0;
  size: number = 10;
  paginas: number[] = [];
  totalPaginas: number = 0;
  totalRegistros: number = 0;

  // modal confirmacion
  mostrarConfirmModal: boolean = false;
  tituloModal: string = '';
  mensajeModal: string = '';
  textoConfirmarModal: string = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal: boolean = false;
  accionPendiente: (() => void) | null = null;

  // modal form
  mostrarFormModal: boolean = false;
  modoForm: 'crear' | 'modificar' = 'crear';
  areaSeleccionada: AreasDTO | null = null;

  // resaltado
  codaResaltada: number | null = null;

  constructor(private areasService: AreasService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.areasService.listar(
      this.filtro || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaAreas = data;

        if (data && data.length > 0 && data[0].totalRegistros !== undefined) {
          this.totalRegistros = data[0].totalRegistros;
        } else {
          this.totalRegistros = 0;
        }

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

  aplicarFiltros() {
    this.page = 0;
    this.cargarListado();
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
    this.cargarListado();
  }

  // confirmacion reutilizable
  abrirConfirmacion(
    titulo: string,
    mensaje: string,
    textoConfirmar: string,
    tipo: 'danger' | 'success' | 'warning' | 'info',
    accion: () => void,
    soloAceptar: boolean = false
  ) {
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
    if (this.accionPendiente) {
      this.accionPendiente();
      this.accionPendiente = null;
    }
  }

  onCancelarModal() {
    this.mostrarConfirmModal = false;
    this.accionPendiente = null;
  }

  // abrir form
  abrirCrear() {
    this.modoForm = 'crear';
    this.areaSeleccionada = null;
    this.mostrarFormModal = true;
  }

  abrirModificar(area: AreasDTO) {
    this.modoForm = 'modificar';
    this.areaSeleccionada = area;
    this.mostrarFormModal = true;
  }

  onCancelarForm() {
    this.mostrarFormModal = false;
    this.areaSeleccionada = null;
  }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.areasService.crear(datos).subscribe({
        next: (areaCreada) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarArea(areaCreada.coda);
          this.cargarListado();
          this.mostrarMensajeExito('Area registrada correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al crear el area.');
        }
      });
    } else {
      if (!this.areaSeleccionada) return;

      this.areasService.modificar(this.areaSeleccionada.coda, datos).subscribe({
        next: (areaActualizada) => {
          this.mostrarFormModal = false;

          const idx = this.encontrarIndice(areaActualizada.coda);
          if (idx !== -1) {
            this.listaAreas[idx] = areaActualizada;
          }

          this.resaltarArea(areaActualizada.coda);
          this.mostrarMensajeExito('Area modificada correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar el area.');
        }
      });
    }
  }

  onEliminar(area: AreasDTO) {
    this.abrirConfirmacion(
      'Eliminar Area',
      `Esta seguro de dar de baja el area ${area.nombre}?`,
      'Aceptar',
      'danger',
      () => {
        this.areasService.eliminar(area.coda).subscribe({
          next: (areaActualizada) => {
            const idx = this.encontrarIndice(areaActualizada.coda);
            if (idx !== -1) {
              this.listaAreas[idx] = areaActualizada;
            }
            this.resaltarArea(areaActualizada.coda);
            this.mostrarMensajeExito('Area dada de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  onHabilitar(area: AreasDTO) {
    this.abrirConfirmacion(
      'Habilitar Area',
      `Esta seguro de habilitar el area ${area.nombre}?`,
      'Aceptar',
      'success',
      () => {
        this.areasService.habilitar(area.coda).subscribe({
          next: (areaActualizada) => {
            const idx = this.encontrarIndice(areaActualizada.coda);
            if (idx !== -1) {
              this.listaAreas[idx] = areaActualizada;
            }
            this.resaltarArea(areaActualizada.coda);
            this.mostrarMensajeExito('Area habilitada correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al habilitar.');
          }
        });
      }
    );
  }

  mostrarMensajeExito(mensaje: string) {
    this.abrirConfirmacion('Exito', mensaje, 'Aceptar', 'success', () => {}, true);
  }

  mostrarMensajeError(mensaje: string) {
    this.abrirConfirmacion('Error', mensaje, 'Aceptar', 'danger', () => {}, true);
  }

  private encontrarIndice(coda: number): number {
    return this.listaAreas.findIndex(a => a.coda === coda);
  }

  private resaltarArea(coda: number) {
    this.codaResaltada = coda;
    this.limpiarResaltadoDespuesDe(5000);
  }

  private limpiarResaltadoDespuesDe(ms: number) {
    const codaActual = this.codaResaltada;
    setTimeout(() => {
      if (this.codaResaltada === codaActual) {
        this.codaResaltada = null;
      }
    }, ms);
  }
}