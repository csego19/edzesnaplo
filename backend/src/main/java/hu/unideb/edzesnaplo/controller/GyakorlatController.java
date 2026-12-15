package hu.unideb.edzesnaplo.controller;

import hu.unideb.edzesnaplo.model.Edzesterv;
import hu.unideb.edzesnaplo.model.Felhasznalo;
import hu.unideb.edzesnaplo.model.Gyakorlat;
import hu.unideb.edzesnaplo.repository.EdzestervRepository;
import hu.unideb.edzesnaplo.repository.FelhasznaloRepository;
import hu.unideb.edzesnaplo.repository.GyakorlatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gyakorlatok")
@CrossOrigin(origins = "http://localhost:4200")
public class GyakorlatController {

    private final GyakorlatRepository gyakorlatRepository;
    private final EdzestervRepository edzestervRepository;
    private final FelhasznaloRepository felhasznaloRepository;

    public GyakorlatController(GyakorlatRepository gyakorlatRepository,
                               EdzestervRepository edzestervRepository,
                               FelhasznaloRepository felhasznaloRepository) {
        this.gyakorlatRepository = gyakorlatRepository;
        this.edzestervRepository = edzestervRepository;
        this.felhasznaloRepository = felhasznaloRepository;
    }

    
    @GetMapping
    public List<Gyakorlat> getAll(@RequestParam(required = false) Long felhasznaloId) {
        if (felhasznaloId != null) {
            return gyakorlatRepository.findByFelhasznaloId(felhasznaloId);
        }
        return gyakorlatRepository.findAll();
    }


    @PostMapping
    public Gyakorlat create(@RequestBody Gyakorlat gyakorlat, @RequestParam(required = false) Long felhasznaloId) {
        gyakorlat.setId(null);
        Long tulajId = felhasznaloId != null ? felhasznaloId
                : (gyakorlat.getFelhasznalo() != null ? gyakorlat.getFelhasznalo().getId() : null);
        if (tulajId != null) {
            Felhasznalo tulaj = felhasznaloRepository.findById(tulajId).orElse(null);
            gyakorlat.setFelhasznalo(tulaj);
        }
        return gyakorlatRepository.save(gyakorlat);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Gyakorlat> update(@PathVariable Long id, @RequestBody Gyakorlat adatok) {
        return gyakorlatRepository.findById(id)
                .map(letezo -> {
                    letezo.setNev(adatok.getNev());
                    letezo.setIzomcsoport(adatok.getIzomcsoport());
                    letezo.setSorozat(adatok.getSorozat());
                    letezo.setIsmetles(adatok.getIsmetles());
                    return ResponseEntity.ok(gyakorlatRepository.save(letezo));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!gyakorlatRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        List<Edzesterv> tervek = edzestervRepository.findAll();
        for (Edzesterv terv : tervek) {
            terv.getGyakorlatok().removeIf(g -> g.getId().equals(id));
        }
        edzestervRepository.saveAll(tervek);
        gyakorlatRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}