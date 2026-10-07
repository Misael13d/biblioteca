export interface AuthResponseDTO {
  fecha: string;
  cedula: string;
  user: string;
  token: string;
  username: string;
  foto: string | null; 
  codper: number;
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