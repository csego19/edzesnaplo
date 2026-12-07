export interface Edzesterv {
  id?: number;
  nev: string;
  cel: string;
  nehezseg: string;
  becsultIdoPerc: number;
}

export interface Gyakorlat {
  id?: number;
  nev: string;
  izomcsoport: string;
  sorozat: number;
  ismetles: number;
  sulyKg: number;
  edzesterv?: Edzesterv | null;
}
