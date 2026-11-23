import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BusquedaDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class BusquedaService {

  private apiUrl = `${environment.apiUrl}/busqueda`;

  constructor(private http: HttpClient) { }

  //busqueda por parametros opcionales
  buscar(titulo?: string, autor?: string, coda?: number, code?: number, codtipo?: number): Observable<BusquedaDTO[]> {
    let params = new HttpParams();
    if (titulo) params = params.set('titulo', titulo);
    if (autor) params = params.set('autor', autor);
    if (coda) params = params.set('coda', coda.toString());
    if (code) params = params.set('code', code.toString());
    if (codtipo) params = params.set('codtipo', codtipo.toString());

    return this.http.get<BusquedaDTO[]>(this.apiUrl, { headers: this.getAuthHeaders(), params });
  }

  // el PDF se pide con el token 
  verDocumento(docum: string): Observable<Blob> {
    const url = `${environment.apiUrl}/documentos/${docum}`;
    return this.http.get(url, {
      headers: this.getAuthHeaders(),
      responseType: 'blob'
    });
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }
}