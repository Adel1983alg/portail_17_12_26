package dz.ba.portail.dto;

import dz.ba.portail.model.Status;

//dz.ba.portail.dto.UserAuthProjection.java
public interface UserAuthProjection {
 Long getIdUser();
 String getUsername();
 String getPassword();
 String getEmail();      // utilisé dans votre switch "n"/"o"
 Status getStatus();
}