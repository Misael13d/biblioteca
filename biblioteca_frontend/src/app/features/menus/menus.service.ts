import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MenusDTO, MenusCreateDTO, MenusUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class MenusService {

  private apiUrl = `${environment.apiUrl}/menus`;

  constructor(private http: HttpClient) { }

  listar(filtro?: string, estado?: number, page: number = 0, size: number = 10): Observable<MenusDTO[]> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());
    
    return this.http.get<MenusDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
  }

  obtener(codm: number): Observable<MenusDTO> {
    return this.http.get<MenusDTO>(`${this.apiUrl}/${codm}`, { headers: this.getAuthHeaders() });
  }

  crear(dto: MenusCreateDTO): Observable<MenusDTO> {
    return this.http.post<MenusDTO>(this.apiUrl, dto, { headers: this.getAuthHeaders() });
  }

  modificar(codm: number, dto: MenusUpdateDTO): Observable<MenusDTO> {
    return this.http.put<MenusDTO>(`${this.apiUrl}/${codm}`, dto, { headers: this.getAuthHeaders() });
  }

  eliminar(codm: number): Observable<MenusDTO> {
    return this.http.delete<MenusDTO>(`${this.apiUrl}/${codm}`, { headers: this.getAuthHeaders() });
  }

  habilitar(codm: number): Observable<MenusDTO> {
    return this.http.patch<MenusDTO>(`${this.apiUrl}/${codm}/habilitar`, {}, { headers: this.getAuthHeaders() });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}