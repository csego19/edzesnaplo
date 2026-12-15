package hu.unideb.edzesnaplo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
public class Felhasznalo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String felhasznalonev;

    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String jelszo;

    private String szerepkor = "USER";

    public Felhasznalo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public String getFelhasznalonev() { return felhasznalonev; }
    public void setFelhasznalonev(String felhasznalonev) { this.felhasznalonev = felhasznalonev; }


    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }


    public String getJelszo() { return jelszo; }
    public void setJelszo(String jelszo) { this.jelszo = jelszo; }

    
    public String getSzerepkor() { return szerepkor; }
    public void setSzerepkor(String szerepkor) { this.szerepkor = szerepkor; }
}