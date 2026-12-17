package dz.ba.portail;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.repo.UserRepo;

@Service("userDetailsService")

public class MyUserDetailsService implements UserDetailsService{
	

	@Autowired 
	UserRepo userRepo;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.findByUsername(username,Status.ACTIVER);
		UserDetails use=null;
        if (user == null) {
            System.err.println("user user data null my user service");
        	throw new UsernameNotFoundException(username);
        }else {
        	System.err.println("user service: "+user.getUsername() );
			/*
			 * use=org.springframework.security.core.userdetails.User.withUsername(user.
			 * getUsername()
			 * ).password(user.getPassword()).authorities(user.getRoleUser()).build();
			 */
        }
		return use;
	}

}
