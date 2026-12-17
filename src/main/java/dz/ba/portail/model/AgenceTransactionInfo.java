package dz.ba.portail.model;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

//This is just for XML parsing, NOT stored in database
@XmlAccessorType(XmlAccessType.FIELD)
public class AgenceTransactionInfo {
 @XmlAttribute(name = "CodeAgence")
 @XmlJavaTypeAdapter(TrimAdapter.class)
 private String codeAgence;
 
 @XmlAttribute(name = "NomAgence")
 @XmlJavaTypeAdapter(TrimAdapter.class)
 private String nomAgence;
 
 @XmlElement(name = "TransactionInfo")
 private List<TransactionInfo> transactions;

public String getCodeAgence() {
	return codeAgence;
}

public void setCodeAgence(String codeAgence) {
	this.codeAgence = codeAgence;
}

public String getNomAgence() {
	return nomAgence;
}

public void setNomAgence(String nomAgence) {
	this.nomAgence = nomAgence;
}

public List<TransactionInfo> getTransactions() {
	return transactions;
}

public void setTransactions(List<TransactionInfo> transactions) {
	this.transactions = transactions;
}
}
