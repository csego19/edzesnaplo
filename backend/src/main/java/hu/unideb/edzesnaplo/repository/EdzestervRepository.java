package hu.unideb.edzesnaplo.repository;

import hu.unideb.edzesnaplo.model.Edzesterv;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EdzestervRepository extends JpaRepository<Edzesterv, Long> 
{
    List<Edzesterv> findByFelhasznaloId(Long felhasznaloId);
}