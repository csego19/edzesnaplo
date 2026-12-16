package hu.unideb.edzesnaplo.repository;

import hu.unideb.edzesnaplo.model.Felhasznalo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FelhasznaloRepository extends JpaRepository<Felhasznalo, Long> 
{
    Optional<Felhasznalo> findByFelhasznalonev(String felhasznalonev);
    boolean existsByFelhasznalonev(String felhasznalonev);
}