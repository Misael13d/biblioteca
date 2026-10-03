import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const token = localStorage.getItem('token');

  // redirigir a la raíz
  if (!token) {
    router.navigate(['/']);
    return false;
  }

  //verificar si la ruta esta permitida para el rol actual
  const rutasPermitidasStr = localStorage.getItem('rutasPermitidas');
  const rutasPermitidas: string[] = rutasPermitidasStr ? JSON.parse(rutasPermitidasStr) : [];

  //si no se han cargado los menus permite el acceso
  if (rutasPermitidas.length === 0) {
    return true;
  }

  //si la ruta actual no esta permitida redirigiir a la raíz
  if (!rutasPermitidas.includes(state.url)) {
    router.navigate(['/']);
    return false;
  }

  return true;
};