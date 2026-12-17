package dz.ba.portail.bean;

import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
//import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
//import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.html.HtmlInputText;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.faces.model.SelectItemGroup;
import javax.faces.view.ViewScoped;
//import javax.inject.Inject;
//import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.map.HashedMap;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
//import org.primefaces.event.TabChangeEvent;
//import org.primefaces.model.StreamedContent;
import org.primefaces.model.datepicker.DateMetadataModel;
import org.primefaces.model.datepicker.DefaultDateMetadata;
import org.primefaces.model.datepicker.DefaultDateMetadataModel;
import org.primefaces.model.datepicker.LazyDateMetadataModel;
import org.primefaces.model.tagcloud.DefaultTagCloudItem;
import org.primefaces.model.tagcloud.DefaultTagCloudModel;
import org.primefaces.model.tagcloud.TagCloudItem;
import org.primefaces.model.tagcloud.TagCloudModel;
import org.primefaces.shaded.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.dto.FileLightDTO;
import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.Nature_Document;
//import dz.ba.portail.model.Organisme1;
import dz.ba.portail.model.RedComplement;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.User;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.BordereauErrorService;
import dz.ba.portail.service.BordereauInfoService;
import dz.ba.portail.service.BordereauService;
import dz.ba.portail.service.FileUploadService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.NatureDocService;
import dz.ba.portail.service.RedComplementService;
import dz.ba.portail.service.TableUploadComplementService;
import dz.ba.portail.service.UserSercvice;
import dz.ba.portail.util.Utils;

// removed 24/02/26 @Named
@Component
@ViewScoped

// removed 25/02/26 @Transactional(rollbackFor = Exception.class)

//@Secured({ "ROLE_UPLOAD" })
public class FileUpTabView implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7822255126309339956L;
	
	private static final Logger LOGGER= LoggerFactory.getLogger(FileUpTabView.class);
	
	@Autowired
	FileUploadService fileUpService;

	@Autowired
	TableUploadComplementService tUpComplementService;

	
	@Autowired
	UserSercvice userService;

	
	@Autowired
	BordereauErrorService bErrorService;

	@Autowired
	BordereauService bordService;

	@Autowired
	BordereauComplementService bordereauComplementService;

	@Autowired
	BordereauInfoService bInfoService;
	
	@Autowired // removed 22/02/2026 @Inject
	SessionMB sessionMB;

	@Autowired
	FilesService fService;

	private User user;
	
	List<LocalDate> liBordereaDate = new ArrayList<LocalDate>();
	List<LocalDate> liBordereaCDate = new ArrayList<LocalDate>();

	
	SimpleDateFormat format = new SimpleDateFormat("MM/yyyy");
	// SimpleDateFormat format2 = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format1 = new SimpleDateFormat("dd/MM/yyyy");
	SimpleDateFormat format2 = new SimpleDateFormat("yyyy-MM-dd");
	// Map<String,Integer>typeDecMap=
	// private PDFOptions pdfOption;

	// ***private Set<BordereauComplement> liBordereauComplement = new HashSet<>();
	List<BordereauComplement> liBordereauComplement = new ArrayList<BordereauComplement>();

	private Map<String, List<String>> mapListMonths = new HashedMap<String, List<String>>();
	private Map<Integer, List<String>> mapListDays = new HashedMap<Integer, List<String>>();
	
	List<BordereauInfo> liBordInfo;
	private LocalDate datel;
	private LocalDate firstDatel;
	
	private List<Integer> invalidDays;

	private String yearDatePicker;
	private String yearPickerRange;

	private TagCloudModel model;
	Files fil;

	private List<BordereauInfo> liBorInfoCalend;

	private DateMetadataModel modelMonth = null;
	private DateMetadataModel modelDay = null;

	private DateMetadataModel lazyModel;
		
	@Autowired
	RedComplementService redService;

	private Map<String,String> mapMonth=new HashedMap<String, String>();
	private Map<Integer,String> mapDays=new HashedMap<Integer, String>();
	private List<LocalDate> liRedDate=new ArrayList<LocalDate>();

	List<RedComplement>  liRed=new ArrayList<RedComplement>();
	List<BordereauInfo> liBordereauInfoDateV=new ArrayList<BordereauInfo>();
	List<BordereauComplement> listBorComplement= new ArrayList<BordereauComplement>();

	private List<RedComplement> liRedCalendar;

	String idDirectionOrdonnateur = null;
	private String beginDate;
	private String pid2;
	private String organismeDest;
	private HtmlInputText pid;
	
	List<TableUpload> listUploads=new ArrayList<TableUpload>();
    List<TableUpload> liUpRed=new ArrayList<TableUpload>();
    List<TableUpload> liUpBlue=new ArrayList<TableUpload>();
    List<TableUpload> liUpGreen=new ArrayList<TableUpload>();
	
    private String seeCalendar;
	private String leg;
	
	private String fileGroup;
	private Files fileGroup1;
	private List<SelectItem> filesGroup;
	private String userHaveFileComplement;
	@Autowired
	NatureDocService nService;

	private String repportName;
	Set<Files> liNatureDocUser=null;
	
	LocalDate monthSelectDate;
	
	boolean containUpload;
	
	
	@PostConstruct
	public void init() {
		
		// removed 22/05/26 System.err.println("init new dash"); System.err.println("sessionMB.getOrg_abreviation() "+sessionMB.getOrg_abreviation());
	 	// removed 04/06/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
		// removed 22/05/26 System.setProperty("UserName", sessionMB.getCurrentUser());
		// removed 04/06/26 MDC.put("UserName", sessionMB.getCurrentUser());
		
		String today = LocalDate.now().toString(); // "2026-05-24"

		// Build the full relative path as the discriminator value
		String userFileKey = sessionMB.getOrg_abreviation() 
		                   + "/" + sessionMB.getOrg_abreviation() + "-" + today 
		                   + "/" + sessionMB.getCurrentUser() + "-" + today;
		// e.g. "BNA/BNA-2026-05-24/bna_x-2026-05-24"

		//MDC.put("BankName", sessionMB.getOrg_abreviation());   // keep for other uses
		//MDC.put("UserFileKey", userFileKey);    // used by SiftingAppender

		// Remove System.setProperty("UserName", ...) entirely
		
		
		LOGGER.info("Init FileUpTabView begin and user: "+sessionMB.getCurrentUser()+" Connected succesfully at -------> : "+Instant.now().getEpochSecond());
		//MDC.remove("BankName");
		//MDC.remove("UserName");
	//	boolean containEdit=		Utils.isUserInRole("ROLE_EDITCOMPLEMENT");
		boolean hasUploadRole=		Utils.isUserInRole("ROLE_UPLOAD");
		
		if (!hasUploadRole ) {
	        LOGGER.info("User has no Upload/Edit role — showing today's calendar only");
	     // removed 22/05/26  System.err.println("no upload , no edit");
	        firstDatel = LocalDate.now();
	        datel      = firstDatel;
	        seeCalendar = "n";
	        Locale loc = FacesContext.getCurrentInstance().getViewRoot().getLocale();
	        //Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
	        PrimeFaces.current().ajax().addCallbackParam("noDay",   firstDatel.getDayOfMonth());
	        PrimeFaces.current().ajax().addCallbackParam("noMonth", 
	            firstDatel.getMonth().getDisplayName(TextStyle.FULL, loc));
	        return; // ← on sort immédiatement, aucun autre appel BD
	    }
		
		// removed 22/05/26 System.err.println("init contain upload : "+hasUploadRole);
		
		filesGroup=new ArrayList<SelectItem>();
		SelectItemGroup exterieur=null;
	// removed 15/04/26 	List<Nature_Document> listNatureDocument=new ArrayList<Nature_Document>();
		
		/*  removed 15/04/26 pour eviter les requette vers Direction et Media TYpe et les autre entite inutilement
		 * 
		 * LOGGER.info("Before call get All Nature Documents");
		 * listNatureDocument=nService.getAllNatureDoc();
		 * LOGGER.info("After get All Documents OK with size of: "+listNatureDocument.
		 * size());
		 */
		// removed 22/05/26 LOGGER.info("Before call get All Files Affected to User: "+sessionMB.getCurrentUser());
	// removed 15/04/26 ****************************************************************************	user = userService.getUserFilesByUsername(sessionMB.getCurrentUser());
		List<FileLightDTO> files = userService.findUserFilesLight(sessionMB.getCurrentUser());
		// removed 22/05/26 System.err.println("list file user light : "+files.size());
		
		if (files == null || files.isEmpty()) {
			LOGGER.info("FileUploadTab View FileLightDTO is empty or null");
		    String message = sessionMB.getCurrentUser() + ". Aucun document n'est rattaché à votre compte.";
		    FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", message);
		    FacesContext.getCurrentInstance().addMessage("msgs", msg);						    
		     PrimeFaces.current().ajax().update("msgs");						    
		  }	else {

			// removed 22/05/26 LOGGER.info("After Call get all Files Affected to the User (DTO)");

			    //  GROUP BY natureDocument
			    Map<String, List<FileLightDTO>> grouped =
			        files.stream().collect(Collectors.groupingBy(FileLightDTO::getLibNatureDocument));

			    for (Map.Entry<String, List<FileLightDTO>> entry : grouped.entrySet()) {

			        String libNature = entry.getKey();
			        List<FileLightDTO> listUser = entry.getValue();

			        //System.err.println("NEW for nature list user stream: " + listUser.size());

			         exterieur = new SelectItemGroup(libNature);

			        if (!listUser.isEmpty()) {

			            // removed 22/05/26 LOGGER.info("List of Files Affected to the User is not Empty");

			            SelectItem[] selectItems = new SelectItem[listUser.size()];
			            int i = 0;

			            for (FileLightDTO f : listUser) {

			                if ("c".equalsIgnoreCase(f.getCalendarType())) {
			                    userHaveFileComplement = f.getCodeFile();
			                    repportName = f.getFilesname();
			                    LOGGER.info("User has File of type complement: " + f.getCodeFile());
			                }

			                selectItems[i++] = new SelectItem(f.getCodeFile(), f.getFilesname());
			            }

			            exterieur.setDescription(listUser.get(0).getDescriptionNatureDocument());
			            exterieur.setSelectItems(selectItems);

			            filesGroup.add(exterieur);
			        }
			    }
			}	
		
		/*  removed 15/04/26 
		 * 
		 * 
		if (user == null) {
			//System.err.println("user null");
			LOGGER.info("User has no File Affected");
			FacesMessage msg = new FacesMessage(sessionMB.getCurrentUser()+" n'a aucun rapport associé, contacter votre interlocuteur" );
		    FacesContext.getCurrentInstance().addMessage("msgs", msg);
			//throw new ViewExpiredException("User not found", "/expired.ba");
		}else {
			LOGGER.info("After Call get all Files Affected to the User");	
			liNatureDocUser=user.getSetFiles();
					for(Nature_Document n:listNatureDocument) {
						
					//  *******************************   removed 01/03/26 	List<Files> listUser=liNatureDocUser.stream().filter(e-> e.getNatureDocument().getLibNatureDocument()==n.getLibNatureDocument()).collect(Collectors.toList());
						List<Files> listUser=liNatureDocUser.stream().filter(e-> e.getNatureDocument().getLibNatureDocument().equals(n.getLibNatureDocument())).collect(Collectors.toList());
						System.err.println("NEW for nature list user stream: "+listUser.size());
						
						exterieur=new SelectItemGroup(n.getLibNatureDocument());
						if(listUser.size()!=0) {
							LOGGER.info("List of Files Affected to the User is not Empty");
							int i=0;
							SelectItem[] selectItems=new SelectItem[listUser.size()] ; 
							for(Files f:listUser) {
								//System.err.println("file user nature");
								if(f.getCalendarType().equalsIgnoreCase("c")) {
									//fileGroup=f.getFilesname();
									userHaveFileComplement=f.getCodeFile();
									repportName=f.getFilesname();
									LOGGER.info("User has File of type complement: "+f.getCodeFile());
								}
								SelectItem sel=new SelectItem(f.getCodeFile(), f.getFilesname());
								selectItems[i]=sel;
								i++;
								
								//exterieur=new SelectItemGroup(n.getLibNatureDocument(), n.getDescriptionNatureDocument(), false, selectItems);
								//filesGroup.add(exterieur);
							}
							//if(selectItems!=null) {
							//	exterieur=new SelectItemGroup(n.getLibNatureDocument(), n.getDescriptionNatureDocument(), false, selectItems);
							exterieur.setDescription(n.getDescriptionNatureDocument());
							exterieur.setSelectItems(selectItems);	
							filesGroup.add(exterieur);	
							//}
						}
						
						
						
						
					}
					//filesGroup.add(exterieur);
					
				
		}	
		
		*/
		
		
		model = new DefaultTagCloudModel(); // 30/6/21
		//System.err.println("user have file complement: "+userHaveFileComplement);
		if( userHaveFileComplement!=null  ) { //containEdit) {
			// removed 22/05/26 System.err.println("init contain edit and repport code: "+userHaveFileComplement);
			LOGGER.info("User has File of type complement --> construct TAG Cloud");
			leg="o";
			invalidDays = new ArrayList<>();
			invalidDays.add(6);
			invalidDays.add(0);
			LocalDate loc = null;
			List<BordereauComplement> liBorComplement1 = bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme());// ***idDirectionOrdonnateur);
			if (!(liBorComplement1.isEmpty())) {
				//System.err.println("li bordere not emty");
				// removed 22/05/26 LOGGER.info("List of Complements of the User is not Empty");
				int i = 1;
				for (BordereauComplement bc : liBorComplement1) {

					if (loc == null) {
						model.addTag(new DefaultTagCloudItem(String.valueOf(bc.getDatevaleur().getYear()), i));
						//System.err.println("loc null i: " + i);
						i++;
						//System.err.println("loc null i +: " + i);
					} else {
						if (bc.getDatevaleur().getYear() != loc.getYear()) {
							// removed 22/05/26 System.err.println("loc not i: " + i);
							if (i == 6) {
								//System.err.println("loc not i 6: " + i);
								i = 1;
								model.addTag(new DefaultTagCloudItem(String.valueOf(bc.getDatevaleur().getYear()), i));
							} else {
								//System.err.println("loc not i not 6: " + i);
								model.addTag(
										new DefaultTagCloudItem(String.valueOf(bc.getDatevaleur().getYear()), i++));
							}
							i++;
						}

					}

					loc = bc.getDatevaleur();
				}
			}

			BordereauInfo b = bInfoService.getFirstDateByOrganisme(sessionMB.getId_organisme());
			BordereauComplement bc = bordereauComplementService.getBordereauMinDateByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme());
			RedComplement redC=redService.getFirstDateByOrganisme(sessionMB.getId_organisme());
			
			if (bc == null) {
				// removed 22/05/26				System.err.println("bc null: ");
				if(redC==null) {
					if (b == null) {
						// removed 22/05/26 System.err.println("bc null b null");
						
						firstDatel = LocalDate.now();
						datel = firstDatel;
						LOGGER.info("No Min Date Found between -- Info * Complement * Red ---> First date is Now: "+firstDatel.toString());
						// removed 22/05/26 System.err.println("aucune min date ---> 1er envoi");
						int dWhite = firstDatel.getDayOfMonth();
						Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
						String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
						PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
						PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);


					} else {
						// removed 22/05/26 System.err.println("bc null b not");
						firstDatel = b.getDateValeur();
						datel = firstDatel;
						LOGGER.info("Min Date Found for -- Info  ---> First date is Now: "+firstDatel.toString());
					}
	
				}else {
					if(b==null) {
						firstDatel = redC.getDatevaleur();
						datel = firstDatel;
						LOGGER.info("Min Date Found for -- Red ---> First date is Now: "+firstDatel.toString());
					}else {
						if(redC.getDatevaleur().isAfter(b.getDateValeur())) {
							// removed 22/05/26System.err.println("bc null redC after b ");
							firstDatel = b.getDateValeur();
							datel = firstDatel;
							LOGGER.info("Min Date Found between -- Info * Red ---> First date is Info date Before Red date: "+firstDatel.toString());
						}else {
							// removed 22/05/26 System.err.println("bc null redC before b");
							firstDatel = redC.getDatevaleur();
							datel = firstDatel;
							LOGGER.info("Min Date Found between -- Info * Red ---> First date is Red date Before Info date: "+firstDatel.toString());
						}
				    }	
				}
				
			 } else {
				// removed 22/05/26 System.err.println("bc not null");  //firstDatel = bc.getDatevaleur();datel = firstDatel;
				if(redC==null) {
					// removed 22/05/26 System.err.println("redc null");
					firstDatel = bc.getDatevaleur();
					datel = firstDatel;
					LOGGER.info("Min Date Found for -- Complement ---> First date : "+firstDatel.toString());
				}else {
				
					if(redC.getDatevaleur().isAfter(bc.getDatevaleur())) {
						// removed 22/05/26 System.err.println("bc before redC bc: "+bc.getDatevaleur()+" redC: "+redC.getDatevaleur());
						firstDatel = bc.getDatevaleur();
						datel = firstDatel;
						LOGGER.info("Min Date Found between -- Complement * Red ---> First date is Complement date Before Red date: "+firstDatel.toString());
					}else {
						// removed 22/05/26 System.err.println("bc after redC :  bc: "+bc.getDatevaleur()+" redC: "+redC.getDatevaleur());
						firstDatel = redC.getDatevaleur();
						datel = firstDatel;
						LOGGER.info("Min Date Found between -- Complement * Red ---> First date is Red date Before Complement date: "+firstDatel.toString());
					}
				}	
			}
			
			// removed 22/05/26 System.err.println("firstdate init: "+firstDatel);   System.err.println("date month init: "+datel);
//liRed=redService.getAllRedByBanque(sessionMB.getId_organisme());

			// removed 22/05/26 LOGGER.info("Before Call services BD to get List -- Red * Info * Complement -- ");
liRed=redService.getAllRedByYearAndBanque(firstDatel.getYear(), sessionMB.getId_organisme());
//removed 22/05/26 System.err.println("red list init: "+liRed.size());


// liBordereauInfoDateV = bInfoService.getAllBordereauInfoByIdOrganisme(sessionMB.getId_organisme()); changed 4/12/21
liBordereauInfoDateV=bInfoService.getAllBordereauInfoByBanqueAndYear(firstDatel.getYear(), sessionMB.getId_organisme());			
//removed 22/05/26 System.err.println("list bord info init size: " + liBordereauInfoDateV.size());
			LocalDate minDate = null, minDateC=null, minRed=null;
			
			/* get bordereau complement set */ 
//listBorComplement = bordereauComplementService.getRealSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme()); changed 4/12/21
listBorComplement =bordereauComplementService.getBordereauComplementByYearAndImageAndOrgOrdonnateur(firstDatel.getYear(), "o", sessionMB.getId_organisme());			
//removed 22/05/26 System.err.println("li bord compleme init size: "+listBorComplement.size());

//removed 22/05/26 LOGGER.info("After Call to get Lists: --> Red size: "+liRed.size()+" --> Info size: "+liBordereauInfoDateV.size()+" --> Complement size: "+listBorComplement.size());			
		}else {  /* not contain edit */
			
			boolean containUpload=		Utils.isUserInRole("ROLE_UPLOAD");
			// removed 22/05/26 System.err.println("dashbord new contain UPLOAD : "+containUpload);
			if(containUpload) {
				// removed 22/05/26 System.err.println("dashbord new not contain edit contain upload");
				LOGGER.info("User has Only Upload Role Calling TraitementUpload from Init");
				leg="n";
				invalidDays = new ArrayList<>();
				invalidDays.add(5);
				invalidDays.add(6);
			    traitementUpload();  // added 28/12/21
				// removed 28/12/21  dashBord_NotBPNew("vide");
			}else {
				// removed 22/05/26 System.err.println("role not complement not upload");
				LOGGER.info("User has Not Upload Role neither Edit");
				firstDatel=LocalDate.now(); datel=firstDatel;
				int dWhite = firstDatel.getDayOfMonth();
				Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
				PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
				PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
			}
				
		}
		
		LOGGER.info("End Init Welcom : "+Instant.now().getEpochSecond());	
		//MDC.clear();  // added 3/4/25
	}   /* End init */
	
	
	public void dashBord_NotBPNew(String year) {
		
		
		// removed 22/05/26 System.err.println("dash not bp: year ---> "+year);
		String ye = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("year");
		// removed 22/05/26 System.err.println("year dash: " + ye);
		Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		// removed 22/05/26 System.err.println("dash not bp local: " + local);
		if(  year!=null  && !(year.equalsIgnoreCase("vide")) ) {
		//if(!(year.equalsIgnoreCase("vide"))) {
		  
			// removed 22/05/26 System.err.println("year dah not bp not vide");
			// removed 22/05/26 System.err.println("dash not bp file selected not null --> we must change request to only the file: "+fileGroup);
			LocalDate lo=null;
		if(fileGroup==null) {
			// removed 22/05/26   System.err.println("aucun fichier selectionne");
			   lo=fileUpService.getMinUploadByYearAndUsername(Integer.valueOf(year), sessionMB.getCurrentUser());  
		  }else {
			// removed 22/05/26  System.err.println("file selected: "+fileGroup);
			  lo=fileUpService.getMinUploadByYearAndUsernameAndCodeFile(Integer.valueOf(year), sessionMB.getCurrentUser(),fileGroup);
		  }
			 //lo=fileUpService.getMinUploadByYearAndUsername(Integer.valueOf(year), sessionMB.getCurrentUser());
		// removed 22/05/26  System.err.println("min date year not vide"); 
		  if(lo!=null) {
			  firstDatel=lo; datel=firstDatel;
			  if(fileGroup==null) {
				// removed 22/05/26  System.err.println("aucun fichier selectionne");
				  listUploads=fileUpService.getUploadsByYearAndUserName(firstDatel.getYear(), sessionMB.getCurrentUser());  
			  }else {
				// removed 22/05/26  System.err.println("file selected: "+fileGroup);
				  listUploads=fileUpService.getUploadsByYearAndUserNameAndCodeFile(firstDatel.getYear(),sessionMB.getCurrentUser(), fileGroup);
			  }
			  
			  //listUploads=fileUpService.getUploadsByYearAndUserName(firstDatel.getYear(), sessionMB.getCurrentUser());
				
				if(listUploads.size()==0) {
					// removed 22/05/26 System.err.println("uploads zero");
					liUpBlue=new ArrayList<TableUpload>(); liUpRed=new ArrayList<TableUpload>(); liUpGreen=new ArrayList<TableUpload>();
				
				}else {
					// removed 22/05/26 System.err.println("uploads not zero : "+listUploads.size());
					liUpRed=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("red")).collect(Collectors.toList());
					liUpBlue=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("blue")).collect(Collectors.toList());
					liUpGreen=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("green")).collect(Collectors.toList());
				
					// removed 22/05/26 System.err.println("li up red size: "+liUpRed.size()); System.err.println("li up blue: "+liUpBlue.size()); System.err.println("li up green: "+liUpGreen.size());
				LOGGER.info("li up red size: "+liUpRed.size()); LOGGER.info("li up blue: "+liUpBlue.size() ); LOGGER.info("li up green: "+liUpGreen.size());
				//traitementUpload();
				    
				
				}
		  }else {
			// removed 22/05/26   System.err.println("lo null ---> not now because yeardatepicker not null");
			  firstDatel=LocalDate.of(Integer.valueOf(year), 1, 1);
			 // firstDatel=LocalDate.now(); 
			  datel=firstDatel;
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
				PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
				liUpRed=new ArrayList<TableUpload>();
				liUpBlue=new ArrayList<TableUpload>();
				liUpGreen=new ArrayList<TableUpload>();
				listUploads=new ArrayList<TableUpload>();
				mapMonth=new HashedMap<String, String>();
				liBordereaCDate=new ArrayList<LocalDate>(); liBordereaDate=new ArrayList<LocalDate>(); liRedDate=new ArrayList<LocalDate>();
		  }
		  
		}else {
			// removed 22/05/26 System.err.println("dash not bp year vide");
			LOGGER.info("DashBord Not BP");
			TableUpload t=null;
			if(fileGroup==null) {
				// removed 22/05/26  System.err.println("aucun fichier selectionne");
				   t=fileUpService.findFirstByUsername(sessionMB.getCurrentUser()); 
			  }else {
				// removed 22/05/26  System.err.println("file selected: "+fileGroup);
				   t=fileUpService.findFirstByUsernameAndCodeFile(sessionMB.getCurrentUser(),fileGroup);
			  }
			
			
			// TableUpload t=fileUpService.findFirstByUsername(sessionMB.getCurrentUser());
			
			if(t==null) {
				// removed 22/05/26 System.err.println("t null first dat is now and ");
				if(monthSelectDate!=null) {
					// removed 22/05/26System.err.println("month select not null  --> month was selected and is first date: "+monthSelectDate);
					//firstDatel=LocalDate.now(); datel=firstDatel;
					int dWhite = monthSelectDate.getDayOfMonth();
					String monthWhite = monthSelectDate.getMonth().getDisplayName(TextStyle.FULL, local);
					PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
					PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
					liUpBlue=new ArrayList<TableUpload>(); liUpRed=new ArrayList<TableUpload>(); liUpGreen=new ArrayList<TableUpload>();
					
				}else {
					// removed 22/05/26System.err.println("month select null --> local date now");
					firstDatel=LocalDate.now(); datel=firstDatel;
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
					PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
					liUpBlue=new ArrayList<TableUpload>(); liUpRed=new ArrayList<TableUpload>(); liUpGreen=new ArrayList<TableUpload>();
				}
				
			}else {
				// removed 22/05/26 System.err.println("t not null");
			    if(monthSelectDate!=null) {
			    	// removed 22/05/26 System.err.println("month select not null ---> is first date: "+monthSelectDate);
			    	firstDatel=monthSelectDate; datel=firstDatel;
			    }else {
			    	// removed 22/05/26 System.err.println("month select date is null --> first date is for file");
			    	firstDatel=t.getDateUpload(); datel=firstDatel;
			    }
				
				//firstDatel=t.getDateUpload(); datel=firstDatel;
				if(fileGroup==null) {
					// removed 22/05/26   System.err.println(" t not null aucun fichier selectionne");
					  listUploads=fileUpService.getUploadsByYearAndUserName(firstDatel.getYear(), sessionMB.getCurrentUser());
				  }else {
					// removed 22/05/26  System.err.println("t not null file selected: "+fileGroup);
					  listUploads=fileUpService.getUploadsByYearAndUserNameAndCodeFile(firstDatel.getYear(), sessionMB.getCurrentUser(),fileGroup);
				  }
				
				//listUploads=fileUpService.getUploadsByYearAndUserName(firstDatel.getYear(), sessionMB.getCurrentUser());
				
				if(listUploads.size()==0) {
					// removed 22/05/26 System.err.println("uploads zero");
	//added 20/12/21
					liUpBlue=new ArrayList<TableUpload>(); liUpRed=new ArrayList<TableUpload>(); liUpGreen=new ArrayList<TableUpload>();
				}else {
					// removed 22/05/26 	System.err.println("uploads not zero : "+listUploads.size());
					liUpRed=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("red")).collect(Collectors.toList());
					liUpBlue=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("blue")).collect(Collectors.toList());
					liUpGreen=listUploads.stream().filter(e->e.getEtatUpload().equalsIgnoreCase("green")).collect(Collectors.toList());
				
					// removed 22/05/26 	System.err.println("li up red size: "+liUpRed.size()); System.err.println("li up blue: "+liUpBlue.size()); System.err.println("li up green: "+liUpGreen.size());
				
				//traitementUpload();
				    
				
				}
				
		     }  /*end upload null*/
			
		}
		
		
		
		
	} /* end dash not bp*/
	
	
	public void traitementUpload() {
		
		LocalDate minDate = null,minRed=null; 
		LocalDate minDateC = null;
		String foundDay="n";
		// removed 22/05/26 System.err.println("traitement upload ");
		Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		// removed 22/05/26 System.err.println("dash not bp local: " + local);
		String ye = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("year");
		//System.err.println("year dash new: " + ye);
		if(  yearDatePicker!=null  && !(yearDatePicker.equalsIgnoreCase("vide")) ) {
		//if(ye!=null && !(ye.equalsIgnoreCase("vide"))) {
			// removed 22/05/26 System.err.println("dash new contain year not null: "+ye);
			dashBord_NotBPNew(yearDatePicker);
			
		}else {
			dashBord_NotBPNew("vide");
		}
		
		
		liRedDate=new ArrayList<LocalDate>(); 	liBordereaDate=new ArrayList<LocalDate>(); liBordereaCDate=new ArrayList<LocalDate>();
		
		if (liUpBlue.size() == 0) {
			// removed 22/05/26 System.err.println("bord info size is empty");
		} else {
			for (TableUpload l : liUpBlue) {
				//System.err.println("date: " + l.getDateValeur());
				if (minDate == null) {
					minDate = l.getDateUpload();
				} else if (minDate.isAfter(l.getDateUpload())) {
					minDate = l.getDateUpload();
				}
				if (!(liBordereaDate.contains(l.getDateUpload()))) {
					liBordereaDate.add(l.getDateUpload());
				}
			}
		}
		
		if (liUpGreen.size() == 0) {
			// removed 22/05/26 System.err.println("li up green is empty");
		} else {
			for (TableUpload l : liUpGreen) {
				//System.err.println("date: " + l.getDatevaleur());
				if (minDateC == null) {
					minDateC = l.getDateUpload();
				} else if (minDateC.isAfter(l.getDateUpload())) {
					minDateC = l.getDateUpload();
				}
				if (!(liBordereaCDate.contains(l.getDateUpload()))) {
					liBordereaCDate.add(l.getDateUpload());
				}
			}
		}
	
		if (liUpRed.size() == 0) {
			// removed 22/05/26 System.err.println("li red1 is empty");
		} else {
			for (TableUpload l : liUpRed) {
				//System.err.println("date: " + l.getDatevaleur());
				if (minRed == null) {
					minRed = l.getDateUpload();
				} else if (minRed.isAfter(l.getDateUpload())) {
					minRed = l.getDateUpload();
				}
				if (!(liRedDate.contains(l.getDateUpload()))) {
					liRedDate.add(l.getDateUpload());
				}
			}
		}
		
		/*  à voir 
		 * 
		 * List<Integer> distinct_list = intlist.stream().distinct() 
                                  .collect(Collectors.toList()); 
		 * */
		
		
	/* start meta data*/
		// removed 22/05/26 	System.err.println("date green size: "+liBordereaCDate.size());System.err.println("date blue size: "+liBordereaDate.size());
	DefaultDateMetadata defMetaBlue= DefaultDateMetadata.builder().styleClass("blue").build();
	DefaultDateMetadata defMetaRed= DefaultDateMetadata.builder().styleClass("red50").build();
	DefaultDateMetadata defMetaGreen= DefaultDateMetadata.builder().styleClass("green").build();
	DefaultDateMetadata defMetaBlueRed= DefaultDateMetadata.builder().styleClass("bluered bluered::before").build();
	DefaultDateMetadata defMetaBlueGreen= DefaultDateMetadata.builder().styleClass("bluegreen bluegreen::before").build();
	DefaultDateMetadata defMetaRedGreen= DefaultDateMetadata.builder().styleClass("redgreen redgreen::before").build();
	DefaultDateMetadata defMetaRedBlueGreen= DefaultDateMetadata.builder().styleClass("redbluegreen redbluegreen::before redbluegreen::after").build();
	
	//DefaultDateMetadata defMetaOrange= DefaultDateMetadata.builder().styleClass("orange").build();
	//DefaultDateMetadata defMetaOrangeBlue= DefaultDateMetadata.builder().styleClass("orangeblue orangeblue::before").build();
	//DefaultDateMetadata defMetaOrangeRed= DefaultDateMetadata.builder().styleClass("redorange redorange::before").build();
	
	//DefaultDateMetadata defMetaOrangeBlueRed= DefaultDateMetadata.builder().styleClass("orangebluered orangebluered::before orangebluered::after").build();
	
	DefaultDateMetadata metadataDisabled = DefaultDateMetadata.builder().disabled(true).build(); 
        
	
	modelMonth=new DefaultDateMetadataModel();
	modelDay=new DefaultDateMetadataModel();
	// removed 22/05/26 System.err.println("first before add traitement upload: "+firstDatel);
	
	
	List<String> liMonth = new ArrayList<String>();
	List<String> listDays = new ArrayList<String>();
	 mapMonth=new HashedMap<String, String>();
	 mapDays=new HashedMap<Integer, String>();
	
	if(liBordereaCDate==null || liBordereaCDate .size()==0) {
		// removed 22/05/26 System.err.println("li up green empty");
		if(liBordereaDate==null ||liBordereaDate.size()==0) {
			
			// removed 03/06/26 System.err.println("li up green empty and blue also");	
		    if(liRedDate==null ||liRedDate.size()==0) {
		    	// removed 22/05/26 	System.err.println("li up green empty and blue and red also");
		    }else {
		    	for(LocalDate l:liRedDate) {   // faire une loop de 1 à 12 janvier à decembre
					//modelMonth.add(l, defMetaBlue);
					//modelDay.add(l, defMetaBlue);
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "red50");
					}
				}
				
		    // *** removed 12/04/22 	List<LocalDate> liInfoNewRemoveMonths=liBordereaDate.stream().filter(e -> e.getMonthValue()== firstDatel.getMonthValue()).collect(Collectors.toList());
		    	
		    	List<LocalDate> liInfoNewRemoveMonths=liRedDate.stream().filter(e -> e.getMonthValue()== firstDatel.getMonthValue()).collect(Collectors.toList());
				for(LocalDate l1: liInfoNewRemoveMonths) {
					if(!(liInfoNewRemoveMonths.contains(firstDatel))) {
						// System.err.println("first not in"); 
						foundDay="n";
					}
					if(!(mapDays.containsKey(l1.getDayOfMonth()))) {  // added 28/12/21
						   mapDays.put(l1.getDayOfMonth(), "r");   
						   modelDay.add(l1.minusDays(1), defMetaRed);
					   }
					
					// removed 28/12/21 modelDay.add(l1, defMetaRed);
				}

		    }
		
		}else {
			// removed 03/06/26 System.err.println("li up green empty and blue not");
			if( liRedDate.size()==0 && liBordereaDate.size()!=0 ){   //liRedDate==null && liBordereaDate!=null) {
				// removed 03/06/26 System.err.println("li up green empty and red also and blue not and size: "+liBordereaDate.size());
				for(LocalDate l:liBordereaDate) {   // faire une loop de 1 à 12 janvier à decembre
					//modelMonth.add(l, defMetaBlue);
					//modelDay.add(l, defMetaBlue);
					//System.err.println("map month: "+mapMonth.size()+" l: "+l.getMonth().getDisplayName(TextStyle.FULL, local));
					//System.err.println("contain: "+mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)));
					//System.err.println("li up green empty and red also and blue not l: "+l);
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//System.err.println("not month");
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");
					}
				}
				List<LocalDate> liInfoNewRemoveMonths=liBordereaDate.stream().filter(e -> e.getMonthValue()== firstDatel.getMonthValue()).collect(Collectors.toList());
				// removed 03/06/26 System.err.println("size day: "+liInfoNewRemoveMonths.size());
				for(LocalDate l1: liInfoNewRemoveMonths) {
					//System.err.println("map day: "+mapDays.size()+" l1: "+l1.getMonth().getDisplayName(TextStyle.FULL, local));
					//System.err.println("contain: "+mapDays.containsKey(l1.getMonth().getDisplayName(TextStyle.FULL, local)));
					//System.err.println("li up green empty and red also and blue not l1: "+l1);
					if(!(liInfoNewRemoveMonths.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in"); 
						foundDay="n";
					}
					if(!(mapDays.containsKey(l1.getDayOfMonth()))) { // added 28/12/21 
						//System.err.println("not map day l1: "+l1+" minus: "+l1.minusDays(1));   
						mapDays.put(l1.getDayOfMonth(), "b");   
						   modelDay.add(l1.minusDays(1), defMetaBlue);
					   }
					
					// removed 28/12/21 modelDay.add(l1, defMetaBlue);
				}
			}else {  // added 15/02/22
				
				// removed 03/06/26 System.err.println("li up green empty and red not and blue not and size: "+liBordereaDate.size());
				// removed 03/06/26 System.err.println("month commun red not 0");
				List<LocalDate> liSameMonth = liBordereaDate.stream()  //   list all same months
						.filter(f -> liRedDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("same -----------");
				// removed 03/06/26		liSameMonth.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonth) {
					// removed 03/06/26 System.err.println("month commun");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "red red::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liRedDate.contains(e) ).collect(Collectors.toList());
				
				liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDate.size()!=0) {
					if(!(liSameDate.contains(firstDatel))) {   // addded 25/12/21
						// removed 03/06/26 System.err.println("first not in"); 
						foundDay="n";
					}
					
					for(LocalDate l:liSameDate) {
					   //if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						 //  mapDays.put(l.getDayOfMonth(), "bo");
						   modelDay.add(l.minusDays(1), defMetaBlueRed);  //  tester aussi ls.of
					   //}
					   
				   }
				}
				
			}
			
			
		}
	}else {
		// removed 03/06/26 System.err.println("li green date not null");
		
		if(liBordereaDate.size()==0 && liRedDate.size() ==0) {
			// removed 03/06/26 System.err.println("li green date not null but blue null and red null");
			for(LocalDate l:liBordereaCDate) {  // revoir la boucle pour les mois de l'annee
				//modelMonth.add(l, defMetaOrange);
				if(!(liBordereaCDate.contains(firstDatel))) {
					// removed 03/06/26	System.err.println("first not in"); 
					foundDay="n";
				}
				if(!(mapDays.containsKey(l.getDayOfMonth()))) {  // added 28/12/21 
					   mapDays.put(l.getDayOfMonth(), "g");   
					   modelDay.add(l.minusDays(1), defMetaGreen);
				   }
				// removed 28/12/21 modelDay.add(l, defMetaGreen);
			}
		}else {
			// removed 03/06/26 System.err.println("li green date not null and blue not null");  // *******    list1.retainAll(list2);
			
			/* only blue */
			if(liRedDate.size()==0) {
				// removed 03/06/26 System.err.println("only blue red 0");
				List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("month in blue  -----------");
				// removed 03/06/26 liMonthInfoNotInComp.forEach(System.out::println);
				
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthInfoNotInComp) {
					// removed 03/06/26 	System.err.println("month blue not in green");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
					}
				}
				// removed 03/06/26 System.err.println("remove from blue not contain in green");
				liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthInfoNotInComp.size()!=0) {
					if(!(liMonthInfoNotInComp.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in");
						foundDay="n";
					}
					for(LocalDate l:liMonthInfoNotInComp) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "b");   
						   modelDay.add(l.minusDays(1), defMetaBlue);
					   }
					   
				   }
				}

			}else {
				// removed 03/06/26 System.err.println("only blue red not 0");
				List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement les mois qui n'existe pas ds les autres
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("month in blue  -----------");
				// removed 03/06/26 	liMonthInfoNotInComp.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthInfoNotInComp) {
					// removed 03/06/26 System.err.println("month blue not in green");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
					}
				}
				// removed 03/06/26 System.err.println("remove from blue not contain in green");
				liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthInfoNotInComp.size()!=0) {
				   for(LocalDate l:liMonthInfoNotInComp) {
					   if(!(liMonthInfoNotInComp.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in");
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "b");   
						   modelDay.add(l.minusDays(1), defMetaBlue);
					   }
					   
				   }
				}

				
			}  /* end only blue*/
			
			
			
			/* only red */
			if(liRedDate.size()==0) {
				// removed 03/06/26 System.err.println("only red red 0");
				
			}else {
				// removed 03/06/26 System.err.println("only blue red not 0");
				List<LocalDate> liMonthRedNotInOthers = liRedDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liBordereaDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("month in red  -----------");
				liMonthRedNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthRedNotInOthers) {
					// removed 03/06/26 System.err.println("month red not others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "red50");  // removed 28/11/21  "orangeblue");
					}
				}
				// removed 03/06/26 System.err.println("remove from red not contain in others");
				liMonthRedNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthRedNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthRedNotInOthers) {
					   if(!(liMonthRedNotInOthers.contains(firstDatel))) {
						// removed 03/06/26	System.err.println("first not in"); 
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "r");   
						   modelDay.add(l.minusDays(1), defMetaRed);
					   }
					   
				   }
				}

				
			}   /* end only red */
			
			
			
			
			/* only green */
			if(liRedDate.size()==0) {
				// removed 03/06/26 System.err.println("only green red 0");
				List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("month in green  -----------");
				liMonthOrangeNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthOrangeNotInOthers) {
					// removed 03/06/26 System.err.println("month green not in others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "green");  // removed 28/11/21  "orangeblue");
					}
				}
				// removed 03/06/26 System.err.println("remove from orange not contain in others");
				liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthOrangeNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthOrangeNotInOthers) {
					   if(!(liMonthOrangeNotInOthers.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in"); 
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "g");   
						   modelDay.add(l.minusDays(1), defMetaGreen);
					   }
					   
				   }
				}

			}else {
				// removed 03/06/26 System.err.println("only green red not 0");
				List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("month in green  -----------");
				// removed 03/06/26 liMonthOrangeNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthOrangeNotInOthers) {
					// removed 03/06/26 System.err.println("month green not in others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "green");  // removed 28/11/21  "orangeblue");
					}
				}
				// removed 03/06/26 System.err.println("remove from green not contain in other");
				liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthOrangeNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthOrangeNotInOthers) {
					   if(!(liMonthOrangeNotInOthers.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in"); 
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "g");   
						   modelDay.add(l.minusDays(1), defMetaGreen);
					   }
					   
				   }
				}

				
			}  /* end only orange*/
			
			
			
			
			
    /*   ce qui est commun entre info et complement    */
	
			
			// removed car on aura que les date commune et non ts les mois List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());

			/* months commun */
			if(liRedDate.size()==0) {
				// removed 03/06/26 System.err.println("month commun red 0");
				List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("same red 0 -----------");
				// removed 03/06/26		liSameMonth.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonth) {
					// removed 03/06/26 System.err.println("month commun");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "bluegreen bluegreen::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());
				
				liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDate.size()!=0) {
				   for(LocalDate l:liSameDate) {
					   if(!(liSameDate.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in"); 
							foundDay="n";
						}
					   //if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						 //  mapDays.put(l.getDayOfMonth(), "bo");
						   modelDay.add(l.minusDays(1), defMetaBlueGreen);  //  tester aussi ls.of
					   //}
					   
				   }
				}
				
			}else{
				// removed 03/06/26 System.err.println("month commun red not 0");
				
		/* same between all */		
				List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                    .anyMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 System.err.println("same red not 0-----------");
				// removed 03/06/26		liSameMonth.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonth) {
					// removed 03/06/26 System.err.println("month commun");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "redbluegreen redbluegreen::before redbluegreen::after");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) && liRedDate.contains(e) ).collect(Collectors.toList());
				
				liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDate.size()!=0) {
				   for(LocalDate l:liSameDate) {
					   if(!(liSameDate.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in");
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "rbg");
						   modelDay.add(l.minusDays(1), defMetaRedBlueGreen);  //  tester aussi ls.of
					   }
					   
				   }
				}
			
		/* commun between blue orange*/	
				List<LocalDate> liSameMonthBlueOrange = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 	System.err.println("same blue green -----------");
				// removed 03/06/26 		liSameMonthBlueOrange.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthBlueOrange) {
					// removed 03/06/26 System.err.println("month commun blue green");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "bluegreen bluegreen::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateBlueOrange=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e)).collect(Collectors.toList());
				
				liSameDateBlueOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateBlueOrange.size()!=0) {
				   for(LocalDate l:liSameDateBlueOrange) {
					   if(!(liSameDateBlueOrange.contains(firstDatel))) {
						// removed 03/06/26	System.err.println("first not in");
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "bg");
						   modelDay.add(l.minusDays(1), defMetaBlueGreen);  //  tester aussi ls.of
					   }
					   
				   }
				}
				
		/* commun blue red */
				
				List<LocalDate> liSameMonthBlueRed = liBordereaDate.stream()  //   list all same months
						.filter(f -> liRedDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 	System.err.println("same blue red -----------");
				// removed 03/06/26		liSameMonthBlueRed.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthBlueRed) {
					// removed 03/06/26 System.err.println("month commun blue red");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "bluered bluered::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateBlueRed=liBordereaDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
				
				liSameDateBlueRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateBlueRed.size()!=0) {
				   for(LocalDate l:liSameDateBlueRed) {
					   if(!(liSameDateBlueRed.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in");
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "br");
						   modelDay.add(l.minusDays(1), defMetaBlueRed);  //  tester aussi ls.of
					   }
					   
				   }
				}
				
	/*  commun orange red */
				
				List<LocalDate> liSameMonthOrangeRed = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liRedDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same green red -----------");
				// removed 03/06/26 	liSameMonthOrangeRed.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthOrangeRed) {
					// removed 03/06/26 System.err.println("month commun red green");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "redgreen redgreen::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateOrangeRed=liBordereaCDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
				
				liSameDateOrangeRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateOrangeRed.size()!=0) {
				   for(LocalDate l:liSameDateOrangeRed) {
					   if(!(liSameDateOrangeRed.contains(firstDatel))) {
						// removed 03/06/26 System.err.println("first not in");
							foundDay="n";
						}
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "rg");
						   modelDay.add(l.minusDays(1), defMetaRedGreen);  //  tester aussi ls.of
					   }
					   
				   }
				}
			
			
			}  /* end commun red not 0*/
			
			
					
			
			/*  end same date  */
			
/* only date background  blue OR orange OR red  not Months        */
			
			
			if(liRedDate.size()==0) {
				// removed 03/06/26 System.err.println("only blue date same month red 0");
				List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
						.filter(f -> liBordereaCDate.stream()
						                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             ))
						.collect(Collectors.toList());
				// removed 03/06/26 	System.err.println("same month not same date blue-----------");
				// removed 03/06/26 	liSameMonthNotDateBlue.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				//remove added to get only for the month of the view 
				liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				for(LocalDate ls: liSameMonthNotDateBlue) {     
					if(!(liSameMonthNotDateBlue.contains(firstDatel))) {
						//System.err.println("first not in"); 
						foundDay="n";
					}
					//modelMonth.add(ls, defMetaOrangeBlue);   
					//System.err.println("ds loop model: "+ls);
					modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
				}
			}else {
				//System.err.println("only blue date same month red not 0");
			List<LocalDate> liBlue=liBordereaDate.stream().filter(e -> !liBordereaCDate.contains(e) && !liRedDate.contains(e) 
					               && e.getMonthValue()==firstDatel.getMonthValue())

						.collect(Collectors.toList());
						//System.err.println("li date blue only same month first date-----------");
			// removed 03/06/26 		liBlue.forEach(System.out::println);

				
				List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
						.filter(f -> liBordereaCDate.stream()
						                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liRedDate.stream()
						                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date blue-----------");
				//liSameMonthNotDateBlue.forEach(System.out::println);  
				// soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				//remove added to get only for the month of the view 
				
				//liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				//System.err.println("only blue date after remove");
				// removed 03/06/26 	liBlue.forEach(System.out::println);
				
				for(LocalDate ls: liBlue) {     
					if(!(liBlue.contains(firstDatel))) {
						//System.err.println("first not in"); 
						foundDay="n";
					}
					//modelMonth.add(ls, defMetaOrangeBlue);   
					//System.err.println("ds loop model: "+ls);
					modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
				}
			}
			
			
			// DATE ORANGE //
			
			if(liRedDate.size()==0) {
				//System.err.println("date green red 0");
				List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date green -----------");
				// removed 03/06/26 	liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				for(LocalDate ls: liSameMonthNotDateOrange) {     
					if(!(liSameMonthNotDateOrange.contains(firstDatel))) {
						//System.err.println("first not in"); 
						foundDay="n";
					}
					//modelMonth.add(ls, defMetaOrangeBlue);   
					//System.err.println("ds loop model orange: "+ls);
					modelDay.add(ls.minusDays(1), defMetaGreen);  //  tester aussi ls.of
				}
			}else {
				//System.err.println("date orange red not 0");
				List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liRedDate.stream()
						                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date green-----------");
				//liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				List<LocalDate> liOrange=liBordereaCDate.stream().filter(e -> !liBordereaDate.contains(e) && !liRedDate.contains(e) 
			               && e.getMonthValue()==firstDatel.getMonthValue() )
						.collect(Collectors.toList());
				// removed 03/06/26 		liOrange.forEach(System.out::println);
				// liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				for(LocalDate ls: liOrange) {     
					if(!(liOrange.contains(firstDatel))) {
						//System.err.println("first not in"); 
						foundDay="n";
					}
					//modelMonth.add(ls, defMetaOrangeBlue);   
					//System.err.println("ds loop model orange: "+ls);
					modelDay.add(ls.minusDays(1), defMetaGreen);  //  tester aussi ls.of
				}
			}
			
			
			//  DATE RED //
			 
			 
			if(liRedDate.size()==0) {
				//System.err.println("date red 0 aucune date red");
			}else {
			   // System.err.println("date red not o");	
			    List<LocalDate> liSameMonthNotDateRed = liRedDate.stream()  // Red date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liBordereaCDate.stream()
						                                     .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date Red-----------");
				//liSameMonthNotDateRed.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				
				// du mois qui ne correspondant pas au mois de firstdate
				
				//liSameMonthNotDateRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				List<LocalDate> liRedOnly=liRedDate.stream().filter(e -> !liBordereaDate.contains(e) && !liBordereaCDate.contains(e) 
			               && e.getMonthValue()==firstDatel.getMonthValue() )
						.collect(Collectors.toList());
				// removed 03/06/26 	liRedOnly.forEach(System.out::println);
				
				for(LocalDate ls: liRedOnly) {     
					if(!(liRedOnly.contains(firstDatel))) {
						//System.err.println("first not in"); 
						foundDay="n";
					}
					//modelMonth.add(ls, defMetaOrangeBlue);   
					//System.err.println("ds loop model orange: "+ls);
					modelDay.add(ls.minusDays(1), defMetaRed);  //  tester aussi ls.of
				}
			}
			
			
/* END  only date background  blue OR orange OR red * /
			
			
		
			
			/* li complement not in info */
           // List<LocalDate> liNotSameDateComplement=liBordereaCDate.stream().filter(e -> !liBordereaDate.contains(e) ).collect(Collectors.toList());
			
			//System.err.println("not same date complement not in info: ");
			//				liNotSameDateComplement.forEach(System.out::println);
			
			
			
		 }  /*  li blue not empty  */
	  
	  }  /*  li green not  empty  */
	
	//System.err.println("end");
	//System.err.println("map size: "+mapMonth.size());
	//System.err.println("map: "+mapMonth.containsValue("blue"));
	
	if(monthSelectDate!=null) {
		//System.err.println("at end month select not null tester si le premier jour de ce mois choisi est contenue ds model days");
		
		if(foundDay.equalsIgnoreCase("n")) {
			  //System.err.println("at end not found day of first date");
			  int dWhite = firstDatel.getDayOfMonth();
				Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
				PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
				//PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
			}
	}
	
	
	JSONObject jMontObject = new JSONObject(mapMonth);
	PrimeFaces.current().ajax().addCallbackParam("mapMonth", jMontObject);
	
		
		
}   /* end traitement upload */
	
	
	//public String dashBord() {}      /*   End dashbord old  */
	
	//private void dashBord_NotBP(String ye, String orgRemote) {}   /*  ENd dashBord Old not BP */
	
	
	//public void handleMonthSelect(SelectEvent<LocalDate> event) {}  /* End handle month Old*/
	
	//private void handle_NotBP(String ye, LocalDate date1) {}  /* Handle Month Old Not BP*/
	
	
	public void handleDateSelect(SelectEvent<LocalDate> event) {
		// Date date2 = event.getObject();

		SecurityContext context = SecurityContextHolder.getContext();
		if (context == null) {
			//System.err.println("context null");
		}
		Authentication authentication = context.getAuthentication();
		if (authentication == null) {
			// removed 03/06/26	System.err.println("auth null");
		}

		String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
		//System.err.println("current: " + currentUser);

		ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
		HttpServletRequest req = (HttpServletRequest) ec.getRequest();
		//System.err.println("req user: " + req.getRemoteUser());
		//System.err.println("req uri: " + req.getRequestURI());
		LocalDate date2 = event.getObject();
		// Add facesmessage
		
		//System.err.println("pid2: " + pid2);

		/*
		 * String val = (String) pid.getValue(); System.err.println("date val: " + val);
		 */

		//System.err.println("id direction: " + idDirectionOrdonnateur);

		//System.err.println("day dat: " + date2);
		
		
		//System.err.println("date select li bordere: " + liBordereauComplement.size());
		// liBordereauComplement =
		// bordereauComplementService.getSetBordereauByImageAndOrgOrdonnateur("o",
		// sessionMB.getId_organisme());//***idDirectionOrdonnateur);

		// ***LocalDate d=convertDateTolocalDate(date2);

liBordereauComplement = bordereauComplementService.getSetBordereauByDateAndImageAndOrgOrdonnateur(date2, "o",sessionMB.getId_organisme()); // ***idDirectionOrdonnateur);
//System.err.println("date select complement: "+ liBordereauComplement.size());
boolean contain = Utils.isUserInRole("ROLE_EDITCOMPLEMENT");
		//System.err.println("contain: " + contain);
        liBorInfoCalend=new ArrayList<BordereauInfo>();
		if (contain) {

			//System.err.println("select date complement size: " + liBordereauComplement.size());
			if (   liBordereauComplement.size() != 0) {    //pid2 != null && pid2.equalsIgnoreCase("BP") && liBordereauComplement.size() != 0) {
				//System.err.println("org bp li complement non vide");
				try {
					// ExternalContext ec= FacesContext.getCurrentInstance().getExternalContext();
					// redirect("/Corrections.ba");
					ec.redirect(ec.getApplicationContextPath() + "/Corrections.ba/" + date2);// New);

					// FacesContext.getCurrentInstance().getExternalContext().redirect("editComplement.xhtml?SelectedDate="+date2New);
					// FacesContext.getCurrentInstance().responseComplete();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					//System.err.println("exception redirect");
					//e.printStackTrace();
				}
			} else if ( liBordereauComplement.size() == 0) {            //pid2 != null && pid2.equalsIgnoreCase("BP") && liBordereauComplement.size() == 0) {
				//System.err.println("org bp list complment 0");
//FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,"Avertissement", "Aucune Formule à Completer pour la date du : " + date2));
				
                 
				liBorInfoCalend=bInfoService.getAllByDateValAndIdOrg(date2, sessionMB.getId_organisme());
				liRedCalendar=redService.getRedByDateAndBanque(date2, sessionMB.getId_organisme());
				
				//System.err.println("date select red list : "+ liRedCalendar.size());
				//System.err.println("date select info list: "+liBorInfoCalend.size());

				if(liBorInfoCalend.size()==0) {
					//System.err.println("b info size 0");
					if(liRedCalendar.size()==0) {
						//System.err.println("date select info et red null");
FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,"Avertissement", "Aucune données pour la date du : " + date2));

					}else {
						//System.err.println("date select info vide but red not ");
						PrimeFaces.current().ajax().update("manage-product-content");
						PrimeFaces.current().executeScript("PF('dlgLogin').show();");
					}
				}else {
					//System.err.println("date select binfo not 0");
					
										//PrimeFaces.current().dialog().openDynamic("bInfo",options,null);
					PrimeFaces.current().ajax().update("manage-product-content");
					PrimeFaces.current().executeScript("PF('dlgLogin').show();");
					
					
				}

			}

			else if (pid2 != null && !(pid2.equalsIgnoreCase("BP"))) {
				//System.err.println("org autre");
				try {
					// ExternalContext ec= FacesContext.getCurrentInstance().getExternalContext();
					ec.redirect(ec.getApplicationContextPath() + "/FilesUploaded.ba/" + pid2 + "/"
							+ idDirectionOrdonnateur + "/" + date2);
					// FacesContext.getCurrentInstance().getExternalContext().redirect("calendrier.xhtml?orgD="+pid2+"&orgO="+idDirectionOrdonnateur);
					// FacesContext.getCurrentInstance().responseComplete();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					//System.err.println("exception redirect");
					//e.printStackTrace();
				}
			}

		} else {
			//System.err.println("not contain ");
			boolean consult = Utils.isUserInRole("ROLE_CONSULTER");
			boolean consultBP = Utils.isUserInRole("ROLE_CONSULTBP");
			boolean bankManager = Utils.isUserInRole("ROLE_BANK_MANAGER");
			//System.err.println("contain: " + consult);
			if ( liBordereauComplement.size() != 0) {   //pid2 != null && pid2.equalsIgnoreCase("BP") && liBordereauComplement.size() != 0) {
				//System.err.println("org bp but not role edit complement and li comple not empty");
				FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,
						"Avertissement",
						"Vous n'avez pas les autorisations requises pour completer le Bordereau, contacter votre interlocuteur"));

			}else if ( liBordereauComplement.size() == 0) { //pid2 != null && pid2.equalsIgnoreCase("BP") && liBordereauComplement.size() == 0) {
				//System.err.println("org bp but not role edit complement and li compleme empty");
				
				if(bankManager) {
					liBorInfoCalend=bInfoService.getAllByDateValAndIdOrg(date2, sessionMB.getId_organisme());
					
					liBorInfoCalend=bInfoService.getAllByDateValAndIdOrg(date2, sessionMB.getId_organisme());
					liRedCalendar=redService.getRedByDateAndBanque(date2, sessionMB.getId_organisme());
					
					//System.err.println("date select red list : "+ liRedCalendar.size());
					//System.err.println("date select info list: "+liBorInfoCalend.size());

					if(liBorInfoCalend.size()==0) {
						//System.err.println("b info size 0");
						if(liRedCalendar.size()==0) {
							//System.err.println("date select info et red null");
	FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,"Avertissement", "Aucune données pour la date du : " + date2));

						}else {
							//System.err.println("date select info vide but red not ");
							PrimeFaces.current().ajax().update("manage-product-content");
							PrimeFaces.current().executeScript("PF('dlgLogin').show();");
						}
					}else {
						//System.err.println("date select binfo not 0");
						
											//PrimeFaces.current().dialog().openDynamic("bInfo",options,null);
						PrimeFaces.current().ajax().update("manage-product-content");
						PrimeFaces.current().executeScript("PF('dlgLogin').show();");
						
						
					}

				}
				
				
				
				

			}
			
			
			else if (pid2 != null && !(pid2.equalsIgnoreCase("BP"))) {
				//System.err.println("consult org autre");
				try {
					// change 27/6/21
					// FacesContext.getCurrentInstance().getExternalContext().redirect("calendrier.xhtml?orgD="+pid2+"&orgO="+idDirectionOrdonnateur);

					ec.redirect(ec.getApplicationContextPath() + "/FilesUploaded.ba/" + pid2 + "/"
							+ idDirectionOrdonnateur + "/" + date2);

					// FacesContext.getCurrentInstance().responseComplete();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					//System.err.println("exception redirect");
					//e.printStackTrace();
				}
			}

			// FacesContext.getCurrentInstance().addMessage("msgs", new
			// FacesMessage(FacesMessage.SEVERITY_FATAL,"ERROR","Vous n'avez pas le
			// droit"));
		}

		/*
		 * change 30/6/21 if(liBordereauComplement.isEmpty()) {
		 * 
		 * FacesContext.getCurrentInstance().addMessage("msgs", new
		 * FacesMessage(FacesMessage.SEVERITY_WARN,
		 * "Warning","Aucune Formule à Completer pour la date du : "+date2 ));
		 */

		//JSONObject jMontObject = new JSONObject(mapListMonths);
		//PrimeFaces.current().ajax().addCallbackParam("mapM", jMontObject);

		JSONObject jDaysObject = new JSONObject(mapListDays);
		PrimeFaces.current().ajax().addCallbackParam("mapD", jDaysObject);
		
		JSONObject jMontObject = new JSONObject(mapMonth);
		PrimeFaces.current().ajax().addCallbackParam("mapMonth", jMontObject);

	}  /* End Handle Date Select */
	
	/*
	 * else {
	 * 
	 * try { boolean ret=
	 * FacesContext.getCurrentInstance().getPartialViewContext().isAjaxRequest();
	 * if(!ret) { System.err.println("ret true"); PartialResponseWriter pRW=
	 * FacesContext.getCurrentInstance().getPartialViewContext().
	 * getPartialResponseWriter();
	 * FacesContext.getCurrentInstance().getExternalContext().setResponseContentType
	 * ("text/xml"); FacesContext.getCurrentInstance().getExternalContext().
	 * setResponseCharacterEncoding("UTF-8");
	 * FacesContext.getCurrentInstance().getExternalContext().addResponseHeader(
	 * "Cache-Control", "no-cache"); pRW.startDocument();
	 * pRW.redirect("portailBA/user/edit_complement.xhtml?SelectedDate=date2");
	 * pRW.endDocument();
	 * 
	 * }
	 * 
	 * FacesContext.getCurrentInstance().getExternalContext().redirect(
	 * "editComplement.xhtml?SelectedDate="+date2New);
	 * FacesContext.getCurrentInstance().responseComplete();
	 * 
	 * 
	 * } catch (IOException e) { // TODO Auto-generated catch block
	 * e.printStackTrace(); }
	 */

	// ** }

	// monthChangeDaysChange(listOfBordComplementView, date2);

	// } change 30/6/21

	public void onSelectNew(SelectEvent<TagCloudItem> event) {
		TagCloudItem item = event.getObject();
		String lab = item.getLabel();
		//System.err.println("year cloud: " + lab);
		mapMonth=new HashedMap<String, String>();
							
			//System.err.println("firstdate cloud new : "+firstDatel);   System.err.println("date month new: "+datel);
			
//BordereauInfo b = bInfoService.getFirstDateByOrganisme(sessionMB.getId_organisme());
//BordereauComplement bc = bordereauComplementService.getBordereauMinDateByImageAndOrgOrdonnateur("o",sessionMB.getId_organisme());
//RedComplement redC=redService.getFirstDateByOrganisme(sessionMB.getId_organisme());
				LocalDate bc=null,  b=null,  rc=null;
bc=bordereauComplementService.getMinBcByYearAndImageAndOrgOrdonnateur(Integer.valueOf(lab), "o", sessionMB.getId_organisme());
b=bInfoService.getMinInfoByYearAndImageAndOrgOrdonnateur(Integer.valueOf(lab), sessionMB.getId_organisme());
rc=redService.getMinRedByYearAndBanque(Integer.valueOf(lab), sessionMB.getId_organisme());
//System.err.println("bc cloud: "+bc); System.err.println("b cloud: "+b);System.err.println("rc cloud: "+rc);				

if (bc == null) {
					//System.err.println("bc null: ");
					if(rc==null) {
						if (b == null) {
							//System.err.println("bc null rc null b null");
							firstDatel = LocalDate.now();
							datel = firstDatel;

						} else {
							//System.err.println("bc null b not");
							firstDatel = b;
							datel = firstDatel;
						}

					}else {
						if(b==null) {
							firstDatel = rc;
							datel = firstDatel;
						}else {
							if(rc.isAfter(b)) {
								//System.err.println("bc null redC after b ");
								firstDatel = b;
								datel = firstDatel;
							}else {
								//System.err.println("bc null redC before b");
								firstDatel = rc;
								datel = firstDatel;
							}
					    }	
					}
					
				 } else {
					//System.err.println("bc not null");  //firstDatel = bc.getDatevaleur();datel = firstDatel;
					if(rc==null) {
						//System.err.println("rc null");
						firstDatel = bc;
						datel = firstDatel;
					}else {
					
						if(rc.isAfter(bc)) {
							//System.err.println("bc before redC bc: "+bc+" redC: "+rc);
							firstDatel = bc;
							datel = firstDatel;
						}else {
							//System.err.println("bc after redC :  bc: "+bc+" redC: "+rc);
							firstDatel = rc;
							datel = firstDatel;
						}
				   }
				 }
				
			//System.err.println("firstdate select new: "+firstDatel);   System.err.println("date month select new: "+datel);
			//liRed=redService.getAllRedByBanque(sessionMB.getId_organisme());
			liRed=redService.getAllRedByYearAndBanque(firstDatel.getYear(), sessionMB.getId_organisme());
			//System.err.println("red list cloud: "+liRed.size());

			//liBordereauInfoDateV = bInfoService.getAllBordereauInfoByIdOrganisme(sessionMB.getId_organisme()); changed 4/12/21
			liBordereauInfoDateV=bInfoService.getAllBordereauInfoByBanqueAndYear(firstDatel.getYear(), sessionMB.getId_organisme());			
			//System.err.println("list bord info cloud size: " + liBordereauInfoDateV.size());
				LocalDate minDate = null, minDateC=null, minRed=null;
				
				/* get bordereau complement set */ 
			//listBorComplement = bordereauComplementService.getRealSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme()); changed 4/12/21
			listBorComplement =bordereauComplementService.getBordereauComplementByYearAndImageAndOrgOrdonnateur(firstDatel.getYear(), "o", sessionMB.getId_organisme());			
			//System.err.println("li bord compleme cloud size: "+listBorComplement.size());

			Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
			//System.err.println("loca from context: " + local);
				dashBordAll(local);

   }  /*End On Select NEW */
	
	
	public void onSelect(SelectEvent<TagCloudItem> event) {}  /* End On Select Old */
	
	
	public void handleMonthSelectNew(SelectEvent<LocalDate> event) {
		// Date date1 = event.getObject();
		//LocalDate date1 = event.getObject();
		

		
		
		monthSelectDate=event.getObject();  //added 25/12/12
		//System.err.println("handle select month new: "+monthSelectDate);
		
		//  removed 25/12/21 int monthVal=date1.getMonthValue();
		int monthVal=monthSelectDate.getMonthValue();
		
		//rcNew([{name:'month', value:'vide'},{name:'year', value:'vide'}])
		//PrimeFaces.current().executeScript("rcNew([ { name:'month', value:"+monthVal+" }, {name:'year', value:'vide'}  ])");
		// executer remote commande from here

		//dashBordNew(date1,0);
	
		
		/*
		 * boolean containEdit= Utils.isUserInRole("ROLE_EDITCOMPLEMENT");
		 * System.err.println("dashbord new contain edit : "+containEdit);
		 * 
		 * String month =
		 * FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap
		 * ().get("month"); System.err.println("month dash new: " + month);
		 * 
		 * String ye =
		 * FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap
		 * ().get("year"); System.err.println("year dash new: " + ye);
		 */		
		
		firstDatel=monthSelectDate; datel=monthSelectDate;  Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		
		//System.err.println("local from context : " + local);
		
		/* added 25/12/21 */
		
		int dWhite = firstDatel.getDayOfMonth();
		String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
		if(!(mapMonth.containsKey(monthWhite))) {
			//System.err.println("handle month select not conoatin: "+monthWhite);
			PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
			PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
		}else {
			//System.err.println("handle month contain month: "+monthWhite);
			//dashBordAll(local);
		}

		dashBordNew();

		monthSelectDate=null;  // reinitialise apres le calcule du dashbord
		
		/*  */
		String q="adel";
		
		if (!(q.equalsIgnoreCase("adel"))) {         //   removed 25/12/21  (containEdit) {
			
//mapListMonths=new HashedMap<String, List<String>>();
//mapListDays=new HashedMap<Integer, List<String>>();
			//System.err.println("handle month not adel");
			invalidDays = new ArrayList<>();
			invalidDays.add(6);
			invalidDays.add(0);
			//System.err.println("firstdate month: "+firstDatel);   System.err.println("date month: "+datel);
			//System.err.println("date info: "+liBordereauInfoDateV.size());  System.err.println("date compl: "+listBorComplement.size());
			
			int dWhite1 = firstDatel.getDayOfMonth();
			String monthWhite1 = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
			if(!(mapMonth.containsKey(monthWhite))) {
				//System.err.println("handle month select not conoatin: "+monthWhite1);
				PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite1);
				PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite1);
			}else {
				//System.err.println("handle month contain month: "+monthWhite);
				//dashBordAll(local);
			}
			
						
		//  removed 25/12/21  dashBordAll(local);
			
			
		
		} /* end contain edit complement */ 
		
		
		
		
	
	} /* End Month Select New */

	
	public void dashBordAll(Locale local) {
		//System.err.println("dash all");
		

		String containFirstDate="n";
		LocalDate minDate = null, minDateC=null, minRed=null;
		
		liRedDate=new ArrayList<LocalDate>();
		
		liBordereaDate=new ArrayList<LocalDate>(); liBordereaCDate=new ArrayList<LocalDate>();
		
		if (liBordereauInfoDateV.size() == 0) {
			//System.err.println("bord info size is empty");
		} else {
			for (BordereauInfo l : liBordereauInfoDateV) {
				//System.err.println("date: " + l.getDateValeur());
				if (minDate == null) {
					minDate = l.getDateValeur();
				} else if (minDate.isAfter(l.getDateValeur())) {
					minDate = l.getDateValeur();
				}
				if (!(liBordereaDate.contains(l.getDateValeur()))) {
					liBordereaDate.add(l.getDateValeur());
				}
			}
		}
		
		if (listBorComplement.size() == 0) {
			//System.err.println("bord compleme size is empty");
		} else {
			for (BordereauComplement l : listBorComplement) {
				//System.err.println("date: " + l.getDatevaleur());
				if (minDateC == null) {
					minDateC = l.getDatevaleur();
				} else if (minDateC.isAfter(l.getDatevaleur())) {
					minDateC = l.getDatevaleur();
				}
				if (!(liBordereaCDate.contains(l.getDatevaleur()))) {
					liBordereaCDate.add(l.getDatevaleur());
				}
			}
		}
	
		if (liRed.size() == 0) {
			//System.err.println("li red1 is empty");
		} else {
			for (RedComplement l : liRed) {
				//System.err.println("date: " + l.getDatevaleur());
				if (minRed == null) {
					minRed = l.getDatevaleur();
				} else if (minRed.isAfter(l.getDatevaleur())) {
					minRed = l.getDatevaleur();
				}
				if (!(liRedDate.contains(l.getDatevaleur()))) {
					liRedDate.add(l.getDatevaleur());
				}
			}
		}
		
		/*  à voir 
		 * 
		 * List<Integer> distinct_list = intlist.stream().distinct() 
                                  .collect(Collectors.toList()); 
		 * */
		
		
	/* start meta data*/
	//System.err.println("date compleme size: "+liBordereaCDate.size());System.err.println("date info size: "+liBordereaDate.size());
	DefaultDateMetadata defMetaBlue= DefaultDateMetadata.builder().styleClass("blue").build();
	DefaultDateMetadata defMetaRed= DefaultDateMetadata.builder().styleClass("red50").build();
	DefaultDateMetadata defMetaOrange= DefaultDateMetadata.builder().styleClass("orange").build();
	DefaultDateMetadata defMetaOrangeBlue= DefaultDateMetadata.builder().styleClass("orangeblue orangeblue::before").build();
	DefaultDateMetadata defMetaOrangeRed= DefaultDateMetadata.builder().styleClass("redorange redorange::before").build();
	DefaultDateMetadata defMetaBlueRed= DefaultDateMetadata.builder().styleClass("bluered bluered::before").build();
	DefaultDateMetadata defMetaOrangeBlueRed= DefaultDateMetadata.builder().styleClass("orangebluered orangebluered::before orangebluered::after").build();
	
	DefaultDateMetadata metadataDisabled = DefaultDateMetadata.builder().disabled(true).build(); 
        
	
	lazyModel = new LazyDateMetadataModel() {
        @Override
        public void loadDateMetadata(LocalDate start, LocalDate end) {
            add(LocalDate.now().withDayOfMonth(5), metadataDisabled);
            add(LocalDate.now().withDayOfMonth(15), defMetaBlue);
            add(LocalDate.now().withDayOfMonth(20), defMetaOrangeBlue);
        }
    };
	
	modelMonth=new DefaultDateMetadataModel();
	modelDay=new DefaultDateMetadataModel();
	//System.err.println("first before add: "+firstDatel);
	
	
	
	//modelDay.add(firstDatel, defMetaOrangeBlue);
	//setFirstDatel(LocalDate.now().withDayOfMonth(10));
	//System.err.println("first add: "+firstDatel);
	//modelDay.add(LocalDate.now().withDayOfMonth(5), metadataDisabled);
	//modelDay.add(LocalDate.now().withDayOfMonth(15), defMetaBlue);
	
	//modelDay.add(LocalDate.now().withDayOfMonth(20), defMetaOrangeBlue);
	//modelMonth.add(firstDatel, defMetaOrangeBlue);
	
	List<String> liMonth = new ArrayList<String>();
	List<String> listDays = new ArrayList<String>();
	 mapMonth=new HashedMap<String, String>();
	 mapDays=new HashedMap<Integer, String>();
	
	if(liBordereaCDate ==null) {
		//System.err.println("li bore comple empty");
		if(liBordereaDate==null) {
			//System.err.println("li bore comple empty and info also");	
		}else {
			//System.err.println("li bore comple empty and info not");
			
			for(LocalDate l:liBordereaDate) {   // faire une loop de 1 à 12 janvier à decembre
				//modelMonth.add(l, defMetaBlue);
				//modelDay.add(l, defMetaBlue);
				if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
					mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");
				}
			}
			List<LocalDate> liInfoNewRemoveMonths=liBordereaDate.stream().filter(e -> e.getMonthValue()== firstDatel.getMonthValue()).collect(Collectors.toList());
			for(LocalDate l1: liInfoNewRemoveMonths) {
				modelDay.add(l1, defMetaBlue);
			}
			
			if((liInfoNewRemoveMonths.contains(firstDatel))) {
				containFirstDate="o";
			}
			
		}
	}else {
		//System.err.println("li bor complement date not null");
		
		if(liBordereaDate==null) {
			//System.err.println("li bor complemebt date not null but info null");
			for(LocalDate l:liBordereaCDate) {  // revoir la boucle pour les mois de l'annee
				//modelMonth.add(l, defMetaOrange);
				modelDay.add(l, defMetaOrange);
				
				if((liBordereaCDate.contains(firstDatel))) {
					containFirstDate="o";
				}
			}
		}else {
			//System.err.println("li bor complemebt date not null and info not null");  // *******    list1.retainAll(list2);
			
			/* only blue */
			if(liRedDate.size()==0) {
				//System.err.println("only blue red 0");
				List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				//System.err.println("month in info  -----------");
				// removed 03/06/26		liMonthInfoNotInComp.forEach(System.out::println);
				
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthInfoNotInComp) {
					//System.err.println("month info not in comp");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
					}
				}
				//System.err.println("remove from info not contain in comp");
				liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthInfoNotInComp.size()!=0) {
				   for(LocalDate l:liMonthInfoNotInComp) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "b");   
						   modelDay.add(l.minusDays(1), defMetaBlue);
					   }
					   
				   }
				   
				   if((liMonthInfoNotInComp.contains(firstDatel))) {
						containFirstDate="o";
					}
				}

			}else {
				//System.err.println("only blue red not 0");
				List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement les mois qui n'existe pas ds les autres
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("month in info  -----------");
				// removed 03/06/26 		liMonthInfoNotInComp.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthInfoNotInComp) {
					//System.err.println("month info not in comp");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
					}
				}
				//System.err.println("remove from info not contain in comp");
				liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthInfoNotInComp.size()!=0) {
				   for(LocalDate l:liMonthInfoNotInComp) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "b");   
						   modelDay.add(l.minusDays(1), defMetaBlue);
					   }
					   
				   }
				   if((liMonthInfoNotInComp.contains(firstDatel))) {
						containFirstDate="o";
					}
				
				}

				
			}  /* end only blue*/
			
			
			
			/* only red */
			if(liRedDate.size()==0) {
				//System.err.println("only red red 0");
				
			}else {
				//System.err.println("only blue red not 0");
				List<LocalDate> liMonthRedNotInOthers = liRedDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaCDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liBordereaDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("month in red  -----------");
				// removed 03/06/26		liMonthRedNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthRedNotInOthers) {
					//System.err.println("month red not others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "red50");  // removed 28/11/21  "orangeblue");
					}
				}
				//System.err.println("remove from red not contain in others");
				liMonthRedNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthRedNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthRedNotInOthers) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "r");   
						   modelDay.add(l.minusDays(1), defMetaRed);
					   }
					   
				   }
				   
				   if((liMonthRedNotInOthers.contains(firstDatel))) {
						containFirstDate="o";
					}
				}

				
			}   /* end only red */
			
			
			
			
			/* only orange */
			if(liRedDate.size()==0) {
				//System.err.println("only orange red 0");
				List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
				//System.err.println("month in Orange  -----------");
				// removed 03/06/26		liMonthOrangeNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthOrangeNotInOthers) {
					//System.err.println("month orange not in others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orange");  // removed 28/11/21  "orangeblue");
					}
				}
				//System.err.println("remove from orange not contain in others");
				liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthOrangeNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthOrangeNotInOthers) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "o");   
						   modelDay.add(l.minusDays(1), defMetaOrange);
					   }
					   
				   }
				   
				   if((liMonthOrangeNotInOthers.contains(firstDatel))) {
						containFirstDate="o";
					}
				}

			}else {
				//System.err.println("only orange red not 0");
				List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
						.filter(f -> liBordereaDate.stream()
						                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("month in orange  -----------");
				// removed 03/06/26		liMonthOrangeNotInOthers.forEach(System.out::println);
				int dWhite = firstDatel.getDayOfMonth();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
				
				
				
				for(LocalDate l:liMonthOrangeNotInOthers) {
					//System.err.println("month orange not in others");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orange");  // removed 28/11/21  "orangeblue");
					}
				}
				//System.err.println("remove from orange not contain in other");
				liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liMonthOrangeNotInOthers.size()!=0) {
				   for(LocalDate l:liMonthOrangeNotInOthers) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "o");   
						   modelDay.add(l.minusDays(1), defMetaOrange);
					   }
					   
				   }
				   
				   if((liMonthOrangeNotInOthers.contains(firstDatel))) {
						containFirstDate="o";
					}
				}

				
			}  /* end only orange*/
			
			
			
			
			
    /*   ce qui est commun entre info et complement    */
	
			
			// removed car on aura que les date commune et non ts les mois List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());

			/* months commun */
			if(liRedDate.size()==0) {
				//System.err.println("month commun red 0");
				List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same -----------");
				// removed 03/06/26			liSameMonth.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonth) {
					//System.err.println("month commun");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangeblue orangeblue::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());
				
				liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDate.size()!=0) {
				   for(LocalDate l:liSameDate) {
					   //if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						 //  mapDays.put(l.getDayOfMonth(), "bo");
						   modelDay.add(l.minusDays(1), defMetaOrangeBlue);  //  tester aussi ls.of
					   //}
					   
				   }
				   
				   if((liSameDate.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
				
			}else{
				//System.err.println("month commun red not 0");
				
		/* same between all */		
				List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             )).filter(g -> liRedDate.stream()
						                    .anyMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same -----------");
				// removed 03/06/26			liSameMonth.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonth) {
					//System.err.println("month commun");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangebluered orangebluered::before orangebluered::after");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) && liRedDate.contains(e) ).collect(Collectors.toList());
				
				liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDate.size()!=0) {
				   for(LocalDate l:liSameDate) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "bor");
						   modelDay.add(l.minusDays(1), defMetaOrangeBlueRed);  //  tester aussi ls.of
					   }
					   
				   }
				   
				   if((liSameDate.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
			
		/* commun between blue orange*/	
				List<LocalDate> liSameMonthBlueOrange = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same blue orange -----------");
				// removed 03/06/26			liSameMonthBlueOrange.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthBlueOrange) {
					//System.err.println("month commun blue orange");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangeblue orangeblue::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateBlueOrange=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e)).collect(Collectors.toList());
				
				liSameDateBlueOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateBlueOrange.size()!=0) {
				   for(LocalDate l:liSameDateBlueOrange) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "bo");
						   modelDay.add(l.minusDays(1), defMetaOrangeBlue);  //  tester aussi ls.of
					   }
					   
				   }
				   
				   if((liSameDateBlueOrange.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
				
		/* commun blue red */
				
				List<LocalDate> liSameMonthBlueRed = liBordereaDate.stream()  //   list all same months
						.filter(f -> liRedDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same blue red -----------");
				// removed 03/06/26		liSameMonthBlueRed.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthBlueRed) {
					//System.err.println("month commun blue orange");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "bluered bluered::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateBlueRed=liBordereaDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
				
				liSameDateBlueRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateBlueRed.size()!=0) {
				   for(LocalDate l:liSameDateBlueRed) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "br");
						   modelDay.add(l.minusDays(1), defMetaBlueRed);  //  tester aussi ls.of
					   }
					   
				   }
				   
				   if((liSameDateBlueOrange.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
				
	/*  commun orange red */
				
				List<LocalDate> liSameMonthOrangeRed = liBordereaCDate.stream()  //   list all same months
						.filter(f -> liRedDate.stream()
						                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
						                             ))
						.collect(Collectors.toList());
						//System.err.println("same orange red -----------");
				// removed 03/06/26		liSameMonthOrangeRed.forEach(System.out::println);
								
				/* traitement month commun */
				
				for(LocalDate l:liSameMonthOrangeRed) {
					//System.err.println("month commun red orange");
					if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
					}
					
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "redorange redorange::before");
					}
				}
				
				/* date commune */
				List<LocalDate> liSameDateOrangeRed=liBordereaCDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
				
				liSameDateOrangeRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameDateOrangeRed.size()!=0) {
				   for(LocalDate l:liSameDateOrangeRed) {
					   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
						   mapDays.put(l.getDayOfMonth(), "or");
						   modelDay.add(l.minusDays(1), defMetaOrangeRed);  //  tester aussi ls.of
					   }
					   
				   }
				   
				   if((liSameDateOrangeRed.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
			
			
			}  /* end commun red not 0*/
			
			
					
			
			/*  end same date  */
			
/* only date background  blue OR orange OR red  not Months        */
			
			
			if(liRedDate.size()==0) {
				//System.err.println("only blue date same month red 0");
				List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
						.filter(f -> liBordereaCDate.stream()
						                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date blue-----------");
				// removed 03/06/26		liSameMonthNotDateBlue.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				//remove added to get only for the month of the view 
				liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liSameMonthNotDateBlue.size()!=0) {
					for(LocalDate ls: liSameMonthNotDateBlue) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model: "+ls);
						modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
					}
					
					if((liSameMonthNotDateBlue.contains(firstDatel))) {
						containFirstDate="o";
					}
				}	
				
			}else {
				//System.err.println("only blue date same month red not 0");
			List<LocalDate> liBlue=liBordereaDate.stream().filter(e -> !liBordereaCDate.contains(e) && !liRedDate.contains(e) 
					               && e.getMonthValue()==firstDatel.getMonthValue())

						.collect(Collectors.toList());
						//System.err.println("li date blue only same month first date-----------");
			// removed 03/06/26		liBlue.forEach(System.out::println);

				
				List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
						.filter(f -> liBordereaCDate.stream()
						                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liRedDate.stream()
						                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date blue-----------");
				//liSameMonthNotDateBlue.forEach(System.out::println);  
				// soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				//remove added to get only for the month of the view 
				
				//liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				//System.err.println("only blue date after remove");
				// removed 03/06/26 		liBlue.forEach(System.out::println);
				if(liBlue.size()!=0) {
					for(LocalDate ls: liBlue) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model: "+ls);
						modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
					}
				
					if((liBlue.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
			}
			
			
			// DATE ORANGE //
			
			if(liRedDate.size()==0) {
				//System.err.println("date orange red 0");
				List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date orange-----------");
				// removed 03/06/26 	liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				if(liSameMonthNotDateOrange.size()!=0) {
					for(LocalDate ls: liSameMonthNotDateOrange) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaOrange);  //  tester aussi ls.of
					}
					
					if((liSameMonthNotDateOrange.contains(firstDatel))) {
						containFirstDate="o";
					}
				}	
			}else {
				//System.err.println("date orange red not 0");
				List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liRedDate.stream()
						                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date orange-----------");
				//liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				// du mois qui ne correspondant pas au mois de firstdate
				
				List<LocalDate> liOrange=liBordereaCDate.stream().filter(e -> !liBordereaDate.contains(e) && !liRedDate.contains(e) 
			               && e.getMonthValue()==firstDatel.getMonthValue() )
						.collect(Collectors.toList());
				// removed 03/06/26		liOrange.forEach(System.out::println);
				// liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				if(liOrange.size()!=0) {
					for(LocalDate ls: liOrange) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaOrange);  //  tester aussi ls.of
					}
					if((liOrange.contains(firstDatel))) {
						containFirstDate="o";
					}
				}	
			}
			
			
			//  DATE RED //
			 
			 
			if(liRedDate.size()==0) {
				//System.err.println("date red 0 aucune date red");
			}else {
			    //System.err.println("date red not o");	
			    List<LocalDate> liSameMonthNotDateRed = liRedDate.stream()  // Red date same month
						.filter(f -> liBordereaDate.stream()
						                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
						                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
						                             )).filter(f -> liBordereaCDate.stream()
						                                     .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
						                                             ))
						.collect(Collectors.toList());
				//System.err.println("same month not same date Red-----------");
				//liSameMonthNotDateRed.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
				
				// du mois qui ne correspondant pas au mois de firstdate
				
				//liSameMonthNotDateRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
				
				List<LocalDate> liRedOnly=liRedDate.stream().filter(e -> !liBordereaDate.contains(e) && !liBordereaCDate.contains(e) 
			               && e.getMonthValue()==firstDatel.getMonthValue() )
						.collect(Collectors.toList());
				// removed 03/06/26		liRedOnly.forEach(System.out::println);
				if(liRedOnly.size()!=0) {
					for(LocalDate ls: liRedOnly) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaRed);  //  tester aussi ls.of
					}
					
					if((liRedOnly.contains(firstDatel))) {
						containFirstDate="o";
					}
				}
				
			}
			
			
/* END  only date background  blue OR orange OR red * /
			
			
		
			
			/* li complement not in info */
            
			// removed 5/12/21  List<LocalDate> liNotSameDateComplement=liBordereaCDate.stream().filter(e -> !liBordereaDate.contains(e) ).collect(Collectors.toList());
			
			
			
		 }  /*  li info not empty  */
	  
	  }  /*  li complement not  empty  */
	
	//System.err.println("end");
	//System.err.println("map size: "+mapMonth.size());
	//System.err.println("map: "+mapMonth.containsValue("blue"));
	JSONObject jMontObject = new JSONObject(mapMonth);
	PrimeFaces.current().ajax().addCallbackParam("mapMonth", jMontObject);
	
	if((containFirstDate.equalsIgnoreCase("n"))) {
		//System.err.println("date not in list days ---> white");
		int dWhite = firstDatel.getDayOfMonth();
		//String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
		PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
		//PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);

	}
		
		
}  /*end dashbord all*/

	
	public void dashBordNew() {
		
		//System.err.println(" dash bord new ");
		boolean hasUpload = Utils.isUserInRole("ROLE_UPLOAD");
		if (!hasUpload ) {
	        LOGGER.info("dashBordNew: no role — return immediately, no DB call");
	        firstDatel = LocalDate.now();
	        datel = firstDatel;
	        Locale loc = FacesContext.getCurrentInstance().getViewRoot().getLocale();
	        PrimeFaces.current().ajax().addCallbackParam("noDay",   firstDatel.getDayOfMonth());
	        PrimeFaces.current().ajax().addCallbackParam("noMonth",
	            firstDatel.getMonth().getDisplayName(TextStyle.FULL, loc));
	        return;  // ← aucun println, aucun appel BD, aucun traitementUpload
	    }
		
		String foundDay="n";
		boolean containEdit=		Utils.isUserInRole("ROLE_EDITCOMPLEMENT");
		//System.err.println("dashbord new contain edit : "+containEdit);
		//System.err.println("dashbord new userhave : "+userHaveFileComplement+" ---> selected file: "+fileGroup);
		
		String month = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("month");
		//System.err.println("month dash new: " + month);

		String ye = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("year");
		//System.err.println("year dash new: " + ye);
		if(ye!=null) {
			yearDatePicker=ye;			
		}

		//System.err.println("year new: "+yearDatePicker);
		//System.err.println("first date dash before calcule peut etre celle du month select à voir ou la reinitialisé: "+firstDatel);
		
		
		if( (fileGroup!=null &&  userHaveFileComplement!=null &&  userHaveFileComplement.equals(fileGroup)) || (userHaveFileComplement!=null && fileGroup==null)  ) {  //containEdit) {  // added userHaveFileComplement != null
//mapListMonths=new HashedMap<String, List<String>>();
//mapListDays=new HashedMap<Integer, List<String>>();
			leg="o";
			invalidDays = new ArrayList<>();
			invalidDays.add(6);
			invalidDays.add(0);
			
			
//System.err.println("firstdate dash new have file: "+firstDatel);   System.err.println("date month new: "+datel);
		

if(  yearDatePicker!=null  && !(yearDatePicker.equalsIgnoreCase("vide")) ) {     //ye!=null &&  !(ye.equalsIgnoreCase("vide"))) {
	//System.err.println("dash new contain ye not null: "+ye);System.err.println("dash new contain yeardatepicker not null: "+yearDatePicker);
	
	if(monthSelectDate!=null) {
		//System.err.println("month select date not null --> first date: "+monthSelectDate);
		datel=firstDatel;
	}else {
		//System.err.println("month select month null");
		
		LocalDate bc=null,b=null,rc=null;
		bc=bordereauComplementService.getMinBcByYearAndImageAndOrgOrdonnateur(Integer.valueOf(yearDatePicker), "o", sessionMB.getId_organisme());
		b=bInfoService.getMinInfoByYearAndImageAndOrgOrdonnateur(Integer.valueOf(yearDatePicker), sessionMB.getId_organisme());
		rc=redService.getMinRedByYearAndBanque(Integer.valueOf(yearDatePicker), sessionMB.getId_organisme());	
		
		if (bc == null) {
			//System.err.println("bc null: ");
			if(rc==null) {
				if (b == null) {
					//System.err.println("bc null b null");
					firstDatel = LocalDate.of(Integer.valueOf(yearDatePicker), 1, 1); //LocalDate.now();
					datel = firstDatel;
					//System.err.println("aucune min date ---> 1er envoi");
					int dWhite = firstDatel.getDayOfMonth();
					Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
					PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
					PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);

				} else {
					//System.err.println("bc null b not");
					firstDatel = b;
					datel = firstDatel;
				}

			}else {
				if(b==null) {
					firstDatel = rc;
					datel = firstDatel;
				}else {
				
					if(rc.isAfter(b)) {
						//System.err.println("bc null redC after b ");
						firstDatel = b;
						datel = firstDatel;
					}else {
						//System.err.println("bc null redC before b");
						firstDatel = rc;
						datel = firstDatel;
					}
			    }	
			}
			
		 } else {
			//System.err.println("bc not null");  //firstDatel = bc.getDatevaleur();datel = firstDatel;
			if(rc==null) {
				firstDatel = bc;
				datel = firstDatel;
			}else {
				if(rc.isAfter(bc)) {
					//System.err.println("bc before redC bc: ");
					firstDatel = bc;
					datel = firstDatel;
				}else {
					//System.err.println("bc after redC :  bc: "+bc+" redC: "+rc);
					firstDatel = rc;
					datel = firstDatel;
				}
		     }	
		}
		
	}
	

//System.err.println("firstdate year not: "+firstDatel);   System.err.println("date month year not: "+datel);
//liRed=redService.getAllRedByBanque(sessionMB.getId_organisme());
liRed=redService.getAllRedByYearAndBanque(firstDatel.getYear(), sessionMB.getId_organisme());
//System.err.println("red list year not: "+liRed.size());

//liBordereauInfoDateV = bInfoService.getAllBordereauInfoByIdOrganisme(sessionMB.getId_organisme()); changed 4/12/21
liBordereauInfoDateV=bInfoService.getAllBordereauInfoByBanqueAndYear(firstDatel.getYear(), sessionMB.getId_organisme());			
//System.err.println("list bord info year not size: " + liBordereauInfoDateV.size());
	LocalDate minDate = null, minDateC=null, minRed=null;
	
	/* get bordereau complement set */ 
//listBorComplement = bordereauComplementService.getRealSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme()); changed 4/12/21
listBorComplement =bordereauComplementService.getBordereauComplementByYearAndImageAndOrgOrdonnateur(firstDatel.getYear(), "o", sessionMB.getId_organisme());			
//System.err.println("li bord compleme year not size: "+listBorComplement.size());

if(liBordereauInfoDateV.size()==0 && listBorComplement.size()==0 && liRed.size()==0) {
	//System.err.println("dashbord new tts les liste vide ----> 1er envoi");
	int dWhite = firstDatel.getDayOfMonth();
	Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
	String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
	PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
	PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
}
			
	
}else {  /* end year !vide */
//System.err.println(" user have or file equal complement");

if(monthSelectDate !=null) {
	//System.err.println(" user have month select not null ---> first date: "+firstDatel+"   and month select: "+monthSelectDate);
}else {
	//System.err.println(" user havefile  month select null --> calcule first depuis min date C date Red ....");
	
	BordereauInfo b = bInfoService.getFirstDateByOrganisme(sessionMB.getId_organisme());
	BordereauComplement bc = bordereauComplementService.getBordereauMinDateByImageAndOrgOrdonnateur("o",
			sessionMB.getId_organisme());
	RedComplement redC=redService.getFirstDateByOrganisme(sessionMB.getId_organisme());

	if (bc == null) {
		//System.err.println("bc null: ");
		if(redC==null) {
			if (b == null) {
				//System.err.println("bc null b null");
				firstDatel = LocalDate.now();
				datel = firstDatel;
				
				//System.err.println("aucune min date ---> 1er envoi");
				int dWhite = firstDatel.getDayOfMonth();
				Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
				String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
				PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
				PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);


			} else {
				//System.err.println("bc null b not");
				firstDatel = b.getDateValeur();
				datel = firstDatel;
			}

		}else {
			if(b==null) {
				firstDatel = redC.getDatevaleur();
				datel = firstDatel;
			}else {
				if(redC.getDatevaleur().isAfter(b.getDateValeur())) {
					//System.err.println("bc null redC after b ");
					firstDatel = b.getDateValeur();
					datel = firstDatel;
				}else {
					//System.err.println("bc null redC before b");
					firstDatel = redC.getDatevaleur();
					datel = firstDatel;
				}
		    }	
		}
		
	 } else {
		//System.err.println("bc not null");  //firstDatel = bc.getDatevaleur();datel = firstDatel;
		if(redC==null) {
			//System.err.println("redc null");
			firstDatel = bc.getDatevaleur();
			datel = firstDatel;
		}else {
		
			if(redC.getDatevaleur().isAfter(bc.getDatevaleur())) {
				//System.err.println("bc before redC bc: "+bc.getDatevaleur()+" redC: "+redC.getDatevaleur());
				firstDatel = bc.getDatevaleur();
				datel = firstDatel;
			}else {
				//System.err.println("bc after redC :  bc: "+bc.getDatevaleur()+" redC: "+redC.getDatevaleur());
				firstDatel = redC.getDatevaleur();
				datel = firstDatel;
			}
		}	
	}


}

//System.err.println("firstdate new dash: "+firstDatel);   System.err.println("date month new dash: "+datel);
//liRed=redService.getAllRedByBanque(sessionMB.getId_organisme());
liRed=redService.getAllRedByYearAndBanque(firstDatel.getYear(), sessionMB.getId_organisme());
//System.err.println("red list new dash: "+liRed.size());

//liBordereauInfoDateV = bInfoService.getAllBordereauInfoByIdOrganisme(sessionMB.getId_organisme()); changed 4/12/21
liBordereauInfoDateV=bInfoService.getAllBordereauInfoByBanqueAndYear(firstDatel.getYear(), sessionMB.getId_organisme());			
//System.err.println("list bord info new dash size: " + liBordereauInfoDateV.size());
LocalDate minDate = null, minDateC=null, minRed=null;

/* get bordereau complement set */ 
//listBorComplement = bordereauComplementService.getRealSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme()); changed 4/12/21
listBorComplement =bordereauComplementService.getBordereauComplementByYearAndImageAndOrgOrdonnateur(firstDatel.getYear(), "o", sessionMB.getId_organisme());			
//System.err.println("li bord compleme new dash size: "+listBorComplement.size());


}
			LocalDate minDate = null, minDateC=null, minRed=null;

			
// change 4/12/21 List<BordereauComplement> listBorComplement = bordereauComplementService.getRealSetBordereauByImageAndOrgOrdonnateur("o", sessionMB.getId_organisme());
			
if(liBordereauInfoDateV.size()==0 && listBorComplement.size()==0 && liRed.size()==0) {
	//System.err.println("dashbord new tts les liste vide ----> 1er envoi");
	int dWhite = firstDatel.getDayOfMonth();
	Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
	String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
	PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
	PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
}
			
			
			Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
			//System.err.println("local from context : " + local);

			int yNew=firstDatel.getYear();
			int mIntNew=firstDatel.getMonthValue();
			String mNew = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
			//System.err.println("first long month: "+mNew);
			//System.err.println(" year New: "+yNew); System.err.println(" month New value: "+firstDatel.getMonth().getValue());
			//System.err.println("month new name: "+firstDatel.getMonth().name());  System.err.println("month new to string : "+firstDatel.getMonth().toString());
		
			
			// listBorComplement.removeIf(br -> br.getDatevaleur().getYear()!=yNew);
			
			List<BordereauComplement> liNewBorComplement=listBorComplement.stream().filter(br -> (br.getDatevaleur().getYear()==yNew)).collect(Collectors.toList());
			
			//System.err.println("li comp after: "+liNewBorComplement.size());
			//System.err.println("li info size before: "+liBordereauInfoDateV.size());
			
			//liBordereauInfoDateV.removeIf(bf -> bf.getDateValeur().getYear() !=yNew);
			
			List<BordereauInfo> liNewBorInfo=liBordereauInfoDateV.stream().filter(br -> (br.getDateValeur().getYear()==yNew)).collect(Collectors.toList());
			
			List<RedComplement> liRed1=liRed.stream().filter(br -> (br.getDatevaleur().getYear()==yNew)).collect(Collectors.toList());
			//System.err.println("li red new: "+liRed1.size());
			
			//System.err.println("li info size after: "+liNewBorInfo.size());
			
			liRedDate=new ArrayList<LocalDate>();
			
			liBordereaDate=new ArrayList<LocalDate>(); liBordereaCDate=new ArrayList<LocalDate>();
			
			if (liNewBorInfo.size() == 0) {
				//System.err.println("bord info size is empty");
			} else {
				for (BordereauInfo l : liNewBorInfo) {
					//System.err.println("date: " + l.getDateValeur());
					if (minDate == null) {
						minDate = l.getDateValeur();
					} else if (minDate.isAfter(l.getDateValeur())) {
						minDate = l.getDateValeur();
					}
					if (!(liBordereaDate.contains(l.getDateValeur()))) {
						liBordereaDate.add(l.getDateValeur());
					}
				}
			}
			
			if (liNewBorComplement.size() == 0) {
				//System.err.println("bord compleme size is empty");
			} else {
				for (BordereauComplement l : liNewBorComplement) {
					//System.err.println("date: " + l.getDatevaleur());
					if (minDateC == null) {
						minDateC = l.getDatevaleur();
					} else if (minDateC.isAfter(l.getDatevaleur())) {
						minDateC = l.getDatevaleur();
					}
					if (!(liBordereaCDate.contains(l.getDatevaleur()))) {
						liBordereaCDate.add(l.getDatevaleur());
					}
				}
			}
		
			if (liRed1.size() == 0) {
				//System.err.println("li red1 is empty");
			} else {
				for (RedComplement l : liRed1) {
					//System.err.println("date: " + l.getDatevaleur());
					if (minRed == null) {
						minRed = l.getDatevaleur();
					} else if (minRed.isAfter(l.getDatevaleur())) {
						minRed = l.getDatevaleur();
					}
					if (!(liRedDate.contains(l.getDatevaleur()))) {
						liRedDate.add(l.getDatevaleur());
					}
				}
			}
			
			/*  à voir 
			 * 
			 * List<Integer> distinct_list = intlist.stream().distinct() 
                                      .collect(Collectors.toList()); 
			 * */
			
			
		/* start meta data*/
		//System.err.println("date compleme size: "+liBordereaCDate.size());System.err.println("date info size: "+liBordereaDate.size());
		DefaultDateMetadata defMetaBlue= DefaultDateMetadata.builder().styleClass("blue").build();
		DefaultDateMetadata defMetaRed= DefaultDateMetadata.builder().styleClass("red50").build();
		DefaultDateMetadata defMetaOrange= DefaultDateMetadata.builder().styleClass("orange").build();
		DefaultDateMetadata defMetaOrangeBlue= DefaultDateMetadata.builder().styleClass("orangeblue orangeblue::before").build();
		DefaultDateMetadata defMetaOrangeRed= DefaultDateMetadata.builder().styleClass("redorange redorange::before").build();
		DefaultDateMetadata defMetaBlueRed= DefaultDateMetadata.builder().styleClass("bluered bluered::before").build();
		DefaultDateMetadata defMetaOrangeBlueRed= DefaultDateMetadata.builder().styleClass("orangebluered orangebluered::before orangebluered::after").build();
		
		DefaultDateMetadata metadataDisabled = DefaultDateMetadata.builder().disabled(true).build(); 
	        
		
		/*
		 * lazyModel = new LazyDateMetadataModel() {
		 * 
		 * @Override public void loadDateMetadata(LocalDate start, LocalDate end) {
		 * add(LocalDate.now().withDayOfMonth(5), metadataDisabled);
		 * add(LocalDate.now().withDayOfMonth(15), defMetaBlue);
		 * add(LocalDate.now().withDayOfMonth(20), defMetaOrangeBlue); } };
		 */
		
		modelMonth=new DefaultDateMetadataModel();
		modelDay=new DefaultDateMetadataModel();
		//System.err.println("first before add: "+firstDatel);
		
		
		
		//modelDay.add(firstDatel, defMetaOrangeBlue);
		//setFirstDatel(LocalDate.now().withDayOfMonth(10));
		//System.err.println("first add: "+firstDatel);
		//modelDay.add(LocalDate.now().withDayOfMonth(5), metadataDisabled);
		//modelDay.add(LocalDate.now().withDayOfMonth(15), defMetaBlue);
		
		//modelDay.add(LocalDate.now().withDayOfMonth(20), defMetaOrangeBlue);
		//modelMonth.add(firstDatel, defMetaOrangeBlue);
		
		List<String> liMonth = new ArrayList<String>();
		List<String> listDays = new ArrayList<String>();
		 mapMonth=new HashedMap<String, String>();
		 mapDays=new HashedMap<Integer, String>();
		
		if(liBordereaCDate ==null) {
			//System.err.println("li bore comple empty");
			if(liBordereaDate==null) {
				//System.err.println("li bore comple empty and info also");	
			}else {
				//System.err.println("li bore comple empty and info not");
				
				for(LocalDate l:liBordereaDate) {   // faire une loop de 1 à 12 janvier à decembre
					//modelMonth.add(l, defMetaBlue);
					//modelDay.add(l, defMetaBlue);
					if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
						mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");
					}
				}
				List<LocalDate> liInfoNewRemoveMonths=liBordereaDate.stream().filter(e -> e.getMonthValue()== mIntNew).collect(Collectors.toList());
				
				if(!(liInfoNewRemoveMonths.contains(firstDatel))) {
					//System.err.println("first not in"); 
					foundDay="n";
				}
				
				for(LocalDate l1: liInfoNewRemoveMonths) {
					modelDay.add(l1, defMetaBlue);
				}
				
			}
		}else {
			//System.err.println("li bor complement date not null");
			
			if(liBordereaDate==null) {
				//System.err.println("li bor complemebt date not null but info null");
				if(!(liBordereaCDate.contains(firstDatel))) {  // added 25/12/21
					//System.err.println("first not in"); 
					foundDay="n";
				}
				for(LocalDate l:liBordereaCDate) {  // revoir la boucle pour les mois de l'annee
					//modelMonth.add(l, defMetaOrange);
					modelDay.add(l, defMetaOrange);
				}
			}else {
				//System.err.println("li bor complemebt date not null and info not null");  // *******    list1.retainAll(list2);
				
				/* only blue */
				if(liRedDate.size()==0) {
					//System.err.println("only blue red 0");
					List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement
							.filter(f -> liBordereaCDate.stream()
							                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
					//System.err.println("month in info  -----------");
					// removed 03/06/26		liMonthInfoNotInComp.forEach(System.out::println);
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					
					
					
					for(LocalDate l:liMonthInfoNotInComp) {
						//System.err.println("month info not in comp");
						
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
						}
					}
					//System.err.println("remove from info not contain in comp");
					liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liMonthInfoNotInComp.size()!=0) {
						
						if(!(liMonthInfoNotInComp.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						for(LocalDate l:liMonthInfoNotInComp) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "b");   
							   modelDay.add(l.minusDays(1), defMetaBlue);
						   }
						   
					   }
					}

				}else {
					//System.err.println("only blue red not 0");
					List<LocalDate> liMonthInfoNotInComp = liBordereaDate.stream()  //  blue list info not in complement les mois qui n'existe pas ds les autres
							.filter(f -> liBordereaCDate.stream()
							                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             )).filter(g -> liRedDate.stream()
							                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("month in info  -----------");
					// removed 03/06/26		liMonthInfoNotInComp.forEach(System.out::println);
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					
					
					
					for(LocalDate l:liMonthInfoNotInComp) {
						//System.err.println("month info not in comp");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "blue");  // removed 28/11/21  "orangeblue");
						}
					}
					//System.err.println("remove from info not contain in comp");
					liMonthInfoNotInComp.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liMonthInfoNotInComp.size()!=0) {
						if(!(liMonthInfoNotInComp.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liMonthInfoNotInComp) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "b");   
							   modelDay.add(l.minusDays(1), defMetaBlue);
						   }
						   
					   }
					}

					
				}  /* end only blue*/
				
				
				
				/* only red */
				if(liRedDate.size()==0) {
					//System.err.println("only red red 0");
					
				}else {
					//System.err.println("only blue red not 0");
					List<LocalDate> liMonthRedNotInOthers = liRedDate.stream()  //  blue list info not in complement
							.filter(f -> liBordereaCDate.stream()
							                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             )).filter(g -> liBordereaDate.stream()
							                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("month in red  -----------");
					// removed 03/06/26		liMonthRedNotInOthers.forEach(System.out::println);
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					
					
					
					for(LocalDate l:liMonthRedNotInOthers) {
						//System.err.println("month red not others");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "red50");  // removed 28/11/21  "orangeblue");
						}
					}
					//System.err.println("remove from red not contain in others");
					liMonthRedNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liMonthRedNotInOthers.size()!=0) {
						if(!(liMonthRedNotInOthers.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liMonthRedNotInOthers) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "r");   
							   modelDay.add(l.minusDays(1), defMetaRed);
						   }
						   
					   }
					}

					
				}   /* end only red */
				
				
				
				
				/* only orange */
				if(liRedDate.size()==0) {
					//System.err.println("only orange red 0");
					List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
							.filter(f -> liBordereaDate.stream()
							                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
					//System.err.println("month in Orange  -----------");
					// removed 03/06/26		liMonthOrangeNotInOthers.forEach(System.out::println);
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					
					
					
					for(LocalDate l:liMonthOrangeNotInOthers) {
						//System.err.println("month orange not in others");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orange");  // removed 28/11/21  "orangeblue");
						}
					}
					//System.err.println("remove from orange not contain in others");
					liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liMonthOrangeNotInOthers.size()!=0) {
						if(!(liMonthOrangeNotInOthers.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in");
							foundDay="n";
						}
						
						for(LocalDate l:liMonthOrangeNotInOthers) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "o");   
							   modelDay.add(l.minusDays(1), defMetaOrange);
						   }
						   
					   }
					}

				}else {
					//System.err.println("only orange red not 0");
					List<LocalDate> liMonthOrangeNotInOthers = liBordereaCDate.stream()  //  blue list info not in complement
							.filter(f -> liBordereaDate.stream()
							                    .noneMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             )).filter(g -> liRedDate.stream()
							                                     .noneMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("month in orange  -----------");
					// removed 03/06/26		liMonthOrangeNotInOthers.forEach(System.out::println);
					int dWhite = firstDatel.getDayOfMonth();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, local);
					
					
					
					for(LocalDate l:liMonthOrangeNotInOthers) {
						//System.err.println("month orange not in others");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orange");  // removed 28/11/21  "orangeblue");
						}
					}
					//System.err.println("remove from orange not contain in other");
					liMonthOrangeNotInOthers.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liMonthOrangeNotInOthers.size()!=0) {
						if(!(liMonthOrangeNotInOthers.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liMonthOrangeNotInOthers) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "o");   
							   modelDay.add(l.minusDays(1), defMetaOrange);
						   }
						   
					   }
					}

					
				}  /* end only orange*/
				
				
				
				
				
        /*   ce qui est commun entre info et complement    */
		
				
				// removed car on aura que les date commune et non ts les mois List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());

				/* months commun */
				if(liRedDate.size()==0) {
					//System.err.println("month commun red 0");
					List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
							//System.err.println("same -----------");
					// removed 03/06/26		liSameMonth.forEach(System.out::println);
									
					/* traitement month commun */
					
					for(LocalDate l:liSameMonth) {
						//System.err.println("month commun");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangeblue orangeblue::before");
						}
					}
					
					/* date commune */
					List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) ).collect(Collectors.toList());
					
					liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameDate.size()!=0) {
						if(!(liSameDate.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liSameDate) {
						   //if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							 //  mapDays.put(l.getDayOfMonth(), "bo");
							   modelDay.add(l.minusDays(1), defMetaOrangeBlue);  //  tester aussi ls.of
						   //}
						   
					   }
					}
					
				}else{
					//System.err.println("month commun red not 0");
					
			/* same between all */		
					List<LocalDate> liSameMonth = liBordereaCDate.stream()  //   list all same months
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             )).filter(g -> liRedDate.stream()
							                    .anyMatch(s1 -> g.getMonthValue()==s1.getMonthValue()
							                             ))
							.collect(Collectors.toList());
							//System.err.println("same -----------");
					// removed 03/06/26			liSameMonth.forEach(System.out::println);
									
					/* traitement month commun */
					
					for(LocalDate l:liSameMonth) {
						//System.err.println("month commun");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangebluered orangebluered::before orangebluered::after");
						}
					}
					
					/* date commune */
					List<LocalDate> liSameDate=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e) && liRedDate.contains(e) ).collect(Collectors.toList());
					
					liSameDate.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameDate.size()!=0) {
						if(!(liSameDate.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liSameDate) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "bor");
							   modelDay.add(l.minusDays(1), defMetaOrangeBlueRed);  //  tester aussi ls.of
						   }
						   
					   }
					}
				
			/* commun between blue orange*/	
					List<LocalDate> liSameMonthBlueOrange = liBordereaCDate.stream()  //   list all same months
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
							//System.err.println("same blue orange -----------");
					// removed 03/06/26			liSameMonthBlueOrange.forEach(System.out::println);
									
					/* traitement month commun */
					
					for(LocalDate l:liSameMonthBlueOrange) {
						//System.err.println("month commun blue orange");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "orangeblue orangeblue::before");
						}
					}
					
					/* date commune */
					List<LocalDate> liSameDateBlueOrange=liBordereaDate.stream().filter(e -> liBordereaCDate.contains(e)).collect(Collectors.toList());
					
					liSameDateBlueOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameDateBlueOrange.size()!=0) {
						if(!(liSameDateBlueOrange.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liSameDateBlueOrange) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "bo");
							   modelDay.add(l.minusDays(1), defMetaOrangeBlue);  //  tester aussi ls.of
						   }
						   
					   }
					}
					
			/* commun blue red */
					
					List<LocalDate> liSameMonthBlueRed = liBordereaDate.stream()  //   list all same months
							.filter(f -> liRedDate.stream()
							                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
							//System.err.println("same blue red -----------");
					// removed 03/06/26			liSameMonthBlueRed.forEach(System.out::println);
									
					/* traitement month commun */
					
					for(LocalDate l:liSameMonthBlueRed) {
						//System.err.println("month commun blue orange");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "bluered bluered::before");
						}
					}
					
					/* date commune */
					List<LocalDate> liSameDateBlueRed=liBordereaDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
					
					liSameDateBlueRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameDateBlueRed.size()!=0) {
						if(!(liSameDateBlueRed.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liSameDateBlueRed) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "br");
							   modelDay.add(l.minusDays(1), defMetaBlueRed);  //  tester aussi ls.of
						   }
						   
					   }
					}
					
		/*  commun orange red */
					
					List<LocalDate> liSameMonthOrangeRed = liBordereaCDate.stream()  //   list all same months
							.filter(f -> liRedDate.stream()
							                    .anyMatch(s -> f.getMonthValue()==s.getMonthValue()
							                             ))
							.collect(Collectors.toList());
							//System.err.println("same orange red -----------");
					// removed 03/06/26			liSameMonthOrangeRed.forEach(System.out::println);
									
					/* traitement month commun */
					
					for(LocalDate l:liSameMonthOrangeRed) {
						//System.err.println("month commun red orange");
						if (!(mapListMonths.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							//mapListMonths.put(l.getMonth().getDisplayName(TextStyle.FULL, local), liMonth);
						}
						
						if(!(mapMonth.containsKey(l.getMonth().getDisplayName(TextStyle.FULL, local)))) {
							mapMonth.put(l.getMonth().getDisplayName(TextStyle.FULL, local), "redorange redorange::before");
						}
					}
					
					/* date commune */
					List<LocalDate> liSameDateOrangeRed=liBordereaCDate.stream().filter(e -> liRedDate.contains(e)).collect(Collectors.toList());
					
					liSameDateOrangeRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameDateOrangeRed.size()!=0) {
						if(!(liSameDateOrangeRed.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate l:liSameDateOrangeRed) {
						   if(!(mapDays.containsKey(l.getDayOfMonth()))) {
							   mapDays.put(l.getDayOfMonth(), "or");
							   modelDay.add(l.minusDays(1), defMetaOrangeRed);  //  tester aussi ls.of
						   }
						   
					   }
					}
				
				
				}  /* end commun red not 0*/
				
				
						
				
				/*  end same date  */
				
	/* only date background  blue OR orange OR red  not Months        */
				
				
				if(liRedDate.size()==0) {
					//System.err.println("only blue date same month red 0");
					List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
							.filter(f -> liBordereaCDate.stream()
							                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
							                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
							                             ))
							.collect(Collectors.toList());
					//System.err.println("same month not same date blue-----------");
					// removed 03/06/26		liSameMonthNotDateBlue.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
					// du mois qui ne correspondant pas au mois de firstdate
					
					//remove added to get only for the month of the view 
					liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					if(liSameMonthNotDateBlue.size()!=0) {
						if(!(liSameMonthNotDateBlue.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate ls: liSameMonthNotDateBlue) {     
							
							//modelMonth.add(ls, defMetaOrangeBlue);   
							//System.err.println("ds loop model: "+ls);
							modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
						}
						
					}
					
				}else {
					//System.err.println("only blue date same month red not 0");
				List<LocalDate> liBlue=liBordereaDate.stream().filter(e -> !liBordereaCDate.contains(e) && !liRedDate.contains(e) 
						               && e.getMonthValue()==firstDatel.getMonthValue())

							.collect(Collectors.toList());
							//System.err.println("li date blue only same month first date-----------");
				// removed 03/06/26			liBlue.forEach(System.out::println);

					
					List<LocalDate> liSameMonthNotDateBlue = liBordereaDate.stream()  // blue date same month
							.filter(f -> liBordereaCDate.stream()
							                    .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()
							                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
							                             )).filter(f -> liRedDate.stream()
							                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("same month not same date blue-----------");
					//liSameMonthNotDateBlue.forEach(System.out::println);  
					// soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
					// du mois qui ne correspondant pas au mois de firstdate
					
					//remove added to get only for the month of the view 
					
					//liSameMonthNotDateBlue.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					
					//System.err.println("only blue date after remove");
					// removed 03/06/26		liBlue.forEach(System.out::println);
					if(liBlue.size()!=0) {
						if(!(liBlue.contains(firstDatel))) {   // addded 25/12/21
							//System.err.println("first not in"); 
							foundDay="n";
						}
						
						for(LocalDate ls: liBlue) {     
							
							//modelMonth.add(ls, defMetaOrangeBlue);   
							//System.err.println("ds loop model: "+ls);
							modelDay.add(ls.minusDays(1), defMetaBlue);  //  tester aussi ls.of
						}
					}
					
				}
				
				
				// DATE ORANGE //
				
				if(liRedDate.size()==0) {
					//System.err.println("date orange red 0");
					List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
							                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
							                             ))
							.collect(Collectors.toList());
					//System.err.println("same month not same date orange-----------");
					// removed 03/06/26		liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
					// du mois qui ne correspondant pas au mois de firstdate
					
					liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					
					if(!(liSameMonthNotDateOrange.contains(firstDatel))) {   // addded 25/12/21
						//System.err.println("first not in"); 
						foundDay="n";
					}
					for(LocalDate ls: liSameMonthNotDateOrange) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaOrange);  //  tester aussi ls.of
					}
				}else {
					//System.err.println("date orange red not 0");
					List<LocalDate> liSameMonthNotDateOrange = liBordereaCDate.stream()  // Orange date same month
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
							                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
							                             )).filter(f -> liRedDate.stream()
							                                     .anyMatch(s ->  !liRedDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("same month not same date orange-----------");
					//liSameMonthNotDateOrange.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
					// du mois qui ne correspondant pas au mois de firstdate
					
					List<LocalDate> liOrange=liBordereaCDate.stream().filter(e -> !liBordereaDate.contains(e) && !liRedDate.contains(e) 
				               && e.getMonthValue()==firstDatel.getMonthValue() )
							.collect(Collectors.toList());
					// removed 03/06/26 liOrange.forEach(System.out::println);
					// liSameMonthNotDateOrange.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					
					if(!(liOrange.contains(firstDatel))) {   // addded 25/12/21
						// removed 03/06/26 System.err.println("first not in"); 
						foundDay="n";
					}
					for(LocalDate ls: liOrange) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaOrange);  //  tester aussi ls.of
					}
				}
				
				
				//  DATE RED //
				 
				 
				if(liRedDate.size()==0) {
					//System.err.println("date red 0 aucune date red");
				}else {
				    //System.err.println("date red not o");	
				    List<LocalDate> liSameMonthNotDateRed = liRedDate.stream()  // Red date same month
							.filter(f -> liBordereaDate.stream()
							                    .anyMatch(s ->  !liBordereaDate.contains(f) && f.getMonthValue()==s.getMonthValue()
							                    // non fonctionnel f.getMonthValue()==s.getMonthValue() && s.getDayOfMonth()!=f.getDayOfMonth()
							                             )).filter(f -> liBordereaCDate.stream()
							                                     .anyMatch(s ->  !liBordereaCDate.contains(f) && f.getMonthValue()==s.getMonthValue()						                                     
							                                             ))
							.collect(Collectors.toList());
					//System.err.println("same month not same date Red-----------");
					//liSameMonthNotDateRed.forEach(System.out::println);   // soit ajouter les class pour les mois qui contiene complement et en suite enlever les date
					
					// du mois qui ne correspondant pas au mois de firstdate
					
					//liSameMonthNotDateRed.removeIf(i -> i.getMonthValue()!= firstDatel.getMonthValue());
					
					List<LocalDate> liRedOnly=liRedDate.stream().filter(e -> !liBordereaDate.contains(e) && !liBordereaCDate.contains(e) 
				               && e.getMonthValue()==firstDatel.getMonthValue() )
							.collect(Collectors.toList());
					// removed 03/06/26		liRedOnly.forEach(System.out::println);
					
					if(!(liRedOnly.contains(firstDatel))) {   // addded 25/12/21
						//System.err.println("first not in"); 
						foundDay="n";
					}
					for(LocalDate ls: liRedOnly) {     
						
						//modelMonth.add(ls, defMetaOrangeBlue);   
						//System.err.println("ds loop model orange: "+ls);
						modelDay.add(ls.minusDays(1), defMetaRed);  //  tester aussi ls.of
					}
				}
				
				
	/* END  only date background  blue OR orange OR red * /
				
				
			
				
				/* li complement not in info */              //removed 25/12/21
	/*
	 * List<LocalDate> liNotSameDateComplement=liBordereaCDate.stream().filter(e ->
	 * !liBordereaDate.contains(e) ).collect(Collectors.toList());
	 * 
	 * System.err.println("not same date complement not in info: ");
	 * liNotSameDateComplement.forEach(System.out::println);
	 */
				
				
				
			 }  /*  li info not empty  */
		  
		  }  /*  li complement not  empty  */
		
	//	System.err.println("end");
	//	System.err.println("map size: "+mapMonth.size());
		//System.err.println("map: "+mapMonth.containsValue("blue"));
	//	System.err.println("end first date: "+firstDatel+" month select: "+monthSelectDate);
		if(monthSelectDate!=null) {
			//System.err.println("at end month select not null tester si le premier jour de ce mois choisi est contenue ds model days");
			
			if(foundDay.equalsIgnoreCase("n")) {
				 // System.err.println("at end not found day of first date");
				  int dWhite = firstDatel.getDayOfMonth();
					Locale localVide = FacesContext.getCurrentInstance().getViewRoot().getLocale();
					String monthWhite = firstDatel.getMonth().getDisplayName(TextStyle.FULL, localVide);
					PrimeFaces.current().ajax().addCallbackParam("noDay", dWhite);
					//PrimeFaces.current().ajax().addCallbackParam("noMonth", monthWhite);
				}
		}
		
		JSONObject jMontObject = new JSONObject(mapMonth);
		PrimeFaces.current().ajax().addCallbackParam("mapMonth", jMontObject);
		
		} /* end contain edit complement */ 
		
		else {  /* not contain edit */
			
			boolean containUpload=		Utils.isUserInRole("ROLE_UPLOAD");
			//System.err.println("dashbord new contain upload : "+containUpload);
			if(userHaveFileComplement==null || userHaveFileComplement!=fileGroup  ) {  //containUpload) {
				//System.err.println("dashbord new not contain edit contain upload");
				if(fileGroup!=null) {
					Files f=fService.getFilesByCode(fileGroup);
					if(f!=null) {
						//System.err.println("file found");
						if(f.getCalendarType().equalsIgnoreCase("n")) {
							//System.err.println("file found and calendar type n");
							invalidDays = new ArrayList<>();
							invalidDays.add(5);
							invalidDays.add(6);
							leg="n";
							traitementUpload();
						}else {
							//System.err.println("file found and calendar type  not n and not c --> also samedi et dimanche weekend");
							if(f.getCalendarType().equalsIgnoreCase("c")) {
								leg="o";
								invalidDays = new ArrayList<>();
								invalidDays.add(0);
								invalidDays.add(6);
								userHaveFileComplement=f.getCodeFile();
								dashBordNew();
							}else {
							invalidDays = new ArrayList<>();
							invalidDays.add(0);
							invalidDays.add(6);
							leg="n";
							traitementUpload();
							
							}
						}
					}else {
						//System.err.println("file not found");
					}
					
				}else {
					//System.err.println("file group null");
					traitementUpload();  // added 28/12/21
				}
				
			  // removed 20/12/21  traitementUpload();
			}else if(userHaveFileComplement==null && fileGroup==null) {
				//System.err.println("role not complement not upload");
				
			}
				
		}
		//System.err.println("end dash new leg: "+leg);
		
		//  remove 9/4/25  MDC.remove("BankName");
		//return "";
}   /* End Dash Bord New */

	
	
	public void handleDateSelect1(SelectEvent<LocalDate> event) {}
	
	public void handleFileChange() {
		//System.err.println("handle file change file selected: "+fileGroup+" --> have complem: "+userHaveFileComplement);
        //System.err.println("yeardatepicker : "+yearDatePicker);
		//String ye = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("year");
		//System.err.println("ye : " + ye);
		
		//liNatureDocUser.stream().filter(e->e.getCodeFile().equals(fileGroup)).
		for(Files f:liNatureDocUser) {
			if(f.getCodeFile().equals(fileGroup)) {
				repportName=f.getFilesname();
			}
		}
		monthSelectDate=null;  // reinitialise la date month select sinon elle sera prise comme first date
		dashBordNew();

		
	}
	
	public Date convertToDateViaSqlDate(LocalDate dateToConvert) {
		return java.sql.Date.valueOf(dateToConvert);
	}

	public LocalDate convertDateTolocalDate(Date d) {
		return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
	}


	public User getUser() {
		return user;
	}


	public void setUser(User user) {
		this.user = user;
	}


	public Map<String, List<String>> getMapListMonths() {
		return mapListMonths;
	}


	public void setMapListMonths(Map<String, List<String>> mapListMonths) {
		this.mapListMonths = mapListMonths;
	}


	public Map<Integer, List<String>> getMapListDays() {
		return mapListDays;
	}


	public void setMapListDays(Map<Integer, List<String>> mapListDays) {
		this.mapListDays = mapListDays;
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


	public List<Integer> getInvalidDays() {
		return invalidDays;
	}


	public void setInvalidDays(List<Integer> invalidDays) {
		this.invalidDays = invalidDays;
	}


	public String getYearDatePicker() {
		return yearDatePicker;
	}


	public void setYearDatePicker(String yearDatePicker) {
		this.yearDatePicker = yearDatePicker;
	}


	public String getYearPickerRange() {
		return yearPickerRange;
	}


	public void setYearPickerRange(String yearPickerRange) {
		this.yearPickerRange = yearPickerRange;
	}


	public TagCloudModel getModel() {
		return model;
	}


	public void setModel(TagCloudModel model) {
		this.model = model;
	}


	public List<BordereauInfo> getLiBorInfoCalend() {
		return liBorInfoCalend;
	}


	public void setLiBorInfoCalend(List<BordereauInfo> liBorInfoCalend) {
		this.liBorInfoCalend = liBorInfoCalend;
	}


	public DateMetadataModel getModelMonth() {
		return modelMonth;
	}


	public void setModelMonth(DateMetadataModel modelMonth) {
		this.modelMonth = modelMonth;
	}


	public DateMetadataModel getModelDay() {
		return modelDay;
	}


	public void setModelDay(DateMetadataModel modelDay) {
		this.modelDay = modelDay;
	}


	public DateMetadataModel getLazyModel() {
		return lazyModel;
	}


	public void setLazyModel(DateMetadataModel lazyModel) {
		this.lazyModel = lazyModel;
	}


	public Map<String, String> getMapMonth() {
		return mapMonth;
	}


	public void setMapMonth(Map<String, String> mapMonth) {
		this.mapMonth = mapMonth;
	}


	public Map<Integer, String> getMapDays() {
		return mapDays;
	}


	public void setMapDays(Map<Integer, String> mapDays) {
		this.mapDays = mapDays;
	}


	public List<LocalDate> getLiRedDate() {
		return liRedDate;
	}


	public void setLiRedDate(List<LocalDate> liRedDate) {
		this.liRedDate = liRedDate;
	}


	public List<RedComplement> getLiRedCalendar() {
		return liRedCalendar;
	}


	public void setLiRedCalendar(List<RedComplement> liRedCalendar) {
		this.liRedCalendar = liRedCalendar;
	}


	public String getBeginDate() {
		return beginDate;
	}


	public void setBeginDate(String beginDate) {
		this.beginDate = beginDate;
	}


	public String getPid2() {
		return pid2;
	}


	public void setPid2(String pid2) {
		this.pid2 = pid2;
	}


	public String getOrganismeDest() {
		return organismeDest;
	}


	public void setOrganismeDest(String organismeDest) {
		this.organismeDest = organismeDest;
	}


	public HtmlInputText getPid() {
		return pid;
	}


	public void setPid(HtmlInputText pid) {
		this.pid = pid;
	}


	public String getSeeCalendar() {
		return seeCalendar;
	}


	public void setSeeCalendar(String seeCalendar) {
		this.seeCalendar = seeCalendar;
	}


	public String getLeg() {
		return leg;
	}


	public void setLeg(String leg) {
		this.leg = leg;
	}


	public String getFileGroup() {
		return fileGroup;
	}


	public void setFileGroup(String fileGroup) {
		this.fileGroup = fileGroup;
	}


	public List<SelectItem> getFilesGroup() {
		return filesGroup;
	}


	public void setFilesGroup(List<SelectItem> filesGroup) {
		this.filesGroup = filesGroup;
	}


	public Files getFileGroup1() {
		return fileGroup1;
	}


	public void setFileGroup1(Files fileGroup1) {
		this.fileGroup1 = fileGroup1;
	}


	public String getUserHaveFileComplement() {
		return userHaveFileComplement;
	}


	public void setUserHaveFileComplement(String userHaveFileComplement) {
		this.userHaveFileComplement = userHaveFileComplement;
	}


	public String getRepportName() {
		return repportName;
	}


	public void setRepportName(String repportName) {
		this.repportName = repportName;
	}


	

		
}
