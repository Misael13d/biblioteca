import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AutoresDTO, AutoresCreateDTO, AutoresUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AutoresService {

  private apiUrl = `${environment.apiUrl}/autores`;

  constructor(private http: HttpClient) { }

  // listar con filtros
  listar(
    filtro?: string,
    estado?: number,
    page: number = 0,
    size: number = 15
  ): Observable<AutoresDTO[]> {

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

    return this.http.get<AutoresDTO[]>(this.apiUrl, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // obtener por coda
  obtener(coda: number): Observable<AutoresDTO> {
    return this.http.get<AutoresDTO>(`${this.apiUrl}/${coda}`, {
      headers: this.getAuthHeaders()
    });
  }

  // crear
  crear(dto: AutoresCreateDTO): Observable<AutoresDTO> {
    return this.http.post<AutoresDTO>(this.apiUrl, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // modificar
  modificar(coda: number, dto: AutoresUpdateDTO): Observable<AutoresDTO> {
    return this.http.put<AutoresDTO>(`${this.apiUrl}/${coda}`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // baja logica
  eliminar(coda: number): Observable<AutoresDTO> {
    return this.http.delete<AutoresDTO>(`${this.apiUrl}/${coda}`, {
      headers: this.getAuthHeaders()
    });
  }

  // habilitar
  habilitar(coda: number): Observable<AutoresDTO> {
    return this.http.patch<AutoresDTO>(`${this.apiUrl}/${coda}/habilitar`, {}, {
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