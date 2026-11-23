import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProcesoAsignacionDTO, MenuAsignacionDTO, RolAsignacionDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AsignacionesService {

  private apiUrl = `${environment.apiUrl}/asignaciones`;

  constructor(private http: HttpClient) { }

  // listar todos los procesos indicando si estan asignados al menu
  listarProcesosDeMenu(codm: number): Observable<ProcesoAsignacionDTO[]> {
    return this.http.get<ProcesoAsignacionDTO[]>(`${this.apiUrl}/menus/${codm}/procesos`, { headers: this.getAuthHeaders() });
  }

  // asignar o quitar proceso al menu
  toggleProcesoMenu(codm: number, codp: number, asignar: boolean): Observable<any> {
    const url = `${this.apiUrl}/menus/${codm}/procesos/${codp}`;
    if (asignar) {
      return this.http.post(url, {}, { headers: this.getAuthHeaders() });
    } else {
      return this.http.delete(url, { headers: this.getAuthHeaders() });
    }
  }

  // listar todos los menus indicando si estan asignados al rol
  listarMenusDeRol(codr: number): Observable<MenuAsignacionDTO[]> {
    return this.http.get<MenuAsignacionDTO[]>(`${this.apiUrl}/roles/${codr}/menus`, { headers: this.getAuthHeaders() });
  }

  // asignar o quitar menu al rol
  toggleMenuRol(codr: number, codm: number, asignar: boolean): Observable<any> {
    const url = `${this.apiUrl}/roles/${codr}/menus/${codm}`;
    if (asignar) {
      return this.http.post(url, {}, { headers: this.getAuthHeaders() });
    } else {
      return this.http.delete(url, { headers: this.getAuthHeaders() });
    }
  }

  // listar todos los roles indicando si estan asignados al usuario
  listarRolesDeUsuario(login: string): Observable<RolAsignacionDTO[]> {
    return this.http.get<RolAsignacionDTO[]>(`${this.apiUrl}/usuarios/${login}/roles`, { headers: this.getAuthHeaders() });
  }

  // asignar o quitar rol al usuario
  toggleRolUsuario(login: string, codr: number, asignar: boolean): Observable<any> {
    const url = `${this.apiUrl}/usuarios/${login}/roles/${codr}`;
    if (asignar) {
      return this.http.post(url, {}, { headers: this.getAuthHeaders() });
    } else {
      return this.http.delete(url, { headers: this.getAuthHeaders() });
    }
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}