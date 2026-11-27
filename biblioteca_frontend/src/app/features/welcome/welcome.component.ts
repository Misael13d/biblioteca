import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

interface Servicio {
  icono: string;
  titulo: string;
  descripcion: string;
}

interface Paso {
  numero: string;
  titulo: string;
  descripcion: string;
}

@Component({
  selector: 'app-welcome',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent implements OnInit {

  usuarioConectado: string = 'Invitado';
  fraseAleatoria: string = '';

  readonly servicios: Servicio[] = [
    { icono: 'fas fa-book', titulo: 'Catálogo bibliográfico', descripcion: 'Búsqueda por título, autor, área, editorial o tipo.' },
    { icono: 'fas fa-hand-holding', titulo: 'Préstamos y devoluciones', descripcion: 'Registro de préstamos, devoluciones y anulaciones.' },
    { icono: 'fas fa-file-pdf', titulo: 'Ejemplares digitales', descripcion: 'Consulta de documentos PDF por texto.' },
    { icono: 'fas fa-user-shield', titulo: 'Gestión por roles', descripcion: 'Accesos y menús según el rol del usuario.' }
  ];

  readonly pasos: Paso[] = [
    { numero: '01', titulo: 'Ingrese al sistema', descripcion: 'Use su usuario y contraseña.' },
    { numero: '02', titulo: 'Busque un texto', descripcion: 'Revise los ejemplares disponibles.' },
    { numero: '03', titulo: 'Registre el préstamo', descripcion: 'Controle la fecha de devolución.' }
  ];

  readonly frases: string[] = [
    '"Un libro abierto es un cerebro que habla; cerrado, un amigo que espera."',
    '"El libro es un amigo que nunca se queja y siempre está dispuesto a enseñar."',
    '"La lectura es la puerta abierta al conocimiento y a la imaginación."',
    '"La información no es conocimiento." — Albert Einstein',
    '"Si quieres que tus hijos sean inteligentes, léeles cuentos de hadas." — Albert Einstein',
    '"Todo debe ser hecho tan simple como se pueda, pero no más simple." — Albert Einstein',
    '"El crecimiento intelectual debe comenzar solo en el nacimiento y cesar con la muerte." — Albert Einstein',
    '"No entiendes realmente algo a menos que seas capaz de explicárselo a tu abuela." — Albert Einstein',
    '"La formulación de un problema es más importante que su solución." — Albert Einstein',
    '"La mente que se abre a una nueva idea jamás volverá a su tamaño original."',
    '"Leer es viajar sin moverse; la biblioteca es el punto de partida."',
    '"Una biblioteca es el lugar donde el pasado conversa con el futuro."'
  ];

  ngOnInit(): void {
    const user = localStorage.getItem('user');
    if (user) this.usuarioConectado = user;
    this.fraseAleatoria = this.obtenerFraseAleatoria();
  }

  obtenerFraseAleatoria(): string {
    if (this.frases.length === 0) return '';
    if (this.frases.length === 1) return this.frases[0];

    let nuevaFrase = this.fraseAleatoria;
    while (nuevaFrase === this.fraseAleatoria) {
      nuevaFrase = this.frases[Math.floor(Math.random() * this.frases.length)];
    }
    return nuevaFrase;
  }

  cambiarFrase(): void {
    this.fraseAleatoria = this.obtenerFraseAleatoria();
  }

  irASeccion(id: string): void {
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}
