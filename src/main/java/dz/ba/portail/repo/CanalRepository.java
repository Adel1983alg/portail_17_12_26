package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Canal;

@Repository
public interface CanalRepository extends JpaRepository<Canal, String>{

}
