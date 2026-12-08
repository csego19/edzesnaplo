package hu.unideb.edzesnaplo;

import hu.unideb.edzesnaplo.model.Edzesterv;
import hu.unideb.edzesnaplo.model.Felhasznalo;
import hu.unideb.edzesnaplo.model.Gyakorlat;
import hu.unideb.edzesnaplo.repository.EdzestervRepository;
import hu.unideb.edzesnaplo.repository.FelhasznaloRepository;
import hu.unideb.edzesnaplo.repository.GyakorlatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;

@Component
public class AdatFeltolto implements CommandLineRunner {

    private final FelhasznaloRepository felhasznaloRepository;
    private final GyakorlatRepository gyakorlatRepository;
    private final EdzestervRepository edzestervRepository;

    public AdatFeltolto(FelhasznaloRepository felhasznaloRepository,
                        GyakorlatRepository gyakorlatRepository,
                        EdzestervRepository edzestervRepository) {
        this.felhasznaloRepository = felhasznaloRepository;
        this.gyakorlatRepository = gyakorlatRepository;
        this.edzestervRepository = edzestervRepository;
    }

    @Override
    public void run(String... args) {
        if (felhasznaloRepository.count() > 0) {
            return;
        }

        // Admin profil (üres adatokkal indul)
        Felhasznalo admin = new Felhasznalo();
        admin.setFelhasznalonev("admin");
        admin.setEmail("admin@edzesnaplo.hu");
        admin.setJelszo(hashJelszo("admin123"));
        admin.setSzerepkor("ADMIN");
        felhasznaloRepository.save(admin);

        // Csaba profil (kizárólag ő kapja meg a kezdő gyakorlatokat és edzésterveket)
        Felhasznalo csaba = new Felhasznalo();
        csaba.setFelhasznalonev("csaba");
        csaba.setEmail("csaba@edzesnaplo.hu");
        csaba.setJelszo(hashJelszo("user123"));
        csaba.setSzerepkor("USER");
        csaba = felhasznaloRepository.save(csaba);

        Gyakorlat futas = ujGyakorlat("Futás", "Kardió", 1, 30, csaba);
        Gyakorlat kerekpar = ujGyakorlat("Kerékpározás", "Kardió", 1, 20, csaba);
        Gyakorlat fekvenyomas = ujGyakorlat("Fekvenyomás", "Mell", 4, 10, csaba);
        Gyakorlat lehuzas = ujGyakorlat("Lehúzás csigán", "Hát", 4, 12, csaba);

        gyakorlatRepository.saveAll(List.of(futas, kerekpar, fekvenyomas, lehuzas));

        Edzesterv kardio = new Edzesterv();
        kardio.setNev("Kardió nap");
        kardio.setNehezseg("Kezdő");
        kardio.setBecsultIdoPerc(45);
        kardio.setAktivNaptarban(true);
        kardio.setKezdoDatum(LocalDate.of(2026, 12, 7));
        kardio.setHetiAlkalom(3);
        kardio.setFelhasznalo(csaba);
        kardio.setGyakorlatok(List.of(futas, kerekpar));

        Edzesterv felsotest = new Edzesterv();
        felsotest.setNev("Felsőtest edzés");
        felsotest.setNehezseg("Középhaladó");
        felsotest.setBecsultIdoPerc(60);
        felsotest.setAktivNaptarban(true);
        felsotest.setKezdoDatum(LocalDate.of(2026, 12, 8));
        felsotest.setHetiAlkalom(2);
        felsotest.setFelhasznalo(csaba);
        felsotest.setGyakorlatok(List.of(fekvenyomas, lehuzas));

        edzestervRepository.saveAll(List.of(kardio, felsotest));
    }

    private Gyakorlat ujGyakorlat(String nev, String izom, int sorozat, int ismetles, Felhasznalo tulajdonos) {
        Gyakorlat g = new Gyakorlat();
        g.setNev(nev);
        g.setIzomcsoport(izom);
        g.setSorozat(sorozat);
        g.setIsmetles(ismetles);
        g.setFelhasznalo(tulajdonos);
        return g;
    }

    private String hashJelszo(String nyers) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(nyers.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("Jelszó titkosítási hiba", e);
        }
    }
}