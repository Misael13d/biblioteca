export interface AuthResponseDTO {
  fecha: string;
  cedula: string;
  user: string;
  token: string;
  username: string;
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