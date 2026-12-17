package dz.ba.portail.chat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

//import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//import dz.ba.portail.bean.SessionMB;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.service.OrganismeService;

@RestController
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class WebSocketConnectionRestController {

	@Autowired
	SimpUserRegistry simp;
	@Autowired
	OrganismeService oService;
	
	
@GetMapping("/connected")
    
    public Map<String,String>  getAllConnectedUsers() {
    	//Map<String,String> mapLi=new HashedMap<String, String>();
    	//System.err.println("rest users: "+simp.getUserCount());
    	Map<String,String> mapListusers=new HashMap<>();  //  removed 15/9/25 new HashedMap<String, String>();
    	//List<String> liUsers=simp .getUsers() .stream() .map(SimpUser::getName) .collect(Collectors.toList());
    	// Defensive: check for null or empty
        Set<SimpUser> users = simp.getUsers();
        if (users == null || users.isEmpty()) {
            System.err.println("Web socket Controller, No connected users in SimpUserRegistry.");
            return mapListusers; // Return empty map
        }
        
        for (SimpUser user : users) {
            String username = user.getName();

            // Use your OrganismeService
            Organisme o = oService.getOrganismeByUsername(username);
            if (o == null) {
                System.err.println("No Organisme found for username: " + username);
                continue; // Skip users without Organisme
            }

            String abreviation = o.getOrganismeAbreviation();
            mapListusers.put(username, abreviation);
        }

        
		/*   removed 15/9/25 
		 * 
		 * if(liUsers!=null) { for(String s:liUsers) {
		 * //System.err.println("user rest: "+s); Organisme
		 * o=oService.getOrganismeByUsername(s); if (o == null) { // added 15/9/25 //
		 * Log and skip or provide a fallback value
		 * System.err.println("No Organisme found for username: " + s); continue; }
		 * String abreviation=o.getOrganismeAbreviation(); mapListusers.put(s,
		 * abreviation); } }else {
		 * System.err.println("No connected users found. websocket Restcontroller"); }
		 */
    	
    	
    	
    	
		/*
		 * return simp .getUsers() .stream() .map(SimpUser::getName)
		 * .collect(Collectors.toList());
		 */
    	//System.err.println("map before return:  "+mapListusers.size());
    	return mapListusers;
    }
    
}
