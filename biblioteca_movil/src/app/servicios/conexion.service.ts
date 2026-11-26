import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

@Service()
export class Conexion {

    private baseurl = environment.apiUrl;
    private http = inject(HttpClient);

    getUsuarios(xlogin: string, xpass: string): Observable<any> {
        const body = {
            login: xlogin,
            password: xpass
        };
        return this.http.post(this.baseurl + '/auth/login', body, {
            headers: {
                'ngrok-skip-browser-warning': 'true'
            }
        });
    }
}