//
// Ce fichier a �t� g�n�r� par l'impl�mentation de r�f�rence JavaTM Architecture for XML Binding (JAXB), v2.2.8-b130911.1802 
// Voir <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Toute modification apport�e � ce fichier sera perdue lors de la recompilation du sch�ma source. 
// G�n�r� le : 2020.08.25 � 11:18:13 PM WAT 
//


package dz.ba.portail.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OrderColumn;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;



@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "declaration"
})
@XmlRootElement(name = "fichier_xml")
public class FichierXml {
	
    @XmlElement(required = true)
    protected List<FichierXml.Declaration> declaration;

    /**
     * Gets the value of the transfert property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the transfert property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getTransfert().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link FichierXml.Transfert }
     * 
     * 
     */
    public List<FichierXml.Declaration> getDeclaration() {
        if (declaration == null) {
        	declaration = new ArrayList<FichierXml.Declaration>();
        }
        return this.declaration;
    }


    /**
     * <p>Classe Java pour anonymous complex type.
     * 
     * <p>Le fragment de sch�ma suivant indique le contenu attendu figurant dans cette classe.
     * 
     * <pre>
     * &lt;complexType>
     *   &lt;complexContent>
     *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *       &lt;sequence>
     *         &lt;element name="bordereau">
     *           &lt;complexType>
     *             &lt;complexContent>
     *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *                 &lt;sequence>
     *                   &lt;element name="TYPE_DECLARATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="SENS_FLUX" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="BANQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="MONNAIE" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="MONTANT_GLOBAL" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="NBR_ENREGISTREMENT" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="DATE_VALEUR" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="COURS" type="{http://www.w3.org/2001/XMLSchema}double"/>
     *                   &lt;element name="CONTRE_VALEUR" type="{http://www.w3.org/2001/XMLSchema}double"/>
     *                 &lt;/sequence>
     *               &lt;/restriction>
     *             &lt;/complexContent>
     *           &lt;/complexType>
     *         &lt;/element>
     *         &lt;element name="formules" maxOccurs="unbounded">
     *           &lt;complexType>
     *             &lt;complexContent>
     *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *                 &lt;sequence>
     *                   &lt;element name="OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="CODE_PAYS" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="RUBRIQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="DESIGNATION_PAYS" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="TARIF_DOUANIER" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="DESIGNATION_OPERATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="NUM_DOMICILIATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="DESIGNATION_OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="CODE_OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="DESIGNATION_DOB" type="{http://www.w3.org/2001/XMLSchema}string"/>
     *                   &lt;element name="REFERENCE_BANQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="MONTANT" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="COURS_F" type="{http://www.w3.org/2001/XMLSchema}double"/>
     *                   &lt;element name="CONTRE_VALEUR_F" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                   &lt;element name="FORMULE" type="{http://www.w3.org/2001/XMLSchema}int"/>
     *                 &lt;/sequence>
     *               &lt;/restriction>
     *             &lt;/complexContent>
     *           &lt;/complexType>
     *         &lt;/element>
     *       &lt;/sequence>
     *     &lt;/restriction>
     *   &lt;/complexContent>
     * &lt;/complexType>
     * </pre>
     * 
     * 
     */
    
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
        "bordereau",
        "formules"
    })
    public static class Declaration {

       
    	@XmlElement(required = true)
        protected FichierXml.Declaration.Bordereau bordereau;
    	
    	
        @XmlElement(required = true)
        protected List<FichierXml.Declaration.Formules> formules;

        /**
         * Obtient la valeur de la propri�t� bordereau.
         * 
         * @return
         *     possible object is
         *     {@link FichierXml.Transfert.Bordereau }
         *     
         */
        public FichierXml.Declaration.Bordereau getBordereau() {
            return bordereau;
        }

        /**
         * D�finit la valeur de la propri�t� bordereau.
         * 
         * @param value
         *     allowed object is
         *     {@link FichierXml.Transfert.Bordereau }
         *     
         */
        public void setBordereau(FichierXml.Declaration.Bordereau value) {
            this.bordereau = value;
        }

        /**
         * Gets the value of the formules property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the formules property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getFormules().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link FichierXml.Transfert.Formules }
         * 
         * 
         */
        public List<FichierXml.Declaration.Formules> getFormules() {
            if (formules == null) {
                formules = new ArrayList<FichierXml.Declaration.Formules>();
            }
            return this.formules;
        }


        /**
         * <p>Classe Java pour anonymous complex type.
         * 
         * <p>Le fragment de sch�ma suivant indique le contenu attendu figurant dans cette classe.
         * 
         * <pre>
         * &lt;complexType>
         *   &lt;complexContent>
         *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
         *       &lt;sequence>
         *         &lt;element name="TYPE_DECLARATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="SENS_FLUX" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="BANQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="MONNAIE" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="MONTANT_GLOBAL" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="NBR_ENREGISTREMENT" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="DATE_VALEUR" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="COURS" type="{http://www.w3.org/2001/XMLSchema}double"/>
         *         &lt;element name="CONTRE_VALEUR" type="{http://www.w3.org/2001/XMLSchema}double"/>
         *       &lt;/sequence>
         *     &lt;/restriction>
         *   &lt;/complexContent>
         * &lt;/complexType>
         * </pre>
         * 
         * 
         */
        
       
        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
            "typedeclaration",
            "sensflux",
            "banque",
            "monnaie",
            "montantglobal",
            "nbrenregistrement",
            "datevaleur",
            "cours",
            "contrevaleur"
        })
        public static class Bordereau {

            @XmlElement(name = "TYPE_DECLARATION", required = true)
            protected String typedeclaration;
            @XmlElement(name = "SENS_FLUX")
            protected int sensflux;
            @XmlElement(name = "BANQUE")
            protected String banque;
            @XmlElement(name = "MONNAIE", required = true)
            protected String monnaie;
            
            @XmlElement(name = "MONTANT_GLOBAL")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            protected BigDecimal montantglobal;
            @XmlElement(name = "NBR_ENREGISTREMENT")
            protected int nbrenregistrement;
            @XmlElement(name = "DATE_VALEUR", required = true)
            protected String datevaleur;
            @XmlElement(name = "COURS")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            protected BigDecimal cours;
            @XmlElement(name = "CONTRE_VALEUR")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            protected BigDecimal contrevaleur;

            /**
             * Obtient la valeur de la propri�t� typedeclaration.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getTYPEDECLARATION() {
                return typedeclaration;
            }

            /**
             * D�finit la valeur de la propri�t� typedeclaration.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setTYPEDECLARATION(String value) {
                this.typedeclaration = value;
            }

            /**
             * Obtient la valeur de la propri�t� sensflux.
             * 
             */
            public int getSENSFLUX() {
                return sensflux;
            }

            /**
             * D�finit la valeur de la propri�t� sensflux.
             * 
             */
            public void setSENSFLUX(int value) {
                this.sensflux = value;
            }

            /**
             * Obtient la valeur de la propri�t� banque.
             * 
             */
            public String getBANQUE() {
                return banque;
            }

            /**
             * D�finit la valeur de la propri�t� banque.
             * 
             */
            public void setBANQUE(String value) {
                this.banque = value;
            }

            /**
             * Obtient la valeur de la propri�t� monnaie.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getMONNAIE() {
                return monnaie;
            }

            /**
             * D�finit la valeur de la propri�t� monnaie.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setMONNAIE(String value) {
                this.monnaie = value;
            }

            /**
             * Obtient la valeur de la propri�t� montantglobal.
             * 
             */
           

            /**
             * Obtient la valeur de la propri�t� nbrenregistrement.
             * 
             */
            public int getNBRENREGISTREMENT() {
                return nbrenregistrement;
            }

            /**
             * D�finit la valeur de la propri�t� nbrenregistrement.
             * 
             */
            public void setNBRENREGISTREMENT(int value) {
                this.nbrenregistrement = value;
            }

            /**
             * Obtient la valeur de la propri�t� datevaleur.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getDATEVALEUR() {
                return datevaleur;
            }

            /**
             * D�finit la valeur de la propri�t� datevaleur.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setDATEVALEUR(String value) {
                this.datevaleur = value;
            }

			public BigDecimal getMontantglobal() {
				return montantglobal;
			}

			public void setMontantglobal(BigDecimal montantglobal) {
				this.montantglobal = montantglobal;
			}

			public BigDecimal getCours() {
				return cours;
			}

			public void setCours(BigDecimal cours) {
				this.cours = cours;
			}

			public BigDecimal getContrevaleur() {
				return contrevaleur;
			}

			public void setContrevaleur(BigDecimal contrevaleur) {
				this.contrevaleur = contrevaleur;
			}

          
        }


        /**
         * <p>Classe Java pour anonymous complex type.
         * 
         * <p>Le fragment de sch�ma suivant indique le contenu attendu figurant dans cette classe.
         * 
         * <pre>
         * &lt;complexType>
         *   &lt;complexContent>
         *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
         *       &lt;sequence>
         *         &lt;element name="OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="CODE_PAYS" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="RUBRIQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="DESIGNATION_PAYS" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="TARIF_DOUANIER" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="DESIGNATION_OPERATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="NUM_DOMICILIATION" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="DESIGNATION_OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="CODE_OPERATEUR" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="DESIGNATION_DOB" type="{http://www.w3.org/2001/XMLSchema}string"/>
         *         &lt;element name="REFERENCE_BANQUE" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="MONTANT" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="COURS_F" type="{http://www.w3.org/2001/XMLSchema}double"/>
         *         &lt;element name="CONTRE_VALEUR_F" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *         &lt;element name="FORMULE" type="{http://www.w3.org/2001/XMLSchema}int"/>
         *       &lt;/sequence>
         *     &lt;/restriction>
         *   &lt;/complexContent>
         * &lt;/complexType>
         * </pre>
         * 
         * 
         */
        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
            "operateur",
            "codepays",
            "rubrique",
            "designationpays",
            "tarifdouanier",
            "designationoperation",
            "numdomiciliation",
            "designationoperateur",
            "codeoperateur",
            "designationdob",
            "referencebanque",
            "montant",
            "coursf",
            "contrevaleurf",
            "formule",
            "modeReglement"
        })
        public static class Formules {

            @XmlElement(name = "OPERATEUR")
            protected int operateur;
            @XmlElement(name = "CODE_PAYS")
            protected int codepays;
            @XmlElement(name = "RUBRIQUE")
            protected String rubrique;
            @XmlElement(name = "DESIGNATION_PAYS", required = true)
            protected String designationpays;
            @XmlElement(name = "TARIF_DOUANIER")
            protected String tarifdouanier;
            @XmlElement(name = "DESIGNATION_OPERATION", required = true)
            protected String designationoperation;
            @XmlElement(name = "NUM_DOMICILIATION", required = true)
            protected String numdomiciliation;
            @XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
            protected String designationoperateur;
            @XmlElement(name = "CODE_OPERATEUR")
            protected String codeoperateur;
            @XmlElement(name = "DESIGNATION_DOB", required = true)
            protected String designationdob;
            @XmlElement(name = "REFERENCE_BANQUE")
            protected String referencebanque;
            @XmlElement(name = "MONTANT")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            protected BigDecimal montant;
            @XmlElement(name = "COURS_F")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            
            protected BigDecimal coursf;
            @XmlElement(name = "CONTRE_VALEUR_F")
            @XmlJavaTypeAdapter(BigDecimalAdaptor.class)
            protected BigDecimal contrevaleurf;
            @XmlElement(name = "FORMULE")
            protected int formule;
            @XmlElement(name = "MODE_REGLEMENT")
            protected String modeReglement;

            /**
             * Obtient la valeur de la propri�t� operateur.
             * 
             */
            public int getOPERATEUR() {
                return operateur;
            }

            /**
             * D�finit la valeur de la propri�t� operateur.
             * 
             */
            public void setOPERATEUR(int value) {
                this.operateur = value;
            }

            /**
             * Obtient la valeur de la propri�t� codepays.
             * 
             */
            public int getCODEPAYS() {
                return codepays;
            }

            /**
             * D�finit la valeur de la propri�t� codepays.
             * 
             */
            public void setCODEPAYS(int value) {
                this.codepays = value;
            }

            /**
             * Obtient la valeur de la propri�t� rubrique.
             * 
             */
            public String getRUBRIQUE() {
                return rubrique;
            }

            /**
             * D�finit la valeur de la propri�t� rubrique.
             * 
             */
            public void setRUBRIQUE(String value) {
                this.rubrique = value;
            }

            /**
             * Obtient la valeur de la propri�t� designationpays.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getDESIGNATIONPAYS() {
                return designationpays;
            }

            /**
             * D�finit la valeur de la propri�t� designationpays.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setDESIGNATIONPAYS(String value) {
                this.designationpays = value;
            }

            /**
             * Obtient la valeur de la propri�t� tarifdouanier.
             * 
             */
            public String getTARIFDOUANIER() {
                return tarifdouanier;
            }

            /**
             * D�finit la valeur de la propri�t� tarifdouanier.
             * 
             */
            public void setTARIFDOUANIER(String value) {
                this.tarifdouanier = value;
            }

            /**
             * Obtient la valeur de la propri�t� designationoperation.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getDESIGNATIONOPERATION() {
                return designationoperation;
            }

            /**
             * D�finit la valeur de la propri�t� designationoperation.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setDESIGNATIONOPERATION(String value) {
                this.designationoperation = value;
            }

            /**
             * Obtient la valeur de la propri�t� numdomiciliation.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getNUMDOMICILIATION() {
                return numdomiciliation;
            }

            /**
             * D�finit la valeur de la propri�t� numdomiciliation.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setNUMDOMICILIATION(String value) {
                this.numdomiciliation = value;
            }

            /**
             * Obtient la valeur de la propri�t� designationoperateur.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getDESIGNATIONOPERATEUR() {
                return designationoperateur;
            }

            /**
             * D�finit la valeur de la propri�t� designationoperateur.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setDESIGNATIONOPERATEUR(String value) {
                this.designationoperateur = value;
            }

           

            /**
             * Obtient la valeur de la propri�t� designationdob.
             * 
             * @return
             *     possible object is
             *     {@link String }
             *     
             */
            public String getDESIGNATIONDOB() {
                return designationdob;
            }

            /**
             * D�finit la valeur de la propri�t� designationdob.
             * 
             * @param value
             *     allowed object is
             *     {@link String }
             *     
             */
            public void setDESIGNATIONDOB(String value) {
                this.designationdob = value;
            }

            /**
             * Obtient la valeur de la propri�t� referencebanque.
             * 
             */
            public String getREFERENCEBANQUE() {
                return referencebanque;
            }

            /**
             * D�finit la valeur de la propri�t� referencebanque.
             * 
             */
            public void setREFERENCEBANQUE(String value) {
                this.referencebanque = value;
            }

         

        

            /**
             * Obtient la valeur de la propri�t� formule.
             * 
             */
            public int getFORMULE() {
                return formule;
            }

            /**
             * D�finit la valeur de la propri�t� formule.
             * 
             */
            public void setFORMULE(int value) {
                this.formule = value;
            }

			public String getCodeoperateur() {
				return codeoperateur;
			}

			public void setCodeoperateur(String codeoperateur) {
				this.codeoperateur = codeoperateur;
			}

			public BigDecimal getMontant() {
				return montant;
			}

			public void setMontant(BigDecimal montant) {
				this.montant = montant;
			}

			public BigDecimal getCoursf() {
				return coursf;
			}

			public void setCoursf(BigDecimal coursf) {
				this.coursf = coursf;
			}

			public BigDecimal getContrevaleurf() {
				return contrevaleurf;
			}

			public void setContrevaleurf(BigDecimal contrevaleurf) {
				this.contrevaleurf = contrevaleurf;
			}

			public String getModeReglement() {
				return modeReglement;
			}

			public void setModeReglement(String modeReglement) {
				this.modeReglement = modeReglement;
			}

        }

    }


	

}
