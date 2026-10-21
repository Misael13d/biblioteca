import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TiposService } from '../tipos.service';
import { TiposDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { TiposFormComponent } from '../modals/tipos-form/tipos-form.component';

@Component({
  selector: 'app-tipos-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, TiposFormComponent],
  templateUrl: './tipos-list.component.html',
  styleUrls: ['./tipos-list.component.css']
})
export class TiposListComponent implements OnInit {

  listaTipos: TiposDTO[] = [];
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
  tipoSeleccionado: TiposDTO | null = null;

  // resaltado
  codtipoResaltado: number | null = null;

  constructor(private tiposService: TiposService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.tiposService.listar(
      this.filtro || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaTipos = data;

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
    this.tipoSeleccionado = null;
    this.mostrarFormModal = true;
  }

  abrirModificar(tipo: TiposDTO) {
    this.modoForm = 'modificar';
    this.tipoSeleccionado = tipo;
    this.mostrarFormModal = true;
  }

  onCancelarForm() {
    this.mostrarFormModal = false;
    this.tipoSeleccionado = null;
  }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.tiposService.crear(datos).subscribe({
        next: (tipoCreado) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarTipo(tipoCreado.codtipo);
          this.cargarListado();
          this.mostrarMensajeExito('Tipo registrado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al crear el tipo.');
        }
      });
    } else {
      if (!this.tipoSeleccionado) return;

      this.tiposService.modificar(this.tipoSeleccionado.codtipo, datos).subscribe({
        next: (tipoActualizado) => {
          this.mostrarFormModal = false;

          const idx = this.encontrarIndice(tipoActualizado.codtipo);
          if (idx !== -1) {
            this.listaTipos[idx] = tipoActualizado;
          }

          this.resaltarTipo(tipoActualizado.codtipo);
          this.mostrarMensajeExito('Tipo modificado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar el tipo.');
        }
      });
    }
  }

  onEliminar(tipo: TiposDTO) {
    this.abrirConfirmacion(
      'Eliminar Tipo',
      `Esta seguro de dar de baja el tipo ${tipo.nombre}?`,
      'Aceptar',
      'danger',
      () => {
        this.tiposService.eliminar(tipo.codtipo).subscribe({
          next: (tipoActualizado) => {
            const idx = this.encontrarIndice(tipoActualizado.codtipo);
            if (idx !== -1) {
              this.listaTipos[idx] = tipoActualizado;
            }
            this.resaltarTipo(tipoActualizado.codtipo);
            this.mostrarMensajeExito('Tipo dado de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  onHabilitar(tipo: TiposDTO) {
    this.abrirConfirmacion(
      'Habilitar Tipo',
      `Esta seguro de habilitar el tipo ${tipo.nombre}?`,
      'Aceptar',
      'success',
      () => {
        this.tiposService.habilitar(tipo.codtipo).subscribe({
          next: (tipoActualizado) => {
            const idx = this.encontrarIndice(tipoActualizado.codtipo);
            if (idx !== -1) {
              this.listaTipos[idx] = tipoActualizado;
            }
            this.resaltarTipo(tipoActualizado.codtipo);
            this.mostrarMensajeExito('Tipo habilitado correctamente.');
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

  private encontrarIndice(codtipo: number): number {
    return this.listaTipos.findIndex(t => t.codtipo === codtipo);
  }

  private resaltarTipo(codtipo: number) {
    this.codtipoResaltado = codtipo;
    this.limpiarResaltadoDespuesDe(5000);
  }

  private limpiarResaltadoDespuesDe(ms: number) {
    const codtipoActual = this.codtipoResaltado;
    setTimeout(() => {
      if (this.codtipoResaltado === codtipoActual) {
        this.codtipoResaltado = null;
      }
    }, ms);
  }
}