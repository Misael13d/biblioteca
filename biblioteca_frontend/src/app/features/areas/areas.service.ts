import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AreasDTO, AreasCreateDTO, AreasUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AreasService {

  private apiUrl = `${environment.apiUrl}/areas`;

  constructor(private http: HttpClient) { }

  // listar con filtros
  listar(
    filtro?: string,
    estado?: number,
    page: number = 0,
    size: number = 10
  ): Observable<AreasDTO[]> {

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

    return this.http.get<AreasDTO[]>(this.apiUrl, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // obtener por coda
  obtener(coda: number): Observable<AreasDTO> {
    return this.http.get<AreasDTO>(`${this.apiUrl}/${coda}`, {
      headers: this.getAuthHeaders()
    });
  }

  // crear
  crear(dto: AreasCreateDTO): Observable<AreasDTO> {
    return this.http.post<AreasDTO>(this.apiUrl, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // modificar
  modificar(coda: number, dto: AreasUpdateDTO): Observable<AreasDTO> {
    return this.http.put<AreasDTO>(`${this.apiUrl}/${coda}`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // baja logica
  eliminar(coda: number): Observable<AreasDTO> {
    return this.http.delete<AreasDTO>(`${this.apiUrl}/${coda}`, {
      headers: this.getAuthHeaders()
    });
  }

  // habilitar
  habilitar(coda: number): Observable<AreasDTO> {
    return this.http.patch<AreasDTO>(`${this.apiUrl}/${coda}/habilitar`, {}, {
      headers: this.getAuthHeaders()
    });
  }

  // token
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
  }
}