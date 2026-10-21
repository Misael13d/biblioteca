import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TiposDTO, TiposCreateDTO, TiposUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TiposService {

  private apiUrl = `${environment.apiUrl}/tipos`;

  constructor(private http: HttpClient) { }

  // listar con filtros
  listar(
    filtro?: string,
    estado?: number,
    page: number = 0,
    size: number = 10
  ): Observable<TiposDTO[]> {

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

    return this.http.get<TiposDTO[]>(this.apiUrl, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // obtener por codtipo
  obtener(codtipo: number): Observable<TiposDTO> {
    return this.http.get<TiposDTO>(`${this.apiUrl}/${codtipo}`, {
      headers: this.getAuthHeaders()
    });
  }

  // crear
  crear(dto: TiposCreateDTO): Observable<TiposDTO> {
    return this.http.post<TiposDTO>(this.apiUrl, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // modificar
  modificar(codtipo: number, dto: TiposUpdateDTO): Observable<TiposDTO> {
    return this.http.put<TiposDTO>(`${this.apiUrl}/${codtipo}`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // baja logica
  eliminar(codtipo: number): Observable<TiposDTO> {
    return this.http.delete<TiposDTO>(`${this.apiUrl}/${codtipo}`, {
      headers: this.getAuthHeaders()
    });
  }

  // habilitar
  habilitar(codtipo: number): Observable<TiposDTO> {
    return this.http.patch<TiposDTO>(`${this.apiUrl}/${codtipo}/habilitar`, {}, {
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