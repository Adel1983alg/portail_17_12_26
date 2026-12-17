package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Direction;

@Repository
public interface DirectionRepo extends JpaRepository<Direction, String>{

}
