export interface AuthResponseDTO {
  fecha: string;
  cedula: string;
  user: string;
  token: string;
  username: string;
  foto: string | null; 
  codper: number;
//  var: string;
}

export interface RolDTO {
  codr: number;
  nombre: string;
}

export interface ProcesoDTO {
  codp: number;
  nombre: string;
  enlace: string;
}

export interface MenuDTO {
  codm: number;
  nombre: string;
  procesos: ProcesoDTO[];
}

export interface PersonalDTO {
  codper: number;
  nombre: string;
  ap: string;
  am: string;
  genero: string;
  estado: number;
  tipoper: string;
  foto: string | null;
  cedula: string | null;
  telefonos: string[];
  tieneAcceso: boolean;
  login: string; 
  totalRegistros?: number;
}

export interface PersonalCreateDTO {
  cedula: string;
  nombre: string;
  ap: string;
  am: string;
  genero: string;
  tipoper: string;
  foto: string | null;
  telefonos: string[];
}

export interface AccesoDTO {
  login: string;
  password: string;
  repetirPassword: string;
}

export interface PasswordUpdateDTO {
  password: string;
  repetirPassword: string;
}

// ==================== areas ====================
export interface AreasDTO {
  coda: number;
  nombre: string;
  estado: number;
 // fecha: string;
  totalRegistros?: number;
}

export interface AreasCreateDTO {
  nombre: string;
}

export interface AreasUpdateDTO {
  nombre: string;
}

// ==================== editoriales ====================
export interface EditorialesDTO {
  code: number;
  nombre: string;
  estado: number;
  totalRegistros?: number;
}

export interface EditorialesCreateDTO {
  nombre: string;
}

export interface EditorialesUpdateDTO {
  nombre: string;
}
// ==================== tipos ====================
export interface TiposDTO {
  codtipo: number;
  nombre: string;
  estado: number;
  sw: number;
  totalRegistros?: number;
}

export interface TiposCreateDTO {
  nombre: string;
  sw: number;
}

export interface TiposUpdateDTO {
  nombre: string;
  sw: number;
}

// ==================== autores ====================
export interface AutoresDTO {
  coda: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
  estado: number;
  totalRegistros?: number;
}

export interface AutoresCreateDTO {
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
}

export interface AutoresUpdateDTO {
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
}

//================roldes=========
export interface RolesDTO {
  codr: number;
  nombre: string;
  estado: number;
  totalRegistros?: number;
}

export interface RolesCreateDTO {
  nombre: string;
}

export interface RolesUpdateDTO {
  nombre: string;
}

// ==================== menus ====================
export interface MenusDTO {
  codm: number;
  nombre: string;
  estado: number;
  totalRegistros?: number;
}

export interface MenusCreateDTO {
  nombre: string;
}

export interface MenusUpdateDTO {
  nombre: string;
}

// ==================== textos ====================
export interface TextosDTO {
  codt: number;
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null;
  coda: number;
  areaNombre: string;
  code: number;
  editorialNombre: string;
  estado: number;
  tipos: string;
  totalRegistros?: number;
}

export interface TextosCreateDTO {
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null;
  coda: number;
  code: number;
}

export interface TextosUpdateDTO extends TextosCreateDTO {}

// ==================== ejemplares ====================
export interface EjemplaresDTO {
  codinv: number;
  disponible: number;
  estado: number;
  codt: number;
  tituloTexto: string;
  perResp: string;
  perAnula: string | null;
  totalRegistros?: number;
}

export interface EjemplaresCreateDTO {
  codinv: number;
}

export interface EjemplaresUpdateDTO {
  codinvNuevo: number;
}

// ==================== prestamos ====================
export interface PrestamoDetalleDTO {
  codinv: number;
  tituloEjemplar: string;
  estado: number;
}

export interface PrestamoDTO {
  codp: number;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
  ci: number;
  estudianteNombre: string;
  login: string;
  detalles: PrestamoDetalleDTO[];
  totalRegistros?: number;
}

export interface PrestamoCreateDTO {
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  ci: number;
  listaCodinv: number[];
}

// ============== asignaciones ================
export interface ProcesoAsignacionDTO {
  codp: number;
  nombre: string;
  asignado: boolean;
}

export interface MenuAsignacionDTO {
  codm: number;
  nombre: string;
  asignado: boolean;
}

export interface RolAsignacionDTO {
  codr: number;
  nombre: string;
  asignado: boolean;
}

// ================== busqueda =================
export interface BusquedaDTO {
  codt: number;
  titulo: string;
  autores: string;
  area: string;
  editorial: string;
  fecha: string;
  tipo: string;
  docum: string | null;
}


// ================ devoluciones ==============
export interface DevolucionDetalleDTO {
  codinv: number;
  tituloEjemplar: string;
}

export interface DevolucionDTO {
  codd: number;
  fecha: string;
  estado: number;
  login: string;
  codp: number;
  estudianteNombre: string;
  detalles: DevolucionDetalleDTO[];
  totalRegistros?: number;
}

export interface DevolucionCreateDTO {
  fecha: string;
  codp: number;
  listaCodinv: number[];
}