package dz.ba.portail.bean;



import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;

import org.apache.commons.collections4.map.HashedMap;
//import org.mozilla.universalchardet.prober.distributionanalysis.CharDistributionAnalysis;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.axes.cartesian.CartesianScales;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearAxes;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearTicks;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.bar.BarChartOptions;
import org.primefaces.model.charts.optionconfig.animation.Animation;
import org.primefaces.model.charts.optionconfig.legend.Legend;
import org.primefaces.model.charts.optionconfig.legend.LegendLabel;
import org.primefaces.model.charts.optionconfig.title.Title;
import org.primefaces.model.charts.optionconfig.tooltip.Tooltip;
import org.primefaces.model.charts.pie.PieChartDataSet;
import org.primefaces.model.charts.pie.PieChartModel;
import org.primefaces.model.charts.polar.PolarAreaChartDataSet;
import org.primefaces.model.charts.polar.PolarAreaChartModel;
//import org.reflections.vfs.Vfs.Dir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Envoi;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.User;
import dz.ba.portail.repo.IBordereauComplementCount;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.EnvoiService;
import dz.ba.portail.service.FileUploadService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.UserSercvice;
import dz.ba.portail.util.Utils;


@Component
@RequestScoped
public class Graph4All implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 2860318767647990158L;
	
	@Autowired
	FileUploadService tUpService;
	
	@Autowired
	SessionMB sessionMB;
	
	@Autowired
	UserSercvice uService;
	
	@Autowired
	OrganismeService orgService;
	
	@Autowired
	EnvoiService envService;
	
	@Autowired
	BordereauComplementService bcService;
	
	private PieChartModel pieModel;

    private PolarAreaChartModel polarAreaModel;

    private User user;
    private List<TableUpload> liTableUp = new ArrayList<>();
    Set<Direction> setDirection=new HashSet<Direction>();
    Set<Envoi> setEnvoi=new HashSet<Envoi>();
    
    private BarChartModel barModel;

    private BarChartModel barModel2;
    private BarChartModel stackedBarModel;

    
    @PostConstruct
    public void ini() {
    	user = uService.getUser1(sessionMB.getCurrentUser(), Status.ACTIVER);
		if(user==null) {
			System.err.println("user null");
			//throw new viewex("User not found");
			}
			
			System.err.println("user lazy: " + user.getIdDirection());
	String		idDirectionOrdonnateur = user.getIdDirection().getIddirection();
			System.err.println("id direc: " + idDirectionOrdonnateur);
		
			
			
		liTableUp=tUpService.findAllByOrdOrDest(idDirectionOrdonnateur,idDirectionOrdonnateur);
    	
		boolean contain=		Utils.isUserInRole("ROLE_CONSULTBP");
	    System.err.println("contain: "+contain);
	    if(contain) {
	    	List<IBordereauComplementCount> liBcNbr=bcService.getCountBCByOrganisme();
	    	createPolarAreaModel(liBcNbr);
	    	createBarModel2(liBcNbr);
	    }
		
		
		  createBarModel(liTableUp); 
		  //createBarModel2(liTableUp);
		  createStackedBarModel(liTableUp,idDirectionOrdonnateur);
		 
    	System.err.println("litable: "+liTableUp.size());
    	
    	Number b=null,r=null,g=null;
    	String b1=null,r1=null,g1=null;
    	String bl1=null,rl1=null,gl1=null;
		for(TableUpload t:liTableUp) {
    		if(t.getEtatUpload().equalsIgnoreCase("blue")) {
    			System.err.println("blue");
    			if(b==null) {
    				b=1;
    			}else {
    				b=b.intValue()+1;
    			}
    			
    			b1="blue";
    			bl1="Uploaded";
    		}else if(t.getEtatUpload().equalsIgnoreCase("red")) {
    			System.err.println("red");
    			if(r==null) {
    				r=1;
    			}else {
    				r=r.intValue()+1;	
    			}
    			r1="red";
    			rl1="Rejected";
    		}else if(t.getEtatUpload().equalsIgnoreCase("green")) {
    			System.err.println("green");
    			if(g==null) {
    				g=1;
    			}else {
    				g=g.intValue()+1;	
    			}
    			g1="green";
    			gl1="Validated";
    		}
    	}
    	pieModel=new PieChartModel();
    	ChartData data=new ChartData();
    	PieChartDataSet dataSet=new PieChartDataSet();
    	List<Number> values = new ArrayList<>();
    	if(b!=null) {
    		values.add(b);	
    	}
    	if(r!=null) {
    		values.add(r);	
    	}
    	if(g!=null) {
    		values.add(g);	
    	}
    	
    	System.err.println("values: "+values.size());
    	dataSet.setData(values);
    	
    	
    	List<String> bgColors = new ArrayList<>();
    	
    	if(b1!=null) {
    		bgColors.add(b1);	
    	}
    	if(r1!=null) {
    		bgColors.add(r1);	
    	}
    	if(g1!=null) {
    		bgColors.add(g1);	
    	}
    	
    	System.err.println("bg: "+bgColors.size());
    	dataSet.setBackgroundColor(bgColors);
    	
    	data.addChartDataSet(dataSet);
    	
    	List<String> labels = new ArrayList<>();
    	if(bl1!=null) {
    		labels.add(bl1);	
    	}
    	if(rl1!=null) {
    		labels.add(rl1);	
    	}
    	if(gl1!=null) {
    		labels.add(gl1);	
    	}
    	
    	
        System.err.println("label: "+labels.size());
        data.setLabels(labels);
        
        pieModel.setData(data);
    }
    
    
    private void createPolarAreaModel(List<IBordereauComplementCount> liBcNbr) {
    	polarAreaModel = new PolarAreaChartModel();
        ChartData data = new ChartData();

        PolarAreaChartDataSet dataSet = new PolarAreaChartDataSet();
        
        //List<BordereauComplement> liBc=bcService.getListBordereauDateAsc();
        //List<IBordereauComplementCount> liBcNbr=bcService.getCountBCByOrganisme();
        System.err.println("count: "+liBcNbr.size());
        List<Number> values = new ArrayList<>();
        List<String> bgColors = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        
       for(IBordereauComplementCount ib:liBcNbr) {
    	   System.err.println(" ib banq: "+ib.getIdBanque()+" ib nbr: "+ib.getNbrBc());
    	   values.add(liBcNbr.get(1).getNbrBc());
    	   String color1="255";String color2="99";String color3="132";
    	   bgColors.add("rgb(255, 99, 132)");
           bgColors.add("rgb(75, 192, 192)");
           bgColors.add("rgb(255, 205, 86)");
           bgColors.add("rgb(201, 203, 207)");
           bgColors.add("rgb(54, 162, 235)");
    	   labels.add(ib.getIdBanque());
       }
       
       dataSet.setData(values);
       dataSet.setBackgroundColor(bgColors);
       data.addChartDataSet(dataSet);
       data.setLabels(labels);
       
       polarAreaModel.setData(data);
	}


	public void createStackedBarModel(List<TableUpload> liTableUp, String idDirectionOrdonnateur) {
		
    
    //	setEnvoi=envService.getAllDirectionsByDirectDest(idDirectionOrdonnateur);
    	
    	System.err.println("set direction: "+setDirection);
    	List<String> directions=new ArrayList<String>();
    	List<String> organismes=new ArrayList<String>();
    	Map<String,String> mapOrgDir=new HashedMap<String, String>();
    	for(Envoi d:setEnvoi) {
			/*
			 * if(!(directions.contains(d.getIdDirectionSource().getIddirection()))) {
			 * directions.add(d.getIdDirectionSource().getIddirection());
			 * mapOrgDir.put(d.getIdDirectionSource().getIddirection(),
			 * d.getIdDirectionSource().getIdOrganisme().getOrganismeAbreviation());
			 * if(!(organismes.contains(d.getIdDirectionSource().getIdOrganisme().
			 * getOrganismeAbreviation()))) {
			 * organismes.add(d.getIdDirectionSource().getIdOrganisme().
			 * getOrganismeAbreviation()); } }
			 */
    		
    	}
    	
    	//  Set<String> setDirec=setDirection.stream().map(Direction::getIddirection).collect(Collectors.toSet());
    		
		/*
		 * liTableUp.stream() .map(TableUpload::getOrgOrdonnateur) .anyMatch(
		 * setDirection.stream() .map(Direction::getIddirection)
		 * .collect(Collectors.toList()) ::contains);
		 */


    	//Predicate<TableUpload> isQualified = item -> item.isQualified(item,setDirection); 
    	//liTableUp.stream().filter(t->setDirection.contains(t.getOrgOrdonnateur()));
    	List<TableUpload> filteredTab1=	liTableUp.stream().filter(t->directions.contains(t.getOrgOrdonnateur())).collect(Collectors.toList());
    	System.err.println("filtered list 1: "+filteredTab1.size());
    
		/*
		 * List<TableUpload> filteredTab=
		 * liTableUp.stream().filter(t->setDirection.stream().
		 * anyMatch(dir->dir.getIddirection().equalsIgnoreCase(t.getOrgOrdonnateur() ) )
		 * ).collect(Collectors.toList());
		 */
    
    	
    
    System.err.println("map list: "+mapOrgDir.size()+" get : "+mapOrgDir.get("DMFEBNA"));
 stackedBarModel = new BarChartModel();
         ChartData data = new ChartData();
         
         BarChartDataSet barDataSet = new BarChartDataSet();
         barDataSet.setLabel("Rejected");
         barDataSet.setBackgroundColor("rgb(255, 0, 0)");
         barDataSet.setBorderColor("rgb(255, 99, 132)");
        
         
         BarChartDataSet barDataSet1 = new BarChartDataSet();
         barDataSet1.setLabel("Uploaded");
         barDataSet1.setBackgroundColor("rgb(0, 0, 255)");
         barDataSet1.setBorderColor("rgb(54, 162, 235)");
         
         BarChartDataSet barDataSet2 = new BarChartDataSet();
         barDataSet2.setLabel("Validated");
         barDataSet2.setBackgroundColor("rgb(19, 255, 13)");
         barDataSet2.setBorderColor("rgb(68, 200, 92)");
         
         List<Number> dataVal = new ArrayList<>();
         List<Number> dataVal1 = new ArrayList<>();
         List<Number> dataVal2 = new ArrayList<>();
         List<String> labels = new ArrayList<>();
       
         for(String l:organismes) {
				/*
				 * List<TableUpload> filteredTab4=
				 * liTableUp.stream().filter(t->setDirection.stream().
				 * anyMatch(dir->dir.getIddirection(). equalsIgnoreCase(t.getOrgOrdonnateur())
				 * && (dir.getIdOrganisme().getOrganismeAbreviation().equalsIgnoreCase(l) ) )
				 * ).collect(Collectors.toList());
				 */
System.err.println("ds boucle: l: "+l+"  size: "+liTableUp.size());
   
// removed 14/12/21 car envoi et direction ne sont plus attacher  List<TableUpload> filteredTab2=	liTableUp.stream().filter(t->setEnvoi.stream().
  //       			anyMatch(en->en.getIdDirectionSource().getIddirection().
    //     					equalsIgnoreCase(t.getOrgOrdonnateur()) && en.getIdDirectionSource().getIdOrganisme().getOrganismeAbreviation().equalsIgnoreCase(l) 		
      //   					)	).collect(Collectors.toList());

     		//System.err.println("ds boucle: "+l+"  size filter:  "+filteredTab2.size());
     		long b=0;	//filteredTab2.stream().filter(f->f.getEtatUpload().equalsIgnoreCase("blue")).count();
            long r=0;	//filteredTab2.stream().filter(f->f.getEtatUpload().equalsIgnoreCase("red")).count();
            long g=0;	//filteredTab2.stream().filter(f->f.getEtatUpload().equalsIgnoreCase("green")).count();
            System.err.println("b: "+l+"  b: "+b);
            System.err.println("r: "+l+"  r: "+r);
            System.err.println("g: "+l+"  g: "+g);
            labels.add(l);
            dataVal.add(r);
            dataVal1.add(b);dataVal2.add(g);
         
         }
     
         
         
          
         for(String g:labels) {
        	 System.err.println("labels: "+g);
         }
         
         
         barDataSet.setData(dataVal);
      
         barDataSet1.setData(dataVal1);

        
         barDataSet2.setData(dataVal2);

         data.addChartDataSet(barDataSet);
         data.addChartDataSet(barDataSet1);
         data.addChartDataSet(barDataSet2);
         data.setLabels(labels);
         stackedBarModel.setData(data);

         //Options
         BarChartOptions options = new BarChartOptions();
         CartesianScales cScales = new CartesianScales();
         CartesianLinearAxes linearAxes = new CartesianLinearAxes();
         linearAxes.setStacked(true);
         linearAxes.setOffset(true);
         cScales.addXAxesData(linearAxes);
         cScales.addYAxesData(linearAxes);
         options.setScales(cScales);

         Title title = new Title();
         title.setDisplay(true);
         title.setText("Bar Chart - Stacked");
         options.setTitle(title);

         Tooltip tooltip = new Tooltip();
         tooltip.setMode("index");
         tooltip.setIntersect(false);
         options.setTooltip(tooltip);

         stackedBarModel.setOptions(options);
		
	}

  
    

	public void createBarModel(List<TableUpload> liTableUp) {
        
    	Number b=null,r=null,g=null;
    	String b1=null,r1=null,g1=null;
    	String bl1=null,rl1=null,gl1=null;
		for(TableUpload t:liTableUp) {
    		if(t.getEtatUpload().equalsIgnoreCase("blue")) {
    			if(b==null) {
    				b=1;
    			}else {
    				b=b.intValue()+1;
    			}
    			
    			b1="blue";
    			bl1="Uploaded";
    		}else if(t.getEtatUpload().equalsIgnoreCase("red")) {
    			
    			if(r==null) {
    				r=1;
    			}else {
    				r=r.intValue()+1;	
    			}
    			r1="red";
    			rl1="Rejected";
    		}else if(t.getEtatUpload().equalsIgnoreCase("green")) {
    			
    			if(g==null) {
    				g=1;
    			}else {
    				g=g.intValue()+1;	
    			}
    			g1="green";
    			gl1="Validated";
    		}
    	}
    	
    	
    	barModel = new BarChartModel();
        ChartData data = new ChartData();

        BarChartDataSet barDataSet = new BarChartDataSet();
        barDataSet.setLabel("My First Dataset");

        List<Number> values = new ArrayList<>();
        if(b!=null) {
    		values.add(b);	
    	}
    	if(r!=null) {
    		values.add(r);	
    	}
    	if(g!=null) {
    		values.add(g);	
    	}
        
        barDataSet.setData(values);

        List<String> bgColor = new ArrayList<>();
        bgColor.add("rgba(75, 192, 192, 0.2)");bgColor.add("rgba(255, 99, 132, 0.2)");bgColor.add("rgba(111, 206, 156, 0.2)");
        
        barDataSet.setBackgroundColor(bgColor);

        List<String> borderColor = new ArrayList<>();
           
        if(b1!=null) {
        	borderColor.add(b1);	
    	}
    	if(r1!=null) {
    		borderColor.add(r1);	
    	}
    	if(g1!=null) {
    		borderColor.add(g1);	
    	}
        
        barDataSet.setBorderColor(borderColor);
        barDataSet.setBorderWidth(1);

        data.addChartDataSet(barDataSet);

        List<String> labels = new ArrayList<>();
        //labels.add("January");
        if(bl1!=null) {
    		labels.add(bl1);	
    	}
    	if(rl1!=null) {
    		labels.add(rl1);	
    	}
    	if(gl1!=null) {
    		labels.add(gl1);	
    	}
        
        data.setLabels(labels);
        barModel.setData(data);

        //Options
        BarChartOptions options = new BarChartOptions();
        CartesianScales cScales = new CartesianScales();
        CartesianLinearAxes linearAxes = new CartesianLinearAxes();
        linearAxes.setOffset(true);
        CartesianLinearTicks ticks = new CartesianLinearTicks();
        ticks.setBeginAtZero(true);
        linearAxes.setTicks(ticks);
        cScales.addYAxesData(linearAxes);
        options.setScales(cScales);

        Title title = new Title();
        title.setDisplay(true);
        title.setText("All Files");
        options.setTitle(title);

        Legend legend = new Legend();
        legend.setDisplay(true);
        legend.setPosition("top");
        LegendLabel legendLabels = new LegendLabel();
        legendLabels.setFontStyle("bold");
        legendLabels.setFontColor("#2980B9");
        legendLabels.setFontSize(24);
        legend.setLabels(legendLabels);
        options.setLegend(legend);

        // disable animation
        Animation animation = new Animation();
        animation.setDuration(5);
        options.setAnimation(animation);

        barModel.setOptions(options);
    }
    
    
    public void createBarModel2(List<IBordereauComplementCount> liBcNbr) {
    	
    	barModel2 = new BarChartModel();
    	ChartData data = new ChartData();
    	BarChartDataSet barDataSet = new BarChartDataSet();
        List<Number> values = new ArrayList<>();
        List<String> bgColors = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        
       for(IBordereauComplementCount ib:liBcNbr) {
    	   System.err.println(" ib banq: "+ib.getIdBanque()+" ib nbr: "+ib.getNbrBc());
    	   values.add(liBcNbr.get(1).getNbrBc());
    	       	   
    	   labels.add(ib.getIdBanque());
       }
       
       barDataSet.setData(values);
             
        barDataSet.setBackgroundColor("rgba(255, 99, 132, 0.2)");
        barDataSet.setBorderColor("rgb(255, 99, 132)");
        barDataSet.setBorderWidth(1);
              
        data.setLabels(labels);
        data.addChartDataSet(barDataSet);
        

        
        barModel2.setData(data);

        //Options
        BarChartOptions options = new BarChartOptions();
        CartesianScales cScales = new CartesianScales();
        CartesianLinearAxes linearAxes = new CartesianLinearAxes();
        linearAxes.setOffset(true);
        CartesianLinearTicks ticks = new CartesianLinearTicks();
        ticks.setBeginAtZero(true);
        linearAxes.setTicks(ticks);
        cScales.addYAxesData(linearAxes);
        options.setScales(cScales);

        Title title = new Title();
        title.setDisplay(true);
        title.setText("Bordereau Complement");
        options.setTitle(title);

        barModel2.setOptions(options);
    }
    
    
	public PieChartModel getPieModel() {
		return pieModel;
	}

	public void setPieModel(PieChartModel pieModel) {
		this.pieModel = pieModel;
	}

	public PolarAreaChartModel getPolarAreaModel() {
		return polarAreaModel;
	}

	public void setPolarAreaModel(PolarAreaChartModel polarAreaModel) {
		this.polarAreaModel = polarAreaModel;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public List<TableUpload> getLiTableUp() {
		return liTableUp;
	}

	public void setLiTableUp(List<TableUpload> liTableUp) {
		this.liTableUp = liTableUp;
	}


	public BarChartModel getBarModel() {
		return barModel;
	}


	public void setBarModel(BarChartModel barModel) {
		this.barModel = barModel;
	}


	public BarChartModel getBarModel2() {
		return barModel2;
	}


	public void setBarModel2(BarChartModel barModel2) {
		this.barModel2 = barModel2;
	}


	public BarChartModel getStackedBarModel() {
		return stackedBarModel;
	}


	public void setStackedBarModel(BarChartModel stackedBarModel) {
		this.stackedBarModel = stackedBarModel;
	}

}
