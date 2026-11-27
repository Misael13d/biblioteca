// Orden fijo del menú lateral y de las listas de asignación.
// Se usa en lugar del orden físico de la BD, que cambia al dar de baja y reasignar.
export const ORDEN_MENUS: number[] = [1, 2, 3];

export const ORDEN_PROCESOS: number[] = [
  1, 9, 6, 13, 14, 15,       // Sistema: Personal, Roles, Menus, Asignar Procesos/Menus/Roles
  2, 3, 4, 5, 10, 11,        // Catálogo: Areas, Editoriales, Tipos, Autores, Textos, Ejemplares
  12, 17, 18                 // Préstamos: Prestamos, Devoluciones, Anular Devoluciones
];

export const ORDEN_ROLES: number[] = [1, 2, 3];

export function ordenarPor<T>(lista: T[], clave: (item: T) => number, orden: number[]): T[] {
  return [...lista].sort((a, b) => {
    const ia = orden.indexOf(clave(a));
    const ib = orden.indexOf(clave(b));
    return (ia < 0 ? Number.MAX_SAFE_INTEGER : ia) -
           (ib < 0 ? Number.MAX_SAFE_INTEGER : ib);
  });
}
