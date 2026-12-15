package hu.unideb.edzesnaplo.controller;

import hu.unideb.edzesnaplo.model.Felhasznalo;
import hu.unideb.edzesnaplo.repository.EdzestervRepository;
import hu.unideb.edzesnaplo.repository.FelhasznaloRepository;
import hu.unideb.edzesnaplo.repository.GyakorlatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final FelhasznaloRepository felhasznaloRepository;
    private final EdzestervRepository edzestervRepository;
    private final GyakorlatRepository gyakorlatRepository;

    public AdminController(FelhasznaloRepository felhasznaloRepository,
                           EdzestervRepository edzestervRepository,
                           GyakorlatRepository gyakorlatRepository) {
        this.felhasznaloRepository = felhasznaloRepository;
        this.edzestervRepository = edzestervRepository;
        this.gyakorlatRepository = gyakorlatRepository;
    }


    @GetMapping("/felhasznalok")
    public List<Felhasznalo> getAllFelhasznalok() {
        return felhasznaloRepository.findAll();
    }


    @PutMapping("/felhasznalok/{id}/szerepkor")
    public ResponseEntity<Felhasznalo> toggleSzerepkor(@PathVariable Long id) {
        return felhasznaloRepository.findById(id)
                .map(u -> {
                    u.setSzerepkor("ADMIN".equals(u.getSzerepkor()) ? "USER" : "ADMIN");
                    return ResponseEntity.ok(felhasznaloRepository.save(u));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    
    @DeleteMapping("/felhasznalok/{id}")
    public ResponseEntity<Void> deleteFelhasznalo(@PathVariable Long id) {
        if (!felhasznaloRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        edzestervRepository.deleteAll(edzestervRepository.findByFelhasznaloId(id));
        gyakorlatRepository.deleteAll(gyakorlatRepository.findByFelhasznaloId(id));
        felhasznaloRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}