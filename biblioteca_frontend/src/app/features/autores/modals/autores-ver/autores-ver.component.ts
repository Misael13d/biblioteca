import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AutoresDTO } from '../../../../core/models/api-response.model';

@Component({
  selector: 'app-autores-ver',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './autores-ver.component.html',
  styleUrls: ['./autores-ver.component.css']
})
export class AutoresVerComponent {

  @Input() autor!: AutoresDTO;
  @Output() cerrar = new EventEmitter<void>();

  onCerrar() {
    this.cerrar.emit();
  }

  onImprimir() {
    window.print();
  }

  get nombreCompleto(): string {
    const partes = [];
    if (this.autor.ap) partes.push(this.autor.ap);
    if (this.autor.am) partes.push(this.autor.am);
    partes.push(this.autor.nombre);
    return partes.join(' ');
  }
}