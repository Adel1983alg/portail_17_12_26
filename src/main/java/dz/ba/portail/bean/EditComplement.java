package dz.ba.portail.bean;

import java.io.Serializable;
import java.sql.ResultSet;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.html.HtmlOutputText;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

import org.apache.commons.collections4.map.HashedMap;
import org.ocpsoft.rewrite.annotation.Join;
import org.ocpsoft.rewrite.annotation.Parameter;
import org.primefaces.PrimeFaces;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.component.graphicimage.GraphicImage;
import org.primefaces.component.inputswitch.InputSwitch;
import org.primefaces.event.CellEditEvent;
import org.primefaces.event.RowEditEvent;
import org.primefaces.event.SelectEvent;
//import org.primefaces.json.JSONArray;
import org.primefaces.shaded.json.JSONArray;
//import org.primefaces.json.JSONObject;
import org.primefaces.shaded.json.JSONObject;
import org.primefaces.util.EscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.Formules;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.model.Pay;
import dz.ba.portail.model.RedComplement;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.model.Typeoperateur;
import dz.ba.portail.model.User;
import dz.ba.portail.model.YearMonthsDays;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.FormuleComplementService;
import dz.ba.portail.service.FormulesService;
import dz.ba.portail.service.PayService;
import dz.ba.portail.service.RedComplementService;
import dz.ba.portail.service.TableUploadComplementService;
import dz.ba.portail.service.TypeOperateurService;
import dz.ba.portail.service.UserSercvice;


@Component

@ViewScoped
@Transactional(rollbackOn = Exception.class)

public class EditComplement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8042716787399728300L;

	@Autowired
	TableUploadComplementService tUpComplement;
	
	/*
	 * @Autowired FormulesService fService;
	 */
	
	@Autowired
	FormuleComplementService fComplementService;
	
	@Autowired
	BordereauComplementService bordereauComplementService;
	
	@Autowired
	UserSercvice userService;
	
	@Autowired
	PayService payService;
	
	@Inject
	SessionMB sessionMb;
	
	/*
	 * private List<TableUploadComplement> liTableComplement= new ArrayList<>();
	 * private List<TableUploadComplement> liTableComplement1= new ArrayList<>();
	 */
	private Set<TableUploadComplement> liTableComplement= new HashSet<>();
	private Set<TableUploadComplement> liTableComplement1= new HashSet<>();
	//*****private Set<BordereauComplement> liBordereauComplement= new HashSet<>();
	private List<BordereauComplement> liBordereauComplement=new ArrayList<BordereauComplement>();
    private FormulesComplement formuleSelected;
    private BordereauComplement bordereauComplement;
    
	
	private Date date;
	private Date firstDate;
	private LocalDate datel;
	private LocalDate firstDatel;
	private List<String> monthsName;
	private Map<String, List<Integer>> yearMonthDayMap;
	
	private List<Integer> liDays;
	
	private List<Integer> liDays1;
	int days;
	private int year;
	private String month;
	private int day;
	
	DateTimeFormatter fomatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
    		.withResolverStyle(ResolverStyle.STRICT);
	SimpleDateFormat format = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format2 = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format1 = new SimpleDateFormat("dd/MM/yyyy");
	String usern=null;
	User user;
	String idDirectionOrdonnateur=null;
	
	private HtmlOutputText codePays;
	private HtmlOutputText desPays;
	private HtmlOutputText desPaysBP;
	private GraphicImage imageF;
	private GraphicImage imageB;
	private HtmlOutputText desOperateur;
	private HtmlOutputText desOperateurBP;
	private HtmlOutputText desOperation;
	private HtmlOutputText dob;
	private HtmlOutputText rub;
	private HtmlOutputText op;
	private InputSwitch desOperationB;
	private InputSwitch opB;
	private InputSwitch rubB;
	private InputSwitch dobB;
	
	String valide = null;
	List<Pay> liPays=new ArrayList<Pay>();
	private List<String> liPayName=new ArrayList<String>();
	private String despays;
	
	Map<String, String> mapPays=new HashedMap<String, String>();
	
	private String progress;
	LocalDate localDatSelected=null;
	
	Map<Integer, String> mapTypOP = new HashMap<>();
	List<Typeoperateur> liTypeoperatteur = new ArrayList<>();
	
	@Autowired
	TypeOperateurService typeOperateur;
	
	@Autowired
	JdbcTemplate jdbcTemplate;
	
	private String tarif_douanier;
	
	@Parameter
	private String selectedDate;
	
	@Autowired
	RedComplementService redService;
	private List<RedComplement> liRedCalendar;
	
	/*
	 * @Parameter private String editDate;
	 */
	
	

	public EditComplement() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	@PostConstruct
	
	public void init() {
        //*****   21/01/20    LocalDate localDatSelected=null;	
		liTypeoperatteur = typeOperateur.getTypeOperateur();
		mapTypOP = liTypeoperatteur.stream()
				.collect(Collectors.toMap(Typeoperateur::getCodeTypeoperateur, Typeoperateur::getCodeoperateur));
		
		Map<String, String> results = new HashedMap<String, String>();
		jdbcTemplate.query("select idparametre,valparametre from portail.parametre", (ResultSet rs) -> {

			while (rs.next()) {
				results.put(rs.getString("idparametre"), rs.getString("valparametre"));

			}
			return results;
		});

		
		tarif_douanier = results.get("tarif_douanier");
		//System.err.println("tarif douanier: "+tarif_douanier);
		
		//System.err.println("edit complement");
		String dat = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("selectedDate");
		//System.err.println("edit complement dat from url: " + dat);

		
		
         usern=	sessionMb.getCurrentUser();
         
         if(usern==null) {
        	 System.err.println("user null");   //        voir avec la session qui expire
         }
        	user = userService.getUser1(usern, Status.ACTIVER);
    		//System.err.println("user : " + user.getIdDirection());
    		 idDirectionOrdonnateur = user.getIdDirection().getIddirection();
    		//System.err.println("id direc: " + idDirectionOrdonnateur);
        	//System.err.println("redirect dat not null");
        	//System.err.println("organisme edit complement: "+sessionMb.getId_organisme());
        	//****bordereauComplement=bordereauComplementService.getBordereauByMinDateAndImage1("o");
        	
        	/* on a pas besoin de bordereau complement min date car on vient on clickant sur une date --> cette date est le min date*/
        	bordereauComplement=bordereauComplementService.getBordereauMinDateByImageAndOrgOrdonnateur("o", sessionMb.getId_organisme());//***idDirectionOrdonnateur);
        //System.err.println("edit complement bordereau complement date: "+bordereauComplement.getDatevaleur());
        	liPays=payService.getAllPays();
        	liPayName=liPays.stream().map(Pay::getPays).collect(Collectors.toList());
        	//System.err.println("li pay: "+liPayName.size());
        	//liPayName=li.stream().sorted(Comparator.naturalOrder()).collect(Collectors.toList());
        	liPayName.sort(String.CASE_INSENSITIVE_ORDER);
        if(dat==null) {
        	//System.err.println("ds dat null");
        	//****liBordereauComplement=bordereauComplementService.getSetBordereauDateByImage(image)("o");
        	liBordereauComplement=bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
        	//System.err.println("li edit "+liBordereauComplement.size());
        	Set<FormulesComplement> liFc = new HashSet<FormulesComplement>();
        	for (BordereauComplement bc : liBordereauComplement) {
        		//***Set<FormulesComplement> liFc = new HashSet<FormulesComplement>();
        		liFc = bc.getFormulesc();
        		//System.err.println("li formule before remove: "+liFc.size());
				liFc.removeIf(fc -> fc.getImage().equalsIgnoreCase("b") || fc.getImage().equalsIgnoreCase("r") || fc.getImage().equalsIgnoreCase("p"));
				//System.err.println("li formule after remove: "+liFc.size());
        	}
    		
    		
        	
    		
        	
    		if(bordereauComplement!=null) {
    		try {
    			//Date d1=format1.parse(bordereauComplement.getDatevaleur());
    			Date d1=convertToDateViaSqlTimes(bordereauComplement.getDatevaleur());
    			firstDate=d1;
    			String dstr=format.format(d1);
    			//System.err.println("new date: "+dstr);
    			date=format.parse(dstr);   				
    			
    		
    		} catch (ParseException e) {
    			// TODO Auto-generated catch block
    			e.printStackTrace();
    		}
    		
    		}
    		
	
        }else {
        	//String org=null;
        	//System.err.println("edit date not null");
        	
        	try {
        	
			
        	localDatSelected=LocalDate.parse(dat);
        		System.err.println("edit locadate: "+localDatSelected);
        	//System.err.println("edit id org: "+sessionMb.getId_organisme());
        	//****liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImage(localDatSelected, "o");
        	
        	List<BordereauComplement> liBordCompl=new ArrayList<BordereauComplement>();
        	
        	//****liBordCompl=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(localDatSelected, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
        	liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(localDatSelected, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
        	//System.err.println("lib : "+liBordereauComplement.size());
        	
        	//System.err.println("lib : "+liBordCompl.size());
        	
        	liRedCalendar=redService.getRedByDateAndBanque(localDatSelected, sessionMb.getId_organisme());
        	//System.err.println("li red size: "+liRedCalendar.size());
        	
        firstDatel=localDatSelected;
        datel=localDatSelected;
        	}catch (Exception e) {
				//System.err.println("ex edit");
				e.printStackTrace();
			}	
        }
        
        int nbrFormule=0;
		
		if(!(liBordereauComplement.isEmpty())) {
			
		
		  for(BordereauComplement bc: liBordereauComplement) {
			Set<FormulesComplement> liF=bc.getFormulesc();
			liF.removeIf(f->f.getImage().equalsIgnoreCase("b")||f.getImage().equalsIgnoreCase("r") ||f.getImage().equalsIgnoreCase("p") );
			//System.err.println("lif table: "+liF.size());
			
			if(liF.size()!=0) {
				if(nbrFormule==0) {
					nbrFormule=liF.size();
				}else {
					nbrFormule=nbrFormule+ liF.size();
				}
				
				
			}
		}
		
		}else {
			/*
			 * FacesMessage msg = new FacesMessage("warning",
			 * "No Formula to correct for the moment");
			 * FacesContext.getCurrentInstance().addMessage("msgs", msg);
			 */
			
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "WARNING", "No Formula to correct for the date of: "+dat));
		}
		
		
		if(nbrFormule==0) {
			/*
			 * FacesMessage msg = new FacesMessage("Avertissement",
			 * "No Formula to correct for the moment");
			 * FacesContext.getCurrentInstance().addMessage("msgs", msg);
			 */
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "WARNING", "No Formula to correct for the date of: "+dat));
		}else {
			FacesMessage msg = new FacesMessage("info",
					"You have : "+nbrFormule+" Fomula to correct");
			FacesContext.getCurrentInstance().addMessage("msgs", msg);
		}
		
		
		
	}
	
	

	public String getSelectedDate() {
		return selectedDate;
	}

	public void setSelectedDate(String selectedDate) {
		this.selectedDate = selectedDate;
	}

	public void execute() {
		//System.err.println("exec edit complement localdate selected date: "+localDatSelected);
		//liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(localDatSelected, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
		
				
	//***  last 03/01/20	liBordereauComplement=bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);

 	List<BordereauComplement> liBorComplement=bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);

		//System.err.println("exec edit libo compl: "+liBorComplement.size());
		if(!(liBorComplement.isEmpty())) {
		
		Locale local	=FacesContext.getCurrentInstance().getViewRoot().getLocale();
		//System.err.println("loca from context: "+local);
		
		//System.err.println("local: "+sessionMb.getLoca());
		//System.err.println("local default: "+Locale.getDefault());
		
		//System.err.println("exec");
		//LocalDate		ldt1= LocalDate.parse(bordereauComplement.getDatevaleur(), fomatter);
		
		LocalDate		ldt1=     localDatSelected;          //      change 7/7/21  on a pas besoin car la date et celle clicker depuis  televersement
				                           // bordereauComplement.getDatevaleur();
		
		
		liDays1=new ArrayList<>();
		 year=ldt1.getYear();
		 month=ldt1.getMonth().getDisplayName(TextStyle.FULL, local);    // change 7/7/21 SHORT, local);
		 day=ldt1.getDayOfMonth();
		 liDays1.add(day);
		//System.err.println("li bordereau: "+liBordereauComplement.size());
		String months=null;
		String ymString=null;
		int days=0;
		LocalDate	ldt=null;
		yearMonthDayMap=new TreeMap<>();
		
		monthsName=new ArrayList<>();
		
		
		for(BordereauComplement bc: liBorComplement) {
			
			
			//*****monthsName=new ArrayList<>();
			//yearMonthDayMap = new HashedMap<>();
			liDays=new ArrayList<>();
			
			
			//ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
			ldt=bc.getDatevaleur();
			days=ldt.getDayOfMonth();
			int y=ldt.getYear();
			String m=ldt.getMonth().getDisplayName(TextStyle.FULL, local);  // change 7/7/21 SHORT, local);
			int d=ldt.getDayOfMonth();
			if(year==y && month.equalsIgnoreCase(m)) {
				if(!(liDays1.contains(d))) {
					liDays1.add(d);
				}
			}
			
			 if(months==null || !(months.equalsIgnoreCase(ldt.getMonth().getDisplayName(TextStyle.FULL, local)))) {     // change  7/7/21 SHORT, local)))) {
				 months=ldt.getMonth().getDisplayName(TextStyle.FULL, local);   // SHORT, local);
				 //  change 7/6/21   monthsName.add(months);
				 if(!(monthsName.contains(months))) {
					 monthsName.add(months);
				 }
				 
				// System.err.println("month: "+months);
			 }
			 
			 if(ymString==null || !(ymString.equalsIgnoreCase(YearMonth.of(bc.getDatevaleur().getYear(), bc.getDatevaleur().getMonth()) .toString()))) {
				 //YearMonth ym=YearMonth.parse(bc.getDatevaleur(), fomatter);
				 YearMonth ym=YearMonth.of(bc.getDatevaleur().getYear(), bc.getDatevaleur().getMonth());
				 ymString=ym.toString();
				  //if(day==0 || !(day==ldt.getDayOfMonth())) {
					if(liDays==null || !(liDays.contains(days))) {
				       liDays.add(days);
					 }
				 
			 }else {
				 
				 if(liDays==null || !(liDays.contains(days))) {
				       liDays.add(days);
					 }
			 }
			 
			 yearMonthDayMap.put(ymString, liDays);
			 
			 
			 
			 
			 
		}
		//monthsName.add("Jan");
		//System.err.println("mnth list : "+monthsName.size());
		
		JSONArray jdays=new JSONArray(liDays1);
		PrimeFaces.current().ajax().addCallbackParam("days", jdays);
		/*
		 * Gson gson=new Gson(); System.err.println("after new gson"); String data =
		 * gson.toJson(monthsName); System.err.println("data: "+data); //JsonArray
		 * json=new JsonParser().parse(data).getAsJsonArray();
		 */		
		
		JSONArray json=new JSONArray(monthsName);
		PrimeFaces.current().ajax().addCallbackParam("mon", json);
		// JSONArray jYearMonth=new JSONArray(yearMonthDayMap);
		 //**** JSONObject jObject=new JSONObject(yearMonthDayMap);
		//System.err.println("json arra: "+json.length());
		PrimeFaces.current().ajax().addCallbackParam("month", months);
		//System.err.println("1 add calba");
		
		
		//PrimeFaces.current().ajax().addCallbackParam("json1", json);
		//System.err.println("last call");
		//*****PrimeFaces.current().ajax().addCallbackParam("ymd", jObject);
	}
	}
	public void handleMonthSelect(SelectEvent<LocalDate> event) {
	    //Date date1 = (Date) event.getObject();
	    //Add facesmessage
	    LocalDate date1=event.getObject();
	    
	    //System.err.println("month dat: "+date1);
	    List<BordereauComplement> liBorComplement=bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);    
	    monthChangeDaysChange(liBorComplement, date1);
	    
	}
	
	public void handleDateSelect(SelectEvent<LocalDate> event) {
	    //Date date2 = (Date) event.getObject();
	    //Add facesmessage
	    LocalDate d= event.getObject();
	    
	   // System.err.println("date select day dat: "+d);  //date2);
	    //LocalDate d=convertDateTolocalDate(date2);
	  //  System.err.println("edit complement session: "+sessionMb.getId_organisme());
	    liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(d, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
	  //  System.err.println("edit handleDateSelect : "+liBordereauComplement.size());
	    
	    Set<FormulesComplement> liFc = new HashSet<FormulesComplement>();
	   
	    	
	    	for (BordereauComplement bc : liBordereauComplement) {
        		//***Set<FormulesComplement> liFc = new HashSet<FormulesComplement>();
        		liFc = bc.getFormulesc();
        		//System.err.println("li formule before remove: "+liFc.size());
				liFc.removeIf(fc -> fc.getImage().equalsIgnoreCase("b") || fc.getImage().equalsIgnoreCase("r") || fc.getImage().equalsIgnoreCase("p"));
				//System.err.println("li formule after remove: "+liFc.size());
        	}
	   
	    
	    JSONArray jdays=new JSONArray(liDays1);
		PrimeFaces.current().ajax().addCallbackParam("days", jdays);
		/*
		 * Gson gson=new Gson(); System.err.println("after new gson"); String data =
		 * gson.toJson(monthsName); System.err.println("data: "+data); //JsonArray
		 * json=new JsonParser().parse(data).getAsJsonArray();
		 */		
		
		JSONArray json=new JSONArray(monthsName);
		PrimeFaces.current().ajax().addCallbackParam("mon", json);
	    
	   // monthChangeDaysChange(liBordereauComplement, date2);
	    
	}
	
	public void monthChangeDaysChange(List<BordereauComplement> bord, LocalDate datSelect) { //dat) {
		
		Locale local	=FacesContext.getCurrentInstance().getViewRoot().getLocale();
		System.err.println("loca from context: "+local);
		
		//System.err.println("local: "+sessionMb.getLoca());
		//System.err.println("local default: "+Locale.getDefault());
		
		//System.err.println("handle date envoi : "+datSelect);
		
		//firstDate=d1;
		
		//	date=format2.parse(d1);
			 datel=datSelect;
			 firstDatel=datSelect;
			//System.err.println("handle date format 2: "+date);
	
		//System.err.println("new date: "+date);
		//date=format2.format(dstr);
		
		//LocalDate datSelect=convertDateTolocalDate(dat);
		
		//LocalDate		ldt1= LocalDate.parse(bordereauComplement.getDatevaleur(), fomatter);
		liDays1=new ArrayList<>();
		 year=datSelect.getYear();
		 month=datSelect.getMonth().getDisplayName(TextStyle.FULL,local); // change 7/6/21 SHORT, local);
		 day=datSelect.getDayOfMonth();
		 
		 //liDays1.add(day);  // change 7/6/21
		
		String months=null,m=null;
		
		int days=0,d=0,y=0;
		LocalDate	ldt=null;
		
		//System.err.println("bord size befor: "+bord.size());
		bord.removeIf(bor -> !(bor.getDatevaleur().getMonth().getDisplayName(TextStyle.FULL, local).equalsIgnoreCase(month)
                &&(bor.getDatevaleur().getYear()==year))); // &&
		//System.err.println("bord size after: "+bord.size());
		
		
		
		for(BordereauComplement bc: bord){      // change 7/6/21 liBordereauComplement) {
			
			
			monthsName=new ArrayList<>();
			//yearMonthDayMap = new HashedMap<>();
			liDays=new ArrayList<>();
			
			
			//ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
			ldt=bc.getDatevaleur();
			days=ldt.getDayOfMonth();
			//firstDate=convertToDateViaSqlTimes(ldt);
			
			 y=ldt.getYear();
			 m=ldt.getMonth().getDisplayName(TextStyle.FULL,local); // change 7/6/21 SHORT, local);
			 d=ldt.getDayOfMonth();
			 //Date f=convertToDateViaSqlTimes(ldt); 
			if(year==y && month.equalsIgnoreCase(m)) {
				if(liDays1==null || !(liDays1.contains(d))) {
					liDays1.add(d);
				}
			}
			
			 if(months==null || !(months.equalsIgnoreCase(ldt.getMonth().getDisplayName(TextStyle.FULL,local)))) { // change 7/6/21 SHORT, local)))) {
				 months=ldt.getMonth().getDisplayName(TextStyle.FULL,local); // change 7/6/21 SHORT, local);SHORT, local);
				 //monthsName.add(months);
				 //System.err.println("month: "+months);
			 }
			 
	     }
		
		//System.err.println("mnth list : "+monthsName.size());
		
		JSONArray jdays=new JSONArray(liDays1);
		PrimeFaces.current().ajax().addCallbackParam("days", jdays);
		/*
		 * Gson gson=new Gson(); System.err.println("after new gson"); String data =
		 * gson.toJson(monthsName); System.err.println("data: "+data); //JsonArray
		 * json=new JsonParser().parse(data).getAsJsonArray();
		 */		
		JSONArray json=new JSONArray(monthsName);
		PrimeFaces.current().ajax().addCallbackParam("mon", json);
		 // JSONArray jYearMonth=new JSONArray(yearMonthDayMap);
		  
		//System.err.println("json arra: "+json.length());
		PrimeFaces.current().ajax().addCallbackParam("month", months);
		//System.err.println("1 add calba");
		
		//PrimeFaces.current().ajax().addCallbackParam("json1", json);
		//System.err.println("last call");
		
		
	}
	
	public LocalDate convertDateTolocalDate(Date d) {
		return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
	}
	
	public Date convertToDateViaSqlTimes(LocalDate dateToConvert) {
	    return java.sql.Date.valueOf(dateToConvert);
	}
	
	public void onCellEdit(CellEditEvent event) {
		Object oldVal=event.getOldValue();
		Object newVal=event.getNewValue();
	
		//System.out.println("row: + "+oldVal+ " : new: "+newVal);
		
	System.out.println("row 1:   rowIndex : "+event.getRowIndex()+"  column client id : "+event.getColumn().getClientId()+"    col select mode :"+
		event.getColumn().getSelectionMode()+"  field: "+event.getColumn().getField()+"  rendred: "+event.getColumn().isRendered()+
		"  col: "+event.getColumn()+" source: "+event.getSource()+"  component id: "
		+event.getComponent().getId()+" colo celleditor: "+event.getColumn().getCellEditor()+" header text: "+
		event.getColumn().getHeaderText()+" colum key: "+event.getColumn().getColumnKey());
		
		DataTable dt=(DataTable)event.getSource();
		FormulesComplement f =(FormulesComplement)dt.getRowData();
		//dt.findColumn(event.getColumn().getClientId()).
		Long fId=f.getFormulesId();
		Optional<FormulesComplement> formuleSe=fComplementService.getFormuleByID(fId);
		if(formuleSe.isPresent()) {
			formuleSelected=formuleSe.get();
			String v=event.getColumn().getHeaderText()+"()";
			//System.err.println("v: "+v);
			//System.err.println("selectde: "+formuleSelected.getRubrique());
			fComplementService.saveFormuleComplement(formuleSelected);
		}
		
		
	}

	
	  public void onRowEditInit(RowEditEvent<FormulesComplement> ev) { 
		  System.out.println("init edit");
	  FormulesComplement f2=(FormulesComplement) ev.getObject();
	 //int j=0;
	  Optional<FormulesComplement> fbd=fComplementService.getFormuleByID(f2.getFormulesId());
	  if(fbd.isPresent()) {
		  //System.err.println("f bd present");
		// FormulesComplement fc= fbd.get();
		 
	  }
	 if(FacesContext.getCurrentInstance().getExternalContext().getSessionMap().containsKey("formule")) {
		 //System.err.println("init contzin");
	 }
	  
	  FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("formule", f2);
       
	 
	  }
	 
	
	public void  onRowEdit(RowEditEvent<FormulesComplement> ev) {
		System.out.println("  component id: "
				+ev.getComponent().getId());
		String messageError=null;
		
		String change="o";		
				//DataTable dt=(DataTable)event.getSource();
				//FormulesComplement f =(FormulesComplement)dt.getRowData();
		
		
		
		//formuleSelected
	FormulesComplement f=(FormulesComplement) ev.getObject();
	
	
	Optional<FormulesComplement> fbd1=fComplementService.getFormuleByID(f.getFormulesId());
	  if(fbd1.isPresent()) {
		  System.err.println("f bd present");
		 formuleSelected = fbd1.get();
		  
	  }	
	
	FormulesComplement f1=(FormulesComplement) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("formule");
	
		
		//System.err.println("f designa pay: "+f.getDesignationpays()+" f : "+f.getDesignationpaysColor());
		
	//System.err.println("selec: "+formuleSelected.getDesignationpays());
		 
	
	//  change 2/11/21  BordereauComplement bc= formuleSelected.getBordereau();
	
			/*
			 * if(formuleSelected.getCodeoperateur().compareTo(f.getCodeoperateur()) !=0) {
			 * System.err.println("code operateur chang");
			 * formuleSelected.setCodeoperateur(f.getCodeoperateur());
			 * formuleSelected.setCodeoperateurColor("purple1");
			 * formuleSelected.setCodeoperateurC(false); } else
			 * if(formuleSelected.getCodeoperateur().compareTo(f.getCodeoperateur()) ==0) {
			 * System.err.println("code operateur chang not");
			 * formuleSelected.setCodeoperateurC(false); }
			 */
			/*
			 * if(formuleSelected.getCodepays()!=f.getCodepays()) {
			 * 
			 * formuleSelected.setCodepays(f.getCodepays());
			 * 
			 * formuleSelected.setCodepaysColor("purple1");
			 * formuleSelected.setCodepaysC(false); codePays.setStyleClass("purple1");
			 * 
			 * //PrimeFaces.current().ajax().addCallbackParam("", jMontObject); }else
			 * if(formuleSelected.getCodepays()==f.getCodepays()) {
			 * System.err.println("code pay chang not");
			 * formuleSelected.setCodepaysC(false); }
			 */
			/*
			 * if(formuleSelected.getContrevaleurf().compareTo(f.getContrevaleurf())!=0) {
			 * formuleSelected.setContrevaleurf(f.getContrevaleurf());
			 * formuleSelected.setContrevaleurfColor("purple1");
			 * formuleSelected.setContrevaleurfC(false); }else
			 * if(formuleSelected.getContrevaleurf().compareTo(f.getContrevaleurf())==0) {
			 * formuleSelected.setContrevaleurfC(false); }
			 * if(formuleSelected.getCoursf().compareTo(f.getCoursf())!=0) {
			 * formuleSelected.setCoursf(f.getCoursf());
			 * formuleSelected.setCoursfColor("purple1"); formuleSelected.setCoursfC(false);
			 * }else if(formuleSelected.getCoursf().compareTo(f.getCoursf())==0) {
			 * formuleSelected.setCoursfC(false); }
			 */
		  
		 String oldPay=formuleSelected.getDesignationpays();
		 System.err.println("old pay: "+oldPay);
		 
		 int oldCodePay=formuleSelected.getCodepays();
		 System.err.println("old code pay: "+oldCodePay);
		 System.err.println("ds edit formul select des pay: "+formuleSelected.getDesignationpays()+" desp colo: "+formuleSelected.getDesignationpaysColor());
		 System.err.println("des pay bp: "+formuleSelected.getDesignationPayBP()+" des pay bp color: "+formuleSelected.getDesignationPayBPColor());
		 System.err.println("des pay bp f: "+f.getDesignationPayBP()+" des pay bp color f: "+f.getDesignationPayBPColor());
		 
		 if(!(formuleSelected.getCodeoperateur().equals(f.getCodeoperateur()))) {
			 System.err.println("code operateur changed ");
			 if (isValideTypeOperateur(f.getOperateur(), f.getCodeoperateur().trim(),
						mapTypOP).equalsIgnoreCase("true")) {
					System.err.println("validate operateur et code operateur sync");
					formuleSelected.setCodeoperateur(f.getCodeoperateur());
					formuleSelected.setCodeoperateurColor("purple1");
					formuleSelected.setCodeoperateurC(false);
					
					f.setCodeoperateur(f.getCodeoperateur());
					f.setCodeoperateurColor("purple1");
					f.setCodeoperateurC(false);
					
					if(!(change.equalsIgnoreCase("n"))) {  
						  change="o";
					  }
				} else {
					System.err.println("validate operateur et code operateur error");
					f.setCodeoperateur(formuleSelected.getCodeoperateur());
						messageError="le code operateur ne correspand pas à l'operateur";
					
				}
		 }else {
			 
			 System.err.println("code operateur non modifier");
			 if(formuleSelected.getCodeoperateurColor().equalsIgnoreCase("purple1") || formuleSelected.getCodeoperateurColor().equalsIgnoreCase("vide")) {
				 System.err.println("code operateur non modifier mais color purple or vide");
			 }else {
				 System.err.println("code operateur non modifier et different de purple or vide --- change n");
				 change="n";
			 }
		 }
		 
		 if(!(formuleSelected.getDesignationoperateur().equals(f. getDesignationoperateur()))) {
			  System.err.println("des operateur changed not equal");
			  formuleSelected.setDesignationoperateur(f.getDesignationoperateur());
			  formuleSelected.setDesignationoperateurColor("purple1");
			  formuleSelected.setDesignationoperateurC(false);
			  
			  //formuleSelected.setDesignationoperateur(f.getDesignationoperateur());
			  f.setDesignationoperateurColor("purple1");  //  added 21/11/21
			  f.setDesignationoperateurC(false);
			  
				/*
				 * String desOperateurID= desOperateur.getClientId();
				 * PrimeFaces.current().ajax().addCallbackParam("desOperateur", desOperateurID);
				 */
			  
			  if(!(change.equalsIgnoreCase("n"))) {  // change 8/6/21
				  change="o";
			  }
			  //change="o";
		  }else if(formuleSelected.getDesignationoperateur().equals(f. getDesignationoperateur())) {
			  System.err.println("des operateur not changed equal");
			  if(formuleSelected.getDesignationoperateurColor().equalsIgnoreCase("purple1") || 
					  formuleSelected.getDesignationoperateurColor().equalsIgnoreCase("vide")) {
				  System.err.println("des operateur not changed vide or purple : "+formuleSelected.getDesignationoperateurColor());
				  if(formuleSelected.getDesignationoperateurColor().equalsIgnoreCase("purple1")) {
					  System.err.println("des operateur not changed  purple");
					
						/*
						 * String desOperateurID= desOperateur.getClientId();
						 * PrimeFaces.current().ajax().addCallbackParam("desOperateur", desOperateurID);
						 */  
				  }
					/*     change 8/6/21  night
					 * if(!(change.equalsIgnoreCase("n"))) { change="o"; }
					 */
				  
				  //String desOperateurID= desOperateur.getClientId();                change 8/6/21
				  //PrimeFaces.current().ajax().addCallbackParam("desOperateur", desOperateurID);   // change 8/6/21
			  }else {
				  System.err.println("des operateur not changed equal red");
				  change="n";
			  }
			  
			  // change 8/6/21  night     formuleSelected.setDesignationoperateurC(false); 
			  
			        /*   verifier la class  enlever car le binding garde la valeur initial du bean car c'est de type view --> si le 1er chargement
			         * 
			         *  seffectue avec red1 il val le garder meme si ds la bd c purple1*/
					/*
					 * String cl=desOperateur.getStyleClass();
					 * System.err.println("cl des operateur: "+cl); String
					 * clBP=desOperateurBP.getStyleClass();
					 * System.err.println("cl des operateur BP: "+clBP); if(cl.equals("red1") &&
					 * clBP.equals("green1")) { change="n"; }
					 */
		  }
		
		  if(!(formuleSelected.getDesignationpays().equals(f.getDesignationpays()))) {
				System.err.println("des pay changed old: "+oldPay+"  last bd formule select : "+formuleSelected.getDesignationpays()
				+" last f: "+f.getDesignationpays());  
			    
				  
			  formuleSelected.setDesignationpays(f.getDesignationpays());
				  formuleSelected.setDesignationpaysColor("purple1");
				  formuleSelected.setDesignationpaysC(false); // changed 21/11/21 formuleSelected.setDesignationpaysC(false);
				  
				  f.setDesignationpays(f.getDesignationpays()); // added 21/11/21
				  f.setDesignationpaysColor("purple1");
				  f.setDesignationpaysC(false);
				  
					/*
					 * String codPaysID=codePays.getClientId();
					 * System.err.println("code pay id: "+codPaysID); String desPaysID=
					 * desPays.getClientId();
					 */
				  
				//****  EscapeUtils.forJavaScript("document.getElementById('" + desPaysID + "').classList.add('purple1')");
				 // String ii="document.getElementById(" + desPaysID +").classList.add('purple1');";
					/*
					 * PrimeFaces.current().executeScript( "document.getElementById('" + desPaysID +
					 * "').classList.add('purple1')");
					 */
				  
				 
				  //PrimeFaces.current().ajax().addCallbackParam("codpaysid", codPaysID);
				  
				  mapPays = liPays.stream().collect(Collectors.toMap(Pay::getPays, Pay::getIso_numerique));
				  String codePaysNew=mapPays.get(f.getDesignationpays());
				  System.err.println("code pay new: "+codePaysNew);
				  
				  formuleSelected.setCodepays(Integer.valueOf(codePaysNew));
				  formuleSelected.setCodepaysColor("purple1");
				  formuleSelected.setCodepaysC(false); // changed 21/11/21  formuleSelected.setCodepaysC(false);
				  
				  f.setCodepays(Integer.valueOf(codePaysNew));
				  f.setCodepaysColor("purple1");
				  f.setCodepaysC(false);
				  
					/*
					 * PrimeFaces.current().ajax().addCallbackParam("codpaysid", codPaysID);
					 * PrimeFaces.current().ajax().addCallbackParam("codpays", codePaysNew);
					 * PrimeFaces.current().ajax().addCallbackParam("despays", desPaysID);
					 */
				  if(!(change.equalsIgnoreCase("n"))) {
					  change="o";
				  }
				  //change="o";  chang 8/6/21
		  }else if(formuleSelected.getDesignationpays().equals(f.getDesignationpays())) {
			  if(formuleSelected.getDesignationpaysColor().equalsIgnoreCase("purple1") || 
					  formuleSelected.getDesignationpaysColor().equalsIgnoreCase("vide")) {
				  
				  if(formuleSelected.getDesignationpaysColor().equalsIgnoreCase("purple1")) {
					System.err.println("des pay not changed purple");
					
					
					/*
					 * String codPaysID=codePays.getClientId();
					 * System.err.println("code pay id: "+codPaysID); String desPaysID=
					 * desPays.getClientId(); System.err.println("des pay id: "+desPaysID);
					 * //desPaysID=desPaysID+"span"; System.err.println("des pay id: "+desPaysID);
					 * PrimeFaces.current().ajax().addCallbackParam("despays", desPaysID);
					 * PrimeFaces.current().ajax().addCallbackParam("codpaysid", codPaysID);
					 */
					   
					  String desPaysNew=f.getDesignationpays(); // change 8/6/21
					  System.err.println("des pay new: "+desPaysNew);
					  // night     PrimeFaces.current().ajax().addCallbackParam("despaysnew", desPaysNew); //change 8/6/21
						 
						                           
						  
						   
						  mapPays  = liPays.stream().collect(Collectors.toMap(Pay::getPays,
						  Pay::getIso_numerique));
												  
						  String codePaysNew=mapPays.get(f.getDesignationpays());
						  System.err.println("code pay new: "+codePaysNew);
						  
						 // PrimeFaces.current().ajax().addCallbackParam("codpays", codePaysNew);
						 
						  if(!(change.equalsIgnoreCase("n"))) {
							  change="o";
						  }  
				  }
				  
				  
			  }else {
				  System.err.println("des pay not changed red");
				  
				  change="n";
				  System.err.println("chang des pay not changed red: "+change);
			  }
			  
			  //  change 8/6/21   formuleSelected.setDesignationpaysC(false);  
			 
			  
			  /*   verifier la class  */
				/*
				 * String cl=desPays.getStyleClass(); System.err.println("cl des pay: "+cl);
				 * String clBP=desPaysBP.getStyleClass();
				 * System.err.println("cl des pay BP: "+clBP); if(cl.equals("red1") &&
				 * clBP.equals("green1")) { change="n"; }
				 */
		  }
		  
			
			/*
			 * if(formuleSelected.getFormule()!=f.getFormule()) {
			 * formuleSelected.setFormule(f.getFormule());
			 * formuleSelected.setFormuleColor("purple1");
			 * formuleSelected.setFormuleC(false); }else
			 * if(formuleSelected.getFormule()==f.getFormule()) {
			 * formuleSelected.setFormuleC(false); }
			 */
			 
			  if(formuleSelected.getOperateur()!=f.getOperateur()) {
					System.err.println("operateur changed");  
				    			
					if (isValideTypeOperateur(f.getOperateur(), f.getCodeoperateur().trim(),
							mapTypOP).equalsIgnoreCase("true")) {
						System.err.println("validate operateur et code operateur sync");
						formuleSelected.setOperateur(f.getOperateur());
						formuleSelected.setOperateurColor("purple1");
						formuleSelected.setOperateurC(false);
						
						f.setOperateur(f.getOperateur());
						f.setOperateurColor("purple1");
						f.setOperateurC(false);
						
						if(!(change.equalsIgnoreCase("n"))) {  
							  change="o";
						  }
							/*
							 * String operateurID= op.getClientId();
							 * PrimeFaces.current().ajax().addCallbackParam("op", operateurID);
							 * 
							 * String operateurBID= opB.getClientId();
							 * System.err.println("opb: "+operateurBID);
							 * PrimeFaces.current().ajax().addCallbackParam("opB", operateurBID);
							 */
						  
					} else {
						f.setOperateur(formuleSelected.getOperateur());
						System.err.println("validate operateur et code operateur error");
						if(messageError==null) {
							messageError="l'opérateur ne correspand pas au code opérateur";
						}else {
							messageError=messageError+" || l'opérateur ne correspand pas au code opérateur";
						}
					}
					
					
					  
					  
					  
			  
			  }else if(formuleSelected.getOperateur()==f.getOperateur()) {
				  if(formuleSelected.getOperateurColor()!=null &&  (formuleSelected.getOperateurColor().equalsIgnoreCase("purple1") || 
						  formuleSelected.getOperateurColor().equalsIgnoreCase("vide"))) {
			    	  System.err.println("op equal and vide or purple");
					  if(formuleSelected.getOperateurColor().equalsIgnoreCase("purple1")) {
						  
							/*
							 * String operateurID= op.getClientId(); System.err.println("op eq and purple");
							 * PrimeFaces.current().ajax().addCallbackParam("op", operateurID);
							 * 
							 * String operateurBID= opB.getClientId();
							 * System.err.println("opb: "+operateurBID);
							 * PrimeFaces.current().ajax().addCallbackParam("opB", operateurBID);
							 */
							/*   change 8/6/21 
							 * if(!(change.equalsIgnoreCase("n"))) { change="o"; }
							 */
					  }
			    	  
			    	  
			      }else {
			    	  System.err.println("op equal not changed and red");
			    	  change="n";
			      }
				  // chang 8/6/21   formuleSelected.setOperateurC(false); 
				  
				  /*   verifier la class*/
					/*
					 * String cl=op.getStyleClass(); System.err.println("cl operateur: "+cl);
					 * 
					 * if(cl.equals("red1") ) { change="n"; }
					 */
			  }
			  
			  System.err.println("rub f: "+f.getRubrique());
			  System.err.println("rub formule select: "+formuleSelected.getRubrique());
			  if(!(formuleSelected.getRubrique().equals(f.getRubrique()))) {
				  System.err.println("rub changed verfifier tarif douanier: "+tarif_douanier);
				  
				  if (isValideTarifDouanier(f.getTarifdouanier().trim(), f.getRubrique().trim())) {
						System.err.println("tarif douanier et rubrique sont synchro");
						
						formuleSelected.setRubrique(f.getRubrique());
						  formuleSelected.setRubriqColor("purple1");
						  formuleSelected.setRubriqueC(false);  // changed 21/11/21 formuleSelected.setRubriqueC(false); 
						  
						  f.setRubriqColor("purple1");
						  f.setRubriqueC(false);  // changed 21/11/21  
						  
						  
							/*
							 * String rubricID= rub.getClientId();
							 * PrimeFaces.current().ajax().addCallbackParam("rub", rubricID);
							 * 
							 * String rubricBID= rubB.getClientId();
							 * System.err.println("rub b: "+rubricBID);
							 * PrimeFaces.current().ajax().addCallbackParam("rubB", rubricBID);
							 */
						  
						  
						  if(!(change.equalsIgnoreCase("n"))) { change="o"; }
						  
					} else {
						System.err.println("tarif douanier et rubrique non synchro");
						f.setRubrique(formuleSelected.getRubrique());
						if(messageError==null) {
							messageError="la nouvelle rubrique ne correspond pas au tarif douanier";
						}else {
							messageError=messageError+" || la nouvelle rubrique ne correspond pas au tarif douanier";
						}
					}
				  
				  // change matin change="o";
			  }else if(formuleSelected.getRubrique().equals(f.getRubrique())) {
			      if(formuleSelected.getRubriqColor()!=null && (formuleSelected.getRubriqColor().equalsIgnoreCase("purple1")
			    		  || formuleSelected.getRubriqColor().equalsIgnoreCase("vide"))) {
			    	  System.err.println("rub not changed red or purple");
			    	  if(formuleSelected.getRubriqColor().equalsIgnoreCase("purple1")) {
			    		System.err.println("rub not changed purple"); 
			    		
						/*
						 * String rubricID= rub.getClientId(); System.err.println("rub eq");
						 * PrimeFaces.current().ajax().addCallbackParam("rub", rubricID);
						 * 
						 * String rubricBID= rubB.getClientId();
						 * System.err.println("rub b: "+rubricBID);
						 * PrimeFaces.current().ajax().addCallbackParam("rubB", rubricBID);
						 */	
			    		/*    chang 8/6/21  night
							 * if(!(change.equalsIgnoreCase("n"))) { change="o"; }
							 */
			    	  }
			    	  
			      }else {
			    	  System.err.println("rub not changed red");
			    	  change="n";
			      }
			    	  
				  //  change 8/6/21 night  formuleSelected.setRubriqueC(false);
				  
				  /*   verifier la class*/
					/*
					 * String cl=rub.getStyleClass(); System.err.println("cl rub: "+cl);
					 * 
					 * if(cl.equals("red1")) { change="n"; }
					 */
			      
			      
			  }
			  
			  if(!(formuleSelected.getDesignationoperation().equals(f.getDesignationoperation()))) {
				  System.err.println("des operation changed not equal");
				  formuleSelected.setDesignationoperation(f.getDesignationoperation());
				  formuleSelected.setDesignationoperationColor("purple1");
				  formuleSelected.setDesignationoperationC(false);   // changed  21/11/21  formuleSelected.setDesignationoperationC(false); 
				  
				  f.setDesignationoperationColor("purple1");
				  f.setDesignationoperationC(false);   // changed  21/11/21  
				  
					/*
					 * String operationID=desOperation.getClientId();
					 * System.err.println("desp operation: "+operationID);
					 * 
					 * String operationBID=desOperationB.getClientId();
					 * System.err.println("des operation b id: "+operationBID);
					 * PrimeFaces.current().ajax().addCallbackParam("operation", operationID);
					 * PrimeFaces.current().ajax().addCallbackParam("operationbid", operationBID);
					 * //PrimeFaces.current().ajax().addCallbackParam("operationW",
					 * desOperationB.getWidgetVar());
					 */
				  
				  // System.err.println("des operation b id get widget: "+desOperationB.getWidgetVar());
				//****  EscapeUtils.forJavaScript("document.getElementById('" + desPaysID + "').classList.add('purple1')");
				  //String ii="document.getElementById(" + desPaysID +").classList.add('purple1');";
					/*
					 * PrimeFaces.current().executeScript( "document.getElementById('" + desPaysID +
					 * "').classList.add('purple1')");
					 */
				  
				  if(!(change.equalsIgnoreCase("n"))) {  // change 8/6/21
					  change="o";
				  }
				  //change="o";
			  }else if(formuleSelected.getDesignationoperation().equals(f.getDesignationoperation())) {
				  System.err.println("des operation not changed  equal");     
				  if(formuleSelected.getDesignationoperationColor()!=null && (formuleSelected.getDesignationoperationColor().equalsIgnoreCase("purple1")
				    		   || formuleSelected.getDesignationoperationColor().equalsIgnoreCase("vide"))) {
				    	   
					  System.err.println("des operation not changed  equal vide or purple");  
					 if(formuleSelected.getDesignationoperationColor().equalsIgnoreCase("purple1")) {
						 System.err.println("des operation not changed  equal purple");
						 
							/*
							 * String operationID=desOperation.getClientId();
							 * System.err.println("des operation eq: "+operationID);
							 * PrimeFaces.current().ajax().addCallbackParam("operation", operationID);
							 * 
							 * String operationBID=desOperationB.getClientId();
							 * System.err.println("des operation b id: "+operationBID);
							 * PrimeFaces.current().ajax().addCallbackParam("operationbid", operationBID);
							 */
						 
						  //System.err.println("des operation b id get widget: "+desOperationB.getWidgetVar());
						  //PrimeFaces.current().ajax().addCallbackParam("operationW", desOperationB.getWidgetVar());
						  /*  also 8/6/21
							 * if(!(change.equalsIgnoreCase("n"))) { change="o"; }
							 */
					 }
					  
				       }else {
				    	   System.err.println("des operation not changed  equal normalement red: "+formuleSelected.getDesignationoperationColor());  
				    	   change="n";
				       }
					  
					  // chang 8/6/21 night  formuleSelected.setDesignationoperationC(false); 
					  
					  /*   verifier la class*/
						/*
						 * String cl=desOperation.getStyleClass();
						 * System.err.println("cl des operation: "+cl);
						 * 
						 * if(cl.equals("red1")) { change="n"; }
						 */
				  }
			  
			  if(!(formuleSelected.getDesignationdob().equals(f.getDesignationdob()))) {
				  System.err.println("des dob changed not equal");
				  formuleSelected.setDesignationdob(f.getDesignationdob());
				  formuleSelected.setDesignationdobColor("purple1");
				  formuleSelected.setDesignationdobC(false);   //  changed 21/11/21  formuleSelected.setDesignationdobC(false); 
				  
				  f.setDesignationdobColor("purple1");
				  f.setDesignationdobC(false);   //  changed 21/11/21   
				  
					/*
					 * String dobID=dob.getClientId(); System.err.println("dob id: "+dobID);
					 * 
					 * String dobBID=dobB.getClientId(); System.err.println("dob bid: "+dobBID);
					 * PrimeFaces.current().ajax().addCallbackParam("dobB", dobBID);
					 * PrimeFaces.current().ajax().addCallbackParam("dob", dobID);
					 */
				//****  EscapeUtils.forJavaScript("document.getElementById('" + desPaysID + "').classList.add('purple1')");
				  //String ii="document.getElementById(" + desPaysID +").classList.add('purple1');";
					/*
					 * PrimeFaces.current().executeScript( "document.getElementById('" + desPaysID +
					 * "').classList.add('purple1')");
					 */
				  
				  
						  if(!(change.equalsIgnoreCase("n"))) { // change 8/6/21
							  change="o";
						  }
						   // change="o";
				  }else if(formuleSelected.getDesignationdob().equals(f.getDesignationdob())) {
				    if(formuleSelected.getDesignationdobColor()!=null && (formuleSelected.getDesignationdobColor().equalsIgnoreCase("purple1") 
				    		|| formuleSelected.getDesignationdobColor().equalsIgnoreCase("vide"))) {
				    	System.err.println("des dob not changed  equal vide or purple");
				    	
				    	if(formuleSelected.getDesignationdobColor().equalsIgnoreCase("purple1") ) {
				    		System.err.println("des dob not changed  equal purple");
				    		
							/*
							 * String dobID=dob.getClientId(); System.err.println("dob id eq: "+dobID);
							 * PrimeFaces.current().ajax().addCallbackParam("dob", dobID);
							 * 
							 * // changed 8/6/21 night
							 * PrimeFaces.current().ajax().addCallbackParam("dobNot", "n");
							 * 
							 * String dobBID=dobB.getClientId(); System.err.println("dob bid: "+dobBID);
							 * PrimeFaces.current().ajax().addCallbackParam("dobB", dobBID);
							 */  
							  if(!(change.equalsIgnoreCase("n"))) {
								  change="o";
							  }
				    	}
				    	
				    }else {
				    	System.err.println("des dob not changed  equal red");
				    	change="n";
				    	
				    }
					  //  chang 8/6/21 night   formuleSelected.setDesignationdobC(false); 
					  
					  /*   verifier la class*/
						/*
						 * String cl=dob.getStyleClass(); System.err.println("cl dob: "+cl);
						 * 
						 * if(cl.equals("red1") ) { change="n"; }
						 */
				  }
			  
			System.err.println("last chang: "+change);  
			
			
			
			  switch (change) {
					case "o":
						if(formuleSelected.getImage().equalsIgnoreCase("o")) {
							  System.err.println("case o image o");
							formuleSelected.setColor("purple"); formuleSelected.setImage("p");
							  String u=imageF.getUrl();
							  System.err.println("u: "+u);
							String imm=  imageF.getClientId();
							String imm1=imageF.getClientId(FacesContext.getCurrentInstance());
							System.err.println("imm: "+imm);
							System.err.println("imm1: "+imm1);
							PrimeFaces.current().ajax().addCallbackParam("imageF", imm);
							
							
							try {
								FormulesComplement fc=	fComplementService.saveFormuleComplement(formuleSelected);
								if(fc==null) {
									System.err.println("fc  null");
								}else {
									System.err.println("fc formule complement  saved");
									
									FacesContext.getCurrentInstance().addMessage("msgs",
											new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
													" La formule est validée"));
									
									/*       added 21/11/21      */
									Long idF=fc.getFormulesId();
									System.err.println("idF: "+idF);
									if(!(liBordereauComplement.isEmpty())) {
										
										
										  for(BordereauComplement bc1: liBordereauComplement) {
											Set<FormulesComplement> liF=bc1.getFormulesc();
											System.err.println("lif formule after edit size: "+liF.size());
											liF.removeIf(fc1->fc1.getFormulesId().compareTo(idF) == 0 );
											System.err.println("lif formule after edit equal size: "+liF.size());
											
										}
									}
								  
								}
							} catch (Exception e) {
								// TODO: handle exception
								System.err.println("formule selected error save");
								FacesContext.getCurrentInstance().addMessage("msgs",
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
												" the Formula was not corrected"));
							}
							
							/*
							 * PrimeFaces.current().executeScript(
							 * "document.getElementById('"+imm+"').src= /resources/images/fileUpload/p.png;"
							 * );
							 */
							  //***imageF.setValue("/resources/images/fileUpload/p.png");
								 //***imageF.setUrl("/resources/images/fileUpload/p.png");
								  //PrimeFaces.current().ajax().addCallbackParam("", jMontObject);
							
								  }else if(formuleSelected.getImage().equalsIgnoreCase("p")) {
											  System.err.println("case o image p");
									//***formuleSelected.setColor("purple"); formuleSelected.setImage("p");
									  String u=imageF.getUrl();
									  System.err.println("u: "+u);
									String imm=  imageF.getClientId();
									String imm1=imageF.getClientId(FacesContext.getCurrentInstance());
									System.err.println("imm: "+imm);
									System.err.println("imm1: "+imm1);
									PrimeFaces.current().ajax().addCallbackParam("imageF", imm);
							
								  }
						
						 /*  verifier que le bordereau aussi est validé*/
						BordereauComplement bc= formuleSelected.getBordereau();
						
						String op="purple";
						  Set<FormulesComplement> fo=bc.getFormulesc();
						  for(FormulesComplement ff:fo) {
							  System.err.println("ff id: "+ff.getFormulesId()+"ff color: "+ff.getColor()+"ff image: "+ff.getImage());
							  if(ff.getImage().equalsIgnoreCase("o")) {
								  op="orange";
							  }
						  }
						  System.err.println("op: "+op);
						  if(op.equalsIgnoreCase("purple")) {
							  bc.setColor("purple"); bc.setImage("p"); 
							  bc.setDateBank(LocalDate.now());
							  
							  String u=imageB.getUrl();
							  System.err.println("im border: "+u);
							String immB=  imageB.getClientId();
							String immB1=imageB.getClientId(FacesContext.getCurrentInstance());
							System.err.println("imm: "+immB);
							System.err.println("imm1: "+immB1);
							PrimeFaces.current().ajax().addCallbackParam("imageB", immB);
							
						  /* save entire bordereau */
							
							try {
								  //****tUpComplement.saveTableComplement(tc);
								BordereauComplement bcSaved=  bordereauComplementService.saveBordereauComplement(bc);
								  FacesContext.getCurrentInstance().addMessage("msgs",
											new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
													" Le Bordereau est validé"));
								  
								  
									if(FacesContext.getCurrentInstance().getExternalContext().getSessionMap().containsValue("formule")) {
										System.err.println("contain");
										FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("formule");
									}
									
									
									/*       added 21/11/21      */
									Long idB=bcSaved.getBordereauId();
									System.err.println("idB: "+idB);
									if(!(liBordereauComplement.isEmpty())) {
										
										
										  //for(BordereauComplement bc1: liBordereauComplement) {  // remove 21/11/21 to void   java.util.ConcurrentModificationException
											
											System.err.println("lif bordereau after edit size: "+liBordereauComplement.size());
											liBordereauComplement.removeIf(fc1->fc1.getBordereauId().compareTo(idB) == 0 );
											System.err.println("lif bordereau after edit equal size: "+liBordereauComplement.size());
											
										//}
									}
									
							  
							  } catch (Exception e) {
								// TODO: handle exception
								  
								  e.printStackTrace();
								  FacesContext.getCurrentInstance().addMessage("msgs",
											new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
													" Le bordereau n'a pas été validé "));
								 
							}
						  
						  }
							/*
							 * TableUploadComplement tc=bc.getTableUploadC(); tc.setColor("purple");
							 * tc.setImage("p"); tc.setEtatUpload("purple");
							 * tc.setEditedBy(sessionMb.getCurrentUser());
							 */
						  
						  
						
						
						break;
		
					case "n":
						FormulesComplement fc=	fComplementService.saveFormuleComplement(formuleSelected);
						if(fc==null) {
							System.err.println("fc  null");
						}else {
							System.err.println("fc  saved edit");
							
							
						  
							if(messageError!=null) {
								System.err.println("message Error contains errors auccune donné enregisterer");
								messageError="les changements ont été effectués mais la formule n'est pas totalement validée || "+messageError;
								FacesContext.getCurrentInstance().addMessage("msgs",
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
												messageError));
							}else {
								System.err.println("message eror null");
								FacesContext.getCurrentInstance().addMessage("msgs",
										new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissemnt",
												" les changements ont été effectués mais la formule n'est pas totalement validée"));
							}
						}
						break;
						
					default:
						break;
					}
			 
		  
			//    }  /*  end test messageError */
		  
		 //*** formuleSelected.setColor("purple"); formuleSelected.setImage("p");
		  
		 //*** imageF.setValue("/resources/images/fileUpload/p.png");
		 
        //****bc.setDateBank(LocalDate.now());

  
			  //  change 1/11/21  Set<User> userSet=new HashSet<User>();
	//	User  user = userService.getUser1(sessionMb.getCurrentUser(), Status.ACTIVER);
	//	System.err.println("user: "+user.getUsername());
		
//		userSet.add(user);
//		  formuleSelected.setEditedBy(userSet);
		  //System.err.println("selectde: "+formuleSelected.set);
		  //fComplementService.saveFormuleComplement(formuleSelected);
		  
		  //***bc.setColor("purple"); bc.setImage("p"); 
		 
		  
		 
		
    }
	

	public String confirme(FormulesComplement fc) {
		System.err.println("confirm  fc:" + fc.getFormulesId());

		BordereauComplement bc=fc.getBordereau();
		
		valide = "o";
						
					if (fc.isDesignationPayBPC()) {
						
						System.err.println("des pay bp");
						 if(valide.equalsIgnoreCase("n")) {
							
						}else {
							valide="o";
						}
							
						
						//valide = "complement";
						 fc.setDesignationPayBPColor("red1");
						 fc.setDesignationPayBPC(true);
						fc.setDesignationpaysColor("purple1");//("green1");
						fc.setDesignationpaysC(true);
						fc.setCodepaysColor("purple1");
						fc.setCodepaysC(true);
					} else {
						System.err.println("not des pay bp");
						if(fc.getDesignationPayBP()==null || fc.getDesignationPayBP().equalsIgnoreCase("o")) {
							if(!(valide.equalsIgnoreCase("n"))) {
												
								valide="o";
							}
							
							fc.setDesignationpaysColor("purple1");//("green1");
							fc.setDesignationpaysC(true);
							fc.setCodepaysColor("purple1");
							fc.setCodepaysC(true);
						}else {
							if(desPays.getStyleClass().equalsIgnoreCase("vide") || desPays.getStyleClass().equalsIgnoreCase("green1")) {
								System.err.println("despays green or vide");
								if(codePays.getStyleClass().equalsIgnoreCase("vide") || codePays.getStyleClass().equalsIgnoreCase("green1")) {
									
									if(!(valide.equalsIgnoreCase("n"))) {
										
										valide="o";
									}
									fc.setDesignationPayBPColor("red1");
									fc.setDesignationPayBPC(true);
									fc.setDesignationpaysColor("purple1");//("green1");
									fc.setDesignationpaysC(true);
									fc.setCodepaysColor("purple1");
									fc.setCodepaysC(true);
								}else {
									valide="n";
									fc.setDesignationPayBPColor("red1");
									fc.setDesignationPayBPC(true);
									fc.setDesignationpaysColor("purple1");//("green1");
									fc.setDesignationpaysC(true);
									
									fc.setCodepaysColor("red1");
									fc.setCodepaysC(true);
								}
							}else {
								if(codePays.getStyleClass().equalsIgnoreCase("vide") || codePays.getStyleClass().equalsIgnoreCase("green1")) {
									valide="n";
									fc.setDesignationPayBPColor("red1");
									fc.setDesignationPayBPC(true);
									fc.setDesignationpaysColor("red1");//("green1");
									fc.setDesignationpaysC(true);
									fc.setCodepaysColor("purple1");
									fc.setCodepaysC(true);
								}else {
									
									valide="n";
									fc.setDesignationPayBPColor("green1");
									fc.setDesignationPayBPC(true);
									fc.setDesignationpaysColor("red1");//("green1");
									fc.setDesignationpaysC(true);
									fc.setCodepaysColor("red1");
									fc.setCodepaysC(true);
								}
							}
						}
						
					}

					if (fc.isDesignationOperateurBPC()) {
                       if(valide.equalsIgnoreCase("n")) {
							
						}else {
							valide="o";
						}
						
						fc.setDesignationOperateurBPColor("red1");
						//valide = "complement";
						
						fc.setDesignationoperateurColor("purple1");//("green1");
						fc.setDesignationoperateurC(true);
					} else {
						if(fc.getDesignationOperateurBP()==null || fc.getDesignationOperateurBP().equalsIgnoreCase("o")) {
							if(!(valide.equalsIgnoreCase("n"))) {
												
								valide="o";
							}
							fc.setDesignationOperateurBPColor("red1");
							fc.setDesignationoperateurColor("purple1");//("green1");
							fc.setDesignationoperateurC(true);
						}else {
							if(desOperateur.getStyleClass().equalsIgnoreCase("vide") || desOperateur.getStyleClass().equalsIgnoreCase("green1")) {
								if(!(valide.equalsIgnoreCase("n"))) {
									
									valide="o";
								}
								fc.setDesignationOperateurBPColor("red1");
								fc.setDesignationoperateurColor("purple1");//("green1");
								fc.setDesignationoperateurC(true);
							}else {
								valide="n";
								fc.setDesignationOperateurBPColor("green1");
								fc.setDesignationoperateurColor("red1");//("green1");
								fc.setDesignationoperateurC(true);
							}
						}
						
						
					}

					if(fc.isDesignationdobC()) {    //   verifier aussi que pour le champs seul comme DAB ,si le css est soit vert soit vide
                        
						if(dob.getStyleClass().equalsIgnoreCase("vide") || dob.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setDesignationdobColor("purple1");
							
							fc.setDesignationdobC(false);
						}else {
							valide="n";

							fc.setDesignationdobColor("red1");//("green1");
							fc.setDesignationdobC(true);
						}
						
						
						//valide="complement";
					}else {      //   verifier aussi que pour le champs seul comme DAB ,si le css depui binding est soit vert soit vide --> si rouge mettre valide=n  sinon mettre valide=o
					    
						
							if(dob.getStyleClass().equalsIgnoreCase("vide") || dob.getStyleClass().equalsIgnoreCase("green1")) {
								if(!(valide.equalsIgnoreCase("n"))) {
									
									valide="o";
								}
								fc.setDesignationdobColor("purple1");
								
								fc.setDesignationdobC(false);
							}else {
								valide="n";
                                fc.setDesignationdobColor("red1");
								
								fc.setDesignationdobC(true);
							}
						
					}
					
					if(fc.isDesignationoperationC()) {
						if(desOperation.getStyleClass().equalsIgnoreCase("vide") || desOperation.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setDesignationoperationColor("purple1");
							
							fc.setDesignationoperationC(false);
						}else {
							valide="n";

							fc.setDesignationoperationColor("red1");//("green1");
							fc.setDesignationoperationC(true);
						}

					}else {
                         
						if(desOperation.getStyleClass().equalsIgnoreCase("vide") || desOperation.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setDesignationoperationColor("purple1");
							
							fc.setDesignationoperationC(false);
						}else {
							valide="n";

							fc.setDesignationoperationColor("red1");//("green1");
							fc.setDesignationoperationC(true);
						}
						
						
					}
					
					/*
					 * if(fc.isDesignationoperateurC()) {
					 * 
					 * if(desOperation.getStyleClass().equalsIgnoreCase("vide") ||
					 * desOperation.getStyleClass().equalsIgnoreCase("green1")) {
					 * if(!(valide.equalsIgnoreCase("n"))) {
					 * 
					 * valide="o"; } fc.setDesignationoperationColor("purple1");
					 * 
					 * fc.setDesignationoperationC(true); }else { valide="n";
					 * 
					 * fc.setDesignationoperationColor("red1");//("green1");
					 * fc.setDesignationoperationC(true); }
					 * 
					 * if(valide.equalsIgnoreCase("n")) {
					 * 
					 * }else { valide="o"; }
					 * 
					 * fc.setDesignationoperateurColor("purple1");//("green1");
					 * //valide="complement"; }else { valide="n";
					 * fc.setDesignationoperateurColor("red1"); }
					 */
					
					if(fc.isOperateurC()) {
						if(op.getStyleClass().equalsIgnoreCase("vide") || op.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setOperateurColor("purple1");
							
							fc.setOperateurC(false);
						}else {
							valide="n";

							fc.setOperateurColor("red1");//("green1");
							fc.setOperateurC(true);
						}
					
					}else {
						
						if(op.getStyleClass().equalsIgnoreCase("vide") || op.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setOperateurColor("purple1");
							
							fc.setOperateurC(false);
						}else {
							valide="n";

							fc.setOperateurColor("red1");//("green1");
							fc.setOperateurC(true);
						}
						
					}
						
					if(fc.isRubriqueC()) {
						if(rub.getStyleClass().equalsIgnoreCase("vide") || rub.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setRubriqColor("purple1");
							
							fc.setRubriqueC(false);
						}else {
							valide="n";

							fc.setRubriqColor("red1");//("green1");
							fc.setRubriqueC(true);
						}
					}else {
						if(rub.getStyleClass().equalsIgnoreCase("vide") || rub.getStyleClass().equalsIgnoreCase("green1")) {
							if(!(valide.equalsIgnoreCase("n"))) {
								
								valide="o";
							}
							fc.setRubriqColor("purple1");
							
							fc.setRubriqueC(false);
						}else {
							valide="n";

							fc.setRubriqColor("red1");//("green1");
							fc.setRubriqueC(true);
						}
					}
					
					if (valide .equalsIgnoreCase("n")) {
						

						bc.setImage("o");
						bc.setColor("orange");
						fc.setColor("orange");
						fc.setImage("o");
					}else {
						fc.setColor("purple");
						fc.setImage("p");
					}
					System.err.println(
							"confirm valide last: " + valide );
					// tUpCompleService.saveTableComplement(t);
	//***bordereauComplementService.saveBordereauComplement(t);
					
					// t1=new TableUploadComplement(t.getFilename(),fc.getOperateurC(),
					// t.getUsername(),
					// fc.getRubriqueC());

				

			//}

			// TableUploadComplement t2=new
			// TableUploadComplement(t.getNumUpload(),String.valueOf(b.getSensflux()),
			// colorBsensF); liTable.add(t1);

			// liTable.add(t2);
			// tUpCompleService.saveTableComplement(t);
			try {
				//tUpCompleService.saveListTableComplement(liTableComplement); // liTable);
				bordereauComplementService.saveBordereauComplement(bc);
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
								" données enregistrées avec Succès"));
			} catch (Exception e) {
				// TODO: handle exception
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
								" données non enregistrées, réessayer"));
			}
			return "";	
			

	
	}	
	
public void changeColor(FormulesComplement f) {
		

		/*
		 * if(f.isRubriqueC()) {
		 * System.err.println("ds cahng color rub : "+f.isRubriqueC());
		 * f.setRubriqColor("red1");
		 * 
		 * int i=f.getFormulesId().intValue()-1; System.err.println("i: "+i); String
		 * id="j_idt119:fUpTable:"+i+":displayB:"+i+":displayF:"+i+":rub"; //String
		 * id1="j_idt119:fUpTable:"+i+":displayB:"+i+":displayF:"+i+":prub";
		 * System.err.println("id: "+id); //PrimeFaces.current().executeScript(
		 * "document.getElementById(id).classList.add('red')");
		 * PrimeFaces.current().executeScript(
		 * "document.getElementById('j_idt119:fUpTable:0:displayB:0:displayF:0:rub').classList.add('red')"
		 * );
		 * 
		 * //PrimeFaces.current().executeScript(
		 * "document.getElementById('id1').addClass('red')");
		 * //PrimeFaces.current().ajax().update("id"); }else { f.setRubriqColor(null);;
		 * }
		 */
		/*
		 * if (f.isCodepaysC()) { System.err.println("ds cahng color rub : " +
		 * f.isCodepaysC()); f.setCodepaysColor("red1"); // int
		 * i=f.getFormulesId().intValue()-1; // System.err.println("i: "+i); // String
		 * id="j_idt119:fUpTable:"+i+":displayB:"+i+":displayF:"+i+":copay"; // String
		 * id1="j_idt119:fUpTable:"+i+":displayB:"+i+":displayF:"+i+":prub"; //
		 * System.err.println("id: "+id); // PrimeFaces.current().executeScript(
		 * "document.getElementById(id).classList.add('red')"); //
		 * PrimeFaces.current().executeScript(
		 * "document.getElementById('j_idt119:fUpTable:0:displayB:0:displayF:0:copay').classList.add('red')"
		 * ); // PrimeFaces.current().executeScript(
		 * "document.getElementById('id1').addClass('red')"); //
		 * PrimeFaces.current().ajax().update(
		 * "j_idt119:fUpTable:0:displayB:0:displayF:0:copay"); } else {
		 * f.setCodepaysColor(null); }
		 */
		

	
	FormulesComplement fChange=null;
	Optional<FormulesComplement> fbd1=fComplementService.getFormuleByID(f.getFormulesId());
	  if(fbd1.isPresent()) {
		  System.err.println("f change color bd present");
		  fChange= fbd1.get();
		  
	  }	
	
	String change="o";

		System.err.println("chang color");
		System.err.println("des pay color: "+fChange.getDesignationpaysColor());
		System.err.println("des op bp: "+f.isDesignationOperateurBPC());

		/*  delete  18/11/21
		 * if (f.isOperateurC()) { System.err.println("op");
		 * fChange.setOperateurColor("red1"); f.setOperateurColor("red1");
		 * 
		 * change="n"; } else { System.err.println("not op");
		 * if(fChange.getOperateurColor().equalsIgnoreCase("red1")) {
		 * fChange.setOperateurColor("purple1"); f.setOperateurColor("purple1");
		 * fChange.setOperateurC(false); if(!(change.equalsIgnoreCase("n"))) {
		 * change="o"; } }
		 * 
		 * //f.setOperateurColor("green1"); }
		 */		
		
		if (f.isDesignationOperateurBPC()) {
			System.err.println("des op bp");
			System.err.println("opc : "+f.isDesignationoperateurC());
			System.err.println("opcolor : "+fChange.getDesignationoperateurColor());
			
			String cl=desOperateur.getStyleClass();
			  System.err.println("cl des operateur: "+cl);	  
			  String clBP=desOperateurBP.getStyleClass();
			  System.err.println("cl des operateur BP: "+clBP);
			
			f.setDesignationOperateurBPColor("red1");  f.setDesignationOperateurBPC(true);
			  fChange.setDesignationOperateurBPColor("red1"); fChange.setDesignationOperateurBPC(true);
			
			if(fChange.getDesignationoperateurColor().equalsIgnoreCase("red1")) {
				System.err.println("des op bp and op red");
				
				fChange.setDesignationoperateurC(false);  //  change 2/11/21 fChange.setDesignationoperateurC(true);
				fChange.setDesignationoperateurColor("purple1");
				
				String deOpID=	desOperateur.getClientId();
				PrimeFaces.current().ajax().addCallbackParam("g", deOpID);
				
				f.setDesignationoperateurC(false); f.setDesignationoperateurColor("purple1");  // change 14/11/21
							
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}
			
			if(fChange.getOperateurColor().equalsIgnoreCase("red1")) {
				fChange.setOperateurColor("purple1");  f.setOperateurColor("purple1");
				f.setOperateurC(false);  // added 18/11/21
				fChange.setOperateurC(false);  //  change  18/11/21 fChange.setOperateurC(false);
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}
			
			if(fChange.getCodeoperateurColor().equalsIgnoreCase("red1")) {
				fChange.setCodeoperateurColor("purple1");  f.setCodeoperateurColor("purple1");
				f.setCodeoperateurC(false);  // added 18/11/21
				fChange.setCodeoperateurC(false);  //  change  18/11/21 fChange.setOperateurC(false);
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}
			
		} else {
			System.err.println("not des op bp");
			System.err.println("des op");
			System.err.println("opc : "+f.isDesignationoperateurC());
			System.err.println("opcolor : "+fChange.getDesignationoperateurColor());
			
			String cl=desOperateur.getStyleClass();
			  System.err.println("cl des operateur: "+cl);	  
			  String clBP=desOperateurBP.getStyleClass();
			  System.err.println("cl des operateur BP: "+clBP);
			
			  fChange.setDesignationOperateurBPColor("green1"); fChange.setDesignationOperateurBPC(false);  // change 14/11/21
			  f.setDesignationOperateurBPColor("green1");  f.setDesignationOperateurBPC(false);  // change 14/11/21
			  
			  fChange.setDesignationoperateurColor("red1");  // change 14/11/21
			  f.setDesignationoperateurColor("red1");  // change 14/11/21
			if(fChange.getDesignationoperateurColor().equalsIgnoreCase("red1") 
					|| fChange.getDesignationoperateurColor().equalsIgnoreCase("purple1")) {  // change 14/11/21
				System.err.println("not des op bp and op red or purple");
				System.err.println("fchange des op color: "+fChange.getDesignationoperateurColor());
				System.err.println("f des pay color: "+f.getDesignationoperateurColor());
				change="n";
				
				fChange.setDesignationoperateurC(true);   //  change 14/11/21  fChange.setDesignationoperateurC(false);
				fChange.setDesignationoperateurColor("red1");
				String deOpID=	desOperateur.getClientId();
						PrimeFaces.current().ajax().addCallbackParam("r", deOpID);
						fChange.setDesignationoperateurColor("red1");
			}else {
				System.err.println("not des op bp and des op not red");
			}
			
			if(fChange.getOperateurColor().equalsIgnoreCase("red1") 
			    || fChange.getOperateurColor().equalsIgnoreCase("purple1") ){  //  added  18/11/21 
					System.err.println("not des op bp and operateur color red");	
					  f.setOperateurColor("red1");
					f.setOperateurC(true);  // added 18/11/21
					  
					change="n";
			
			}
			
			if(fChange.getCodeoperateurColor().equalsIgnoreCase("red1") // il faut verifier les null
				|| fChange.getCodeoperateurColor().equalsIgnoreCase("purple1")	) {
				System.err.println("not des op bp and code operateur color red");
				 f.setCodeoperateurColor("red1");
				f.setCodeoperateurC(true);  // added 18/11/21
				
					change="n";
				
			}
			
			
		}

		if (f.isDesignationPayBPC()) {
			System.err.println("des pay");
			fChange.setDesignationPayBPColor("red1");   f.setDesignationPayBPColor("red1"); f.setDesignationPayBPC(true);
			fChange.setDesignationPayBPC(true);
			
           if(fChange.getDesignationpaysColor().equalsIgnoreCase("red1") ) {
	        	System.err.println("des pay red devient purple");
	        	fChange.setCodepaysC(false);  // change 14/11/21   fChange.setCodepaysC(false);
	        	fChange.setCodepaysColor("purple1");
	        	
	        	f.setCodepaysColor("purple1");
	   			
	        	fChange.setDesignationpaysC(false);  //  change 14/11/21  fChange.setDesignationpaysC(false);
	        	fChange.setDesignationpaysColor("purple1");
	        	
	        	f.setDesignationpaysColor("purple1");
	   			
	   			if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
		    }
			
			
		} else {
			System.err.println("not des pay: "+fChange.getDesignationpaysColor());
			fChange.setDesignationPayBPColor("green1"); fChange.setDesignationPayBPC(false);  // change 14/11/21
			
			f.setDesignationPayBPColor("green1"); f.setDesignationPayBPC(false);
			
			
			String codPaysID=codePays.getClientId();
			  System.err.println("code pay id: "+codPaysID);System.err.println("code pay color: "+codePays.getStyleClass());
			  String desPaysID= desPays.getClientId();
			  System.err.println("des pay id: "+desPaysID);System.err.println("des pay color: "+desPays.getStyleClass());
			  
			
			if(fChange.getDesignationpaysColor().equalsIgnoreCase("red1") 
					|| fChange.getDesignationpaysColor().equalsIgnoreCase("purple1")) {
				change="n";
				System.err.println("des pay red1");
				 
				fChange.setDesignationpaysC(true); //  change 1/11/21  f.setDesignationpaysC(false);
				fChange.setDesignationpaysColor("red1");  f.setDesignationpaysColor("red1");
				fChange.setCodepaysC(true);   //  change 1/11/21  f.setCodepaysC(false); 
				fChange.setCodepaysColor("red1");  f.setCodepaysColor("red1");
				 
			}
			
		}

		if (f.isDesignationdobC()) {
			System.err.println("des dob");
			fChange.setDesignationdobColor("red1"); f.setDesignationdobColor("red1");
			fChange.setDesignationdobC(true);
			change="n";
		} else {
			System.err.println("not des dob: "+fChange.getDesignationdobColor());
			if(fChange.getDesignationdobColor().equalsIgnoreCase("red1") 
					|| fChange.getDesignationdobColor().equalsIgnoreCase("purple1")) {   // change 14/11/21
				System.err.println("not des dob red");
				fChange.setDesignationdobColor("purple1");  f.setDesignationdobColor("purple1");  f.setDesignationdobC(false); //  change 14/11/21
				fChange.setDesignationdobC(false); // change 14/11/21   fChange.setDesignationdobC(false);
				
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}else {
				System.err.println("not des dob not red1" );
			}
			
			
		}
		
		/*    change 31/10/21 
		 * if (f.isDesignationoperateurC()) { System.err.println("des operateur");
		 * f.setDesignationoperateurColor("red1"); change="n"; } else {
		 * System.err.println("not des operateur");
		 * if(f.getDesignationoperateurColor().equalsIgnoreCase("red1")) {
		 * f.setDesignationoperateurColor("purple1"); f.setDesignationoperateurC(false);
		 * 
		 * if(!(change.equalsIgnoreCase("n"))) { change="o"; } }
		 * //f.setDesignationoperateurColor("green1"); }
		 */
		
		
		System.err.println("fChange des operation: "+f.isDesignationoperationC()+" color: "+fChange.getDesignationoperationColor());
		
		if (f.isDesignationoperationC()) {
			System.err.println("des operation");
			fChange.setDesignationoperationColor("red1");  f.setDesignationoperationColor("red1");
			fChange.setDesignationoperationC(true); f.setDesignationoperationC(true);
			change="n";
		} else {
			System.err.println("not des operation");
			if(fChange.getDesignationoperationColor().equalsIgnoreCase("red1")) {
				System.err.println("not des operation red");
				fChange.setDesignationoperationColor("purple1"); f.setDesignationoperationColor("purple1"); f.setDesignationoperationC(false); // added 21/11/21
				fChange.setDesignationoperationC(false);  // changed 21/11/21  fChange.setDesignationoperationC(false);
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}else{
				System.err.println("not des operation not red: "+fChange.getDesignationoperationColor());
				
			}
			//f.setDesignationoperationColor("green1");
		}
		
		System.err.println("rub before: f color --- "+f.getRubriqColor()+" f C ----- "+f.isRubriqueC());
		System.err.println("rub before: fChange color --- "+fChange.getRubriqColor()+" fChange C ----- "+fChange.isRubriqueC());
		if (f.isRubriqueC()) {
			System.err.println("rub");
			System.err.println("not rub : "+fChange.getRubriqColor());
			fChange.setRubriqColor("red1");  f.setRubriqColor("red1");
			fChange.setRubriqueC(true);
			change="n";
		} else {
			System.err.println("not rub: "+fChange.getRubriqColor());
			System.err.println("not rub : "+fChange.getRubriqColor());
			if(fChange.getRubriqColor().equalsIgnoreCase("red1")) {
				System.err.println("not rub red");
				fChange.setRubriqColor("purple1");  f.setRubriqColor("purple1"); f.setRubriqueC(false);
				fChange.setRubriqueC(false);  // change 21/11/21  fChange.setRubriqueC(false);
				if(!(change.equalsIgnoreCase("n"))) {
					change="o";
				}
			}else {
				System.err.println("not rub not red");
			}
				
			
		}
		

		System.err.println("last change: "+change);
		if(change.equalsIgnoreCase("n")) {
			System.err.println("change n update formule");
			try {
				FormulesComplement fc=	fComplementService.saveFormuleComplement(fChange);
				if(fc==null) {
					System.err.println("fc  null");
				}else {
					System.err.println("fc  saved");
					
					FacesContext.getCurrentInstance().addMessage("msgs",
							new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissemnt",
									" les changements ont été effectués mais la formule n'est pas totalement validée"));
				  
				}
					
					
				} catch (Exception e) {
					// TODO: handle exception
					System.err.println("last change n --> formule not saved");
					e.printStackTrace();
					FacesContext.getCurrentInstance().addMessage("msgs",
							new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
									" La Formule n'a pas été enregistrée "));
				}
		}else {
			System.err.println("change o");
			
			
			
			//Set<User> userSet=new HashSet<User>();
			
			//User  user = userService.getUser1(sessionMb.getCurrentUser(), Status.ACTIVER);
			//System.err.println("user: "+user.getUsername());
			
			//userSet.add(user);
			  //f.setEditedBy(userSet);
			fChange.setImage("p");
			fChange.setColor("purple");
			  String imm=  imageF.getClientId();
				String imm1=imageF.getClientId(FacesContext.getCurrentInstance());
				System.err.println("imm: "+imm);
				System.err.println("imm1: "+imm1);
				PrimeFaces.current().ajax().addCallbackParam("imageF", imm);
			  //System.err.println("selectde: "+formuleSelected.set);
			  //fComplementService.saveFormuleComplement(formuleSelected);
			  
			  //***bc.setColor("purple"); bc.setImage("p");
				
				try {
					FormulesComplement fc=	fComplementService.saveFormuleComplement(fChange);
					if(fc==null) {
						System.err.println("fc  null");
					}else {
						System.err.println("change color fc  saved");
						
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
										" La formule est validée"));
						
						/*       added 21/11/21      */
						Long idF=fc.getFormulesId();
						System.err.println("idF change color: "+idF);
						if(!(liBordereauComplement.isEmpty())) {
							
							
							  for(BordereauComplement bc1: liBordereauComplement) {  
								Set<FormulesComplement> liF=bc1.getFormulesc();
								System.err.println("lif formule after change color size: "+liF.size());
								liF.removeIf(fc1->fc1.getFormulesId().compareTo(idF) == 0 );
								System.err.println("lif formule after change color equal size: "+liF.size());
								
							}
						}
					  
						
					  
					}
						
						
					} catch (Exception e) {
						// TODO: handle exception
						System.err.println("last change n --> formule not saved");
						e.printStackTrace();
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
										" La Formule n'a pas été enregistrée "));
					}
				
				
			 String op="purple";
			 BordereauComplement bc=fChange.getBordereau();
			  Set<FormulesComplement> fo=bc.getFormulesc();
			  for(FormulesComplement ff:fo) {
				  System.err.println("ff id: "+ff.getFormulesId()+"ff color: "+ff.getColor()+"ff image: "+ff.getImage());
				  if(ff.getImage().equalsIgnoreCase("o")) {
					  op="orange";
				  }
			  }
			  System.err.println("op: "+op);
			  if(op.equalsIgnoreCase("purple")) {
				  System.err.println("op purple save bordereau and formule: "+op);
				  bc.setColor("purple"); bc.setImage("p"); 
				  bc.setDateBank(LocalDate.now());
				  
				  String u=imageB.getUrl();
				  System.err.println("im border: "+u);
				String immB=  imageB.getClientId();
				String immB1=imageB.getClientId(FacesContext.getCurrentInstance());
				System.err.println("imm: "+immB);
				System.err.println("imm1: "+immB1);
				PrimeFaces.current().ajax().addCallbackParam("imageB", immB);
				
				try {
					  //****tUpComplement.saveTableComplement(tc);
					  BordereauComplement bcSaved= bordereauComplementService.saveBordereauComplement(bc);
					  FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
										" Le bordereau est validé "));
					  
					  
						if(FacesContext.getCurrentInstance().getExternalContext().getSessionMap().containsValue("formule")) {
							System.err.println("contain");
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("formule");
						}
						
						
						/*       added 21/11/21      */
						Long idB=bcSaved.getBordereauId();
						System.err.println("idB: "+idB);
						if(!(liBordereauComplement.isEmpty())) {
							
							
						//	  for(BordereauComplement bc1: liBordereauComplement) {
								
								System.err.println("lif bordereau after change color size: "+liBordereauComplement.size());
								liBordereauComplement.removeIf(fc1->fc1.getBordereauId().compareTo(idB) == 0 );
								System.err.println("lif bordereau after change color equal size: "+liBordereauComplement.size());
								
							//}
						}
						
				  
				  } catch (Exception e) {
					// TODO: handle exception
					  
					  e.printStackTrace();
					  FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
										" Le bordereau n'a pas été validé "));
					 
				}
				
			  }
			  
			  /*
				 * TableUploadComplement tc=bc.getTableUploadC(); tc.setColor("purple");
				 * tc.setImage("p"); tc.setEtatUpload("purple");
				 * tc.setEditedBy(sessionMb.getCurrentUser());
				 */
			  PrimeFaces.current().ajax().update("f");
			  
		}
		
		
		
//fComplementService.saveFormuleComplement(f);
		

	}


public String save() {
	System.err.println("edit save :" + liBordereauComplement.size());

	/*
	 * System.err.println("op save: " + isOperateurC());
	 * System.err.println("op save: " + operateurC); System.err.println("pay save: "
	 * + codepaysC); System.err.println("rubri save: " + rubriqueC);
	 */
	valide = null;
	// System.err.println("ds save op 1: " + colorOperateur+" op:
	// "+fc.isOperateurC());
	for (BordereauComplement t : liBordereauComplement) { // liTable) {

		
			Set<FormulesComplement> liF = t.getFormulesc();
			for (FormulesComplement fc : liF) {
				valide = null;
				// if (colorOperateur.equalsIgnoreCase("red")) {

				

				if (fc.isDesignationPayBPC()) {
					
					fc.setDesignationPayBPColor("red1");
					valide = "complement";
					
					fc.setDesignationpaysColor("green1");
					fc.setDesignationpaysC(true);
				} else {
					fc.setDesignationPayBPColor("green1");
					
					fc.setDesignationpaysColor("red1");
					fc.setDesignationpaysC(false);
				}

				if (fc.isDesignationOperateurBPC()) {
					
					fc.setDesignationOperateurBPColor("red1");
					valide = "complement";
					
					fc.setDesignationoperateurColor("green1");
					fc.setDesignationoperateurC(true);
				} else {
					fc.setDesignationOperateurBPColor("green1");
					
					fc.setDesignationoperateurColor("red1");
					fc.setDesignationoperateurC(false);
				}

				if(fc.isDesignationdobC()) {
					fc.setDesignationdobColor("green1");
					valide="complement";
				}else {
					fc.setDesignationdobColor("red1");
				}
				
				if(fc.isDesignationoperationC()) {
					fc.setDesignationoperationColor("green1");
					valide="complement";
				}else {
					fc.setDesignationoperationColor("red1");
				}
				
				if(fc.isDesignationoperateurC()) {
					fc.setDesignationoperateurColor("green1");
					valide="complement";
				}else {
					fc.setDesignationoperateurColor("red1");
				}
				
				if(fc.isOperateurC()) {
					fc.setOperateurColor("green1");
					valide="complement";
				}else {
					fc.setOperateurColor("red1");
				}
					
				if(fc.isRubriqueC()) {
					fc.setRubriqColor("green1");
					valide="complement";
				}else {
					fc.setRubriqColor("red1");
				}
				
				if (valide != null) {
					

					t.setImage("o");
					t.setColor("orange");
					fc.setColor("orange");
					fc.setImage("o");
				}
				System.err.println(
						"save valide: " + valide );
				// tUpCompleService.saveTableComplement(t);
//***bordereauComplementService.saveBordereauComplement(t);
				
				// t1=new TableUploadComplement(t.getFilename(),fc.getOperateurC(),
				// t.getUsername(),
				// fc.getRubriqueC());

			}

		//}

		// TableUploadComplement t2=new
		// TableUploadComplement(t.getNumUpload(),String.valueOf(b.getSensflux()),
		// colorBsensF); liTable.add(t1);

		// liTable.add(t2);
		// tUpCompleService.saveTableComplement(t);
		try {
			//tUpCompleService.saveListTableComplement(liTableComplement); // liTable);
			bordereauComplementService.saveBordereauComplement(t);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
							" données enregistrées avec Succès"));
		} catch (Exception e) {
			// TODO: handle exception
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
							" données non enregistrées, réessayer"));
		}

	}

	// liTable.add(t1);
	// }
	return "";
}

	
public void onRowCancel(RowEditEvent<FormulesComplement> event) {
    System.err.println("on row cancel");
	//FacesMessage msg = new FacesMessage("Edit Cancelled", String.valueOf(event.getObject().getCode()));
    //FacesContext.getCurrentInstance().addMessage(null, msg);
    String dat = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("selectedDate");
	System.err.println("edit complement dat cancel from url: " + dat);
	
	
	try {
    	
	
	localDatSelected=LocalDate.parse(dat);
		System.err.println("edit locadate: "+localDatSelected);
	System.err.println("edit id org: "+sessionMb.getId_organisme());
	//****liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImage(localDatSelected, "o");
	
	List<BordereauComplement> liBordCompl=new ArrayList<BordereauComplement>();
	
	//****liBordCompl=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(localDatSelected, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
	liBordereauComplement=bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(localDatSelected, "o",sessionMb.getId_organisme()); //***idDirectionOrdonnateur);
	System.err.println("lib cancel : "+liBordereauComplement.size());
	
	System.err.println("lib : "+liBordCompl.size());

	}catch (Exception e) {
		System.err.println("ex edit");
		e.printStackTrace();
	}	
}

    

public String isValideTypeOperateur(int code, String codeOperateur, Map<Integer, String> map1) {
	String resOp = null;
	String g = map1.get(code);
	System.err.println("code op: " + codeOperateur);
	switch (g) {
	case "15":
		if (codeOperateur.length() == 15) {
			resOp = "true";
		} else {
			resOp = "false";
		}
		break;

	case "0":
		if (codeOperateur.equals("0")  || codeOperateur.length() == 15) {   // change 11/8/21
			resOp = "true";
		} else {
			resOp = "false";
		}
		break;
	case "1":
		if (codeOperateur.equals("1") || codeOperateur.length() == 15) {    // change 11/8/21
			resOp = "true";
		} else {
			resOp = "false";
		}
		break;
	case "2":
		if (codeOperateur.equals("2")) {
			resOp = "true";
		} else {
			resOp = "false";
		}
		break;
	}

	return resOp;

}


public Boolean isValideTarifDouanier(String tarif, String rubrique) {

	switch (rubrique) {
	case "010":
	case "012":
		System.err.println("is valid tarif: " + tarif_douanier);
		if (tarif.length() == Integer.valueOf(tarif_douanier)) {// 4 //8
			if(tarif.matches("[0-9]+")) {  // added 24/10/21
				System.err.println("tarif douaniers sur 4 est que des digit");
				return true;
			}
			
			//return true;
		}
		break;

	case "":
	case " ":
		return false;
	default:
		System.err.println("default: " + tarif + " " + rubrique);
		if (tarif.equalsIgnoreCase("STD"))
			return true;
		break;
	}
	return false;
}


	public Set<TableUploadComplement> getLiTableComplement() {
		return liTableComplement;
	}

	public void setLiTableComplement(Set<TableUploadComplement> liTableComplement) {
		this.liTableComplement = liTableComplement;
	}

	

	public Set<TableUploadComplement> getLiTableComplement1() {
		return liTableComplement1;
	}

	public void setLiTableComplement1(Set<TableUploadComplement> liTableComplement1) {
		this.liTableComplement1 = liTableComplement1;
	}

	
	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public void setFormuleSelected(FormulesComplement formuleSelected) {
		this.formuleSelected = formuleSelected;
	}

	

	public BordereauComplement getBordereauComplement() {
		return bordereauComplement;
	}

	public void setBordereauComplement(BordereauComplement bordereauComplement) {
		this.bordereauComplement = bordereauComplement;
	}

	public List<String> getMonthsName() {
		return monthsName;
	}

	public void setMonthsName(List<String> monthsName) {
		this.monthsName = monthsName;
	}

	public Date getFirstDate() {
		return firstDate;
	}

	public void setFirstDate(Date firstDate) {
		this.firstDate = firstDate;
	}

	public Map<String, List<Integer>> getYearMonthDayMap() {
		return yearMonthDayMap;
	}

	public void setYearMonthDayMap(Map<String, List<Integer>> yearMonthDayMap) {
		this.yearMonthDayMap = yearMonthDayMap;
	}

	public List<Integer> getLiDays() {
		return liDays;
	}

	public void setLiDays(List<Integer> liDays) {
		this.liDays = liDays;
	}

	public List<Integer> getLiDays1() {
		return liDays1;
	}

	public void setLiDays1(List<Integer> liDays1) {
		this.liDays1 = liDays1;
	}

	public int getYear() {
		return year;
	}

	public void setYear(int year) {
		this.year = year;
	}

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public int getDay() {
		return day;
	}

	public void setDay(int day) {
		this.day = day;
	}

	public List<BordereauComplement> getLiBordereauComplement() {
		return liBordereauComplement;
	}

	public void setLiBordereauComplement(List<BordereauComplement> liBordereauComplement) {
		this.liBordereauComplement = liBordereauComplement;
	}

	public HtmlOutputText getCodePays() {
		return codePays;
	}

	public void setCodePays(HtmlOutputText codePays) {
		this.codePays = codePays;
	}

	public HtmlOutputText getDesPays() {
		return desPays;
	}

	public void setDesPays(HtmlOutputText desPays) {
		this.desPays = desPays;
	}

	public GraphicImage getImageF() {
		return imageF;
	}

	public void setImageF(GraphicImage imageF) {
		this.imageF = imageF;
	}

	public GraphicImage getImageB() {
		return imageB;
	}

	public void setImageB(GraphicImage imageB) {
		this.imageB = imageB;
	}

	public HtmlOutputText getDesOperateur() {
		return desOperateur;
	}

	public void setDesOperateur(HtmlOutputText desOperateur) {
		this.desOperateur = desOperateur;
	}

	public HtmlOutputText getDesOperation() {
		return desOperation;
	}

	public void setDesOperation(HtmlOutputText desOperation) {
		this.desOperation = desOperation;
	}

	public HtmlOutputText getDob() {
		return dob;
	}

	public void setDob(HtmlOutputText dob) {
		this.dob = dob;
	}

	public List<String> getLiPayName() {
		return liPayName;
	}

	public void setLiPayName(List<String> liPayName) {
		this.liPayName = liPayName;
	}

	public String getDespays() {
		return despays;
	}

	public void setDespays(String despays) {
		this.despays = despays;
	}

	public HtmlOutputText getRub() {
		return rub;
	}

	public void setRub(HtmlOutputText rub) {
		this.rub = rub;
	}

	public HtmlOutputText getOp() {
		return op;
	}

	public void setOp(HtmlOutputText op) {
		this.op = op;
	}

	public HtmlOutputText getDesPaysBP() {
		return desPaysBP;
	}

	public void setDesPaysBP(HtmlOutputText desPaysBP) {
		this.desPaysBP = desPaysBP;
	}

	public HtmlOutputText getDesOperateurBP() {
		return desOperateurBP;
	}

	public void setDesOperateurBP(HtmlOutputText desOperateurBP) {
		this.desOperateurBP = desOperateurBP;
	}

	public String getProgress() {
		return progress;
	}

	public void setProgress(String progress) {
		this.progress = progress;
	}

	public LocalDate getDatel() {
		return datel;
	}

	public void setDatel(LocalDate datel) {
		this.datel = datel;
	}

	public LocalDate getFirstDatel() {
		return firstDatel;
	}

	public void setFirstDatel(LocalDate firstDatel) {
		this.firstDatel = firstDatel;
	}

	public InputSwitch getDesOperationB() {
		return desOperationB;
	}

	public void setDesOperationB(InputSwitch desOperationB) {
		this.desOperationB = desOperationB;
	}

	public InputSwitch getOpB() {
		return opB;
	}

	public void setOpB(InputSwitch opB) {
		this.opB = opB;
	}

	public InputSwitch getRubB() {
		return rubB;
	}

	public void setRubB(InputSwitch rubB) {
		this.rubB = rubB;
	}

	public InputSwitch getDobB() {
		return dobB;
	}

	public void setDobB(InputSwitch dobB) {
		this.dobB = dobB;
	}

	public String getTarif_douanier() {
		return tarif_douanier;
	}

	public void setTarif_douanier(String tarif_douanier) {
		this.tarif_douanier = tarif_douanier;
	}

	public List<RedComplement> getLiRedCalendar() {
		return liRedCalendar;
	}

	public void setLiRedCalendar(List<RedComplement> liRedCalendar) {
		this.liRedCalendar = liRedCalendar;
	}
}
