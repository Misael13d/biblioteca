import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthResponseDTO, RolDTO, MenuDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = environment.apiUrl; //conexion al servidor 

  constructor(private http: HttpClient) { }

  //Login
  login(login: string, password: string): Observable<AuthResponseDTO> {
    const body = { login, password };
    return this.http.post<AuthResponseDTO>(`${this.apiUrl}/auth/login`, body);
  }

  //Obtener los roles del usuario logueado
  obtenerRoles(): Observable<RolDTO[]> {
    return this.http.get<RolDTO[]>(`${this.apiUrl}/usuario/roles`, {
      headers: this.getAuthHeaders()
    });
  }

  //Obtener los menús y procesos según el rol seleccionado
  obtenerMenus(codr: number): Observable<MenuDTO[]> {
    return this.http.get<MenuDTO[]>(`${this.apiUrl}/usuario/menus/${codr}`, {
      headers: this.getAuthHeaders()
    });
  }

  // construir el header con el token
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
  }

  //cambiar la foto del usuario logueado
  cambiarFoto(archivo: File): Observable<any> {
    const formData = new FormData();
    formData.append('archivo', archivo);

    return this.http.post(`${this.apiUrl}/usuario/foto`, formData, {
      headers: this.getAuthHeaders()
    });
  }
}