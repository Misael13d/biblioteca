import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PersonalService } from '../personal.service';
import { PersonalDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../modals/confirm-modal.component';
import { PersonalFormComponent } from '../modals/personal-form/personal-form.component';
import { PersonalAccesoComponent } from '../modals/personal-acceso/personal-acceso.component';
import { PersonalVerComponent } from '../modals/personal-ver/personal-ver.component';

@Component({
  selector: 'app-personal-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, PersonalFormComponent, PersonalAccesoComponent, PersonalVerComponent],
  templateUrl: './personal-list.component.html',
  styleUrls: ['./personal-list.component.css']
})
export class PersonalListComponent implements OnInit {

  listaPersonal: PersonalDTO[] = [];
  loading: boolean = false;
  errorMessage: string = '';
  

  //filtros
  filtro: string = '';
  tipoper: string = '';
  estado: number | null = null;

  //paginacion
  page: number = 0;
  size: number = 10;

  mostrarConfirmModal: boolean = false;
  tituloModal: string = '';
  mensajeModal: string = '';
  textoConfirmarModal: string = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal: boolean = false;
  accionPendiente: (() => void) | null = null;

  //personal
  mostrarFormModal: boolean = false;
  modoForm: 'crear' | 'modificar' = 'crear';
  personalSeleccionado: PersonalDTO | null = null;

  mostrarAccesoModal: boolean = false;
  personalAcceso: PersonalDTO | null = null;

  mostrarVerModal: boolean = false;
  personalVer: PersonalDTO | null = null;

  totalRegistros: number = 0;

  constructor(
    private personalService: PersonalService
  ) {}

  ngOnInit(): void {
    this.cargarListado();
  }


  cargarListado() {
    this.loading = true;
    this.errorMessage = '';

    this.personalService.listar(
      this.filtro || undefined,
      this.tipoper || undefined,
      this.estado !== null ? this.estado : undefined,
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaPersonal = data;

        //obtener todos los registros
        if (data && data.length > 0 && data[0].totalRegistros !== undefined) {
          this.totalRegistros = data[0].totalRegistros;
        } else {
          this.totalRegistros = 0;
        }

        //total paginas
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

  //filtros
  aplicarFiltros() {
    this.page = 0;
    this.cargarListado();
  }


  // paginacion
  paginaAnterior() {
    if (this.page > 0) {
      this.page--;
      this.cargarListado();
    }
  }

  paginaSiguiente() {
    this.page++;
    this.cargarListado();
  }

  // url de la fotografia
  getFotoUrl(foto: string | null): string {
    return this.personalService.getFotoUrl(foto);
  }

  // Propiedades adicionales para el paginador
  paginas: number[] = [];   // numeros de página a mostrar
  totalPaginas: number = 0;

  // Actualizar lista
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


  // Método para abrir el modal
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

  // Al confirmar
  onConfirmarModal() {
    this.mostrarConfirmModal = false;
    if (this.accionPendiente) {
      this.accionPendiente();
      this.accionPendiente = null;
    }
  }

  // Al cancelar
  onCancelarModal() {
    this.mostrarConfirmModal = false;
    this.accionPendiente = null;
  }

  // abrir el form crear
  abrirCrear() {
    this.modoForm = 'crear';
    this.personalSeleccionado = null;
    this.mostrarFormModal = true;
  }

  // abrir el form modificar
  abrirModificar(persona: PersonalDTO) {
    this.modoForm = 'modificar';
    this.personalSeleccionado = persona;
    this.mostrarFormModal = true;
  }

  // cancelar
  onCancelarForm() {
    this.mostrarFormModal = false;
    this.personalSeleccionado = null;
  }


  // Guardar el form
  onGuardarForm(evento: any) {
    const { datos, archivo } = evento;

    if (this.modoForm === 'crear') {
      //llama al servicio crear
      this.personalService.crear(datos).subscribe({
        next: (personaCreada) => {
          // Si hay archivo, subirlo después de crear
          if (archivo) {
            this.personalService.subirFoto(personaCreada.codper, archivo).subscribe({
              next: () => {
                this.mostrarFormModal = false;
                this.cargarListado();
                this.mostrarMensajeExito('Persona registrada correctamente');
              },
              error: (err) => {
                this.mostrarMensajeExito('Persona registrada, pero la foto no se pudo subir');
              }
            });
          } else {
            this.mostrarFormModal = false;
            this.cargarListado();
            this.mostrarMensajeExito('Persona registrada correctamente');
          }
        },
        error: (err) => {
          alert(err?.error?.message || 'Error al crear');
        }
      });
    } else {
      // Modificar
      if (!this.personalSeleccionado) return;

      this.personalService.modificar(this.personalSeleccionado.codper, datos).subscribe({
        next: () => {
          // Si hay archivo nuevo, subirlo
          if (archivo) {
            this.personalService.subirFoto(this.personalSeleccionado!.codper, archivo).subscribe({
              next: () => {
                this.mostrarFormModal = false;
                this.cargarListado();
                this.mostrarMensajeExito('Persona modificada correctamente');
              },
              error: () => {
                this.mostrarFormModal = false;
                this.cargarListado();
                this.mostrarMensajeExito('Persona modificada, pero la foto no se pudo actualizar');
              }
            });
          } else {
            this.mostrarFormModal = false;
            this.cargarListado();
            this.mostrarMensajeExito('Persona modificada correctamente');
          }
        },
        error: (err) => {
          alert(err?.error?.message || 'Error al modificar');
        }
      });
    }
  }

  // Mostrar mensaje de éxito usando el mismo modal
  mostrarMensajeExito(mensaje: string) {
    this.abrirConfirmacion(
      'Éxito',
      mensaje,
      'Aceptar',
      'success',
      () => {},   // no hace nada al confirmar
      true        // soloAceptar
    );
  }

  onAcceso(persona: PersonalDTO) {
    this.personalAcceso = persona;
    this.mostrarAccesoModal = true;
  }

  onCancelarAcceso() {
    this.mostrarAccesoModal = false;
    this.personalAcceso = null;
  }

  onGuardarAcceso(datos: any) {
    if (!this.personalAcceso) return;

    const esAsignar = !this.personalAcceso.tieneAcceso;

    if (esAsignar) {
      // POST /personal/{codper}/acceso
      this.personalService.asignarAcceso(this.personalAcceso.codper, {
        login: datos.login,
        password: datos.password,
        repetirPassword: datos.repetirPassword
      }).subscribe({
        next: () => {
          this.mostrarAccesoModal = false;
          this.personalAcceso = null;
          this.cargarListado();
          this.mostrarMensajeExito('Acceso asignado correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al asignar acceso.');
        }
      });
    } else {
      // PUT /personal/{codper}/password
      this.personalService.modificarPassword(this.personalAcceso.codper, {
        password: datos.password,
        repetirPassword: datos.repetirPassword
      }).subscribe({
        next: () => {
          this.mostrarAccesoModal = false;
          this.personalAcceso = null;
          this.mostrarMensajeExito('Contraseña modificada correctamente.');
        },
        error: (err) => {
          this.mostrarMensajeError(err?.error?.message || 'Error al modificar la contraseña.');
        }
      });
    }
  }


  // Eliminar
  onEliminar(persona: PersonalDTO) {
    this.abrirConfirmacion(
      'Eliminar Personal',
      `¿Está seguro de eliminar los datos de ${persona.nombre} ${persona.ap || ''} ${persona.am || ''}?`,
      'Aceptar',
      'danger',
      () => {
        this.personalService.eliminar(persona.codper).subscribe({
          next: () => {
            this.cargarListado();
            this.mostrarMensajeExito('Persona dada de baja correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.');
          }
        });
      }
    );
  }

  // Habilitar
  onHabilitar(persona: PersonalDTO) {
    this.abrirConfirmacion(
      'Habilitar Personal',
      `¿Está seguro de habilitar a ${persona.nombre} ${persona.ap || ''} ${persona.am || ''}?`,
      'Aceptar',
      'success',
      () => {
        this.personalService.habilitar(persona.codper).subscribe({
          next: () => {
            this.cargarListado();
            this.mostrarMensajeExito('Persona habilitada correctamente.');
          },
          error: (err) => {
            this.mostrarMensajeError(err?.error?.message || 'Error al habilitar.');
          }
        });
      }
    );
  }

  // Auxiliar para mostrar error
  mostrarMensajeError(mensaje: string) {
    this.abrirConfirmacion(
      'Error',
      mensaje,
      'Aceptar',
      'danger',
      () => {},
      true
    );
  }

  onVer(persona: PersonalDTO) {
    this.personalVer = persona;
    this.mostrarVerModal = true;
  }

  onCerrarVer() {
    this.mostrarVerModal = false;
    this.personalVer = null;
  }

}