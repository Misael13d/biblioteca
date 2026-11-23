import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DevolucionDTO, DevolucionCreateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class DevolucionesService {
  private apiUrl = `${environment.apiUrl}/devoluciones`;

  constructor(private http: HttpClient) { }

  // EL RETORNO DEBE SER DEVOLUCION DTO
  listar(filtro?: string, fini?: string, ffin?: string, estado?: number, page: number = 0, size: number = 10): Observable<DevolucionDTO[]> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    if (filtro) params = params.set('filtro', filtro);
    if (fini) params = params.set('fini', fini);
    if (ffin) params = params.set('ffin', ffin);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());
    
    return this.http.get<DevolucionDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
  }

  crear(dto: DevolucionCreateDTO): Observable<DevolucionDTO> {
    return this.http.post<DevolucionDTO>(this.apiUrl, dto, { headers: this.getAuthHeaders() });
  }

  anular(codd: number): Observable<DevolucionDTO> {
    return this.http.delete<DevolucionDTO>(`${this.apiUrl}/${codd}`, { headers: this.getAuthHeaders() });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}