import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AutoresService } from '../autores.service';
import { AutoresDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { AutoresFormComponent } from '../modals/autores-form/autores-form.component';
import { AutoresVerComponent } from '../modals/autores-ver/autores-ver.component';

@Component({
  selector: 'app-autores-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, AutoresFormComponent, AutoresVerComponent],
  templateUrl: './autores-list.component.html',
  styleUrls: ['./autores-list.component.css']
})
export class AutoresListComponent implements OnInit {

  listaAutores: AutoresDTO[] = [];
  loading: boolean = false;
  errorMessage: string = '';

  // filtros
  filtro: string = '';
  estado: number | null = null;

  // paginacion
  page: number = 0;
  size: number = 15;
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
  autorSeleccionado: AutoresDTO | null = null;

  // modal ver
  mostrarVerModal: boolean = false;
  autorVer: AutoresDTO | null = null;

  // resaltado
  codaResaltada: number | null = null;

  constructor(private autoresService: AutoresService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.autoresService.listar(
      this.filtro || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaAutores = data;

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
    this.autorSeleccionado = null;
    this.mostrarFormModal = true;
  }

  abrirModificar(autor: AutoresDTO) {
    this.modoForm = 'modificar';
    this.autorSeleccionado = autor;
    this.mostrarFormModal = true;
  }

  onCancelarForm() {
    this.mostrarFormModal = false;
    this.autorSeleccionado = null;
  }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.autoresService.crear(datos).subscribe({
        next: (autorCreado) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarAutor(autorCreado.coda);
          this.cargarListado();
          this.mostrarMensajeExito('Autor registrado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al crear el autor.');
        }
      });
    } else {
      if (!this.autorSeleccionado) return;

      this.autoresService.modificar(this.autorSeleccionado.coda, datos).subscribe({
        next: (autorActualizado) => {
          this.mostrarFormModal = false;

          const idx = this.encontrarIndice(autorActualizado.coda);
          if (idx !== -1) {
            this.listaAutores[idx] = autorActualizado;
          }

          this.resaltarAutor(autorActualizado.coda);
          this.mostrarMensajeExito('Autor modificado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar el autor.');
        }
      });
    }
  }

  onEliminar(autor: AutoresDTO) {
    this.abrirConfirmacion(
      'Eliminar Autor',
      `Esta seguro de dar de baja al autor ${autor.nombre} ${autor.ap || ''} ${autor.am || ''}?`,
      'Aceptar',
      'danger',
      () => {
        this.autoresService.eliminar(autor.coda).subscribe({
          next: (autorActualizado) => {
            const idx = this.encontrarIndice(autorActualizado.coda);
            if (idx !== -1) {
              this.listaAutores[idx] = autorActualizado;
            }
            this.resaltarAutor(autorActualizado.coda);
            this.mostrarMensajeExito('Autor dado de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  onHabilitar(autor: AutoresDTO) {
    this.abrirConfirmacion(
      'Habilitar Autor',
      `Esta seguro de habilitar al autor ${autor.nombre} ${autor.ap || ''} ${autor.am || ''}?`,
      'Aceptar',
      'success',
      () => {
        this.autoresService.habilitar(autor.coda).subscribe({
          next: (autorActualizado) => {
            const idx = this.encontrarIndice(autorActualizado.coda);
            if (idx !== -1) {
              this.listaAutores[idx] = autorActualizado;
            }
            this.resaltarAutor(autorActualizado.coda);
            this.mostrarMensajeExito('Autor habilitado correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al habilitar.');
          }
        });
      }
    );
  }

  onVer(autor: AutoresDTO) {
    this.autorVer = autor;
    this.mostrarVerModal = true;
  }

  onCerrarVer() {
    this.mostrarVerModal = false;
    this.autorVer = null;
  }

  mostrarMensajeExito(mensaje: string) {
    this.abrirConfirmacion('Exito', mensaje, 'Aceptar', 'success', () => {}, true);
  }

  mostrarMensajeError(mensaje: string) {
    this.abrirConfirmacion('Error', mensaje, 'Aceptar', 'danger', () => {}, true);
  }

  private encontrarIndice(coda: number): number {
    return this.listaAutores.findIndex(a => a.coda === coda);
  }

  private resaltarAutor(coda: number) {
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