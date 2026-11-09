import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TextosDTO, AutoresDTO, TiposDTO } from '../../../../core/models/api-response.model';
import { AreasService } from '../../../areas/areas.service';
import { EditorialesService } from '../../../editoriales/editoriales.service';
import { AutoresService } from '../../../autores/autores.service';
import { TiposService } from '../../../tipos/tipos.service';
import { TextosService } from '../../textos.service';

@Component({
  selector: 'app-textos-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './textos-form.component.html',
  styleUrls: ['./textos-form.component.css']
})
export class TextosFormComponent implements OnInit {
  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() texto: TextosDTO | null = null;
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  // Campos
  titulo: string = '';
  resumen: string = '';
  isbn: string = '';
  edicion: number | null = null;
  fechapub: string = '';
  coda: number | null = null;
  code: number | null = null;

  // Listas
  listaAreas: any[] = [];
  listaEditoriales: any[] = [];
  listaAutoresDisponibles: AutoresDTO[] = [];
  listaTiposDisponibles: TiposDTO[] = [];

  // Autores
  autoresAsignados: AutoresDTO[] = [];
  autorSeleccionadoId: number | null = null;

  // Tipo (Radio Button)
  tipoSeleccionado: TiposDTO | null = null;
  archivoDocumento: File | null = null;
  nombreDocumento: string | null = null;

  errorMessage: string = '';

  constructor(
    private areasService: AreasService,
    private editorialesService: EditorialesService,
    private autoresService: AutoresService,
    private tiposService: TiposService,
    private textosService: TextosService
  ) {}

  ngOnInit(): void {
    this.areasService.listar(undefined, 1, 0, 100).subscribe(data => this.listaAreas = data);
    this.editorialesService.listar(undefined, 1, 0, 100).subscribe(data => this.listaEditoriales = data);
    this.autoresService.listar(undefined, 1, 0, 100).subscribe(data => this.listaAutoresDisponibles = data);
    this.tiposService.listar(undefined, 1, 0, 100).subscribe(data => this.listaTiposDisponibles = data);

    if (this.modo === 'modificar' && this.texto) {
      this.titulo = this.texto.titulo;
      this.resumen = this.texto.resumen || '';
      this.isbn = this.texto.isbn || '';
      this.edicion = this.texto.edicion;
      this.coda = this.texto.coda;
      this.code = this.texto.code;

      if (this.texto.fechapub) {
        const [dia, mes, anio] = this.texto.fechapub.split('/');
        this.fechapub = `${anio}-${mes}-${dia}`;
      }

      // Autores
      this.textosService.obtenerAutores(this.texto.codt).subscribe({
        next: (autores) => this.autoresAsignados = autores
      });

      // Tipo (traemos el primero que tenga asignado)
      this.textosService.obtenerTipos(this.texto.codt).subscribe({
        next: (tipos) => {
          if (tipos.length > 0) {
            const t = tipos[0];
            this.tipoSeleccionado = this.listaTiposDisponibles.find(x => x.codtipo === t.codtipo) || null;
            this.nombreDocumento = t.docum;
          }
        }
      });
    }
  }

  // Autores
  agregarAutor() {
    if (!this.autorSeleccionadoId) return;
    const autor = this.listaAutoresDisponibles.find(a => a.coda === this.autorSeleccionadoId);
    if (autor && !this.autoresAsignados.find(a => a.coda === autor.coda)) {
      this.autoresAsignados.push(autor);
    }
    this.autorSeleccionadoId = null;
  }

  quitarAutor(coda: number) {
    this.autoresAsignados = this.autoresAsignados.filter(a => a.coda !== coda);
  }

  // Documento
  onFileSelected(event: any) {
    const archivo = event.target.files[0];
    if (archivo) {
      if (archivo.type !== 'application/pdf') {
        this.errorMessage = 'Solo se permiten archivos PDF.';
        return;
      }
      this.archivoDocumento = archivo;
      this.nombreDocumento = archivo.name;
      this.errorMessage = '';
    }
  }

  onGuardar() {
    if (!this.titulo.trim()) { this.errorMessage = 'El título es obligatorio.'; return; }
    if (!this.coda) { this.errorMessage = 'Debe seleccionar un área.'; return; }
    if (!this.code) { this.errorMessage = 'Debe seleccionar una editorial.'; return; }
    if (!this.tipoSeleccionado) { this.errorMessage = 'Debe seleccionar un tipo.'; return; }

    let fechaBackend: string | null = null;
    if (this.fechapub) {
      const [anio, mes, dia] = this.fechapub.split('-');
      fechaBackend = `${dia}/${mes}/${anio}`;
    }

    this.guardar.emit({
      datos: {
        titulo: this.titulo.trim(),
        resumen: this.resumen.trim() || null,
        isbn: this.isbn.trim() || null,
        edicion: this.edicion || null,
        fechapub: fechaBackend,
        coda: this.coda,
        code: this.code
      },
      autoresIds: this.autoresAsignados.map(a => a.coda),
      tipoId: this.tipoSeleccionado.codtipo,
      archivoPdf: this.archivoDocumento
    });
  }

  onCancelar() { this.cancelar.emit(); }
}