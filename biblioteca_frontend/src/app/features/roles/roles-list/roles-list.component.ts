import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RolesService } from '../roles.service';
import { RolesDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { RolesFormComponent } from '../modals/roles-form/roles-form.component';

@Component({
  selector: 'app-roles-list', // <-- Corregido
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, RolesFormComponent],
  templateUrl: './roles-list.component.html',
  styleUrls: ['./roles-list.component.css']
})
export class RolesListComponent implements OnInit {

  listaRoles: RolesDTO[] = [];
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
  rolSeleccionado: RolesDTO | null = null;

  // resaltado
  codrResaltada: number | null = null; // <-- Corregido

  constructor(private rolesService: RolesService) {}

  ngOnInit(): void {
    this.cargarListado();
  }

  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.rolesService.listar(
      this.filtro || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaRoles = data;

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
    this.rolSeleccionado = null;
    this.mostrarFormModal = true;
  }

  abrirModificar(rol: RolesDTO) {
    this.modoForm = 'modificar';
    this.rolSeleccionado = rol;
    this.mostrarFormModal = true;
  }

  onCancelarForm() {
    this.mostrarFormModal = false;
    this.rolSeleccionado = null;
  }

  onGuardarForm(datos: any) {
    if (this.modoForm === 'crear') {
      this.rolesService.crear(datos).subscribe({
        next: (rolCreado) => {
          this.page = 0;
          this.mostrarFormModal = false;
          this.resaltarRol(rolCreado.codr);
          this.cargarListado();
          this.mostrarMensajeExito('Rol registrado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al crear el rol.');
        }
      });
    } else {
      if (!this.rolSeleccionado) return;

      // Corregido: usar this.rolSeleccionado.codr en lugar de this.rolesService.codr
      this.rolesService.modificar(this.rolSeleccionado.codr, datos).subscribe({
        next: (rolActualizado) => {
          this.mostrarFormModal = false;

          const idx = this.encontrarIndice(rolActualizado.codr);
          if (idx !== -1) {
            this.listaRoles[idx] = rolActualizado;
          }

          this.resaltarRol(rolActualizado.codr); // Corregido
          this.mostrarMensajeExito('Rol modificado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar el rol.');
        }
      });
    }
  }

  // Corregido: el parametro es 'rol' y usamos 'RolesDTO'
  onEliminar(rol: RolesDTO) {
    this.abrirConfirmacion(
      'Eliminar Rol',
      `Esta seguro de dar de baja el rol ${rol.nombre}?`,
      'Aceptar',
      'danger',
      () => {
        this.rolesService.eliminar(rol.codr).subscribe({
          next: (rolActualizado) => {
            const idx = this.encontrarIndice(rolActualizado.codr);
            if (idx !== -1) {
              this.listaRoles[idx] = rolActualizado;
            }
            this.resaltarRol(rolActualizado.codr);
            this.mostrarMensajeExito('Rol dado de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  // Corregido: el parametro es 'rol' y usamos 'RolesDTO'
  onHabilitar(rol: RolesDTO) {
    this.abrirConfirmacion(
      'Habilitar Rol',
      `Esta seguro de habilitar el rol ${rol.nombre}?`,
      'Aceptar',
      'success',
      () => {
        this.rolesService.habilitar(rol.codr).subscribe({
          next: (rolActualizado) => {
            const idx = this.encontrarIndice(rolActualizado.codr);
            if (idx !== -1) {
              this.listaRoles[idx] = rolActualizado;
            }
            this.resaltarRol(rolActualizado.codr);
            this.mostrarMensajeExito('Rol habilitado correctamente.');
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

  // Corregido: busca en listaRoles usando codr
  private encontrarIndice(codr: number): number {
    return this.listaRoles.findIndex(r => r.codr === codr);
  }

  // Corregido: nombre del metodo y variable
  private resaltarRol(codr: number) {
    this.codrResaltada = codr;
    this.limpiarResaltadoDespuesDe(5000);
  }

  // Corregido: usa codrResaltada
  private limpiarResaltadoDespuesDe(ms: number) {
    const codrActual = this.codrResaltada;
    setTimeout(() => {
      if (this.codrResaltada === codrActual) {
        this.codrResaltada = null;
      }
    }, ms);
  }
}