export interface Felhasznalo 
{
  id?: number;
  felhasznalonev: string;
  email: string;
  jelszo?: string;
  szerepkor: 'USER' | 'ADMIN';
}

export interface Gyakorlat 
{
  id?: number;
  nev: string;
  izomcsoport: string;
  sorozat: number;
  ismetles: number;
  felhasznalo?: Felhasznalo;
}

export interface Edzesterv 
{
  id?: number;
  nev: string;
  nehezseg: string;
  becsultIdoPerc: number;
  aktivNaptarban: boolean;
  kezdoDatum: string;
  hetiAlkalom: number;
  felhasznalo?: Felhasznalo;
  gyakorlatok: Gyakorlat[];
}