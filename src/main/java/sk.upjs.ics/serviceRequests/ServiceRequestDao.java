
package sk.upjs.ics.serviceRequests;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestDao {

    List<ServiceRequest> findAll();

    Optional<ServiceRequest> findById(Long id);

    ServiceRequest save(ServiceRequest serviceRequest);

    void deleteById(Long id);
}
