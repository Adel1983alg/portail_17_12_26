package dz.ba.portail.model;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @Data
 * 
 * @NoArgsConstructor
 * 
 * @AllArgsConstructor
 */
@XmlType(name = "EnteteTransaction")
public class EnteteTransaction {
    
    @Column(name = "date_arrete", nullable = false)
    //@Temporal(TemporalType.DATE)
    @XmlElement(name = "DateArrete")
    //@XmlJavaTypeAdapter(DateAdapter.class) // For DD/MM/YYYY format
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateArrete;
    
    //@Column(name = "etablissement_declarant", length = 20)
    @XmlElement(name = "EtablissementDeclarant")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String etablissementDeclarant;
    
    //@Column(name = "Monnaie", length = 3)
    @XmlElement(name = "Monnaie")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String monnaie;

	public LocalDate getDateArrete() {
		return dateArrete;
	}

	public void setDateArrete(LocalDate dateArrete) {
		this.dateArrete = dateArrete;
	}

	public String getEtablissementDeclarant() {
		return etablissementDeclarant;
	}

	public void setEtablissementDeclarant(String etablissementDeclarant) {
		this.etablissementDeclarant = etablissementDeclarant;
	}

	public String getMonnaie() {
		return monnaie;
	}

	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}
}
