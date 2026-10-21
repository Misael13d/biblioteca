import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EditorialesService } from '../editoriales.service';
import { EditorialesDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { EditorialesFormComponent } from '../modals/editoriales-form/editoriales-form.component';

@Component({
  selector: 'app-editoriales-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, EditorialesFormComponent],
  templateUrl: './editoriales-list.component.html',
  styleUrls: ['./editoriales-list.component.css']
})
export class EditorialesListComponent implements OnInit {

  listaEditoriales: EditorialesDTO[] = [];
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
  editorialSeleccionada: EditorialesDTO | null = null;

  // resaltado
  codeResaltado: number | null = null;

  constructor(private editorialesService: EditorialesService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.editorialesService.listar(
      this.filtro || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaEditoriales = data;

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
    this.editorialSeleccionada = null;
    this.mostrarFormModal = true;
  }

  abrirModificar(editorial: EditorialesDTO) {
    this.modoForm = 'modificar';
    this.editorialSeleccionada = editorial;
    this.mostrarFormModal = true;
  }

  onCancelarForm() {
    this.mostrarFormModal = false;
    this.editorialSeleccionada = null;
  }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.editorialesService.crear(datos).subscribe({
        next: (editorialCreada) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarEditorial(editorialCreada.code);
          this.cargarListado();
          this.mostrarMensajeExito('Editorial registrada correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al crear la editorial.');
        }
      });
    } else {
      if (!this.editorialSeleccionada) return;

      this.editorialesService.modificar(this.editorialSeleccionada.code, datos).subscribe({
        next: (editorialActualizada) => {
          this.mostrarFormModal = false;

          const idx = this.encontrarIndice(editorialActualizada.code);
          if (idx !== -1) {
            this.listaEditoriales[idx] = editorialActualizada;
          }

          this.resaltarEditorial(editorialActualizada.code);
          this.mostrarMensajeExito('Editorial modificada correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar la editorial.');
        }
      });
    }
  }

  onEliminar(editorial: EditorialesDTO) {
    this.abrirConfirmacion(
      'Eliminar Editorial',
      `Esta seguro de dar de baja la editorial ${editorial.nombre}?`,
      'Aceptar',
      'danger',
      () => {
        this.editorialesService.eliminar(editorial.code).subscribe({
          next: (editorialActualizada) => {
            const idx = this.encontrarIndice(editorialActualizada.code);
            if (idx !== -1) {
              this.listaEditoriales[idx] = editorialActualizada;
            }
            this.resaltarEditorial(editorialActualizada.code);
            this.mostrarMensajeExito('Editorial dada de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  onHabilitar(editorial: EditorialesDTO) {
    this.abrirConfirmacion(
      'Habilitar Editorial',
      `Esta seguro de habilitar la editorial ${editorial.nombre}?`,
      'Aceptar',
      'success',
      () => {
        this.editorialesService.habilitar(editorial.code).subscribe({
          next: (editorialActualizada) => {
            const idx = this.encontrarIndice(editorialActualizada.code);
            if (idx !== -1) {
              this.listaEditoriales[idx] = editorialActualizada;
            }
            this.resaltarEditorial(editorialActualizada.code);
            this.mostrarMensajeExito('Editorial habilitada correctamente.');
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

  private encontrarIndice(code: number): number {
    return this.listaEditoriales.findIndex(e => e.code === code);
  }

  private resaltarEditorial(code: number) {
    this.codeResaltado = code;
    this.limpiarResaltadoDespuesDe(5000);
  }

  private limpiarResaltadoDespuesDe(ms: number) {
    const codeActual = this.codeResaltado;
    setTimeout(() => {
      if (this.codeResaltado === codeActual) {
        this.codeResaltado = null;
      }
    }, ms);
  }
}