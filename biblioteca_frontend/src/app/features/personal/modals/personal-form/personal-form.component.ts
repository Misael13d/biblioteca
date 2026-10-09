import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PersonalDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-personal-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './personal-form.component.html',
  styleUrls: ['./personal-form.component.css']
})
export class PersonalFormComponent implements OnInit {

  @Input() modo: 'crear' | 'modificar' = 'crear';
  @Input() personal: PersonalDTO | null = null;

  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  //campos del formulario
  cedula: string = '';   
  nombre: string = '';
  ap: string = '';
  am: string = '';
  genero: string = '';   
  tipoper: string = '';    
  foto: string | null = null;
  telefonos: string[] = [];

  // Foto
  archivoFoto: File | null = null;
  nombreArchivoFoto: string = '';

  // Errores
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.personal) {
      this.cedula = this.personal.cedula || '';
      this.nombre = this.personal.nombre;
      this.ap = this.personal.ap || '';
      this.am = this.personal.am || '';
      this.genero = this.personal.genero;
      this.tipoper = this.personal.tipoper;
      this.foto = this.personal.foto;
      this.telefonos = this.personal.telefonos && this.personal.telefonos.length > 0
        ? [...this.personal.telefonos]
        : [''];
    } else {
      this.telefonos = [''];
    }
  }

  agregarTelefono() {
    this.telefonos.push('');
  }

  eliminarTelefono(index: number) {
    if (this.telefonos.length === 1) {
      this.telefonos[0] = '';
    } else {
      this.telefonos.splice(index, 1);
    }
  }

  trackByIndex(index: number, item: any): number {
    return index;
  }

  soloNumerosInput(event: any, index: number) {
    const valorOriginal = event.target.value;
    const valorLimpio = valorOriginal.replace(/[^0-9+\-]/g, '');

    if (valorOriginal !== valorLimpio) {
      event.target.value = valorLimpio;
      this.telefonos[index] = valorLimpio;
    }
  }

  soloDigitosInput(event: any) {
    const valorOriginal = event.target.value;
    const valorLimpio = valorOriginal.replace(/[^0-9]/g, '');

    if (valorOriginal !== valorLimpio) {
      event.target.value = valorLimpio;
      this.cedula = valorLimpio;
    }
  }

  onFileSelected(event: any) {
    const archivo: File = event.target.files[0];
    if (archivo) {
      const nombre = archivo.name.toLowerCase();
      if (!nombre.endsWith('.jpg') && !nombre.endsWith('.jpeg') && !nombre.endsWith('.png')) {
        this.errorMessage = 'Solo se permiten archivos .jpg, .jpeg o .png';
        return;
      }
      this.archivoFoto = archivo;
      this.nombreArchivoFoto = archivo.name;
      this.errorMessage = '';
    }
  }

  onGuardar() {
    //nombre obligatorio
    if (!this.nombre || !this.nombre.trim()) {
      this.errorMessage = 'El nombre es obligatorio.';
      return;
    }

    //al menos uno de los dos apellidos
    const tieneAp = this.ap && this.ap.trim() !== '';
    const tieneAm = this.am && this.am.trim() !== '';
    if (!tieneAp && !tieneAm) {
      this.errorMessage = 'Debe ingresar al menos un apellido';
      return;
    }

    //genero obligatorio
    if (!this.genero) {
      this.errorMessage = 'Debe seleccionar el género.';
      return;
    }

    //tipo de personal obligatorio
    if (!this.tipoper) {
      this.errorMessage = 'Debe seleccionar el tipo de personal.';
      return;
    }

    //cedula opcional
    const cedulaLimpia = this.cedula ? this.cedula.replace(/[^0-9]/g, '') : '';
    const cedulaFinal = cedulaLimpia !== '' ? cedulaLimpia : null;
    
    //filtrar telefonos vacíos
    const telefonosLimpios = this.telefonos.filter(t => t && t.trim() !== '');

    //datos
    const datos = {
      cedula: cedulaFinal,
      nombre: this.nombre,
      ap: this.ap,
      am: this.am,
      genero: this.genero,
      tipoper: this.tipoper,
      foto: this.foto,
      telefonos: telefonosLimpios
    };

    this.guardar.emit({
      datos: datos,
      archivo: this.archivoFoto
    });
  }

  onCancelar() {
    this.cancelar.emit();
  }
}