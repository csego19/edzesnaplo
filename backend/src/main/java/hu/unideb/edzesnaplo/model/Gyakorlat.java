package hu.unideb.edzesnaplo.model;

import jakarta.persistence.*;

@Entity
public class Gyakorlat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nev;
    private String izomcsoport;
    private Integer sorozat;
    private Integer ismetles;


    @ManyToOne
    @JoinColumn(name = "felhasznalo_id")
    private Felhasznalo felhasznalo;

    
    public Gyakorlat() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }


    public String getIzomcsoport() { return izomcsoport; }
    public void setIzomcsoport(String izomcsoport) { this.izomcsoport = izomcsoport; }


    public Integer getSorozat() { return sorozat; }
    public void setSorozat(Integer sorozat) { this.sorozat = sorozat; }


    public Integer getIsmetles() { return ismetles; }
    public void setIsmetles(Integer ismetles) { this.ismetles = ismetles; }


    public Felhasznalo getFelhasznalo() { return felhasznalo; }
    public void setFelhasznalo(Felhasznalo felhasznalo) { this.felhasznalo = felhasznalo; }
}