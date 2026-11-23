import type { OnInit} from '@angular/core';
import { ChangeDetectorRef, Component, inject, viewChild } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { IonButton, IonContent, IonIcon, IonInput } from '@ionic/angular';

import { Conexion } from '../servicios/conexion.service';


@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  imports: [
    ReactiveFormsModule,
    IonContent,
    IonInput,
    IonIcon,
    IonButton,
  ],
})
export class HomePage implements OnInit {

  private fb = inject(FormBuilder);
  private conexion = inject(Conexion);
  private router = inject(Router);
  private ruta = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);

  // Referencias a los dos campos (foco desde la etiqueta y salto con Enter)
  private inputUsuario = viewChild<IonInput>('inputUsuario');
  private inputClave = viewChild<IonInput>('inputClave');

  // Mismos nombres del formulario: apodo (login) y clave
  readonly credentials = this.fb.nonNullable.group({
    apodo: ['', [Validators.required]],
    clave: ['', [Validators.required]],
  });

  verClave = false;
  cargando = false;
  errorLogin = '';

  get apodo() {
    return this.credentials.controls.apodo;
  }

  get clave() {
    return this.credentials.controls.clave;
  }

  ngOnInit(): void {
    // Si volvimos de la lista porque el token venció, se avisa aquí
    if (this.ruta.snapshot.queryParamMap.get('expirado') === '1') {
      this.errorLogin = 'Tu sesión expiró. Vuelve a iniciar sesión.';
      this.cdr.detectChanges();
    }
  }

  /**
   * Enfoca el input nativo con "preventScroll: true".
   * Sin eso, el navegador desplaza el contenedor para traer el campo a la vista
   * y todo el formulario "salta" hacia el fondo de la pantalla.
   */
  private async enfocar(componente: () => IonInput | undefined) {
    const entrada = componente();
    if (!entrada) return;

    const nativo = await entrada.getInputElement();
    nativo.focus({ preventScroll: true });
  }

  enfocarUsuario() {
    return this.enfocar(this.inputUsuario);
  }

  enfocarClave() {
    return this.enfocar(this.inputClave);
  }

  login() {
    this.credentials.markAllAsTouched();

    if (this.credentials.invalid || this.cargando) {
      this.cdr.detectChanges();
      return;
    }

    const { apodo, clave } = this.credentials.getRawValue();

    this.errorLogin = '';
    this.cargando = true;
    this.cdr.detectChanges();

    this.conexion.getUsuarios(apodo.trim(), clave.trim()).subscribe(
      (data: any) => {
        if (data && data.token) {
          // Igual que en tu proyecto: se guarda la respuesta completa
          localStorage.setItem('currentUser', JSON.stringify(data));
          this.cargando = false;
          this.cdr.detectChanges();
          this.router.navigateByUrl('/prestamos');
        } else {
          this.errorLogin = 'El servidor no devolvió un token.';
          this.cargando = false;
          this.cdr.detectChanges();
        }
      },
      (error: any) => {
        this.cargando = false;

        if (error?.status === 0) {
          this.errorLogin =
            'No se pudo conectar con el servidor. Revisa la IP en src/environments/environment.ts';
        } else {
          // El backend responde 404 con { statusCode, message }
          this.errorLogin =
            error?.error?.message || 'Credenciales incorrectas, o el usuario no existe.';
        }

        this.cdr.detectChanges();
      },
      () => console.log('login finalizado')
    );
  }
}