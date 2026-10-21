import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EditorialesDTO, EditorialesCreateDTO, EditorialesUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class EditorialesService {

  private apiUrl = `${environment.apiUrl}/editoriales`;

  constructor(private http: HttpClient) { }

  // listar con filtros
  listar(
    filtro?: string,
    estado?: number,
    page: number = 0,
    size: number = 10
  ): Observable<EditorialesDTO[]> {

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filtro) params = params.set('filtro', filtro);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

    return this.http.get<EditorialesDTO[]>(this.apiUrl, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // obtener por code
  obtener(code: number): Observable<EditorialesDTO> {
    return this.http.get<EditorialesDTO>(`${this.apiUrl}/${code}`, {
      headers: this.getAuthHeaders()
    });
  }

  // crear
  crear(dto: EditorialesCreateDTO): Observable<EditorialesDTO> {
    return this.http.post<EditorialesDTO>(this.apiUrl, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // modificar
  modificar(code: number, dto: EditorialesUpdateDTO): Observable<EditorialesDTO> {
    return this.http.put<EditorialesDTO>(`${this.apiUrl}/${code}`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  // baja logica
  eliminar(code: number): Observable<EditorialesDTO> {
    return this.http.delete<EditorialesDTO>(`${this.apiUrl}/${code}`, {
      headers: this.getAuthHeaders()
    });
  }

  // habilitar
  habilitar(code: number): Observable<EditorialesDTO> {
    return this.http.patch<EditorialesDTO>(`${this.apiUrl}/${code}/habilitar`, {}, {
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