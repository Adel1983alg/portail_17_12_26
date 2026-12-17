package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.PosteFrontiere;

@Repository
public interface PosteFrontiereRepository extends JpaRepository<PosteFrontiere, String> {
    @Query("SELECT p FROM PosteFrontiere p")
    List<PosteFrontiere> findAllPostes();
    

}
