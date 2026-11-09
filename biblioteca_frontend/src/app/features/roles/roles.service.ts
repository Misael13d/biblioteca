import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RolesDTO, RolesCreateDTO, RolesUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RolesService {
  private apiUrl = `${environment.apiUrl}/roles`;

  constructor(private http: HttpClient) { }

  listar(filtro?: string, estado?: number, page: number = 0, size: number = 10): Observable<RolesDTO[]> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());
    return this.http.get<RolesDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
  }

  crear(dto: RolesCreateDTO): Observable<RolesDTO> {
    return this.http.post<RolesDTO>(this.apiUrl, dto, { headers: this.getAuthHeaders() });
  }

  modificar(codr: number, dto: RolesUpdateDTO): Observable<RolesDTO> {
    return this.http.put<RolesDTO>(`${this.apiUrl}/${codr}`, dto, { headers: this.getAuthHeaders() });
  }

  eliminar(codr: number): Observable<RolesDTO> {
    return this.http.delete<RolesDTO>(`${this.apiUrl}/${codr}`, { headers: this.getAuthHeaders() });
  }

  habilitar(codr: number): Observable<RolesDTO> {
    return this.http.patch<RolesDTO>(`${this.apiUrl}/${codr}/habilitar`, {}, { headers: this.getAuthHeaders() });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}