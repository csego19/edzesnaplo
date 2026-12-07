package hu.unideb.edzesnaplo.repository;

import hu.unideb.edzesnaplo.model.Gyakorlat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GyakorlatRepository extends JpaRepository<Gyakorlat, Long> {
}