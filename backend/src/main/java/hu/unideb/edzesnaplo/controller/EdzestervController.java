package hu.unideb.edzesnaplo.controller;

import hu.unideb.edzesnaplo.model.Edzesterv;
import hu.unideb.edzesnaplo.model.Felhasznalo;
import hu.unideb.edzesnaplo.model.Gyakorlat;
import hu.unideb.edzesnaplo.repository.EdzestervRepository;
import hu.unideb.edzesnaplo.repository.FelhasznaloRepository;
import hu.unideb.edzesnaplo.repository.GyakorlatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/edzestervek")
@CrossOrigin(origins = "http://localhost:4200")
public class EdzestervController {

    private final EdzestervRepository edzestervRepository;
    private final GyakorlatRepository gyakorlatRepository;
    private final FelhasznaloRepository felhasznaloRepository;

    
    public EdzestervController(EdzestervRepository edzestervRepository,
                               GyakorlatRepository gyakorlatRepository,
                               FelhasznaloRepository felhasznaloRepository) {
        this.edzestervRepository = edzestervRepository;
        this.gyakorlatRepository = gyakorlatRepository;
        this.felhasznaloRepository = felhasznaloRepository;
    }


    @GetMapping
    public List<Edzesterv> getAll(@RequestParam(required = false) Long felhasznaloId) {
        if (felhasznaloId != null) {
            return edzestervRepository.findByFelhasznaloId(felhasznaloId);
        }
        return edzestervRepository.findAll();
    }


    @PostMapping
    public Edzesterv create(@RequestBody Edzesterv edzesterv, @RequestParam(required = false) Long felhasznaloId) {
        edzesterv.setId(null);
        Long tulajId = felhasznaloId != null ? felhasznaloId
                : (edzesterv.getFelhasznalo() != null ? edzesterv.getFelhasznalo().getId() : null);
        if (tulajId != null) {
            Felhasznalo tulaj = felhasznaloRepository.findById(tulajId).orElse(null);
            edzesterv.setFelhasznalo(tulaj);
        }
        edzesterv.setGyakorlatok(feloldGyakorlatok(edzesterv.getGyakorlatok()));
        return edzestervRepository.save(edzesterv);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Edzesterv> update(@PathVariable Long id, @RequestBody Edzesterv adatok) {
        return edzestervRepository.findById(id)
                .map(letezo -> {
                    letezo.setNev(adatok.getNev());
                    letezo.setNehezseg(adatok.getNehezseg());
                    letezo.setBecsultIdoPerc(adatok.getBecsultIdoPerc());
                    letezo.setAktivNaptarban(adatok.getAktivNaptarban());
                    letezo.setKezdoDatum(adatok.getKezdoDatum());
                    letezo.setHetiAlkalom(adatok.getHetiAlkalom());
                    letezo.setGyakorlatok(feloldGyakorlatok(adatok.getGyakorlatok()));
                    return ResponseEntity.ok(edzestervRepository.save(letezo));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!edzestervRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        edzestervRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    private List<Gyakorlat> feloldGyakorlatok(List<Gyakorlat> bejovo) {
        if (bejovo == null || bejovo.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> idk = bejovo.stream()
                .map(Gyakorlat::getId)
                .filter(Objects::nonNull)
                .toList();
        return new ArrayList<>(gyakorlatRepository.findAllById(idk));
    }
}