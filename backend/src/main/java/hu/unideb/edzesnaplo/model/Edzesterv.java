package hu.unideb.edzesnaplo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Edzesterv {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nev;
    private String nehezseg;
    private Integer becsultIdoPerc;
    private Boolean aktivNaptarban = false;
    private LocalDate kezdoDatum;
    private Integer hetiAlkalom = 3;

    
    @ManyToOne
    @JoinColumn(name = "felhasznalo_id")
    private Felhasznalo felhasznalo;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "edzesterv_gyakorlat",
        joinColumns = @JoinColumn(name = "edzesterv_id"),
        inverseJoinColumns = @JoinColumn(name = "gyakorlat_id")
    )
    private List<Gyakorlat> gyakorlatok = new ArrayList<>();

    public Edzesterv() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }


    public String getNehezseg() { return nehezseg; }
    public void setNehezseg(String nehezseg) { this.nehezseg = nehezseg; }


    public Integer getBecsultIdoPerc() { return becsultIdoPerc; }
    public void setBecsultIdoPerc(Integer becsultIdoPerc) { this.becsultIdoPerc = becsultIdoPerc; }


    public Boolean getAktivNaptarban() { return aktivNaptarban; }
    public void setAktivNaptarban(Boolean aktivNaptarban) { this.aktivNaptarban = aktivNaptarban; }


    public LocalDate getKezdoDatum() { return kezdoDatum; }
    public void setKezdoDatum(LocalDate kezdoDatum) { this.kezdoDatum = kezdoDatum; }


    public Integer getHetiAlkalom() { return hetiAlkalom; }
    public void setHetiAlkalom(Integer hetiAlkalom) { this.hetiAlkalom = hetiAlkalom; }


    public Felhasznalo getFelhasznalo() { return felhasznalo; }
    public void setFelhasznalo(Felhasznalo felhasznalo) { this.felhasznalo = felhasznalo; }


    public List<Gyakorlat> getGyakorlatok() { return gyakorlatok; }
    public void setGyakorlatok(List<Gyakorlat> gyakorlatok) { this.gyakorlatok = gyakorlatok; }
}