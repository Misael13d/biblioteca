import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

@Service()
export class PrestamosService {

    private apiUrl = environment.apiUrl;
    private http = inject(HttpClient);

    // GET /prestamos/mis-prestamos?soloActivos=true|false
    getMisPrestamos(soloActivos: boolean): Observable<any> {
        const currentUserJson = localStorage.getItem('currentUser');
        let token: string = '';
        if (currentUserJson) {
            const currentUser = JSON.parse(currentUserJson);
            token = currentUser.token || '';
        }

        const headers = new HttpHeaders({
            'Content-type': 'application/json',
            'Authorization': 'Bearer ' + token,
            'ngrok-skip-browser-warning': 'true'
        });

        return this.http.get(
            this.apiUrl + '/prestamos/mis-prestamos?soloActivos=' + soloActivos,
            { headers }
        );
    }
}