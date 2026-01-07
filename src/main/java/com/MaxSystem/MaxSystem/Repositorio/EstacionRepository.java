package com.MaxSystem.MaxSystem.Repositorio;

import com.MaxSystem.MaxSystem.Entidad.Estacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface EstacionRepository extends JpaRepository<Estacion, Long> {
    List<Estacion> findByNombreContainingIgnoreCase(String nombre);
    List<Estacion> findByUsuarioContainingIgnoreCase(String usuario);
    List<Estacion> findByAreaContainingIgnoreCase(String area);
    // combinación simple: filter por nombre, usuario, area o ubicacion
    @Query("select e from Estacion e where " +
            "(:qNombre is null or lower(e.nombre) like concat('%',lower(:qNombre),'%')) and " +
            "(:qUsuario is null or lower(e.usuario) like concat('%',lower(:qUsuario),'%')) and " +
            "(:qArea is null or lower(e.area) like concat('%',lower(:qArea),'%')) and " +
            "(:qUbicacion is null or lower(e.ubicacion) like concat('%',lower(:qUbicacion),'%'))")
    List<Estacion> buscarFiltros(String qNombre, String qUsuario, String qArea, String qUbicacion);
}
