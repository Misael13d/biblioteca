import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { BusquedaService } from './busqueda.service';
import { AreasService } from '../areas/areas.service';
import { EditorialesService } from '../editoriales/editoriales.service';
import { TiposService } from '../tipos/tipos.service';
import { AreasDTO, BusquedaDTO, EditorialesDTO, TiposDTO } from '../../core/models/api-response.model';

@Component({
  selector: 'app-busqueda',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './busqueda.component.html',
  styleUrls: ['./busqueda.component.css']
})
export class BusquedaComponent implements OnInit, OnDestroy {

  // parametros de busqueda (todos opcionales)
  titulo: string = '';
  autor: string = '';
  coda: number | null = null;
  code: number | null = null;
  codtipo: number | null = null;

  // combos
  listaAreas: AreasDTO[] = [];
  listaEditoriales: EditorialesDTO[] = [];
  listaTipos: TiposDTO[] = [];

  // resultados
  resultados: BusquedaDTO[] = [];
  resultadosPagina: BusquedaDTO[] = [];
  buscado: boolean = false;
  loading: boolean = false;
  mensajeError: string = '';

  // B-20.1: ejemplar que se esta visualizando en el area de contenidos
  ejemplarSeleccionado: BusquedaDTO | null = null;
  pdfSeguro: SafeResourceUrl | null = null;
  cargandoPdf: boolean = false;

  // paginacion en memoria (el endpoint devuelve la lista completa)
  page: number = 0;
  readonly pageSize: number = 10;
  totalRegistros: number = 0;
  totalPaginas: number = 0;
  paginas: number[] = [];

  private temporizador: any = null;
  private combosCargados: boolean = false;
  private pdfObjectUrl: string | null = null;

  constructor(
    private busquedaService: BusquedaService,
    private areasService: AreasService,
    private editorialesService: EditorialesService,
    private tiposService: TiposService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    // B-20 es la presentacion del sitio: si no hay sesion no se consulta nada
    if (!this.haySesion()) return;
    this.cargarCombos();
    this.buscar();
  }

  ngOnDestroy(): void {
    if (this.temporizador) clearTimeout(this.temporizador);
    this.liberarPdf();
  }

  // ============================
  // BUSQUEDA
  // ============================
  buscar(): void {
    if (!this.haySesion()) {
      this.buscado = true;
      this.resultados = [];
      this.resultadosPagina = [];
      this.totalRegistros = 0;
      this.totalPaginas = 0;
      this.paginas = [];
      this.mensajeError = 'Debe iniciar sesión para consultar el catálogo de ejemplares.';
      return;
    }

    // si el usuario acaba de iniciar sesion, los combos se cargan aqui
    this.cargarCombos();

    this.loading = true;
    this.buscado = true;
    this.mensajeError = '';

    this.busquedaService.buscar(
      this.titulo.trim() || undefined,
      this.autor.trim() || undefined,
      this.coda ?? undefined,
      this.code ?? undefined,
      this.codtipo ?? undefined
    ).subscribe({
      next: (data) => {
        this.resultados = data;
        this.totalRegistros = data.length;
        this.page = 0;
        this.actualizarPaginas();
        this.loading = false;
      },
      error: (err) => {
        this.resultados = [];
        this.totalRegistros = 0;
        this.actualizarPaginas();
        this.loading = false;
        this.mensajeError = (err && err.status === 401)
          ? 'Debe iniciar sesión para consultar el catálogo de ejemplares.'
          : 'Ocurrió un error al realizar la búsqueda.';
      }
    });
  }

  // espera 400 ms desde la ultima tecla para no lanzar una peticion por letra
  programarBusqueda(): void {
    if (this.temporizador) clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => this.buscar(), 400);
  }

  // ============================
  // B-20.1 VISUALIZAR UN EJEMPLAR (en el area de contenidos, sin pestañas)
  // ============================
  abrirEjemplar(res: BusquedaDTO): void {
    if (!res.docum) return;

    this.ejemplarSeleccionado = res;
    this.cargandoPdf = true;
    this.pdfSeguro = null;
    this.mensajeError = '';
    this.liberarPdf();

    // el iframe no puede enviar la cabecera Authorization: se descarga con el token
    // y se sirve al visor nativo del navegador como blob
    this.busquedaService.verDocumento(res.docum).subscribe({
      next: (blob) => {
        const pdf = new Blob([blob], { type: 'application/pdf' });
        this.pdfObjectUrl = URL.createObjectURL(pdf);
        this.pdfSeguro = this.sanitizer.bypassSecurityTrustResourceUrl(this.pdfObjectUrl);
        this.cargandoPdf = false;
      },
      error: () => {
        this.cargandoPdf = false;
        this.mensajeError = 'No se pudo cargar el ejemplar digital.';
      }
    });
  }

  cerrarVista(): void {
    this.ejemplarSeleccionado = null;
    this.pdfSeguro = null;
    this.cargandoPdf = false;
    this.liberarPdf();
  }

  private liberarPdf(): void {
    if (this.pdfObjectUrl) {
      URL.revokeObjectURL(this.pdfObjectUrl);
      this.pdfObjectUrl = null;
    }
  }

  // ============================
  // PAGINACION
  // ============================
  private actualizarPaginas(): void {
    this.totalPaginas = Math.ceil(this.totalRegistros / this.pageSize);
    if (this.totalPaginas === 0) this.totalPaginas = 1;
    if (this.page > this.totalPaginas - 1) this.page = this.totalPaginas - 1;
    if (this.page < 0) this.page = 0;

    const inicio = this.page * this.pageSize;
    this.resultadosPagina = this.resultados.slice(inicio, inicio + this.pageSize);

    // ventana de paginas +/-2, igual que en el resto del sistema
    const desde = Math.max(0, this.page - 2);
    const hasta = Math.min(this.totalPaginas - 1, this.page + 2);
    this.paginas = [];
    for (let p = desde; p <= hasta; p++) this.paginas.push(p);
  }

  irAPagina(p: number): void {
    if (p < 0 || p > this.totalPaginas - 1 || p === this.page) return;
    this.page = p;
    this.actualizarPaginas();
  }

  paginaAnterior(): void {
    this.irAPagina(this.page - 1);
  }

  paginaSiguiente(): void {
    this.irAPagina(this.page + 1);
  }

  // ============================
  // APOYO
  // ============================
  formatearFecha(fecha: string): string {
    if (!fecha) return '';
    const partes = fecha.split('-'); // el back devuelve aaaa-mm-dd
    return partes.length === 3 ? `${partes[2]}/${partes[1]}/${partes[0]}` : fecha;
  }

  private cargarCombos(): void {
    if (this.combosCargados || !this.haySesion()) return;
    this.combosCargados = true;

    this.areasService.listar(undefined, 1, 0, 100).subscribe({
      next: (data) => this.listaAreas = data,
      error: () => { this.listaAreas = []; this.combosCargados = false; }
    });

    this.editorialesService.listar(undefined, 1, 0, 100).subscribe({
      next: (data) => this.listaEditoriales = data,
      error: () => { this.listaEditoriales = []; this.combosCargados = false; }
    });

    this.tiposService.listar(undefined, 1, 0, 100).subscribe({
      next: (data) => this.listaTipos = data,
      error: () => { this.listaTipos = []; this.combosCargados = false; }
    });
  }

  private haySesion(): boolean {
    return !!localStorage.getItem('token');
  }
}