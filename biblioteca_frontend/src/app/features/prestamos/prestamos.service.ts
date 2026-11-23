import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PrestamoDTO, PrestamoCreateDTO, PersonalDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class PrestamosService {
  private apiUrl = `${environment.apiUrl}/prestamos`;

  constructor(private http: HttpClient) { }

listar(filtro?: string, codp?: number, fini?: string, ffin?: string, estado?: number, page: number = 0, size: number = 10): Observable<PrestamoDTO[]> {
  let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
  if (filtro) params = params.set('filtro', filtro);
  if (codp !== undefined && codp !== null) params = params.set('codp', codp.toString());
  if (fini) params = params.set('fini', fini);
  if (ffin) params = params.set('ffin', ffin);
  if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

  return this.http.get<PrestamoDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
}

  crear(dto: PrestamoCreateDTO): Observable<PrestamoDTO> {
    return this.http.post<PrestamoDTO>(this.apiUrl, dto, { headers: this.getAuthHeaders() });
  }

  eliminar(codp: number): Observable<PrestamoDTO> {
    return this.http.delete<PrestamoDTO>(`${this.apiUrl}/${codp}`, { headers: this.getAuthHeaders() });
  }
    // Obtener solo estudiantes 
  listarEstudiantes(): Observable<PersonalDTO[]> {
    return this.http.get<PersonalDTO[]>(`${this.apiUrl}/estudiantes`, {
      headers: this.getAuthHeaders()
    });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}