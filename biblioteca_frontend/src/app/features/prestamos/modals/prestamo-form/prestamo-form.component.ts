import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { PrestamosService } from '../../prestamos.service';
import { PersonalService } from '../../../personal/personal.service';
import { TextosService } from '../../../textos/textos.service';
import { EjemplaresService } from '../../../ejemplares/ejemplares.service';
import { PersonalDTO } from '../../../../core/models/api-response.model';


@Component({
  selector: 'app-prestamo-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './prestamo-form.component.html',
  styleUrls: ['./prestamo-form.component.css']
})
export class PrestamoFormComponent implements OnInit {
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  fecha: string = new Date().toISOString().split('T')[0];
  fini: string = new Date().toISOString().split('T')[0];
  ffin: string = '';
  tipopres: number = 1; // 1 = Sala, 2 = Domicilio
  ciSeleccionada: any = null;

  listaPrestatarios: any[] = [];
  listaEjemplaresDisponibles: any[] = [];
  detalles: any[] = []; // Arreglo dinámico para los ejemplares seleccionados

  errorMessage: string = '';

  constructor(
    private personalService: PersonalService,
    private ejemplaresService: EjemplaresService
  ) {}

  ngOnInit(): void {
    this.detalles = [{ codinv: null }]; 
    // Público y administrativo con cédula
    this.personalService.listarPrestatarios().subscribe(data => this.listaPrestatarios = data);
    this.cargarEjemplaresDisponibles();
  }

  cargarEjemplaresDisponibles() {
    this.ejemplaresService.listarDisponibles().subscribe(data => this.listaEjemplaresDisponibles = data);
  }

  agregarDetalle() {
    this.detalles.push({ codinv: null });
  }

  quitarDetalle(index: number) {
    this.detalles.splice(index, 1);
  }

  onGuardar() {
    // Validación robusta (revisa si es nulo o si es texto vacío)
    if (!this.ciSeleccionada || this.ciSeleccionada.toString().trim() === '') { 
      this.errorMessage = 'Seleccione un prestatario.'; 
      return; 
    }
    
    if (this.detalles.length === 0) { this.errorMessage = 'Debe agregar al menos un ejemplar.'; return; }
    
    const ejemplaresValidos = this.detalles.map(d => d.codinv).filter(id => id !== null);
    if (ejemplaresValidos.length === 0) { this.errorMessage = 'Seleccione los ejemplares válidos.'; return; }

    if (!this.fini || !this.ffin) {
      this.errorMessage = 'Debe seleccionar ambas fechas (inicio y fin).';
      return;
    }

    if (this.ffin < this.fini) {
      this.errorMessage = 'La fecha fin no puede ser anterior a la fecha de inicio.';
      return;
    }

    const formatDate = (dateStr: string) => {
      if (!dateStr) return '';
      const [year, month, day] = dateStr.split('-');
      return `${day}/${month}/${year}`;
    };

    this.guardar.emit({
      fecha: formatDate(this.fecha),
      fini: formatDate(this.fini),
      ffin: formatDate(this.ffin),
      tipopres: Number(this.tipopres),
      ci: Number(this.ciSeleccionada), // <-- AQUÍ convertimos a número justo antes de enviar
      listaCodinv: ejemplaresValidos
    });
  }
    // Método para validar si el usuario cambia la fecha de inicio
  validarFechaInicio() {
    // Si ya hay una fecha fin seleccionada y la nueva fecha inicio es mayor
    if (this.ffin && this.fini && this.ffin < this.fini) {
      this.ffin = ''; // Borramos la fecha fin para que el usuario la vuelva a elegir
      this.errorMessage = 'La fecha fin no puede ser anterior a la nueva fecha de inicio.';
    } else {
      this.errorMessage = '';
    }
  }

  onCancelar() { this.cancelar.emit(); }
}