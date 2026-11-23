import type { OnInit } from '@angular/core';
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import {
  IonContent,
  IonHeader,
  IonIcon,
  IonSpinner,
  IonToolbar,
} from '@ionic/angular';

import { PrestamosService } from '../servicios/prestamos.service';

@Component({
  selector: 'app-prestamos',
  templateUrl: 'prestamos.page.html',
  styleUrls: ['prestamos.page.scss'],
  imports: [IonContent, IonHeader, IonIcon, IonSpinner, IonToolbar],
})
export class PrestamosPage implements OnInit {

  apiService = inject(PrestamosService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);

  listaPrestamos: any[] = [];
  cargando: boolean = true;
  mensajeError: string = '';
  usuario: string = '';
  cedula: string = '';

  get inicialUsuario(): string {
    return (this.usuario || '?').trim().charAt(0).toUpperCase();
  }

  ngOnInit() {
    // Sin sesión guardada no tiene sentido seguir
    if (!localStorage.getItem('currentUser')) {
      this.router.navigateByUrl('/home');
      return;
    }

    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
    this.usuario = currentUser.user || currentUser.username || '';
    this.cedula = currentUser.cedula || '';

    this.cargarInformacion();
  }

  cargarInformacion() {
    this.cargando = true;
    this.mensajeError = '';
    this.cdr.detectChanges();

    // false = todos los préstamos del usuario
    this.apiService.getMisPrestamos(false).subscribe(
      (data: any) => {
        // La biblioteca responde un array directo, no { data: [...] }
        console.log('Préstamos recibidos:', data);
        this.listaPrestamos = data || [];
        this.cargando = false;
        this.cdr.detectChanges();
      },
      (error: any) => {
        this.cargando = false;

        // Token vencido o inválido: la biblioteca responde 403 (y podría 401)
        if (error?.status === 401 || error?.status === 403) {
          localStorage.removeItem('currentUser');
          this.router.navigate(['/home'], { queryParams: { expirado: '1' } });
          return;
        }

        this.mensajeError =
          error?.error?.message || 'No se pudieron cargar los préstamos.';
        this.cdr.detectChanges();
      },
      () => console.log('consulta finalizada')
    );
  }

  salir() {
    localStorage.removeItem('currentUser');
    this.router.navigateByUrl('/home');
  }

  cantidadLibros(prestamo: any): number {
    return prestamo?.detalles ? prestamo.detalles.length : 0;
  }

  etiquetaTipo(tipopres: any): string {
    return tipopres === 1 ? 'Sala' : 'Domicilio';
  }

  estadoDetalle(estado: any): string {
    return estado === 1 ? 'En préstamo' : 'Devuelto';
  }
}