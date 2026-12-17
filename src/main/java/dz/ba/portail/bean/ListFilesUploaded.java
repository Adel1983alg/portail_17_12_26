package dz.ba.portail.bean;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.Transactional;

import org.apache.commons.collections4.map.HashedMap;
import org.apache.poi.hpsf.Array;
//import org.apache.ws.commons.schema.utils.CollectionFactory;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.Formules;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.model.Typedeclaration;
import dz.ba.portail.model.User;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.BordereauService;
import dz.ba.portail.service.FileUploadService;
import dz.ba.portail.service.FormuleComplementService;
import dz.ba.portail.service.FormulesService;
import dz.ba.portail.service.TableUploadComplementService;
import dz.ba.portail.service.TypeDeclarationService;
import dz.ba.portail.service.UserSercvice;
import lombok.Getter;
import lombok.Setter;

@Component
//@SessionScoped
//@RequestScoped
@ViewScoped

// removed 23/03/26 @Transactional(rollbackOn = Exception.class)

public class ListFilesUploaded implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6051389336148885591L;

	@Autowired
	private FileUploadService fileUpService;

	@Autowired
	BordereauService bService;

	@Autowired
	FormulesService fService;

	@Autowired
	TableUploadComplementService tUpCompleService;

	@Autowired
	BordereauComplementService bSeviceComplement;

	@Autowired
	FormuleComplementService fServiceComplement;

	@Inject
	SessionMB sessionMb;

	private String colorBtypeDec;
	private String colorBsensF;
	private String colorBiD;

	private String colorFileType;
	private String colorUser;

	private List<TableUpload> liTableUpload = new ArrayList<>();
	private List<TableUploadComplement> liTable1 = new ArrayList<TableUploadComplement>();
	private List<TableUploadComplement> liTableComplement = new ArrayList<TableUploadComplement>();
	private Set<TableUploadComplement> liTable;
	private TableUploadComplement tc;

	private Set<BordereauComplement> setBordereauC;

	private Set<BordereauComplement> setOfBordereauC;

	private List<BordereauComplement> listOfBordereauC;
	private List<BordereauComplement> listOfBordComplementView;
	private BordereauComplement bordereauC;

	private BordereauComplement bordereauComplement;

	private Date dateInit;

	DateTimeFormatter fomatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
	SimpleDateFormat format = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format2 = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format1 = new SimpleDateFormat("dd/MM/yyyy");

	private Date date;
	private Date firstDate;
	private List<String> monthsName;

	private List<Integer> liDays;

	private List<Integer> liDays1;
	int days;
	private int year;
	private String month;
	private int day;

	TableUploadComplement t1, t2, t3;

	int i = 0, j = 0, k = 0;

	private List<FormulesComplement> liFC1;
	private Set<FormulesComplement> liFC;
	private FormulesComplement fc;
	private BordereauComplement bord;
	private List<BordereauComplement> liB1;
	private Set<BordereauComplement> liB;

	

	String valide = null;

	public ListFilesUploaded() {
		// super();
		// TODO Auto-generated constructor stub

	}

	@PostConstruct
	public void init() {
		
		liTableUpload = fileUpService.getAllFileUp();
		//***liTable1 = tUpCompleService.getAll();
		liTable1 = tUpCompleService.getAllByIdorganisme(sessionMb.getId_organisme());
		
		listOfBordComplementView = new ArrayList<BordereauComplement>();

		setOfBordereauC = new HashSet<BordereauComplement>();
		setOfBordereauC = bSeviceComplement.getSetBordereauIdAsc(sessionMb.getId_organisme());

		listOfBordereauC = new ArrayList<BordereauComplement>();
		listOfBordereauC = bSeviceComplement.getListBordereauIdAsc(sessionMb.getId_organisme());
		if (setOfBordereauC.isEmpty()) {

		}

		// Set<BordereauComplement> setBordC=new HashSet<BordereauComplement>();
		// setBordereauC=new HashSet<BordereauComplement>();
		Set<BordereauComplement> listBordereauTmp = new HashSet<BordereauComplement>();
		List<BordereauComplement> li1 = new ArrayList<BordereauComplement>();
		if (liTable1.isEmpty()) {
			liTable = new HashSet<>();
			System.err.println("emty complement");
			liTable = buildComplement(liTableUpload);

			liTableComplement = buildComplementList(liTableUpload);

			// setBordereauC=tUpCompleService.getAllBordereauByOrangeAndPurple("o", "p");

			List<BordereauComplement> liBordereauTemp = new ArrayList<BordereauComplement>();
			Set<BordereauComplement> liBc = new HashSet<BordereauComplement>();
			for (TableUploadComplement t : liTableComplement) {
				liBc = t.getBordereau();

				liBordereauTemp = liBc.stream().sorted(Comparator.comparing(BordereauComplement::getBordereauId))
						.collect(Collectors.toList());

				listOfBordComplementView.addAll(liBordereauTemp);

			}

			/*
			 * liBordereauTemp= listBordereauTmp.stream()
			 * .sorted(Comparator.comparing(BordereauComplement::getBordereauId))
			 * .collect(Collectors.toList()); setBordereauC=new
			 * HashSet<BordereauComplement>(liBordereauTemp);
			 */

			// tUpCompleService.saveListTableComplement(liTable);
			try {
				tUpCompleService.savelistUpComplement(liTableComplement);
			} catch (Exception e) {
				// TODO: handle exception
				System.err.println("exeption save list");
				e.printStackTrace();

			}

		} else {
			liTable = new HashSet<>();

			setBordereauC = new HashSet<BordereauComplement>();
			Set<TableUploadComplement> liTabUpComplementNonMatch = new HashSet<TableUploadComplement>();
			List<TableUploadComplement> listTabUpComplementNonMatch = new ArrayList<TableUploadComplement>();
			// List<TableUploadComplement> liNonMatch=liTable1.stream()

			List<TableUpload> liNonMatch = liTableUpload.stream()
					.filter(two -> liTable1.stream().noneMatch(one -> one.getNumUpload() == two.getNumUpload()))
					.collect(Collectors.toList());
			//System.err.println("non match: " + liNonMatch.size());
			listTabUpComplementNonMatch = buildComplementList(liNonMatch);
			liTableComplement = Stream.of(liTable1, listTabUpComplementNonMatch).flatMap(x -> x.stream())
					.collect(Collectors.toList());
			//System.err.println("new li compleme : " + liTableComplement.size());

			liTable = new HashSet<>(liTableComplement);

			Set<BordereauComplement> liBc = new HashSet<BordereauComplement>();
			Set<BordereauComplement> liBcTemp = new HashSet<BordereauComplement>();
			List<BordereauComplement> liBordereauTemp = new ArrayList<BordereauComplement>();
			// for(TableUploadComplement t: liTable) {
			for (TableUploadComplement t : liTableComplement) {
				liBc = t.getBordereau();

				Set<FormulesComplement> liFc = new HashSet<FormulesComplement>();
				for (BordereauComplement bc : liBc) {
					liFc = bc.getFormulesc();
					liFc.removeIf(fc -> fc.getImage().equalsIgnoreCase("o") || fc.getImage().equalsIgnoreCase("r"));
				}

				liBordereauTemp = liBc.stream().sorted(Comparator.comparing(BordereauComplement::getBordereauId))
						.collect(Collectors.toList());

				liBcTemp = liBc.stream().sorted(Comparator.comparing(BordereauComplement::getBordereauId))
						.collect(Collectors.toSet());

				listOfBordComplementView.addAll(liBordereauTemp);
				setBordereauC.addAll(liBc); // liBcTemp);
				// System.err.println("list bordere: "+setBordereauC.size());
				// setBordereauC.addAll(t.getBordereau());
			}
			// setBordereauC=new HashSet<BordereauComplement>(liBordereauTemp);

			tUpCompleService.savelistUpComplement(listTabUpComplementNonMatch);
			// tUpCompleService.saveListTableComplement(liTabUpComplementNonMatch);
		}

		bordereauComplement = bSeviceComplement.getBordereauMinDateByImage1OrImage("b", "p");
		// System.err.println("1 border: "+bordereauComplement.getDatevaleur());
		try {

			Date d1 = convertToDateViaSqlDate(bordereauComplement.getDatevaleur());
			// Date d1=format1.parse(bordereauComplement.getDatevaleur());
			firstDate = d1;
			String dstr = format.format(d1);
			System.err.println("new date: " + dstr);
			date = format.parse(dstr);
		} catch (Exception e) {
			// TODO: handle exception
			System.err.println("li file uplo exception");
			e.printStackTrace();
		}
		System.err.println("li: :" + liTableUpload.size());
		// System.err.println("li new: :"+liTable.size());
	}

	public void execute() {
		Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		System.err.println("loca from context: " + local);

		System.err.println("local session: " + sessionMb.getLoca());
		System.err.println("local default: " + Locale.getDefault());

		Map<String, String> mapMonths = new HashedMap<String, String>();
		Map<String, List<String>> mapListMonths = new HashedMap<String, List<String>>();
		Map<Integer, List<String>> mapListDays = new HashedMap<Integer, List<String>>();
		String monthTest = null;
		Map<String, String> mapDays = new HashedMap<String, String>();

		List<String> liMonth = new ArrayList<String>();
		List<String> listDays = new ArrayList<String>();

		System.err.println("exec");
		// *******LocalDate ldt1= LocalDate.parse(bordereauComplement.getDatevaleur(),
		// fomatter);

		LocalDate ldt1 = bordereauComplement.getDatevaleur();
		liDays1 = new ArrayList<>();
		year = ldt1.getYear();
		System.err.println("first year: " + year);
		month = ldt1.getMonth().getDisplayName(TextStyle.SHORT, local);
		System.err.println("first month: " + month);
		day = ldt1.getDayOfMonth();
		System.err.println("first day: " + day);
		liDays1.add(day);
		// System.err.println("execute li bordereau: "+setBordereauC.size());
		String months = null;

		int days = 0;
		LocalDate ldt = null;

		monthsName = new ArrayList<>();

		monthsName.add(month);
		days = 0;
		int y = 0;
		String m = null;

		Set<BordereauComplement> bordereaubyDateValeur = bSeviceComplement.getSetBordereauBy2ImageDateAsc("b", "p");// getSetBordereauDateAsc();
		System.err.println("execute new li bordereau: " + bordereaubyDateValeur.size());

		// for(BordereauComplement bc: setBordereauC) {
		for (BordereauComplement bc : bordereaubyDateValeur) {

			// monthsName=new ArrayList<>();

			/*
			 * ldt= LocalDate.parse(bc.getDatevaleur(), fomatter); days=ldt.getDayOfMonth();
			 * System.err.println("exe day: "+days); int y=ldt.getYear();
			 * System.err.println("exe year: "+y); String
			 * m=ldt.getMonth().getDisplayName(TextStyle.SHORT, local);
			 * System.err.println("exe month: "+m);
			 */

			System.err.println("date val: " + bc.getDatevaleur());
			// ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
			ldt = bc.getDatevaleur();
			int d = ldt.getDayOfMonth();

			if (monthTest == null) {

				// mapMonths.put(m, bc.getImage());

				// ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
				ldt = bc.getDatevaleur();
				days = ldt.getDayOfMonth();
				System.err.println("exe day: " + days);
				y = ldt.getYear();
				System.err.println("exe year: " + y);
				m = ldt.getMonth().getDisplayName(TextStyle.SHORT, local);
				System.err.println("exe month: " + m);
				monthTest = m;

				Set<FormulesComplement> lifc = bc.getFormulesc();
				for (FormulesComplement fc : lifc) {
					String color = fc.getImage();
					if (!(liMonth.contains(color))) {
						liMonth.add(color);
					}
					if (!(listDays.contains(color))) {
						listDays.add(color);
					}
				}

				/*
				 * liMonth.add(bc.getImage()); listDays.add(bc.getImage());
				 */
			} else {
				// ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
				ldt = bc.getDatevaleur();
				if (ldt.getYear() == y && ldt.getMonth().getDisplayName(TextStyle.SHORT, local).equalsIgnoreCase(m)
						&& days == ldt.getDayOfMonth()) {
					System.err.println("meme year meme month meme days");
					// liMonth.add(bc.getImage());
					Set<FormulesComplement> lifc = bc.getFormulesc();
					for (FormulesComplement fc : lifc) {
						String color = fc.getImage();
						if (!(liMonth.contains(color))) {
							liMonth.add(color);
						}
						if (!(listDays.contains(color))) {
							listDays.add(color);
						}
					}
				} else

				if (ldt.getYear() == y && ldt.getMonth().getDisplayName(TextStyle.SHORT, local).equalsIgnoreCase(m)
						&& days != ldt.getDayOfMonth()) {
					System.err.println("meme year meme month not days");
					// liMonth.add(bc.getImage());
					mapListDays.put(days, listDays);
					days = 0;
					listDays = new ArrayList<String>();
					days = ldt.getDayOfMonth();
					Set<FormulesComplement> lifc = bc.getFormulesc();
					for (FormulesComplement fc : lifc) {
						String color = fc.getImage();
						if (!(liMonth.contains(color))) {
							liMonth.add(color);
						}
						if (!(listDays.contains(color))) {
							listDays.add(color);
						}
					}

				} else if (ldt.getYear() == y
						&& !(ldt.getMonth().getDisplayName(TextStyle.SHORT, local).equalsIgnoreCase(m))) {
					System.err.println("same year but not same month");
					mapListMonths.put(monthTest, liMonth);
					liMonth = new ArrayList<String>();
					monthTest = ldt.getMonth().getDisplayName(TextStyle.SHORT, local);
					days = ldt.getDayOfMonth();
					Set<FormulesComplement> lifc = bc.getFormulesc();
					for (FormulesComplement fc : lifc) {
						String color = fc.getImage();
						if (!(liMonth.contains(color))) {
							liMonth.add(color);
						}
						if (!(listDays.contains(color))) {
							listDays.add(color);
						}
					}

				}
			}

			mapListMonths.put(monthTest, liMonth);
			mapListDays.put(days, listDays);

			if (year == y && month.equalsIgnoreCase(m)) {

				System.err.println("yera month eq");
				if (!(liDays1.contains(d))) {
					System.err.println("li days not contain: " + d);
					liDays1.add(d);
				} else {
					System.err.println("li day contain");
				}
			}

			if (months == null || !(months.equalsIgnoreCase(ldt.getMonth().getDisplayName(TextStyle.SHORT, local)))) {
				months = ldt.getMonth().getDisplayName(TextStyle.SHORT, local);

				if (!(monthsName.contains(months))) {
					monthsName.add(months);
				}
				// monthsName.add(months);
				System.err.println("month: " + months);
			}

		}
		mapListMonths.put(monthTest, liMonth);
		System.err.println("map list: " + mapListMonths.size());
		System.err.println("color list: " + liMonth.size());

		JSONObject jMontObject = new JSONObject(mapListMonths);
		PrimeFaces.current().ajax().addCallbackParam("mapM", jMontObject);

		JSONObject jDaysObject = new JSONObject(mapListDays);
		PrimeFaces.current().ajax().addCallbackParam("mapD", jDaysObject);
		// monthsName.add("Jan");
		System.err.println("map month json : " + jMontObject.length());
		System.err.println("map day json : " + jDaysObject.length());
		System.err.println("mnth list : " + monthsName.size());
		System.err.println("day list : " + liDays1.size());

		/*
		 * JSONArray jdays=new JSONArray(liDays1);
		 * PrimeFaces.current().ajax().addCallbackParam("days", jdays);
		 * 
		 * JSONArray json=new JSONArray(monthsName);
		 * 
		 * 
		 * PrimeFaces.current().ajax().addCallbackParam("month", months);
		 * 
		 * PrimeFaces.current().ajax().addCallbackParam("mon", json);
		 */
		// PrimeFaces.current().ajax().addCallbackParam("json1", json);
		System.err.println("last call");

	}

	public Set<TableUploadComplement> buildComplement(List<TableUpload> liTableUpload) {
		// TODO Auto-generated method stub
		Set<TableUploadComplement> liComplement = new HashSet<TableUploadComplement>();
		for (TableUpload t : liTableUpload) {

			tc = new TableUploadComplement();
			liB1 = new ArrayList<>();
			liFC1 = new ArrayList<>();

			liB = new HashSet<>();
			// liFC=new HashSet<>();

			tc.setNumUpload(t.getNumUpload()); // removed 19/05/26 .intValue());
			tc.setDescription(t.getDescription());
			tc.setFilename(t.getFilename());
			tc.setFiletype(t.getFiletype());
			tc.setUsername(t.getUsername());
			tc.setDateUpload(t.getDateUpload());
			tc.setTimeUpload(t.getTimeUpload());
			tc.setBeginAt(t.getBeginAt());
			tc.setColor(t.getColor());
			tc.setEndsAt(t.getEndsAt());
			tc.setEtatUpload(t.getEtatUpload());
			tc.setNewFilename(t.getNewFilename());
			tc.setOrgDestinataire(t.getOrgDestinataire());
			tc.setOrgOrdonnateur(t.getOrgOrdonnateur());
			tc.setImage(t.getImage());
			tc.setEnvoi(t.getEnvoi());

			// List<Bordereau> liBor = bService.getBordereauBytableUpload(t);
			// System.err.println("li bordereau: "+liBor.size());

			List<Bordereau> liB1 = (List<Bordereau>) t.getBordereau();   //cast added 28/7/21
			System.err.println("lib borde get " + liB1.size());

			// tc.setBordereau(liB);

			for (Bordereau b : liB1) {
				// System.err.println("j: "+j);
				// ++j;
				System.err.println("b: " + b.getBanque());

				liFC = new HashSet<>(); // new

				bord = new BordereauComplement();
				bord.setTableUploadC(tc);
				bord.setBanque(b.getBanque());
				bord.setBordereauId(b.getBordereauId());
				bord.setContrevaleur(b.getContrevaleur());
				bord.setCours(b.getCours());
				bord.setDatevaleur(b.getDatevaleur());
				bord.setMonnaie(b.getMonnaie());
				bord.setMontantglobal(b.getMontantglobal());
				bord.setNbrenregistrement(b.getNbrenregistrement());
				bord.setSensflux(b.getSensflux());
				bord.setTypedeclaration(b.getTypedeclaration());

				bord.setImage("b");
				bord.setColor("blue");

				List<Formules> liF = (List<Formules>) b.getFormules();  //cast added 28/7/21
				// System.err.println("b: "+b.getBanque());
				// List<Formules> liForm = fService.getFormule(b);
				System.err.println("li formule: " + liF.size());
				for (Formules f : liF) {
					fc = new FormulesComplement();
					// System.err.println("k: "+k);
					// k++;
					// System.err.println("k: "+k);
					System.err.println("f true: " + f.getFormule());
					fc.setBordereau(bord);
					fc.setCodeoperateur(f.getCodeoperateur());
					fc.setCodepays(f.getCodepays());
					
					fc.setContrevaleurf(f.getContrevaleurf());
					fc.setCoursf(f.getCoursf());
					fc.setDesignationdob(f.getDesignationdob());
					
					fc.setDesignationoperateur(f.getDesignationoperateur());
					fc.setDesignationoperateurC(false);
					fc.setDesignationpays(f.getDesignationpays());
					fc.setDesignationpaysC(false);
					fc.setDesignationoperation(f.getDesignationoperation());
					
					
					fc.setOperateur(f.getOperateur());
					
					fc.setRubrique(f.getRubrique());
					
					fc.setImage("b");
					
					fc.setDesignationoperateurColor("vide");
					
					fc.setDesignationpaysColor("vide");
					fc.setDesignationPayBP("ALGERIE");
					fc.setDesignationPayBPColor("green");
					fc.setDesignationOperateurBP("xxx xxx");
					fc.setDesignationOperateurBPColor("green");
					
					fc.setDesignationOperateurBPC(false);
					fc.setDesignationpaysC(false);
					
					fc.setFormule(f.getFormule());
					fc.setFormulesId(f.getFormulesId());
					fc.setMontant(f.getMontant());
					fc.setNumdomiciliation(f.getNumdomiciliation());
					fc.setReferencebanque(f.getReferencebanque());
					fc.setTarifdouanier(f.getTarifdouanier());
					// fServiceComplement.saveFormuleComplement(fc);

					liFC.add(fc);

				} /* formules */
				bord.setFormulesc(liFC);
				liB.add(bord);

			} /* bordereau */
			tc.setBordereau(liB);

			// tUpCompleService.saveTableComplement(tc); // old liTable.add(tc);
			liComplement.add(tc);
		}
		System.err.println("ret complem: " + liComplement.size());
//tUpCompleService.saveListTableComplement(liComplement);
		return liComplement;

	}

	public List<TableUploadComplement> buildComplementList(List<TableUpload> liTableUpload) {
		// TODO Auto-generated method stub
		List<TableUploadComplement> liComplement = new ArrayList<TableUploadComplement>();
		System.err.println("build");
				
		for (TableUpload t : liTableUpload) {

			tc = new TableUploadComplement();
			liB1 = new ArrayList<>();
			liFC1 = new ArrayList<>();

			liB = new HashSet<>();
			// liFC=new HashSet<>();

			tc.setNumUpload(t.getNumUpload()); // removed 19/05/26 .intValue());
			tc.setDescription(t.getDescription());
			tc.setFilename(t.getFilename());
			tc.setFiletype(t.getFiletype());
			tc.setUsername(t.getUsername());
			tc.setDateUpload(t.getDateUpload());
			tc.setTimeUpload(t.getTimeUpload());
			tc.setBeginAt(t.getBeginAt());
			tc.setColor(t.getColor());
			tc.setEndsAt(t.getEndsAt());
			tc.setEtatUpload(t.getEtatUpload());
			tc.setNewFilename(t.getNewFilename());
			tc.setOrgDestinataire(t.getOrgDestinataire());
			tc.setOrgOrdonnateur(t.getOrgOrdonnateur());
			tc.setImage(t.getImage());
			tc.setEnvoi(t.getEnvoi());

			// List<Bordereau> liBor = bService.getBordereauBytableUpload(t);
			// System.err.println("li bordereau: "+liBor.size());

			List<Bordereau> liB1 = (List<Bordereau>) t.getBordereau();   //cast added 28/7/21
			System.err.println("lib borde get " + liB1.size());

			// tc.setBordereau(liB);

			for (Bordereau b : liB1) {
				// System.err.println("j: "+j);
				// ++j;
				System.err.println("b: " + b.getBanque());

				liFC = new HashSet<>(); // new

				bord = new BordereauComplement();
				bord.setTableUploadC(tc);
				bord.setBanque(b.getBanque());
				bord.setBordereauId(b.getBordereauId());
				bord.setContrevaleur(b.getContrevaleur());
				bord.setCours(b.getCours());
				bord.setDatevaleur(b.getDatevaleur());
				bord.setMonnaie(b.getMonnaie());
				bord.setMontantglobal(b.getMontantglobal());
				bord.setNbrenregistrement(b.getNbrenregistrement());
				bord.setSensflux(b.getSensflux());
				bord.setTypedeclaration(b.getTypedeclaration());

				bord.setImage("b");
				bord.setColor("blue");
				
				bord.setDateBP(b.getDatevaleur());
				bord.setDateBank(null);

				List<Formules> liF = (List<Formules>) b.getFormules();  //cast added 28/7/21
				// System.err.println("b: "+b.getBanque());
				// List<Formules> liForm = fService.getFormule(b);
				System.err.println("li formule: " + liF.size());
				for (Formules f : liF) {
					fc = new FormulesComplement();
					// System.err.println("k: "+k);
					// k++;
					// System.err.println("k: "+k);
					System.err.println("f: " + f.getFormule());
					fc.setBordereau(bord);
					fc.setCodeoperateur(f.getCodeoperateur());
					
					fc.setCodepays(f.getCodepays());
					fc.setCodepaysC(false);
					fc.setCodepaysColor("vide");
					
					
					
					fc.setDesignationdob(f.getDesignationdob());
					fc.setDesignationdobC(false);
					fc.setDesignationdobColor("vide");
					
					fc.setDesignationoperateur(f.getDesignationoperateur());
					fc.setDesignationoperateurC(false);
					fc.setDesignationoperateurColor("vide");
					
					
					fc.setDesignationpays(f.getDesignationpays());
					fc.setDesignationpaysC(false);
					fc.setDesignationpaysColor("vide");
					
					fc.setRubrique(f.getRubrique());
					fc.setRubriqueC(false);
					fc.setRubriqColor("vide");
					
					fc.setOperateur(f.getOperateur());
					fc.setOperateurC(false);
					fc.setOperateurColor("vide");
					
					fc.setDesignationoperation(f.getDesignationoperation());
					fc.setDesignationoperationC(false);
					fc.setDesignationoperationColor("vide");
					
					fc.setFormule(f.getFormule());
					fc.setFormulesId(f.getFormulesId());
					fc.setMontant(f.getMontant());
					fc.setNumdomiciliation(f.getNumdomiciliation());
					
					
					fc.setReferencebanque(f.getReferencebanque());
					
					fc.setTarifdouanier(f.getTarifdouanier());
					
					fc.setContrevaleurf(f.getContrevaleurf());
					fc.setCoursf(f.getCoursf());					

					fc.setImage("b");
					fc.setColor("blue");

					
					
					fc.setDesignationpaysColor("vide");
					fc.setDesignationPayBP("ALGERIE");
					fc.setDesignationPayBPColor("green1");
					
					fc.setDesignationOperateurBPC(false);					
					fc.setDesignationOperateurBP("xxx xxx");
					fc.setDesignationOperateurBPColor("green1");
					
fc.setModeReglement(f.getModeReglement());
					// fServiceComplement.saveFormuleComplement(fc);

					liFC.add(fc);

				} /* formules */
				bord.setFormulesc(liFC);
				liB.add(bord);

			} /* bordereau */
			tc.setBordereau(liB);

			// tUpCompleService.saveTableComplement(tc); // old liTable.add(tc);
			liComplement.add(tc);
		}
		System.err.println("ret complem list: " + liComplement.size());
//tUpCompleService.saveListTableComplement(liComplement);
		return liComplement;

	}

	public String save() {
		System.err.println("li save :" + liTableComplement.size());

		/*
		 * System.err.println("op save: " + isOperateurC());
		 * System.err.println("op save: " + operateurC); System.err.println("pay save: "
		 * + codepaysC); System.err.println("rubri save: " + rubriqueC);
		 */
		valide = null;
		// System.err.println("ds save op 1: " + colorOperateur+" op:
		// "+fc.isOperateurC());
		for (TableUploadComplement t : liTableComplement) { // liTable) {

			Set<BordereauComplement> liB = t.getBordereau();
			for (BordereauComplement b : liB) {
				Set<FormulesComplement> liF = b.getFormulesc();
				for (FormulesComplement fc : liF) {
					valide = null;
					// if (colorOperateur.equalsIgnoreCase("red")) {

					
					if (fc.isDesignationoperateurC()) {
						
						fc.setDesignationoperateurColor("red1");
						valide = "complement";
					} else {
						fc.setDesignationoperateurColor("vide");
					}

					

					if (fc.isDesignationpaysC()) {
						
						fc.setDesignationpaysColor("red1");
						valide = "complement";
					} else {
						fc.setDesignationpaysColor("vide");
					}

					/*
					 * if(valide==null) { t.setEtatUpload("green"); t.setColor("00a65a");
					 * t.setImage("g"); }
					 */
					if (valide != null) {
						t.setEtatUpload("orange");
						t.setColor("f39c12");
						t.setImage("o");
						

						b.setImage("o");
						b.setColor("orange");
						fc.setColor("orange");
						fc.setImage("o");
					}
					System.err.println(
							"save valide: " + valide + " etat: " + t.getEtatUpload() + " color: " + t.getColor());
					// tUpCompleService.saveTableComplement(t);

					// t1=new TableUploadComplement(t.getFilename(),fc.getOperateurC(),
					// t.getUsername(),
					// fc.getRubriqueC());

				}

			}

			// TableUploadComplement t2=new
			// TableUploadComplement(t.getNumUpload(),String.valueOf(b.getSensflux()),
			// colorBsensF); liTable.add(t1);

			// liTable.add(t2);
			// tUpCompleService.saveTableComplement(t);
			try {
				tUpCompleService.saveListTableComplement(liTableComplement); // liTable);
			} catch (Exception e) {
				// TODO: handle exception
			}

		}

		// liTable.add(t1);
		// }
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
		

		System.err.println("change color list files");

		

		

		if (f.isDesignationoperateurC()) {
			f.setDesignationoperateurColor("red1");
		} else {
			f.setDesignationoperateurColor("vide");
		}

	

		if (f.isDesignationpaysC()) {
			f.setDesignationpaysColor("red1");
		} else {
			f.setDesignationpaysColor("vide");
		}
		
		if (f.isCodepaysC()) {
			f.setCodepaysColor("red1");
		} else {
			f.setCodepaysColor("vide");
		}
		
		if (f.isRubriqueC()) {
			f.setRubriqColor("red1");
		} else {
			f.setRubriqColor("vide");
		}
		
		if (f.isOperateurC()) {
			f.setOperateurColor("red1");
		} else {
			f.setOperateurColor("vide");
		}
		
		if (f.isDesignationoperationC()) {
			f.setDesignationoperationColor("red1");
		} else {
			f.setDesignationoperationColor("vide");
		}
		
		if (f.isDesignationdobC()) {
			f.setDesignationdobColor("red1");
		} else {
			f.setDesignationdobColor("vide");
		}

		

		

		

	}

	/* *********** change month ************** */

	public void handleMonthSelect(SelectEvent event) throws Exception {
		Date date1 = (Date) event.getObject();
		// Add facesmessage

		System.err.println("month dat: " + date1);
		System.err.println("handle month : " + listOfBordComplementView.size());
		List<BordereauComplement> listBordereauByDateValeur = bSeviceComplement.getListBordereauBy2ImageDateAsc("b",
				"p");// getListBordereauDateAsc();
		System.err.println("liost border by date: " + listBordereauByDateValeur.size());
		for (BordereauComplement b : listBordereauByDateValeur) {
			System.err.println("date val: " + b.getDatevaleur());
		}
		monthChangeDaysChange(listBordereauByDateValeur, date1);

	}

	public void handleDateSelect(SelectEvent event) {
		Date date2 = (Date) event.getObject();
		// Add facesmessage

		System.err.println("day dat: " + date2);
		// monthChangeDaysChange(listOfBordComplementView, date2);

	}

	public void monthChangeDaysChange(List<BordereauComplement> bord, Date dat) throws Exception {

		Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		System.err.println("loca from context: " + local);

		System.err.println("local: " + sessionMb.getLoca());
		System.err.println("local default: " + Locale.getDefault());
		Map<Integer, List<String>> mapListDays = new HashedMap<Integer, List<String>>();

		Map<String, List<String>> mapListMonths = new HashedMap<String, List<String>>();

		List<String> liMonth = new ArrayList<String>();
		List<String> listDays = new ArrayList<String>();
		// System.err.println("exec");
		String d1 = format1.format(dat);
		// firstDate=d1;
		try {
			date = format2.parse(d1);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.err.println("new date: " + date);
		// date=format2.format(dstr);

		LocalDate datSelect = convertDateTolocalDate(dat);

		// LocalDate ldt1= LocalDate.parse(bordereauComplement.getDatevaleur(),
		// fomatter);
		monthsName = new ArrayList<>();
		year = datSelect.getYear();
		month = datSelect.getMonth().getDisplayName(TextStyle.SHORT, local);
		day = datSelect.getDayOfMonth();
		// liDays1.add(day);

		String months = null, m = null;

		int days = 0, d = 0, y = 0;
		LocalDate ldt = null;

		for (BordereauComplement bc : bord) {

			/*
			 * monthsName=new ArrayList<>(); liDays=new ArrayList<>();
			 */
			// if(mapListDays.isEmpty()) {
			System.err.println("map day is empty");
			// ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
			ldt = bc.getDatevaleur();
			d = ldt.getDayOfMonth();
			y = ldt.getYear();
			m = ldt.getMonth().getDisplayName(TextStyle.SHORT, local);
			if (year == y && month.equalsIgnoreCase(m)) {
				// firstDate=format1.parse(bc.getDatevaleur());
				firstDate = convertToDateViaSqlDate(bc.getDatevaleur());
				if (days == 0) {
					days = ldt.getDayOfMonth();
					Set<FormulesComplement> lifc = bc.getFormulesc();
					for (FormulesComplement fc : lifc) {
						String color = fc.getImage();

						if (!(listDays.contains(color))) {
							listDays.add(color);
						}
					}
				} else {

					if (d == days) {
						Set<FormulesComplement> lifc = bc.getFormulesc();
						for (FormulesComplement fc : lifc) {
							String color = fc.getImage();

							if (!(listDays.contains(color))) {
								listDays.add(color);
							}
						}
					} else {
						mapListDays.put(days, listDays);
						listDays = new ArrayList<String>();
						days = d;
						Set<FormulesComplement> lifc = bc.getFormulesc();
						for (FormulesComplement fc : lifc) {
							String color = fc.getImage();

							if (!(listDays.contains(color))) {
								listDays.add(color);
							}
						}
					}

				}
				// ***ldt= LocalDate.parse(bc.getDatevaleur(), fomatter);
				// ***days=ldt.getDayOfMonth();
				// ***firstDate=convertToDateViaSqlTimes(ldt);

			}

		} /* fin bordereau for */
		if (days != 0 && !(listDays.isEmpty())) {
			mapListDays.put(days, listDays);
			JSONObject jDaysObjectChangMonth = new JSONObject(mapListDays);
			PrimeFaces.current().ajax().addCallbackParam("mapDayChangMonth", jDaysObjectChangMonth);
			System.err.println("map day chang month: " + mapListDays.size());
			System.err.println("map day chang month json: " + jDaysObjectChangMonth.length());
		} else {
			firstDate = dat;
			System.err.println("day: " + day);
			PrimeFaces.current().ajax().addCallbackParam("noDay", day);
			PrimeFaces.current().ajax().addCallbackParam("noMonth", month);
			FacesMessage msg = new FacesMessage("fatal", "No Bordereau existe for month: " + month);
			FacesContext.getCurrentInstance().addMessage("msgs", msg);
		}

		/*
		 * Gson gson=new Gson(); System.err.println("after new gson"); String data =
		 * gson.toJson(monthsName); System.err.println("data: "+data); //JsonArray
		 * json=new JsonParser().parse(data).getAsJsonArray();
		 */

		System.err.println("last call");

	}

	public LocalDate convertDateTolocalDate(Date d) {
		return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
	}

	public Date convertToDateViaSqlTimes(LocalDate dateToConvert) {
		return java.sql.Date.valueOf(dateToConvert);
	}

	/*
	 * public void changeColor() {
	 * 
	 * valide=null;
	 * System.err.println("chang color: "+isOperateurC()+" rubriq: "+isRubriqueC()
	 * +" code pay: "+isCodepaysC()); String summary = operateurC ? "Checked" :
	 * "Unchecked"; System.err.println("color pay : "+colorCodepays);
	 * System.err.println("color op : "+colorOperateur);
	 * System.err.println("color rub : "+colorRubrique);
	 * 
	 * if(summary.equalsIgnoreCase("Checked")) { System.err.println("yes");
	 * colorBtypeDec="red";
	 * 
	 * }
	 * 
	 * 
	 * if(isOperateurC()) {
	 * System.err.println("ds cahng color op : "+isOperateurC());
	 * colorOperateur="red"; //setImage("o"); } if(isCodeoperateurC()) {
	 * colorCodeOperateur="red"; //t.setImage("o");
	 * 
	 * } if(isCodepaysC()) {
	 * 
	 * System.err.println("ds cahng color pay : "+isOperateurC());
	 * colorCodepays="red"; //t.setImage("o"); } if(isContrevaleurfC()) {
	 * colorContreValeurf="red"; //t.setImage("o"); } if(isCoursfC()) {
	 * colorCoursf="red"; //t.setImage("o"); } if(isDesignationdobC()) {
	 * colorDesignationDob="red"; //t.setImage("o"); } if(isDesignationoperateurC())
	 * { colorDesignationOperateur="red"; //t.setImage("o"); }
	 * if(isDesignationoperationC()) { colorDesignationOperation="red"; //
	 * t.setImage("o"); } if(isDesignationpaysC()) { colorDesignationpays="red";
	 * //t.setImage("o"); } if(isFormuleC()) { colorFormule="red"; //
	 * t.setImage("o"); } if(isMontantC()) { colorMontant="red"; // t.setImage("o");
	 * } if(isNumdomiciliationC()) { colorNumDomiciliation="red"; //t.setImage("o");
	 * } if(isOperateurC()) { colorOperateur="red"; // t.setImage("o"); }
	 * if(isReferencebanqueC()) { colorReferenceBanque="red"; //t.setImage("o"); }
	 * if(isRubriqueC()) {
	 * System.err.println("ds cahng color rubr : "+isRubriqueC());
	 * colorRubrique="red"; //t.setImage("o"); } if(isTarifdouanierC()) {
	 * colorTarifDouanier="red"; // t.setImage("o"); }
	 * 
	 * if(valide==null) {
	 * 
	 * //t.setImage("g"); }
	 * 
	 * 
	 * 
	 * //PrimeFaces.current().executeScript("alert('adel')");
	 * //PrimeFaces.current().ajax().addCallbackParam("summary",summary); }
	 */

	public FileUploadService getFileUpService() {
		return fileUpService;
	}

	public List<TableUpload> getLiTableUpload() {
		return liTableUpload;
	}

	public void setLiTableUpload(List<TableUpload> liTableUpload) {
		this.liTableUpload = liTableUpload;
	}

	public String getColorBtypeDec() {
		return colorBtypeDec;
	}

	public void setColorBtypeDec(String colorBtypeDec) {
		this.colorBtypeDec = colorBtypeDec;
	}

	public String getColorBsensF() {
		return colorBsensF;
	}

	public void setColorBsensF(String colorBsensF) {
		this.colorBsensF = colorBsensF;
	}

	public String getColorBiD() {
		return colorBiD;
	}

	public void setColorBiD(String colorBiD) {
		this.colorBiD = colorBiD;
	}

	public String getColorFileType() {
		return colorFileType;
	}

	public void setColorFileType(String colorFileType) {
		this.colorFileType = colorFileType;
	}

	public String getColorUser() {
		return colorUser;
	}

	public void setColorUser(String colorUser) {
		this.colorUser = colorUser;
	}

	public FormulesComplement getFc() {
		return fc;
	}

	public void setFc(FormulesComplement fc) {
		this.fc = fc;
	}

	public TableUploadComplement getTc() {
		return tc;
	}

	public void setTc(TableUploadComplement tc) {
		this.tc = tc;
	}

	public BordereauComplement getBord() {
		return bord;
	}

	public void setBord(BordereauComplement bord) {
		this.bord = bord;
	}

	

	public void setFileUpService(FileUploadService fileUpService) {
		this.fileUpService = fileUpService;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public Date getDateInit() {
		return dateInit;
	}

	public void setDateInit(Date dateInit) {
		this.dateInit = dateInit;
	}

	public void setLiTable(Set<TableUploadComplement> liTable) {
		this.liTable = liTable;
	}

	public List<TableUploadComplement> getLiTable1() {
		return liTable1;
	}

	public void setLiTable1(List<TableUploadComplement> liTable1) {
		this.liTable1 = liTable1;
	}

	public List<FormulesComplement> getLiFC1() {
		return liFC1;
	}

	public void setLiFC1(List<FormulesComplement> liFC1) {
		this.liFC1 = liFC1;
	}

	public List<BordereauComplement> getLiB1() {
		return liB1;
	}

	public void setLiB1(List<BordereauComplement> liB1) {
		this.liB1 = liB1;
	}

	public void setLiFC(Set<FormulesComplement> liFC) {
		this.liFC = liFC;
	}

	public void setLiB(Set<BordereauComplement> liB) {
		this.liB = liB;
	}

	public Set<TableUploadComplement> getLiTable() {
		return liTable;
	}

	public Set<FormulesComplement> getLiFC() {
		return liFC;
	}

	public Set<BordereauComplement> getLiB() {
		return liB;
	}

	public List<TableUploadComplement> getLiTableComplement() {
		return liTableComplement;
	}

	public void setLiTableComplement(List<TableUploadComplement> liTableComplement) {
		this.liTableComplement = liTableComplement;
	}

	public Set<BordereauComplement> getSetBordereauC() {
		return setBordereauC;
	}

	public void setSetBordereauC(Set<BordereauComplement> setBordereauC) {
		this.setBordereauC = setBordereauC;
	}

	public BordereauComplement getBordereauC() {
		return bordereauC;
	}

	public void setBordereauC(BordereauComplement bordereauC) {
		this.bordereauC = bordereauC;
	}

	public Date getFirstDate() {
		return firstDate;
	}

	public void setFirstDate(Date firstDate) {
		this.firstDate = firstDate;
	}

	public List<String> getMonthsName() {
		return monthsName;
	}

	public void setMonthsName(List<String> monthsName) {
		this.monthsName = monthsName;
	}

	public List<Integer> getLiDays1() {
		return liDays1;
	}

	public void setLiDays1(List<Integer> liDays1) {
		this.liDays1 = liDays1;
	}

	public BordereauComplement getBordereauComplement() {
		return bordereauComplement;
	}

	public void setBordereauComplement(BordereauComplement bordereauComplement) {
		this.bordereauComplement = bordereauComplement;
	}

	public Set<BordereauComplement> getSetOfBordereauC() {
		return setOfBordereauC;
	}

	public void setSetOfBordereauC(Set<BordereauComplement> setOfBordereauC) {
		this.setOfBordereauC = setOfBordereauC;
	}

	public List<BordereauComplement> getListOfBordereauC() {
		return listOfBordereauC;
	}

	public void setListOfBordereauC(List<BordereauComplement> listOfBordereauC) {
		this.listOfBordereauC = listOfBordereauC;
	}

	public List<BordereauComplement> getListOfBordComplementView() {
		return listOfBordComplementView;
	}

	public void setListOfBordComplementView(List<BordereauComplement> listOfBordComplementView) {
		this.listOfBordComplementView = listOfBordComplementView;
	}

	public Date convertToDateViaSqlDate(LocalDate dateToConvert) {
		return java.sql.Date.valueOf(dateToConvert);
	}

}
