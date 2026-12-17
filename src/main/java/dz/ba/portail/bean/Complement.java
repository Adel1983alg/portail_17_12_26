package dz.ba.portail.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.enterprise.context.SessionScoped;
import javax.faces.view.ViewScoped;

import org.springframework.stereotype.Component;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.Formules;
import dz.ba.portail.model.TableUpload;

@Component
//@SessionScoped
@RequestScoped
//@ViewScoped
public class Complement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2868312045181625806L;
private Formules f;
private TableUpload t1;
private String coloring;
private String complement1;
private String colorTypeDec;
private String colorSensF;
private List<TableUpload> liTable=new ArrayList<TableUpload>();
	public void compleFormule(Formules f) {
		System.err.println("comp: "+f.getOperateur());
	}
	
	public void compleFormuleImG(Formules f,String s) {
		System.err.println("comp 1: "+f.getCodepays()+" s: "+s);
	}
	
	public void compleFormuleTable(TableUpload t,Bordereau b,Formules f,String s) {
		System.err.println("comp 1: "+f.getCodepays()+" s: "+s);
	}
	
	public void compleTableUpload(TableUpload t) {
		System.err.println("t: "+t.getFilename());
		System.err.println("coloring: "+coloring);
		System.err.println("color picker: "+complement1);
		System.err.println("color picker get: "+getComplement1());
		//return "";
	List<Bordereau> liB=	(List<Bordereau>) t.getBordereau();  //cast added 28/7/21
	for(Bordereau b: liB) {
		List<Formules> liF=(List<Formules>) b.getFormules();//cast added 28/7/21
		
		System.err.println("b: "+b.getTypedeclaration()+" colo: "+colorTypeDec);
		System.err.println("b1: "+b.getSensflux()+" colo: "+colorSensF);
		
		t1=new TableUpload(t.getNumUpload(), b.getTypedeclaration(), colorTypeDec);
		t1=new TableUpload(t.getNumUpload(),String.valueOf(b.getSensflux()), colorSensF);
	}
	
	
		liTable.add(t1);
	}
	
	public void compleTableUploadImg(TableUpload t,String s) {
		System.err.println("t: "+t.getFilename()+"  s: "+s);
		System.err.println("coloring: "+coloring);
		//return "";
	}
	
	public void compleBordereau(TableUpload t,Bordereau b) {
		System.err.println("t: "+t.getFilename());
		//return "";
	}

	public Formules getF() {
		return f;
	}

	public void setF(Formules f) {
		this.f = f;
	}

	public TableUpload getT1() {
		return t1;
	}

	public void setT1(TableUpload t1) {
		this.t1 = t1;
	}

	public String getColoring() {
		return coloring;
	}

	public void setColoring(String coloring) {
		this.coloring = coloring;
	}

	

	public List<TableUpload> getLiTable() {
		return liTable;
	}

	public void setLiTable(List<TableUpload> liTable) {
		this.liTable = liTable;
	}

	public String getComplement1() {
		return complement1;
	}

	public void setComplement1(String complement1) {
		this.complement1 = complement1;
	}

	public String getColorTypeDec() {
		return colorTypeDec;
	}

	public void setColorTypeDec(String colorTypeDec) {
		this.colorTypeDec = colorTypeDec;
	}

	public String getColorSensF() {
		return colorSensF;
	}

	public void setColorSensF(String colorSensF) {
		this.colorSensF = colorSensF;
	}
	
}
