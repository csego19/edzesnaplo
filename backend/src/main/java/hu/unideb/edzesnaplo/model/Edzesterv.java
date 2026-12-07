package hu.unideb.edzesnaplo.model;

import jakarta.persistence.*;

@Entity
public class Edzesterv {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nev;
    private String cel;
    private String nehezseg;
    private Integer becsultIdoPerc;

    public Edzesterv() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }

    public String getCel() { return cel; }
    public void setCel(String cel) { this.cel = cel; }

    public String getNehezseg() { return nehezseg; }
    public void setNehezseg(String nehezseg) { this.nehezseg = nehezseg; }

    public Integer getBecsultIdoPerc() { return becsultIdoPerc; }
    public void setBecsultIdoPerc(Integer becsultIdoPerc) { this.becsultIdoPerc = becsultIdoPerc; }
}