package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.MoyenTransport;

@Repository
public interface MoyenTransportRepository extends JpaRepository<MoyenTransport, String> {

	@Query("SELECT p FROM MoyenTransport p")
	List<MoyenTransport> findAllMoyenTransport();
}
