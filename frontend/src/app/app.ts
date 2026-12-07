import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Edzesterv, Gyakorlat } from './models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private http = inject(HttpClient);
  private cdr = inject(ChangeDetectorRef);
  private apiUrl = 'http://localhost:8080/api';

  aktivFul: 'edzestervek' | 'gyakorlatok' = 'edzestervek';

  edzestervek: Edzesterv[] = [];
  gyakorlatok: Gyakorlat[] = [];

  edzestervForm: Edzesterv = this.uresEdzesterv();
  gyakorlatForm: Gyakorlat = this.uresGyakorlat();
  kivalasztottEdzestervId: number | null = null;

  ngOnInit(): void {
    this.betoltMindent();
  }

  betoltMindent(): void {
    this.http.get<Edzesterv[]>(`${this.apiUrl}/edzestervek`).subscribe(adat => {
      this.edzestervek = adat;
      this.cdr.detectChanges();
    });
    this.http.get<Gyakorlat[]>(`${this.apiUrl}/gyakorlatok`).subscribe(adat => {
      this.gyakorlatok = adat;
      this.cdr.detectChanges();
    });
  }

  mentEdzesterv(): void {
    if (this.edzestervForm.id) {
      this.http.put(`${this.apiUrl}/edzestervek/${this.edzestervForm.id}`, this.edzestervForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseEdzesterv();
        });
    } else {
      this.http.post(`${this.apiUrl}/edzestervek`, this.edzestervForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseEdzesterv();
        });
    }
  }

  szerkesztEdzesterv(terv: Edzesterv): void {
    this.edzestervForm = { ...terv };
  }

  torolEdzesterv(id?: number): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/edzestervek/${id}`).subscribe(() => {
      this.betoltMindent();
    });
  }

  megseEdzesterv(): void {
    this.edzestervForm = this.uresEdzesterv();
  }

  private uresEdzesterv(): Edzesterv {
    return { nev: '', cel: '', nehezseg: 'Kezdő', becsultIdoPerc: 45 };
  }

  mentGyakorlat(): void {
    const kuldendo: Gyakorlat = {
      ...this.gyakorlatForm,
      edzesterv: this.kivalasztottEdzestervId ? { id: Number(this.kivalasztottEdzestervId) } as Edzesterv : null
    };

    if (this.gyakorlatForm.id) {
      this.http.put(`${this.apiUrl}/gyakorlatok/${this.gyakorlatForm.id}`, kuldendo)
        .subscribe(() => {
          this.betoltMindent();
          this.megseGyakorlat();
        });
    } else {
      this.http.post(`${this.apiUrl}/gyakorlatok`, kuldendo)
        .subscribe(() => {
          this.betoltMindent();
          this.megseGyakorlat();
        });
    }
  }

  szerkesztGyakorlat(gy: Gyakorlat): void {
    this.gyakorlatForm = { ...gy };
    this.kivalasztottEdzestervId = gy.edzesterv?.id ?? null;
  }

  torolGyakorlat(id?: number): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/gyakorlatok/${id}`).subscribe(() => {
      this.betoltMindent();
    });
  }

  megseGyakorlat(): void {
    this.gyakorlatForm = this.uresGyakorlat();
    this.kivalasztottEdzestervId = null;
  }

  private uresGyakorlat(): Gyakorlat {
    return { nev: '', izomcsoport: '', sorozat: 3, ismetles: 10, sulyKg: 20 };
  }
}
