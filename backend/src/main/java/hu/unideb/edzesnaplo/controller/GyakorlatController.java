package hu.unideb.edzesnaplo.controller;

import hu.unideb.edzesnaplo.model.Edzesterv;
import hu.unideb.edzesnaplo.model.Gyakorlat;
import hu.unideb.edzesnaplo.repository.EdzestervRepository;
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

    public GyakorlatController(GyakorlatRepository gyakorlatRepository, EdzestervRepository edzestervRepository) {
        this.gyakorlatRepository = gyakorlatRepository;
        this.edzestervRepository = edzestervRepository;
    }

    @GetMapping
    public List<Gyakorlat> getAll() {
        return gyakorlatRepository.findAll();
    }

    @PostMapping
    public Gyakorlat create(@RequestBody Gyakorlat gyakorlat) {
        gyakorlat.setId(null);
        if (gyakorlat.getEdzesterv() != null && gyakorlat.getEdzesterv().getId() != null) {
            Edzesterv terv = edzestervRepository.findById(gyakorlat.getEdzesterv().getId()).orElse(null);
            gyakorlat.setEdzesterv(terv);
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
                    letezo.setSulyKg(adatok.getSulyKg());
                    if (adatok.getEdzesterv() != null && adatok.getEdzesterv().getId() != null) {
                        Edzesterv terv = edzestervRepository.findById(adatok.getEdzesterv().getId()).orElse(null);
                        letezo.setEdzesterv(terv);
                    } else {
                        letezo.setEdzesterv(null);
                    }
                    return ResponseEntity.ok(gyakorlatRepository.save(letezo));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!gyakorlatRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        gyakorlatRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}