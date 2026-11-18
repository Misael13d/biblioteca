import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EjemplaresDTO, EjemplaresCreateDTO, EjemplaresUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class EjemplaresService {
  private apiUrl = `${environment.apiUrl}/textos`;

  constructor(private http: HttpClient) { }

  listar(codt: number, estado?: number, page: number = 0, size: number = 10): Observable<EjemplaresDTO[]> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());
    
    return this.http.get<EjemplaresDTO[]>(`${this.apiUrl}/${codt}/ejemplares`, { headers: this.getAuthHeaders(), params });
  }

  crear(codt: number, dto: EjemplaresCreateDTO): Observable<EjemplaresDTO> {
    return this.http.post<EjemplaresDTO>(`${this.apiUrl}/${codt}/ejemplares`, dto, { headers: this.getAuthHeaders() });
  }

  modificar(codt: number, codinv: number, dto: EjemplaresUpdateDTO): Observable<EjemplaresDTO> {
    return this.http.put<EjemplaresDTO>(`${this.apiUrl}/${codt}/ejemplares/${codinv}`, dto, { headers: this.getAuthHeaders() });
  }

  eliminar(codt: number, codinv: number): Observable<EjemplaresDTO> {
    return this.http.delete<EjemplaresDTO>(`${this.apiUrl}/${codt}/ejemplares/${codinv}`, { headers: this.getAuthHeaders() });
  }

  habilitar(codt: number, codinv: number): Observable<EjemplaresDTO> {
    return this.http.patch<EjemplaresDTO>(`${this.apiUrl}/${codt}/ejemplares/${codinv}/habilitar`, {}, { headers: this.getAuthHeaders() });
  }
    // Obtener todos los ejemplares que estén disponibles 1
  listarDisponibles(): Observable<EjemplaresDTO[]> {
    return this.http.get<EjemplaresDTO[]>(`${environment.apiUrl}/ejemplares/disponibles`, {
      headers: this.getAuthHeaders()
    });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}