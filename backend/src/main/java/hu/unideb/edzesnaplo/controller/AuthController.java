package hu.unideb.edzesnaplo.controller;

import hu.unideb.edzesnaplo.model.Felhasznalo;
import hu.unideb.edzesnaplo.repository.FelhasznaloRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final FelhasznaloRepository felhasznaloRepository;

    public AuthController(FelhasznaloRepository felhasznaloRepository) {
        this.felhasznaloRepository = felhasznaloRepository;
    }

    @PostConstruct
    public void initAlapFelhasznalok() {
        if (felhasznaloRepository.count() == 0) {
            Felhasznalo admin = new Felhasznalo();
            admin.setFelhasznalonev("admin");
            admin.setEmail("admin@edzesnaplo.hu");
            admin.setJelszo(hashJelszo("admin123"));
            admin.setSzerepkor("ADMIN");
            felhasznaloRepository.save(admin);

            Felhasznalo user = new Felhasznalo();
            user.setFelhasznalonev("csaba");
            user.setEmail("csaba@edzesnaplo.hu");
            user.setJelszo(hashJelszo("user123"));
            user.setSzerepkor("USER");
            felhasznaloRepository.save(user);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Felhasznalo uj) {
        if (uj.getFelhasznalonev() == null || uj.getFelhasznalonev().trim().isEmpty()
                || uj.getJelszo() == null || uj.getJelszo().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("uzenet", "A felhasználónév és a jelszó megadása kötelező!"));
        }

        String nev = uj.getFelhasznalonev().trim();
        if (felhasznaloRepository.existsByFelhasznalonev(nev)) {
            return ResponseEntity.badRequest().body(Map.of("uzenet", "Ez a felhasználónév már foglalt!"));
        }

        Felhasznalo mentendo = new Felhasznalo();
        mentendo.setFelhasznalonev(nev);
        mentendo.setEmail(uj.getEmail() != null ? uj.getEmail().trim() : "");
        mentendo.setJelszo(hashJelszo(uj.getJelszo()));
        mentendo.setSzerepkor("USER");

        Felhasznalo mentett = felhasznaloRepository.save(mentendo);
        return ResponseEntity.ok(mentett);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Felhasznalo belepo) {
        if (belepo.getFelhasznalonev() == null || belepo.getJelszo() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("uzenet", "Add meg a felhasználónevet és a jelszót!"));
        }

        Optional<Felhasznalo> talalat = felhasznaloRepository.findByFelhasznalonev(belepo.getFelhasznalonev().trim());
        if (talalat.isEmpty() || !talalat.get().getJelszo().equals(hashJelszo(belepo.getJelszo()))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("uzenet", "Hibás felhasználónév vagy jelszó!"));
        }

        return ResponseEntity.ok(talalat.get());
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