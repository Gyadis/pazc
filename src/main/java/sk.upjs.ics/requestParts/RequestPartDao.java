
package sk.upjs.ics.requestParts;

import java.util.List;
import java.util.Optional;

public interface RequestPartDao {

    List<RequestPart> findAll();

    Optional<RequestPart> findById(Long id);

    RequestPart save(RequestPart requestPart);

    void deleteById(Long id);
}
