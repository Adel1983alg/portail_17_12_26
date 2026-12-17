package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Access;
import javax.persistence.AccessType;

import javax.persistence.Entity;



import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

//import org.hibernate.annotations.Columns;
//import org.springframework.data.annotation.Id;

@XmlRootElement(name = "person")

@Access(value=AccessType.FIELD)
public class Person implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7237139895258240111L;


	
	@XmlElement
	 int personId;
	
	
	@XmlElement
	 String firstName;
	
	@XmlElement
	 String lastName;
	
	@XmlElement
	 String email;
	
	@XmlElement
	 int age;
	
	
	

	public Person() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Person(int personId, String firstName, String lastName, String email, int age) {
		super();
		this.personId = personId;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.age = age;
	}

	@Override
	public String toString() {
		return "Person [personId=" + personId + ", firstName=" + firstName + ", lastName=" + lastName + ", email="
				+ email + ", age=" + age + "]";
	}

	
	
	
}


