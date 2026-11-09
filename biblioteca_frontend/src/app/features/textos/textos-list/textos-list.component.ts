import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TextosService } from '../textos.service';
import { TextosDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { TextosFormComponent } from '../modals/textos-form/textos-form.component';
import { AreasService } from '../../areas/areas.service';
import { EditorialesService } from '../../editoriales/editoriales.service';
import { TiposService } from '../../tipos/tipos.service';

@Component({
  selector: 'app-textos-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, TextosFormComponent],
  templateUrl: './textos-list.component.html',
  styleUrls: ['./textos-list.component.css']
})
export class TextosListComponent implements OnInit {
  listaTextos: TextosDTO[] = [];
  listaAreas: any[] = [];
  listaEditoriales: any[] = [];
  listaTipos: any[] = [];
mostrarVerModal = false;
  textoVer: TextosDTO | null = null;
  
  
  loading: boolean = false;
  errorMessage: string = '';

  // filtros
  filtro: string = '';
  coda: number | null = null;
  code: number | null = null;
  estado: number | null = null;
  codtipo: number | null = null;

  // paginacion
  page: number = 0;
  size: number = 10;
  paginas: number[] = [];
  totalPaginas: number = 0;
  totalRegistros: number = 0;

  // modales
  mostrarConfirmModal: boolean = false;
  tituloModal: string = '';
  mensajeModal: string = '';
  textoConfirmarModal: string = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal: boolean = false;
  accionPendiente: (() => void) | null = null;

  mostrarFormModal: boolean = false;
  modoForm: 'crear' | 'modificar' = 'crear';
  textoSeleccionado: TextosDTO | null = null;

  codtResaltada: number | null = null;

  constructor(
    private textosService: TextosService,
    private areasService: AreasService,
    private editorialesService: EditorialesService,
    private tiposService: TiposService
  ) {}

  ngOnInit(): void {
    this.cargarCombos();
    this.cargarListado();
  }

  cargarCombos() {
    this.areasService.listar(undefined, 1, 0, 100).subscribe(data => this.listaAreas = data);
    this.editorialesService.listar(undefined, 1, 0, 100).subscribe(data => this.listaEditoriales = data);
    this.tiposService.listar(undefined, 1, 0, 100).subscribe(data => this.listaTipos = data);
  }

  cargarListado() {
    this.loading = true;
    this.textosService.listar(
      this.filtro || undefined,       // 1. filtro
      this.code || undefined,         // 2. Editorial (code)
      this.coda || undefined,         // 3. Área (coda)
      this.codtipo || undefined,      // 4. Tipo (codtipo)
      this.estado !== null ? this.estado : undefined, // 5. Estado
      this.page,
      this.size
    ).subscribe({
      next: (data) => {
        this.listaTextos = data;
        this.totalRegistros = data.length > 0 && data[0].totalRegistros ? data[0].totalRegistros : 0;
        this.totalPaginas = Math.ceil(this.totalRegistros / this.size);
        this.actualizarPaginas();
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Error al cargar textos.';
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

  // Confirmaciones
  abrirConfirmacion(titulo: string, mensaje: string, textoConfirmar: string, tipo: 'danger' | 'success' | 'warning' | 'info', accion: () => void, soloAceptar: boolean = false) {
    this.tituloModal = titulo; this.mensajeModal = mensaje; this.textoConfirmarModal = textoConfirmar;
    this.tipoModal = tipo; this.accionPendiente = accion; this.soloAceptarModal = soloAceptar;
    this.mostrarConfirmModal = true;
  }
  onConfirmarModal() { this.mostrarConfirmModal = false; if (this.accionPendiente) { this.accionPendiente(); this.accionPendiente = null; } }
  onCancelarModal() { this.mostrarConfirmModal = false; this.accionPendiente = null; }

  // Formulario
  abrirCrear() { this.modoForm = 'crear'; this.textoSeleccionado = null; this.mostrarFormModal = true; }
  abrirModificar(texto: TextosDTO) { this.modoForm = 'modificar'; this.textoSeleccionado = texto; this.mostrarFormModal = true; }
  onCancelarForm() { this.mostrarFormModal = false; this.textoSeleccionado = null; }

  onGuardarForm(evento: any) {
    const { datos, autoresIds, tipoId, archivoPdf } = evento;

    if (this.modoForm === 'crear') {
      this.textosService.crear(datos).subscribe({
        next: (creado) => {
          this.page = 0; 
          this.mostrarFormModal = false;
          this.resaltarTexto(creado.codt);
          
          // Asignar autores
          if (autoresIds.length > 0) {
            autoresIds.forEach((coda: number) => this.textosService.asignarAutor(creado.codt, coda).subscribe());
          }

          // Asignar tipo y subir PDF
          this.asignarTipoYDocumento(creado.codt, tipoId, archivoPdf);
          
          this.cargarListado();
          this.mostrarMensajeExito('Texto registrado.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al crear.')
      });
    } else {
      if (!this.textoSeleccionado) return;
      
      this.textosService.modificar(this.textoSeleccionado.codt, datos).subscribe({
        next: (actualizado) => {
          this.mostrarFormModal = false;
          
          this.sincronizarAutores(actualizado.codt, autoresIds);
          
          // Quitar el tipo anterior y poner el nuevo (por si cambió)
          this.textosService.obtenerTipos(actualizado.codt).subscribe(tipos => {
            tipos.forEach(t => {
              if (t.codtipo !== tipoId) {
                this.textosService.quitarTipo(actualizado.codt, t.codtipo).subscribe();
              }
            });
            this.asignarTipoYDocumento(actualizado.codt, tipoId, archivoPdf);
          });
          
          const idx = this.listaTextos.findIndex(t => t.codt === actualizado.codt);
          if (idx !== -1) this.listaTextos[idx] = actualizado;
          this.resaltarTexto(actualizado.codt);
          this.mostrarMensajeExito('Texto modificado.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al modificar.')
      });
    }
  }

  private asignarTipoYDocumento(codt: number, tipoId: number, archivo: File | null) {
    this.textosService.asignarTipo(codt, tipoId).subscribe({
      next: () => {
        if (archivo) {
          this.textosService.subirDocumento(codt, tipoId, archivo).subscribe();
        }
      },
      error: () => {
        // Si ya existía (error 400 por duplicado), igual intentamos subir el archivo
        if (archivo) {
          this.textosService.subirDocumento(codt, tipoId, archivo).subscribe();
        }
      }
    });
  }

  // Mantén sincronizarAutores como estaba

  // Mantén tu método sincronizarAutores tal como lo tenías

  // Método privado para comparar quién entró y quién salió
  private sincronizarAutores(codt: number, nuevosIds: number[]) {
    this.textosService.obtenerAutores(codt).subscribe({
      next: (autoresActuales) => {
        const actualesIds = autoresActuales.map(a => a.coda);

        // Quiénes están en la BD pero no en la nueva lista (para eliminar)
        const aEliminar = actualesIds.filter(id => !nuevosIds.includes(id));
        // Quiénes están en la nueva lista pero no en la BD (para agregar)
        const aAgregar = nuevosIds.filter((id: number) => !actualesIds.includes(id));

        aEliminar.forEach((id: number) => {
          this.textosService.quitarAutor(codt, id).subscribe();
        });
        aAgregar.forEach((id: number) => {
          this.textosService.asignarAutor(codt, id).subscribe();
        });
      }
    });
  }

  onEliminar(texto: TextosDTO) {
    this.abrirConfirmacion('Eliminar Texto', `¿Dar de baja "${texto.titulo}"?`, 'Aceptar', 'danger', () => {
      this.textosService.eliminar(texto.codt).subscribe({
        next: (actualizado) => {
          const idx = this.listaTextos.findIndex(t => t.codt === actualizado.codt);
          if (idx !== -1) this.listaTextos[idx] = actualizado;
          this.resaltarTexto(actualizado.codt);
          this.mostrarMensajeExito('Texto dado de baja.');
        }
      });
    });
  }

  onHabilitar(texto: TextosDTO) {
    this.abrirConfirmacion('Habilitar Texto', `¿Habilitar "${texto.titulo}"?`, 'Aceptar', 'success', () => {
      this.textosService.habilitar(texto.codt).subscribe({
        next: (actualizado) => {
          const idx = this.listaTextos.findIndex(t => t.codt === actualizado.codt);
          if (idx !== -1) this.listaTextos[idx] = actualizado;
          this.resaltarTexto(actualizado.codt);
          this.mostrarMensajeExito('Texto habilitado.');
        }
      });
    });
  }

  mostrarMensajeExito(m: string) { this.abrirConfirmacion('Éxito', m, 'Aceptar', 'success', () => {}, true); }
  mostrarMensajeError(m: string) { this.abrirConfirmacion('Error', m, 'Aceptar', 'danger', () => {}, true); }
  
  private resaltarTexto(codt: number) {
    this.codtResaltada = codt;
    setTimeout(() => { if (this.codtResaltada === codt) this.codtResaltada = null; }, 5000);
  }

  onVer(texto: TextosDTO) {
    this.textoVer = texto;
    this.mostrarVerModal = true;
  }

  onCerrarVer() {
    this.mostrarVerModal = false;
    this.textoVer = null;
  }

  onImprimir() {
    window.print();
  }
}