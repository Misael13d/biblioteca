import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TextosDTO, TextosCreateDTO, TextosUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class TextosService {
  private apiUrl = `${environment.apiUrl}/textos`;

  constructor(private http: HttpClient) { }

  listar(filtro?: string, code?: number, coda?: number, codtipo?: number, estado?: number, page: number = 0, size: number = 10): Observable<TextosDTO[]> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    if (filtro) params = params.set('filtro', filtro);
    if (code) params = params.set('code', code.toString());
    if (coda) params = params.set('coda', coda.toString());
    if (codtipo) params = params.set('codtipo', codtipo.toString());
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());
    
    return this.http.get<TextosDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
  }

  crear(dto: TextosCreateDTO): Observable<TextosDTO> {
    return this.http.post<TextosDTO>(this.apiUrl, dto, { headers: this.getAuthHeaders() });
  }

  modificar(codt: number, dto: TextosUpdateDTO): Observable<TextosDTO> {
    return this.http.put<TextosDTO>(`${this.apiUrl}/${codt}`, dto, { headers: this.getAuthHeaders() });
  }

  eliminar(codt: number): Observable<TextosDTO> {
    return this.http.delete<TextosDTO>(`${this.apiUrl}/${codt}`, { headers: this.getAuthHeaders() });
  }

  habilitar(codt: number): Observable<TextosDTO> {
    return this.http.patch<TextosDTO>(`${this.apiUrl}/${codt}/habilitar`, {}, { headers: this.getAuthHeaders() });
  }

    // --- TIPOS ---
  obtenerTipos(codt: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${codt}/tipos`, { headers: this.getAuthHeaders() });
  }

  asignarTipo(codt: number, codtipo: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${codt}/tipos`, { codtipo }, { headers: this.getAuthHeaders() });
  }

  quitarTipo(codt: number, codtipo: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${codt}/tipos/${codtipo}`, { headers: this.getAuthHeaders() });
  }

  // --- DOCUMENTO PDF ---
  subirDocumento(codt: number, codtipo: number, archivo: File): Observable<any> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    return this.http.post(`${this.apiUrl}/${codt}/tipos/${codtipo}/documento`, formData, { headers: this.getAuthHeaders() });
  }

// Obtener los autores asignados a un texto
  obtenerAutores(codt: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${codt}/autores`, { headers: this.getAuthHeaders() });
  }

  // Asignar un autor al texto
  asignarAutor(codt: number, coda: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${codt}/autores/${coda}`, {}, { headers: this.getAuthHeaders() });
  }

  // Quitar un autor del texto
  quitarAutor(codt: number, coda: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${codt}/autores/${coda}`, { headers: this.getAuthHeaders() });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }

}