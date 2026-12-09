
package sk.upjs.ics.spareParts;

import java.util.List;
import java.util.Optional;

public interface SparePartDao {

    List<SparePart> findAll();

    Optional<SparePart> findById(Long id);

    SparePart save(SparePart sparePart);

    void deleteById(Long id);
}
