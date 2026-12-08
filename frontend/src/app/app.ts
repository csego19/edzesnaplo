import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Edzesterv, Felhasznalo, Gyakorlat } from './models';

export interface NaptarCella {
  nap: number | null;
  datum: string | null;
}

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

  aktualisFelhasznalo: Felhasznalo | null = null;
  authMod: 'login' | 'register' = 'login';
  loginForm = { felhasznalonev: '', jelszo: '' };
  registerForm = { felhasznalonev: '', email: '', jelszo: '', jelszoUjra: '' };
  authHiba: string = '';
  authSiker: string = '';

  aktivFul: 'gyakorlatok' | 'edzestervek' | 'naptar' | 'admin' = 'gyakorlatok';

  // Saját profil adatai
  edzestervek: Edzesterv[] = [];
  gyakorlatok: Gyakorlat[] = [];

  // Admin áttekintő adatok
  felhasznalok: Felhasznalo[] = [];
  osszesEdzestervAdmin: Edzesterv[] = [];
  osszesGyakorlatAdmin: Gyakorlat[] = [];

  gyakorlatForm: Gyakorlat = this.uresGyakorlat();
  edzestervForm: Edzesterv = this.uresEdzesterv();
  kivalasztottGyakorlatIdTervhez: { [tervId: number]: number | null } = {};

  aktualisEv: number = new Date().getFullYear();
  aktualisHonap: number = new Date().getMonth();
  kivalasztottDatum: string = this.maDatum();
  hetiOpciok: number[] = [1, 2, 3, 4, 5, 6, 7];

  private honapNevek = [
    'Január', 'Február', 'Március', 'Április', 'Május', 'Június',
    'Július', 'Augusztus', 'Szeptember', 'Október', 'November', 'December'
  ];

  ngOnInit(): void {
    const mentett = localStorage.getItem('edzesnaplo_user');
    if (mentett) {
      try {
        this.aktualisFelhasznalo = JSON.parse(mentett);
        this.betoltMindent();
        if (this.aktualisFelhasznalo?.szerepkor === 'ADMIN') {
          this.betoltAdminAdatok();
        }
      } catch {
        localStorage.removeItem('edzesnaplo_user');
      }
    }
  }

  // --- HITELESÍTÉS ---
  valtsAuthMod(mod: 'login' | 'register'): void {
    this.authMod = mod;
    this.authHiba = '';
    this.authSiker = '';
  }

  bejelentkezes(): void {
    this.authHiba = '';
    this.authSiker = '';

    this.http.post<Felhasznalo>(`${this.apiUrl}/auth/login`, this.loginForm).subscribe({
      next: (user) => {
        this.aktualisFelhasznalo = user;
        localStorage.setItem('edzesnaplo_user', JSON.stringify(user));
        this.loginForm = { felhasznalonev: '', jelszo: '' };
        this.aktivFul = 'gyakorlatok';
        this.edzestervek = [];
        this.gyakorlatok = [];
        this.betoltMindent();
        if (user.szerepkor === 'ADMIN') {
          this.betoltAdminAdatok();
        }
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.authHiba = err.error?.uzenet || 'Sikertelen bejelentkezés!';
        this.cdr.detectChanges();
      }
    });
  }

  regisztracio(): void {
    this.authHiba = '';
    this.authSiker = '';

    if (this.registerForm.jelszo !== this.registerForm.jelszoUjra) {
      this.authHiba = 'A két jelszó nem egyezik meg!';
      return;
    }

    const kuldendo = {
      felhasznalonev: this.registerForm.felhasznalonev,
      email: this.registerForm.email,
      jelszo: this.registerForm.jelszo
    };

    this.http.post<Felhasznalo>(`${this.apiUrl}/auth/register`, kuldendo).subscribe({
      next: () => {
        this.authSiker = 'Sikeres regisztráció! Most már bejelentkezhetsz.';
        this.loginForm.felhasznalonev = this.registerForm.felhasznalonev;
        this.registerForm = { felhasznalonev: '', email: '', jelszo: '', jelszoUjra: '' };
        this.authMod = 'login';
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.authHiba = err.error?.uzenet || 'Hiba történt a regisztráció során!';
        this.cdr.detectChanges();
      }
    });
  }

  kijelentkezes(): void {
    this.aktualisFelhasznalo = null;
    this.edzestervek = [];
    this.gyakorlatok = [];
    this.felhasznalok = [];
    this.osszesEdzestervAdmin = [];
    this.osszesGyakorlatAdmin = [];
    this.gyakorlatForm = this.uresGyakorlat();
    this.edzestervForm = this.uresEdzesterv();
    localStorage.removeItem('edzesnaplo_user');
    this.aktivFul = 'gyakorlatok';
    this.cdr.detectChanges();
  }

  valtsFult(ful: 'gyakorlatok' | 'edzestervek' | 'naptar' | 'admin'): void {
    this.aktivFul = ful;
    if (ful === 'admin' && this.aktualisFelhasznalo?.szerepkor === 'ADMIN') {
      this.betoltAdminAdatok();
    }
  }

  // --- ADMIN ADATOK ---
  betoltAdminAdatok(): void {
    this.http.get<Felhasznalo[]>(`${this.apiUrl}/admin/felhasznalok`).subscribe(adat => {
      this.felhasznalok = adat;
      this.cdr.detectChanges();
    });
    this.http.get<Edzesterv[]>(`${this.apiUrl}/edzestervek`).subscribe(adat => {
      this.osszesEdzestervAdmin = adat;
      this.cdr.detectChanges();
    });
    this.http.get<Gyakorlat[]>(`${this.apiUrl}/gyakorlatok`).subscribe(adat => {
      this.osszesGyakorlatAdmin = adat;
      this.cdr.detectChanges();
    });
  }

  szerepkorValtas(user: Felhasznalo): void {
    if (!user.id) return;
    this.http.put<Felhasznalo>(`${this.apiUrl}/admin/felhasznalok/${user.id}/szerepkor`, {}).subscribe(() => {
      this.betoltAdminAdatok();
    });
  }

  torolFelhasznalo(id?: number): void {
    if (!id || id === this.aktualisFelhasznalo?.id) return;
    this.http.delete(`${this.apiUrl}/admin/felhasznalok/${id}`).subscribe(() => {
      this.betoltAdminAdatok();
    });
  }

  // --- SAJÁT PROFIL ADATAINAK BETÖLTÉSE ---
  betoltMindent(): void {
    const userId = this.aktualisFelhasznalo?.id;
    if (!userId) {
      this.gyakorlatok = [];
      this.edzestervek = [];
      return;
    }

    this.http.get<Gyakorlat[]>(`${this.apiUrl}/gyakorlatok?felhasznaloId=${userId}`).subscribe(adat => {
      this.gyakorlatok = adat;
      this.cdr.detectChanges();
    });
    this.http.get<Edzesterv[]>(`${this.apiUrl}/edzestervek?felhasznaloId=${userId}`).subscribe(adat => {
      this.edzestervek = adat;
      for (const t of adat) {
        if (t.id && this.kivalasztottGyakorlatIdTervhez[t.id] === undefined) {
          this.kivalasztottGyakorlatIdTervhez[t.id] = null;
        }
      }
      this.cdr.detectChanges();
    });
  }

  // --- GYAKORLATOK CRUD ---
  mentGyakorlat(): void {
    const userId = this.aktualisFelhasznalo?.id;
    if (!userId) return;

    if (this.gyakorlatForm.id) {
      this.http.put(`${this.apiUrl}/gyakorlatok/${this.gyakorlatForm.id}`, this.gyakorlatForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseGyakorlat();
        });
    } else {
      this.http.post(`${this.apiUrl}/gyakorlatok?felhasznaloId=${userId}`, this.gyakorlatForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseGyakorlat();
        });
    }
  }

  szerkesztGyakorlat(gy: Gyakorlat): void {
    this.gyakorlatForm = { ...gy };
  }

  torolGyakorlat(id?: number): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/gyakorlatok/${id}`).subscribe(() => {
      this.betoltMindent();
    });
  }

  megseGyakorlat(): void {
    this.gyakorlatForm = this.uresGyakorlat();
  }

  private uresGyakorlat(): Gyakorlat {
    return { nev: '', izomcsoport: 'Kardió', sorozat: 1, ismetles: 30 };
  }

  // --- EDZÉSTERVEK CRUD ---
  mentEdzesterv(): void {
    const userId = this.aktualisFelhasznalo?.id;
    if (!userId) return;

    if (this.edzestervForm.id) {
      this.http.put(`${this.apiUrl}/edzestervek/${this.edzestervForm.id}`, this.edzestervForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseEdzesterv();
        });
    } else {
      this.http.post(`${this.apiUrl}/edzestervek?felhasznaloId=${userId}`, this.edzestervForm)
        .subscribe(() => {
          this.betoltMindent();
          this.megseEdzesterv();
        });
    }
  }

  szerkesztEdzesterv(terv: Edzesterv): void {
    this.edzestervForm = {
      ...terv,
      gyakorlatok: [...(terv.gyakorlatok || [])]
    };
  }

  torolEdzesterv(id?: number): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/edzestervek/${id}`).subscribe(() => {
      this.betoltMindent();
      if (this.aktualisFelhasznalo?.szerepkor === 'ADMIN') {
        this.betoltAdminAdatok();
      }
    });
  }

  megseEdzesterv(): void {
    this.edzestervForm = this.uresEdzesterv();
  }

  gyakorlatHozzarendeleseTervhez(terv: Edzesterv): void {
    if (!terv.id) return;
    const gyId = Number(this.kivalasztottGyakorlatIdTervhez[terv.id]);
    if (!gyId) return;

    const marBenneVan = (terv.gyakorlatok || []).some(g => g.id === gyId);
    if (marBenneVan) {
      this.kivalasztottGyakorlatIdTervhez[terv.id] = null;
      return;
    }

    const frissitett: Edzesterv = {
      ...terv,
      gyakorlatok: [...(terv.gyakorlatok || []), { id: gyId } as Gyakorlat]
    };

    this.http.put(`${this.apiUrl}/edzestervek/${terv.id}`, frissitett).subscribe(() => {
      this.kivalasztottGyakorlatIdTervhez[terv.id!] = null;
      this.betoltMindent();
    });
  }

  gyakorlatEltavolitasaTervbol(terv: Edzesterv, gyId?: number): void {
    if (!terv.id || !gyId) return;
    const frissitett: Edzesterv = {
      ...terv,
      gyakorlatok: (terv.gyakorlatok || []).filter(g => g.id !== gyId)
    };
    this.http.put(`${this.apiUrl}/edzestervek/${terv.id}`, frissitett).subscribe(() => {
      this.betoltMindent();
    });
  }

  elerhetoGyakorlatokTervhez(terv: Edzesterv): Gyakorlat[] {
    const benneId = new Set((terv.gyakorlatok || []).map(g => g.id));
    return this.gyakorlatok.filter(g => !benneId.has(g.id));
  }

  private uresEdzesterv(): Edzesterv {
    return {
      nev: '',
      nehezseg: 'Kezdő',
      becsultIdoPerc: 45,
      aktivNaptarban: false,
      kezdoDatum: this.maDatum(),
      hetiAlkalom: 3,
      gyakorlatok: []
    };
  }

  // --- NAPTÁR ---
  napKivalasztasa(datum: string | null): void {
    if (datum) {
      this.kivalasztottDatum = datum;
    }
  }

  naptarBeallitasMentese(terv: Edzesterv): void {
    if (!terv.id) return;
    if (!terv.kezdoDatum) {
      terv.kezdoDatum = this.maDatum();
    }
    const ertek = Number(terv.hetiAlkalom);
    terv.hetiAlkalom = ertek >= 1 && ertek <= 7 ? ertek : 1;

    this.http.put(`${this.apiUrl}/edzestervek/${terv.id}`, terv).subscribe(() => {
      this.betoltMindent();
    });
  }

  get aktualisHonapCim(): string {
    return `${this.aktualisEv}. ${this.honapNevek[this.aktualisHonap]}`;
  }

  honapValtas(irany: number): void {
    this.aktualisHonap += irany;
    if (this.aktualisHonap < 0) {
      this.aktualisHonap = 11;
      this.aktualisEv--;
    } else if (this.aktualisHonap > 11) {
      this.aktualisHonap = 0;
      this.aktualisEv++;
    }
  }

  getNaptarCellak(): NaptarCella[] {
    const elsoNapIndex = (new Date(this.aktualisEv, this.aktualisHonap, 1).getDay() + 6) % 7;
    const napokSzama = new Date(this.aktualisEv, this.aktualisHonap + 1, 0).getDate();
    const cellak: NaptarCella[] = [];

    for (let i = 0; i < elsoNapIndex; i++) {
      cellak.push({ nap: null, datum: null });
    }
    for (let nap = 1; nap <= napokSzama; nap++) {
      cellak.push({
        nap,
        datum: this.formatDatum(this.aktualisEv, this.aktualisHonap, nap)
      });
    }
    return cellak;
  }

  edzesekAdottNapon(datumStr: string | null): Edzesterv[] {
    if (!datumStr) return [];
    const cel = this.parseLocalDate(datumStr);

    const hetiMintak: { [alkalom: number]: number[] } = {
      1: [0],
      2: [0, 3],
      3: [0, 2, 4],
      4: [0, 1, 3, 4],
      5: [0, 1, 2, 3, 4],
      6: [0, 1, 2, 3, 4, 5],
      7: [0, 1, 2, 3, 4, 5, 6]
    };

    return this.edzestervek.filter(terv => {
      if (!terv.aktivNaptarban || !terv.kezdoDatum) return false;
      const start = this.parseLocalDate(terv.kezdoDatum);
      if (cel.getTime() < start.getTime()) return false;

      const alkalom = terv.hetiAlkalom >= 1 && terv.hetiAlkalom <= 7 ? terv.hetiAlkalom : 1;
      const startNap = (start.getDay() + 6) % 7;
      const celNap = (cel.getDay() + 6) % 7;
      const eltolas = ((celNap - startNap) + 7) % 7;

      return hetiMintak[alkalom].includes(eltolas);
    });
  }

  private parseLocalDate(datumStr: string): Date {
    const [y, m, d] = datumStr.split('-').map(Number);
    return new Date(y, m - 1, d);
  }

  private formatDatum(ev: number, honap: number, nap: number): string {
    const m = String(honap + 1).padStart(2, '0');
    const d = String(nap).padStart(2, '0');
    return `${ev}-${m}-${d}`;
  }

  maDatum(): string {
    const ma = new Date();
    return this.formatDatum(ma.getFullYear(), ma.getMonth(), ma.getDate());
  }
}