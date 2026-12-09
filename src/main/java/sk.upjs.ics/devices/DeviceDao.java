
package sk.upjs.ics.devices;

import java.util.List;
import java.util.Optional;

public interface DeviceDao {
    List<Device> findAll();

    Optional<Device> findById(Long id);

    Device save(Device device);

    void deleteById(Long id);
}
