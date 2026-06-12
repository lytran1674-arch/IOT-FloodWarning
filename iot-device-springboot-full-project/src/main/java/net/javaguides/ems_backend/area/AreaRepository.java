package net.javaguides.ems_backend.area;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AreaRepository extends JpaRepository<Area, String> {

    @Query("SELECT a FROM Area a WHERE a.lat IS NOT NULL AND a.lon IS NOT NULL")
    List<Area> findAllWithLatLon();
}
