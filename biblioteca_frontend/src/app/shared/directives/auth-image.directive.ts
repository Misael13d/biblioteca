import { Directive, ElementRef, Input, OnChanges, OnDestroy, SimpleChanges } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Directive({
  selector: 'img[appAuthImage]',
  standalone: true
})
export class AuthImageDirective implements OnChanges, OnDestroy {

  @Input() appAuthImage: string | null = null;
  @Input() defaultImage: string = 'usuario.png';

  private currentUrl: string | null = null;

  constructor(
    private el: ElementRef<HTMLImageElement>,
    private http: HttpClient
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['appAuthImage']) {
      this.cargarImagen();
    }
  }

  ngOnDestroy(): void {
    this.revocarUrl();
  }

  private cargarImagen(): void {
    this.revocarUrl();

    // Si no hay nombre de foto, usar la imagen por defecto
    if (!this.appAuthImage || this.appAuthImage.trim() === '') {
      this.el.nativeElement.src = this.defaultImage;
      return;
    }

    // Cargar con el token
    const token = localStorage.getItem('token') || '';
    const headers = new HttpHeaders({ 'Authorization': `Bearer ${token}` });

    this.http.get(`${environment.apiUrl}/uploads/${this.appAuthImage}`, {
      headers,
      responseType: 'blob'
    }).subscribe({
      next: (blob) => {
        this.currentUrl = URL.createObjectURL(blob);
        this.el.nativeElement.src = this.currentUrl;
      },
      error: () => {
        this.el.nativeElement.src = this.defaultImage;
      }
    });
  }

  private revocarUrl(): void {
    if (this.currentUrl) {
      URL.revokeObjectURL(this.currentUrl);
      this.currentUrl = null;
    }
  }
}