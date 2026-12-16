package hu.unideb.edzesnaplo.repository;

import hu.unideb.edzesnaplo.model.Gyakorlat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GyakorlatRepository extends JpaRepository<Gyakorlat, Long> 
{
    List<Gyakorlat> findByFelhasznaloId(Long felhasznaloId);
}