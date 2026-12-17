package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ChatEvent;



@Repository
public interface AddEventRepo extends JpaRepository<ChatEvent, Long>{

	
	public List<ChatEvent> findAllByActive(String s);
	
	/*
	 * @Query("select u from ChatEvent u JOIN FETCH u.userList i where u.id= :id and u.active= :statu"
	 * ) public ChatEvent findById(Long id,String statu);
	 */
	//@Query("select u from ChatEvent u JOIN FETCH u.UsersEventsList i where u.id= :id and u.active= :statu") 
    public ChatEvent findByIdAndActive(Long id,String statu);
	
	@Query("select u from ChatEvent u JOIN FETCH u.UsersEventsList i where  u.active= :statu ") 
    public List<ChatEvent> findAllByIdAndActive(String statu);
}
