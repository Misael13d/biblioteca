import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PersonalDTO, PersonalCreateDTO, AccesoDTO, PasswordUpdateDTO } from '../../core/models/api-response.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PersonalService {

  private apiUrl =`${environment.apiUrl}/personal`;
  private uploadUrl = `${environment.apiUrl}/uploads`;

  constructor(private http: HttpClient) { }

  // PRÉSTAMOS ---
  listarEstudiantes(): Observable<PersonalDTO[]> {
    return this.http.get<PersonalDTO[]>(`${this.apiUrl}/estudiantes`, {
      headers: this.getAuthHeaders()
    });
  }

  // Público y administrativo con cédula (para préstamos)
  listarPrestatarios(): Observable<PersonalDTO[]> {
    return this.http.get<PersonalDTO[]>(`${this.apiUrl}/prestatarios`, {
      headers: this.getAuthHeaders()
    });
  }

  //listar con filtros
  listar(
    filtro?: string,
    tipoper?: string,
    estado?: number,
    page: number = 0,
    size: number = 15
  ): Observable<PersonalDTO[]> {

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filtro) params = params.set('filtro', filtro);
    if (tipoper) params = params.set('tipoper', tipoper);
    if (estado !== undefined && estado !== null) params = params.set('estado', estado.toString());

    return this.http.get<PersonalDTO[]>(this.apiUrl, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  //obtener persona con el codper
  obtenerPorCodper(codper: number): Observable<PersonalDTO> {
    return this.http.get<PersonalDTO>(`${this.apiUrl}/${codper}`, {
      headers: this.getAuthHeaders()
    });
  }

  //adicionar persona
  crear(dto: PersonalCreateDTO): Observable<PersonalDTO> {
    return this.http.post<PersonalDTO>(this.apiUrl, dto, {
      headers: this.getAuthHeaders()
    });
  }

  //modificar persona
  modificar(codper: number, dto: PersonalCreateDTO): Observable<PersonalDTO> {
    return this.http.put<PersonalDTO>(`${this.apiUrl}/${codper}`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  //elimar
  eliminar(codper: number): Observable<PersonalDTO> {
    return this.http.delete<PersonalDTO>(`${this.apiUrl}/${codper}`, {
      headers: this.getAuthHeaders()
    });
  }

  //habilitar
  habilitar(codper: number): Observable<PersonalDTO> {
    return this.http.patch<PersonalDTO>(`${this.apiUrl}/${codper}/habilitar`, {}, {
      headers: this.getAuthHeaders()
    });
  }

  // acceso
  asignarAcceso(codper: number, dto: AccesoDTO): Observable<PersonalDTO> {
    return this.http.post<PersonalDTO>(`${this.apiUrl}/${codper}/acceso`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  //modificar contraseña
  modificarPassword(codper: number, dto: PasswordUpdateDTO): Observable<PersonalDTO> {
    return this.http.put<PersonalDTO>(`${this.apiUrl}/${codper}/password`, dto, {
      headers: this.getAuthHeaders()
    });
  }

  //subir foto
  subirFoto(codper: number, archivo: File): Observable<PersonalDTO> {
    const formData = new FormData();
    formData.append('archivo', archivo);

    return this.http.post<PersonalDTO>(`${this.apiUrl}/${codper}/foto`, formData, {
      headers: this.getAuthHeaders()
    });
  }

  // pbtener la url de la foto
  getFotoUrl(nombreFoto: string | null): string {
    if (!nombreFoto) return 'usuario.png';   // foto por defecto
    return `${this.uploadUrl}/${nombreFoto}`;
  }

  //token
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
  }
}