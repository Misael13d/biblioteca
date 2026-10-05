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

  //crear o modificar
  @Input() modo: 'crear' | 'modificar' = 'crear';

  //cargar datos para modificar
  @Input() personal: PersonalDTO | null = null;

  //eventos hacia el padre
  @Output() guardar = new EventEmitter<any>();
  @Output() cancelar = new EventEmitter<void>();

  //formulario
  cedula: string = '';
  nombre: string = '';
  ap: string = '';
  am: string = '';
  genero: string = 'M';
  tipoper: string = 'A';
  foto: string | null = null;
  telefonos: string[] = [];

  //fotos
  archivoFoto: File | null = null;
  nombreArchivoFoto: string = '';

  //errores frontend
  errorMessage: string = '';

  ngOnInit(): void {
    if (this.modo === 'modificar' && this.personal) {
      this.cedula = this.personal.cedula;
      this.nombre = this.personal.nombre;
      this.ap = this.personal.ap || '';
      this.am = this.personal.am || '';
      this.genero = this.personal.genero;
      this.tipoper = this.personal.tipoper;
      this.foto = this.personal.foto;
      this.telefonos = this.personal.telefonos ? [...this.personal.telefonos] : [];
    } else {
      //telfono vacio
      this.telefonos = [''];
    }
  }

  //adicionar telefono
  agregarTelefono() {
    this.telefonos.push('');
  }

  //eliminar telefono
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

    //filtro de teclas para los numeros
    soloNumerosInput(event: any, index: number) {
        const valorOriginal = event.target.value;
        const valorLimpio = valorOriginal.replace(/[^0-9+\-]/g, '');

        if (valorOriginal !== valorLimpio) {
            event.target.value = valorLimpio;
            this.telefonos[index] = valorLimpio;
        }
    }

  //manejo del archivo para la fotografia
  onFileSelected(event: any) {
    const archivo: File = event.target.files[0];
    if (archivo) {
      //validar extension del lado del frontend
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

  // guardar
  onGuardar() {
    // verficar que todos los campos esten llenados
    if (!this.cedula || !this.nombre || !this.genero || !this.tipoper) {
      this.errorMessage = 'Complete todos los campos';
      return;
    }

    // telefonos vacios
    const telefonosLimpios = this.telefonos.filter(t => t && t.trim() !== '');

    const datos = {
      cedula: this.cedula,
      nombre: this.nombre,
      ap: this.ap,
      am: this.am,
      genero: this.genero,
      tipoper: this.tipoper,
      foto: this.foto,
      telefonos: telefonosLimpios
    };

    //guardar todo y enviar
    this.guardar.emit({
      datos: datos,
      archivo: this.archivoFoto
    });
  }

  // cancelar
  onCancelar() {
    this.cancelar.emit();
  }
}