import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TextosService } from '../../textos/textos.service';
import { EjemplaresService } from '../ejemplares.service';
import { TextosDTO, EjemplaresDTO } from '../../../core/models/api-response.model';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';
import { EjemplarFormComponent } from '../modals/ejemplar-form/ejemplar-form.component';
import { AreasService } from '../../areas/areas.service';
import { EditorialesService } from '../../editoriales/editoriales.service';
import { TiposService } from '../../tipos/tipos.service';

@Component({
  selector: 'app-ejemplares-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ConfirmModalComponent, EjemplarFormComponent],
  templateUrl: './ejemplares-list.component.html',
  styleUrls: ['./ejemplares-list.component.css']
})
export class EjemplaresListComponent implements OnInit {
  // Panel superior (Textos)
  listaTextos: TextosDTO[] = [];
  listaAreas: any[] = [];
  listaEditoriales: any[] = [];
  listaTipos: any[] = [];
  
  filtroTexto: string = '';
  code: number | null = null;
  coda: number | null = null;
  codtipo: number | null = null;
  estadoTexto: number | null = 1; // Por defecto activos

  pageTextos: number = 0;
  totalPaginasTextos: number = 0;
  paginasTextos: number[] = [];
  
  textoSeleccionado: TextosDTO | null = null; // El radio button

  // Panel inferior (Ejemplares)
  listaEjemplares: EjemplaresDTO[] = [];
  estadoEjemplar: number | null = 1; // Activos por defecto
  pageEjemplares: number = 0;
  totalPaginasEjemplares: number = 0;
  paginasEjemplares: number[] = [];

  loadingTextos: boolean = false;
  loadingEjemplares: boolean = false;

  // Modales
  mostrarConfirmModal: boolean = false;
  mostrarVerModal: boolean = false;
  tituloModal: string = '';
  mensajeModal: string = '';
  textoConfirmarModal: string = '';
  tipoModal: 'danger' | 'success' | 'warning' | 'info' = 'warning';
  soloAceptarModal: boolean = false;
  accionPendiente: (() => void) | null = null;

  mostrarFormModal: boolean = false;
  modoForm: 'crear' | 'modificar' = 'crear';
  ejemplarSeleccionado: EjemplaresDTO | null = null;

  constructor(
    private textosService: TextosService,
    private ejemplaresService: EjemplaresService,
    private areasService: AreasService,
    private editorialesService: EditorialesService,
    private tiposService: TiposService
  ) {}

  ngOnInit(): void {
    this.cargarCombos();
    this.cargarTextos();
  }

  cargarCombos() {
    this.areasService.listar(undefined, 1, 0, 100).subscribe(data => this.listaAreas = data);
    this.editorialesService.listar(undefined, 1, 0, 100).subscribe(data => this.listaEditoriales = data);
    this.tiposService.listar(undefined, 1, 0, 100).subscribe(data => this.listaTipos = data);
  }

  // --- CARGA DE TEXTOS ---
  cargarTextos() {
    this.loadingTextos = true;
    this.textosService.listar(
      this.filtroTexto || undefined,
      this.code || undefined,
      this.coda || undefined,
      this.codtipo || undefined,
      this.estadoTexto !== null ? this.estadoTexto : undefined,
      this.pageTextos,
      10
    ).subscribe({
      next: (data) => {
        this.listaTextos = data;
        const total = data.length > 0 && data[0].totalRegistros ? data[0].totalRegistros : 0;
        this.totalPaginasTextos = Math.ceil(total / 10);
        this.actualizarPaginasTextos();
        this.loadingTextos = false;
        
        // Si no hay texto seleccionado y hay datos, seleccionar el primero por defecto
        if (!this.textoSeleccionado && this.listaTextos.length > 0) {
          this.seleccionarTexto(this.listaTextos[0]);
        } else if (this.textoSeleccionado) {
          // Si el texto seleccionado aún está en la lista, recargar sus ejemplares
          this.cargarEjemplares();
        }
      },
      error: () => this.loadingTextos = false
    });
  }

  aplicarFiltrosTextos() { this.pageTextos = 0; this.cargarTextos(); }

  actualizarPaginasTextos() {
    const inicio = Math.max(0, this.pageTextos - 2);
    const fin = Math.min(this.totalPaginasTextos - 1, this.pageTextos + 2);
    this.paginasTextos = [];
    for (let i = inicio; i <= fin; i++) { this.paginasTextos.push(i); }
  }

  irAPaginaTextos(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasTextos) return;
    this.pageTextos = pagina;
    this.cargarTextos();
  }

  seleccionarTexto(texto: TextosDTO) {
    this.textoSeleccionado = texto;
    this.pageEjemplares = 0;
    this.cargarEjemplares();
  }

  // --- CARGA DE EJEMPLARES ---
  cargarEjemplares() {
    if (!this.textoSeleccionado) return;
    
    this.loadingEjemplares = true;
    this.ejemplaresService.listar(
      this.textoSeleccionado.codt,
      this.estadoEjemplar !== null ? this.estadoEjemplar : undefined,
      this.pageEjemplares,
      10
    ).subscribe({
      next: (data) => {
        this.listaEjemplares = data;
        const total = data.length > 0 && data[0].totalRegistros ? data[0].totalRegistros : 0;
        this.totalPaginasEjemplares = Math.ceil(total / 10);
        this.actualizarPaginasEjemplares();
        this.loadingEjemplares = false;
      },
      error: () => this.loadingEjemplares = false
    });
  }

  aplicarFiltrosEjemplares() { this.pageEjemplares = 0; this.cargarEjemplares(); }

  actualizarPaginasEjemplares() {
    const inicio = Math.max(0, this.pageEjemplares - 2);
    const fin = Math.min(this.totalPaginasEjemplares - 1, this.pageEjemplares + 2);
    this.paginasEjemplares = [];
    for (let i = inicio; i <= fin; i++) { this.paginasEjemplares.push(i); }
  }

  irAPaginaEjemplares(pagina: number) {
    if (pagina < 0 || pagina >= this.totalPaginasEjemplares) return;
    this.pageEjemplares = pagina;
    this.cargarEjemplares();
  }

  // --- ACCIONES CRUD EJEMPLARES ---
  abrirCrear() {
    if (!this.textoSeleccionado) return;
    this.modoForm = 'crear';
    this.ejemplarSeleccionado = null;
    this.mostrarFormModal = true;
  }

  abrirVer(texto: TextosDTO) {
  this.textoSeleccionado = texto;
  this.mostrarVerModal = true;
}

  onCancelarVer() {
    this.mostrarVerModal = false;
  }

  abrirModificar(ejemplar: EjemplaresDTO) {
    this.modoForm = 'modificar';
    this.ejemplarSeleccionado = ejemplar;
    this.mostrarFormModal = true;
  }

  onCancelarForm() { this.mostrarFormModal = false; this.ejemplarSeleccionado = null; }

  onGuardarForm(datos: any) {
    if (!this.textoSeleccionado) return;

    if (this.modoForm === 'crear') {
      this.ejemplaresService.crear(this.textoSeleccionado.codt, datos).subscribe({
        next: () => {
          this.mostrarFormModal = false;
          this.cargarEjemplares();
          this.mostrarMensajeExito('Ejemplar registrado.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al crear.')
      });
    } else {
      if (!this.ejemplarSeleccionado) return;
      this.ejemplaresService.modificar(this.textoSeleccionado.codt, this.ejemplarSeleccionado.codinv, datos).subscribe({
        next: () => {
          this.mostrarFormModal = false;
          this.cargarEjemplares();
          this.mostrarMensajeExito('Ejemplar modificado.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al modificar.')
      });
    }
  }

  onEliminar(ejemplar: EjemplaresDTO) {
    if (!this.textoSeleccionado) return;
    this.abrirConfirmacion('Eliminar Ejemplar', `¿Dar de baja el ejemplar ${ejemplar.codinv}?`, 'Aceptar', 'danger', () => {
      this.ejemplaresService.eliminar(this.textoSeleccionado!.codt, ejemplar.codinv).subscribe({
        next: () => {
          this.cargarEjemplares();
          this.mostrarMensajeExito('Ejemplar dado de baja.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al eliminar.')
      });
    });
  }

  onHabilitar(ejemplar: EjemplaresDTO) {
    if (!this.textoSeleccionado) return;
    this.abrirConfirmacion('Habilitar Ejemplar', `¿Habilitar el ejemplar ${ejemplar.codinv}?`, 'Aceptar', 'success', () => {
      this.ejemplaresService.habilitar(this.textoSeleccionado!.codt, ejemplar.codinv).subscribe({
        next: () => {
          this.cargarEjemplares();
          this.mostrarMensajeExito('Ejemplar habilitado.');
        },
        error: (err) => this.mostrarMensajeError(err?.error?.message || 'Error al habilitar.')
      });
    });
  }

  // Helpers de mensajes
  abrirConfirmacion(titulo: string, mensaje: string, textoConfirmar: string, tipo: 'danger' | 'success' | 'warning' | 'info', accion: () => void, soloAceptar: boolean = false) {
    this.tituloModal = titulo; this.mensajeModal = mensaje; this.textoConfirmarModal = textoConfirmar;
    this.tipoModal = tipo; this.accionPendiente = accion; this.soloAceptarModal = soloAceptar;
    this.mostrarConfirmModal = true;
  }
  onConfirmarModal() { this.mostrarConfirmModal = false; if (this.accionPendiente) { this.accionPendiente(); this.accionPendiente = null; } }
  onCancelarModal() { this.mostrarConfirmModal = false; this.accionPendiente = null; }
  mostrarMensajeExito(m: string) { this.abrirConfirmacion('Éxito', m, 'Aceptar', 'success', () => {}, true); }
  mostrarMensajeError(m: string) { this.abrirConfirmacion('Error', m, 'Aceptar', 'danger', () => {}, true); }
}