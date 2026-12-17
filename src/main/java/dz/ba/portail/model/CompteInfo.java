package dz.ba.portail.model;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@XmlAccessorType(XmlAccessType.FIELD)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteInfo {
    
    @Column(name = "numero_compte", nullable = false, length = 30)
    @XmlElement(name = "NumeroCompte")
    private String numeroCompte;
    
    @Column(name = "code_banque", nullable = false, length = 20)
    @XmlElement(name = "CodeBanque")
    private String codeBanque;
    
    //private String typeCompte;
}