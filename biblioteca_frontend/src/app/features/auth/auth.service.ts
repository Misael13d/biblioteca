import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthResponseDTO } from '../../core/models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/auth/login';

  constructor(private http: HttpClient) { }

  login(login: string, password: string): Observable<AuthResponseDTO> {
    const body = { login, password };
    return this.http.post<AuthResponseDTO>(this.apiUrl, body);
  }
}