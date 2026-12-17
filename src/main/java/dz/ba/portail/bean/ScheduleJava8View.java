package dz.ba.portail.bean;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.DirectoryStream;
//import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
//import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
//import java.util.Collection;
//import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
//import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
//import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
//import java.util.zip.ZipOutputStream;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
//import javax.mail.MessagingException;
//import javax.mail.internet.MimeMessage;

//import org.apache.commons.collections4.map.HashedMap;
import org.omnifaces.util.Faces;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultScheduleEvent;
//import org.primefaces.model.DefaultScheduleEvent.Builder;
import org.primefaces.model.DefaultScheduleModel;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.LazyScheduleModel;
import org.primefaces.model.ScheduleDisplayMode;
import org.primefaces.model.ScheduleEvent;
import org.primefaces.model.ScheduleModel;
import org.primefaces.model.StreamedContent;
//import org.primefaces.shaded.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.data.domain.Example;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import dz.ba.portail.dto.MailValidationDTO;
import dz.ba.portail.model.AgendaShowObject;
import dz.ba.portail.model.BordereauInfo;
//import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Files;
//import dz.ba.portail.model.Mail_Bean;
import dz.ba.portail.model.Organisme;
//import dz.ba.portail.model.Status;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.model.User;
import dz.ba.portail.service.BordereauInfoService;
import dz.ba.portail.service.FileUploadService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.MailService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.TableUploadComplementService;
import dz.ba.portail.service.UserSercvice;
import dz.ba.portail.util.EmailParameterCache;
import dz.ba.portail.util.Utils;

//@Named
@Component
@ViewScoped
public class ScheduleJava8View implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6853134871491363097L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ScheduleJava8View.class);

	@Autowired
	TableUploadComplementService tUpComplement;

	@Autowired
	FileUploadService tUpService;

	@Autowired
	SessionMB sessionMB;

	@Autowired
	UserSercvice uService;

	@Autowired
	OrganismeService oService;

	@Autowired
	BordereauInfoService bInfoService;

	/*
	 * @Autowired FileUploadService fUpService;
	 */

	private List<TableUploadComplement> liTableComplement = new ArrayList<>();

	private List<TableUpload> liTableUp = new ArrayList<>();

	private ScheduleModel eventModel;

	private ScheduleModel lazyEventModel;

	// private ScheduleEvent event = new DefaultScheduleEvent(); pr7
	// private DefaultScheduleEvent<ScheduleEvent> event = new
	// DefaultScheduleEvent<ScheduleEvent>();
	private ScheduleEvent<?> event = new DefaultScheduleEvent<>();
	private boolean showWeekends = true;
	private boolean tooltip = true;
	private boolean allDaySlot = true;

	private String timeFormat;
	private String slotDuration = "00:30:00";
	private String slotLabelInterval;
	private String scrollTime = "06:00:00";
	private String minTime = "04:00:00";
	private String maxTime = "20:00:00";
	private String locale = "en";
	private String timeZone = "";
	private String clientTimeZone = "local";
	private String columnHeaderFormat = "";

	private String detail;
	private String img;
	private TableUpload o;

	private Object ob;

	private User user;
	private String dialogColor;

	private Organisme organisme;
	private List<Organisme> liOrganismes;

	private LocalDate firstDate;
	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
	private Path mainPath; // store main file path for reuse
	private List<String> relatedFiles = new ArrayList<>();
	private boolean relatedFilesAvailable;
	private Path lastMainPath;

	private String cachedBank;
	private String cachedBankAbrev;
	private String cachedDest;
	private String cachedUsername; // pour le cas non-bankManager
	/* ═══ recherche agenda v4 (21/10/26) ═══ */
	private String searchQuery;                 // dernière chaîne recherchée (trace/logs)

	public String getSearchQuery() {
		return searchQuery;
	}

	public void setSearchQuery(String searchQuery) {
		this.searchQuery = searchQuery;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	List<AgendaShowObject> liAgenda = new ArrayList<AgendaShowObject>();

	// @Autowired
	// UserSercvice userService;
	Set<Files> liNatureDocUser = new HashSet<Files>();
	private Set<Integer> liIdFiles = new HashSet<Integer>();
	DateTimeFormatter formatterNewName = DateTimeFormatter.ofPattern("yyyyMMdd");
	private String path_archive;
	private String download;
	private String pathAll;
	private String email_valider_sender;
	private boolean showDownload;
	private boolean showGreen = false;
	String datenewName = null;
	String fileName = null;
	String directionName;
	private String green;

	boolean contain;
	boolean bankManager;
	boolean containBP;
	boolean containDGE;
	boolean containDGIG;
	boolean containFiles;
	boolean metier;

	String mail;
	String email_address_to_1;
	String email_address;
	String path_in_dest;

	
	  @Autowired JdbcTemplate jdbcTemplate;
	  
	  @Autowired JavaMailSender javaMailSender;
	 
	@Autowired
	FilesService fService;

	@Autowired
	EmailParameterCache paramCache;

	@Autowired
	MailService mailService;

	private StreamedContent file;

	/*
	 * // Cache TTL (60 secondes) private static final long RELATED_FILES_CACHE_TTL
	 * = 60_000;
	 * 
	 * // Structure cache private static class CachedRelatedFiles { List<String>
	 * files; long timestamp;
	 * 
	 * CachedRelatedFiles(List<String> files) { this.files = files; this.timestamp =
	 * System.currentTimeMillis(); }
	 * 
	 * boolean isExpired() { return System.currentTimeMillis() - timestamp >
	 * RELATED_FILES_CACHE_TTL; } }
	 * 
	 * // Cache thread-safe private final Map<String, CachedRelatedFiles>
	 * relatedFilesCache = new ConcurrentHashMap<>();
	 */
	
	private boolean ensureParamCacheLoaded() {
	    // Si le cache paramètre est vide (DB indisponible au démarrage),
	    // on retente une fois le chargement.
		String[] requiredParams = {
		        "pathArchives",
		        "downLoad",
		        "path",
		        "email_valider_sender",
		        "mail",
		        "email_address_to_1",
		        "email_address",
		        "path_in_dest"
		    };

		    boolean missing = false;

		    for (String key : requiredParams) {
		        String value = paramCache.get(key);

		        if (value == null || value.trim().isEmpty()) {
		            LOGGER.warn("Paramètre manquant dans EmailParameterCache : {}", key);
		            missing = true;
		        }
		    }
		    if (missing) {
		        LOGGER.info("EmailParameterCache incomplet — tentative de rechargement forcé");

		        try {
		            paramCache.forceReload();

		            LOGGER.info("EmailParameterCache rechargé avec succès");

		        } catch (Exception ex) {

		            LOGGER.error(
		                "Impossible de recharger EmailParameterCache : {}",
		                ex.getMessage(),
		                ex
		            );
		            
		            return false;
		        }
		    }
		    
		 // Validation après reload
	        for (String key : requiredParams) {

	            String value = paramCache.get(key);

	            if (value == null || value.trim().isEmpty()) {

	                LOGGER.error(
	                    "Paramètre critique toujours absent après reload : {}",
	                    key
	                );

	                return false;
	            }
	        }
	        
	        return true;
	}

	@PostConstruct
	public void init() {
		// removed 04/06/26 MDC.put("BankName", sessionMB.getOrg_abreviation());  // added 22/05/26
		// removed 04/06/26 MDC.put("UserName", sessionMB.getCurrentUser());
		System.err.println("Init called");
		 LOGGER.info("Init CALLED");
		eventModel = new DefaultScheduleModel();

		// removed 22/05/26 System.err.println("ds schedules");
	
		// APRÈS — lecture du cache en mémoire, zéro requête DB
		// ensureParamCacheLoaded();  // added 19/05/26 
		if (!ensureParamCacheLoaded()) {

			FacesContext.getCurrentInstance().addMessage(
				    null,
				    new FacesMessage(
				        FacesMessage.SEVERITY_WARN,
				        "Information système",
				        "Certains paramètres de l'application n'ont pas pu être chargés. "
				        + "Si un dysfonctionnement survient, veuillez contacter votre interlocuteur."
				    )
				);

		    PrimeFaces.current().ajax().update("msgs");

		  //  return;
		}
		
		path_archive = paramCache.get("pathArchives");
		download = paramCache.get("downLoad");
		pathAll = paramCache.get("path");
		email_valider_sender = paramCache.get("email_valider_sender");
		mail = paramCache.get("mail");
		email_address_to_1 = paramCache.get("email_address_to_1");
		email_address = paramCache.get("email_address");
		path_in_dest = paramCache.get("path_in_dest");

		// removed 24/05/26 
		  System.err.println("archive path: " + path_archive);
		  System.err.println("path all: " + pathAll);
		  System.err.println("email valider sender: " + email_valider_sender);
		  System.err.println("mail: " + mail);
		 

		Locale local = FacesContext.getCurrentInstance().getViewRoot().getLocale();
		 System.err.println("agenda local: " + local);
		// System.err.println("agenda local language: "+local.getLanguage());
		// System.err.println("agenda new get loacal: "+ local.getLanguage().equals(new
		// Locale("fr").getLanguage()) );
		 System.err.println("agenda locale string : "+locale);

		contain = Utils.isUserInRole("ROLE_VALIDER_FILES");
		bankManager = Utils.isUserInRole("ROLE_BANK_MANAGER");
		containBP = Utils.isUserInRole("ROLE_CONSULTBP");
		containDGE = Utils.isUserInRole("ROLE_CONSULTDGE");
		containDGIG = Utils.isUserInRole("ROLE_CONSULTDGIG");
		containFiles = Utils.isUserInRole("ROLE_CONSULTFILES");
		metier = Utils.isUserInRole("ROLE_METIER");

		 System.err.println("metier: "+metier);
		 System.err.println("contain valider: "+contain);
		if (contain || containBP || containDGE || containDGIG || containFiles || metier) {
			// removed 22/05/26 System.err.println("schedule contain valider file metier: " + metier);
		
			if (local.getLanguage().equals(new Locale("fr").getLanguage())) { // added 2_1_23
				// System.err.println("fr");
				green = "Traité";
			} else if (local.getLanguage().equals(new Locale("en").getLanguage())) {
				// System.err.println("en");
				green = "Processed"; 
			} else {
				// System.err.println("ar");
				green = "تمت المعالجة ";
						}

			showGreen = true;
			// removed 05/04/26 liOrganismes = oService.getAllOrganisme();
			// Un seul appel, léger (JDBC), filtré par la base de données
			this.liOrganismes = oService.getAuthorizedOrganismes(sessionMB.getCurrentUser(), metier);
			//System.err.println("schedule org list size: " + liOrganismes.size());
			LOGGER.info("schedule org list new size: {}", liOrganismes.size());
			// removed 18/03/26 List<String> liManage = new ArrayList<String>();
		
			//  APRÈS — délégué au service
			
			showDownload = true;
			
			// APRÈS — deux requêtes légères, zéro entité Files chargée
			directionName=sessionMB.getUserDirectionId();
			cachedDest=sessionMB.getUserDirectionId();
			System.err.println("scheduler direction name : "+directionName+" , cached dest: "+cachedDest);
			liIdFiles = uService.getFileIdsByUsername(sessionMB.getCurrentUser());
			if (liIdFiles == null || liIdFiles.isEmpty()) {
				LOGGER.info("User {} has no File Associated", sessionMB.getCurrentUser());
				// removed 05/04/26 FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(sessionMB.getCurrentUser() + " n'a aucun rapport associé, contacter votre interlocuteur"));
			} else {
				//directionName=sessionMB.getUserDirectionId();
				// System.err.println("scheduler direction id: "+directionName+" cached dest: "+cachedDest);
				//  removed 05/04/26 directionName = uService.getDirectionByUsername(sessionMB.getCurrentUser());
			}

			lazyEventModel = new LazyScheduleModel() {

				/**
				 *
				 */
				@Override
				public void loadEvents(LocalDateTime start, LocalDateTime end) {
					// TODO Auto-generated method stub
					// removed 22/05/26 System.err.println("load events,  first date: " + firstDate + ", start :  " + start + " , end: " + end+ " , selected year: "+selectedYear);
					LOGGER.info("load events,  first date: " + firstDate + ", start :  " + start + " , end: " + end+ " , selected year: "+selectedYear);
					selectedYear = start.getYear();
					if (local.getLanguage().equals(new Locale("fr").getLanguage())) { // added 2_1_23
						// System.err.println("fr");
						green = "Traité";
					} else if (local.getLanguage().equals(new Locale("en").getLanguage())) {
						// System.err.println("en");
						green = "Processed"; 
					} else {
						// System.err.println("ar");
						green = "تمت المعالجة ";
								}
					
					
					// Si pas encore de banque sélectionnée
					if (cachedBank == null) {
						firstDate = LocalDate.now();
						return;
					}

					LocalDate rangeStart = start.toLocalDate();
					LocalDate rangeEnd = end.toLocalDate();

					// UNE requête DB filtrée sur la plage visible selon le rôle
					List<TableUpload> pageUploads;
					boolean isBordereauFetched = false; // Le drapeau de sécurité
					if (containFiles){  // removed 05/04/26 (Utils.isUserInRole("ROLE_CONSULTFILES")) {
						// removed 05/04/26 pageUploads = tUpService.findByEnvoiInAndBankAndDateRange(liIdFiles, cachedBank, rangeStart,rangeEnd);
						if (liIdFiles == null || liIdFiles.isEmpty()) {
					        LOGGER.info("User {} has no File Associated", sessionMB.getCurrentUser());
					        pageUploads = new ArrayList<>(); 
					       // firstDate = LocalDate.now();
					        FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(sessionMB.getCurrentUser() + " n'a aucun rapport associé, contacter votre interlocuteur"));
					    } else {
					        // Utilisation de la version optimisée sans jointure
					        // removed 05/04/26 pageUploads = tUpService.findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo(liIdFiles, cachedBank, rangeStart, rangeEnd);
					    //	firstDate = tUpService.getMaxUploadByYearAndBankAndFile(LocalDate.now().getYear(), organisme.getCodeNum(),liIdFiles);
					    	// removed 22/05/26 System.err.println("consult file first date: "+firstDate);
					    	LOGGER.info("consult file first date: "+firstDate);
					        pageUploads = tUpService.findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo(liIdFiles, cachedBank, rangeStart, rangeEnd);
					    	
					    }
					} else if (cachedDest != null) {
						// removed 05/04/26 pageUploads = tUpService.findByBankAndDestAndDateRange(cachedBank, cachedDest, rangeStart,rangeEnd);
						// Utilisation de la version optimisée sans jointure
						// firstDate = tUpService.getMaxUploadByYearAndDestAndBank(LocalDate.now().getYear(), cachedDest,organisme.getCodeNum());
						// removed 22/05/26 System.err.println("cached dest page uploads  first date: "+firstDate);
					    pageUploads = tUpService.findByBankAndDestAndDateRangeWithoutBordereauInfo(cachedBank, cachedDest, rangeStart, rangeEnd);
					}else if (containBP) {
						//System.err.println("contain BP role consult BP");
						if (liIdFiles == null || liIdFiles.isEmpty()) {
							LOGGER.info("Consult BP  {} has no File Associated", sessionMB.getCurrentUser());
							pageUploads = new ArrayList<>(); 
							FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(sessionMB.getCurrentUser() + " n'a aucun rapport associé, contacter votre interlocuteur"));
						}else {
							LOGGER.info("Consult BP  {} has Files Associated", sessionMB.getCurrentUser());
							// Utilisation de la version optimisée sans jointure
						    //pageUploads = tUpService.findByBankAndDestAndDateRangeWithoutBordereauInfo(cachedBank, cachedDest, rangeStart, rangeEnd);
							isBordereauFetched = true; // Le drapeau de sécurité
						    pageUploads=tUpService.findByEnvoiInAndBankAndDateRange(liIdFiles, cachedBank, rangeStart, rangeEnd);
							
						}
						
					} 
					
					else {
						 // removed 05/04/26 pageUploads = tUpService.findByBankAndDateRange(cachedBank, rangeStart, rangeEnd);
						// Utilisation de la version optimisée sans jointure
					    // removed 05/04/26 pageUploads = tUpService.findByUserNameAndDateRangeWithoutBordereauInfo(sessionMB.getCurrentUser(), rangeStart, rangeEnd);
					    // removed 05/04/26 pageUploads = tUpService.findByBankAndDateRange(cachedBank, rangeStart, rangeEnd);
					    
					    pageUploads = tUpService.findByBankAndDateRangeWithoutBordereauInfo(cachedBank, rangeStart, rangeEnd);  // if by user ?
					}

					if (pageUploads.isEmpty())
						return;

					// UNE seule requête pour tous les BordereauInfo du mois
					// possible si IN contient 1000 possible crach oracle une requête SQL avec IN (id1, id2, id3...)
				
					// removed 05/04/26   	List<Long> ids = pageUploads.stream().map(TableUpload::getNumUpload).collect(Collectors.toList());
				//	removed 05/04/26        Map<Long, List<BordereauInfo>> bInfoMap = bInfoService.getBordereauInfoMapByUploadIds(ids);
				
				

					for (TableUpload t : pageUploads) { // visibleUploads) {

						// Calcul firstDate
						// removed 15/03/26 if (firstDate == null ||
						// firstDate.isAfter(t.getDateUpload())) { setFirstDate(t.getDateUpload()); }

						// CORRECTION BUG : créer la liste UNE FOIS par upload, PAS dans la boucle
						// globale
						List<AgendaShowObject> liAgendaLocal = new ArrayList<>();
					// removed 05/04/26 	List<BordereauInfo> liBI = bInfoMap.getOrDefault(t.getNumUpload(), Collections.emptyList());
						// On utilise le "drapeau" (flag) dont on a parlé précédemment
					    // isBordereauFetched est TRUE si on a utilisé la méthode "WithBordereauInfo"
					    if (isBordereauFetched) {
					        // C'est ici la magie du FETCH JOIN : on récupère la liste DEPUIS l'entité
					        Collection<BordereauInfo> bordInfoCol = t.getBordInfo();
					        
					        if (bordInfoCol != null && !bordInfoCol.isEmpty()) {  // removed 05/04/26 if (!liBI.isEmpty()) {
								for (BordereauInfo b : bordInfoCol) { // removed 05/04/26  liBI) {
									AgendaShowObject o = new AgendaShowObject();
	
									o.setColor(t.getColor());
									o.setContrevaleur(b.getContrevaleur());
									o.setCours(b.getCours());
									o.setDateReception(t.getDateUpload());
									o.setDateTimeReception(t.getTimeUpload());
									o.setDateValeur(b.getDateValeur());
									o.setDestinataire(t.getOrgDestinataire());
									o.setEtatUpload(t.getEtatUpload());
									o.setIdOrganisme(b.getIdOrganisme());
									o.setImage(t.getImage());
									o.setMonnaie(b.getMonnaie());
									o.setMontantglobal(b.getMontantglobal());
									o.setNbrBordereaus(b.getNbrBordereaus());
									o.setNbrFormules(b.getNbrFormules());
									o.setOrdonnateur(t.getOrgOrdonnateur());
									o.setSensflux(b.getSensflux());
									o.setTypedeclaration(b.getTypedeclaration());
									o.setIdTableUp(t.getNumUpload());
									o.setNewFileName(t.getNewFilename());   // ← AJOUT  21 /10 / 26
	
									liAgendaLocal.add(o);
	
								}
					        }
						} // removed 05/04/26 else {
							
					 // Le fameux cas de sécurité : si la liste est toujours vide 
					    // (soit l'utilisateur n'a pas le droit de voir les bordereaux, 
					    // soit l'upload n'avait vraiment aucun bordereau rattaché)
							    if (liAgendaLocal.isEmpty()) {
							        AgendaShowObject o = new AgendaShowObject();
		
									o.setColor(t.getColor());
									o.setContrevaleur(null);
									o.setCours(null);
									o.setDateReception(t.getDateUpload());
									o.setDateTimeReception(t.getTimeUpload());
									o.setDateValeur(null);
									o.setDestinataire(t.getOrgDestinataire());
									o.setEtatUpload(t.getEtatUpload());
									o.setIdOrganisme(null);
									o.setImage(t.getImage());
									o.setMonnaie(null);
									o.setMontantglobal(null);
									o.setNbrBordereaus(0);
									o.setNbrFormules(0);
									o.setOrdonnateur(t.getOrgOrdonnateur());
									o.setSensflux(0);
									o.setTypedeclaration(null);
									o.setIdTableUp(t.getNumUpload());
									o.setNewFileName(t.getNewFilename());
		
									liAgendaLocal.add(o);
								}

						String dotColor = getDotColor(t.getEtatUpload());
						
						/* 
						 * org/primefaces/model/DefaultScheduleEvent$Builder.class

private Builder();                       ← constructeur : AUCUN randomUUID
public Builder<T> id(java.lang.String);  ← id défini UNIQUEMENT si on appelle .id(...)
```

**PrimeFaces 10.0.0 ne génère AUCUN UUID automatiquement** (contrairement aux versions
suivantes). Résultat, avec ton code actuel :

1. `loadEvents` construit les événements **sans `.id(...)`** → `ev.getId() = null` pour tous.
2. `searchFiles()` fait `ids.add(ev.getId())` → `ids = [null, null, …]` →
   `String.join(",", ids)` = `",,"` → **`args.hits` vide après `filter(Boolean)`** → `serverIds = []`.
3. Côté DOM, `info.event.id` est aussi `null` → `data-eid="null"`.
4. Donc seuls les titres sont cherchés (côté client) → **« CBR » trouvé (c'est le titre), « ACA » jamais.**

C'est exactement le symptôme observé. Mon rapport V1 avait raison sur ce point ; le V2 s'est trompé
en disant que le `.id()` était inutile — **il est indispensable en PF 10.0.0** (preuve ci-dessus).

### Correctif — UNE ligne dans chacun des 2 `buildEvents` (lignes ~576 et ~814)
						 * 
						 * 
						 * 
						 */
						
						// removed 21/10/26 pour les raison avant cette ligne  addEvent(DefaultScheduleEvent.builder().title(t.getFilename()).startDate(t.getBeginAt())
						
						addEvent(DefaultScheduleEvent.builder().id(String.valueOf(t.getNumUpload())).title(t.getFilename()).startDate(t.getBeginAt())
								.endDate(t.getBeginAt()).description(t.getDescription()).data(liAgendaLocal) // chaque
																												// événement
																												// a sa
																												// propre
																												// liste
								.display(ScheduleDisplayMode.LIST_ITEM).styleClass(t.getEtatUpload())
								.backgroundColor(t.getEtatUpload()).borderColor(dotColor).textColor("#fff").build());
					}


					// System.err.println("end first: "+firstDate);
					/*
					 * PrimeFaces.current().ajax().update("da"); JSONObject json1=new
					 * JSONObject(firstDate); PrimeFaces.current().ajax().addCallbackParam("y",
					 * json1);
					 */

					// removed for the new handle change }

				}
			};

		} else {
			//System.err.println("schedule not contain valide file or other interne role ");

			if (local.getLanguage().equals(new Locale("fr").getLanguage())) { // added 2_1_23
				// System.err.println("fr");
				green = "Traité";
			} else if (local.getLanguage().equals(new Locale("en").getLanguage())) {
				// System.err.println("en");
				green = "Treated";
			} else {
				// System.err.println("ar");
				green = "قبول";
			}

			if (download.equalsIgnoreCase("o")) {
				// System.err.println("user show download: "+download);
				showDownload = true;
			} else {
				// System.err.println("user show download: "+download);
				showDownload = false;
			}
			String orgDest = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap()
					.get("orgD");
			//System.err.println("org dest: " + orgDest);

			String orgOrd = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("orgO");
			//System.err.println("org dest: " + orgDest);

			String datInit = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("dat");
			//System.err.println("date init: " + datInit);

			if (datInit == null && orgDest == null && orgOrd == null) {
				
				String idDirectionOrdonnateur = null;
				// Peut être null si l'user n'a pas de direction — comportement identique
				
				idDirectionOrdonnateur = sessionMB.getUserDirectionId();
				//System.err.println("bank manager or user idDirectionOrdonnateur = : "+idDirectionOrdonnateur);
			
				// System.err.println("id direc: " + idDirectionOrdonnateur);
				TableUpload ta = null;
				// change 30/6/21
				// liTableUp=tUpService.findAllByOrdOrDest(idDirectionOrdonnateur,idDirectionOrdonnateur);
				if (bankManager) {
					 //System.err.println("not validate but bank manager");
					
					// Stocker le critère, ne plus charger liTableUp // added 01/03/26
					 cachedBank = sessionMB.getCode_organisme();

					// firstDate via requête max — existante, légère
					// firstDate = tUpService.getMaxUploadByYearAndBank(LocalDate.now().getYear(),	sessionMB.getCode_organisme());  removed 03/05/26
					firstDate = tUpService.getMaxUploadByBank(sessionMB.getCode_organisme());
					if (firstDate == null) {
						firstDate = LocalDate.now();
					}

				} else {
					// System.err.println("not validate not bank manager ---> by username");
					// Stocker le username, ne plus charger liTableUp
					cachedUsername = sessionMB.getCurrentUser();

					// getMinUploadByYearAndUsername existe déjà dans le service
					// Mais on veut le MAX pour naviguer vers le dernier dépôt
					// Ajouter cette méthode si elle n'existe pas encore :
					// firstDate = tUpService.getMaxUploadByYearAndUsername(LocalDate.now().getYear(),	sessionMB.getCurrentUser());  removed 03/05/26
					firstDate = tUpService.getMaxUploadByUsername(sessionMB.getCurrentUser());
					if (firstDate == null) {
						firstDate = LocalDate.now();
					}

					// liTableUp vide — loadEvents() charge selon la plage visible
					liTableUp = new ArrayList<>();

			
				}

				lazyEventModel = new LazyScheduleModel() {

					@Override
					public void loadEvents(LocalDateTime start, LocalDateTime end) {
						// TODO Auto-generated method stub
						// System.err.println("in lazy : "+firstDate);
						// firstDate=LocalDate.of(2022, 1, 15);
						//System.err.println("load events NOT DGIG ,  first date: " + firstDate + ", start :  " + start + " , end: " + end+ " , selected year: "+selectedYear);
						//System.err.println("load event not DGIG in lazy first : " + firstDate);

						if (local.getLanguage().equals(new Locale("fr").getLanguage())) { // added 2_1_23
							// System.err.println("fr");
							green = "Traité";
						} else if (local.getLanguage().equals(new Locale("en").getLanguage())) {
							// System.err.println("en");
							green = "Processed";
						} else {
							// System.err.println("ar");
							green = "تمت المعالجة";
						}

						// removed 01/03/26 if (liTableUp.size() == 0) {
						// removed 01/03/26 FacesContext.getCurrentInstance().addMessage("msgs", new
						// FacesMessage( FacesMessage.SEVERITY_WARN, "Avertissement", "Aucun
						// Téléversement trouvé "));

						// removed 01/03/26 } else {

						LocalDate rangeStart = start.toLocalDate();
						LocalDate rangeEnd = end.toLocalDate();

						// UNE seule requête filtrée + bordInfo déjà chargé
						List<TableUpload> pageUploads;
						boolean isBordereauFetched = false; // Le drapeau de sécurité
						if (bankManager) {
							// removed 05/04/26 pageUploads = tUpService.findByBankAndDateRangeWithBordInfo(cachedBank, rangeStart,	rangeEnd);
							liIdFiles = uService.getFileIdsByUsername(sessionMB.getCurrentUser());
						    if (liIdFiles == null || liIdFiles.isEmpty()) {
						        //System.err.println("Bank Manager without Bordereau Info");
						        pageUploads = tUpService.findByBankAndDateRangeWithoutBordereauInfo(cachedBank, rangeStart, rangeEnd);
						    } else {
						       // System.err.println("Bank Manager with Bordereau Info");
						        isBordereauFetched = true;
						        // Utilisez bien une méthode avec LEFT JOIN FETCH ici !
						        pageUploads = tUpService.findByBankAndDateRangeWithBordInfo(cachedBank, rangeStart, rangeEnd);
						    }
							
						} else {
							
						//	pageUploads = tUpService.findByUsernameAndDateRangeWithBordInfo(cachedUsername, rangeStart,	rangeEnd);
							
							if (Utils.isUserInRole("ROLE_EDITCOMPLEMENT")) {
						        //System.err.println("User with BP");
						        isBordereauFetched = true;
						        // Utilisez bien une méthode avec LEFT JOIN FETCH ici !
						        pageUploads = tUpService.findByUsernameAndDateRangeWithBordInfo(sessionMB.getCurrentUser(), rangeStart, rangeEnd);
						    } else {
						        //System.err.println("User without Bordereau");
						        pageUploads = tUpService.findByUserNameAndDateRangeWithoutBordereauInfo(sessionMB.getCurrentUser(), rangeStart, rangeEnd);
						    }
						}
//System.err.println("page upload size: "+pageUploads.size());
						if (pageUploads == null || pageUploads.isEmpty()) {
							FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement", "Aucun Téléversement trouvé"));
							PrimeFaces.current().ajax().update(":growl");
							return;
						}
						for (TableUpload t : pageUploads) { // liTableUp) {

							// CORRECTION BUG — liste créée UNE FOIS par upload
							List<AgendaShowObject> liAgendaLocal = new ArrayList<>();

							// 1. On ne lit les bordereaux QUE si on a utilisé une requête "WithBordereauInfo"
						    if (isBordereauFetched) {
							// bordInfo déjà chargé par JOIN FETCH — pas de requête supplémentaire
							//System.err.println("yes user isBordereauFetched fetched");
								Collection<BordereauInfo> bordInfoCol = t.getBordInfo(); // Sans danger ici
							// removed 05/04/26 	List<BordereauInfo> liBI = (bordInfoCol != null) ? new ArrayList<>(bordInfoCol)	: Collections.emptyList();
	
							// removed 05/04/26 	if (!liBI.isEmpty()) {
								if (bordInfoCol != null && !bordInfoCol.isEmpty()) {
									//System.err.println("bordInfoCol != null && !bordInfoCol.isEmpty()");
									for (BordereauInfo b : bordInfoCol) { // removed 05/04/26 for (BordereauInfo b : liBI) {
										//System.err.println("in for");
										AgendaShowObject o = new AgendaShowObject();
										o.setColor(t.getColor());
										o.setContrevaleur(b.getContrevaleur());
										o.setCours(b.getCours());
										o.setDateReception(t.getDateUpload());
										o.setDateTimeReception(t.getTimeUpload());
										o.setDateValeur(b.getDateValeur());
										o.setDestinataire(t.getOrgDestinataire());
										o.setEtatUpload(t.getEtatUpload());
										o.setIdOrganisme(b.getIdOrganisme());
										o.setImage(t.getImage());
										o.setMonnaie(b.getMonnaie());
										o.setMontantglobal(b.getMontantglobal());
										o.setNbrBordereaus(b.getNbrBordereaus());
										o.setNbrFormules(b.getNbrFormules());
										o.setOrdonnateur(t.getOrgOrdonnateur());
										o.setSensflux(b.getSensflux());
										o.setTypedeclaration(b.getTypedeclaration());
										o.setIdTableUp(t.getNumUpload());
										o.setNewFileName(t.getNewFilename());
										liAgendaLocal.add(o);
									}
								}
						    }
						//	removed 05/04/26 } else {
							
							// 2. Si on n'a PAS lu les bordereaux, OU s'il n'y en avait aucun dans la base
						    // On doit quand même créer un objet pour l'agenda avec les infos du TableUpload !
						    if (liAgendaLocal.isEmpty()) {
						    	//System.err.println("li agenda empty");
						    	AgendaShowObject o = new AgendaShowObject();
								o.setColor(t.getColor());
								o.setContrevaleur(null);
								o.setCours(null);
								o.setDateReception(t.getDateUpload());
								o.setDateTimeReception(t.getTimeUpload());
								o.setDateValeur(null);
								o.setDestinataire(t.getOrgDestinataire());
								o.setEtatUpload(t.getEtatUpload());
								o.setIdOrganisme(null);
								o.setImage(t.getImage());
								o.setMonnaie(null);
								o.setMontantglobal(null);
								o.setNbrBordereaus(0);
								o.setNbrFormules(0);
								o.setOrdonnateur(t.getOrgOrdonnateur());
								o.setSensflux(0);
								o.setTypedeclaration(null);
								o.setIdTableUp(t.getNumUpload());
								o.setNewFileName(t.getNewFilename());
								liAgendaLocal.add(o);
							}

							String dotColor = getDotColor(t.getEtatUpload());
							
							/* 
							 * org/primefaces/model/DefaultScheduleEvent$Builder.class

	private Builder();                       ← constructeur : AUCUN randomUUID
	public Builder<T> id(java.lang.String);  ← id défini UNIQUEMENT si on appelle .id(...)
	```

	**PrimeFaces 10.0.0 ne génère AUCUN UUID automatiquement** (contrairement aux versions
	suivantes). Résultat, avec ton code actuel :

	1. `loadEvents` construit les événements **sans `.id(...)`** → `ev.getId() = null` pour tous.
	2. `searchFiles()` fait `ids.add(ev.getId())` → `ids = [null, null, …]` →
	   `String.join(",", ids)` = `",,"` → **`args.hits` vide après `filter(Boolean)`** → `serverIds = []`.
	3. Côté DOM, `info.event.id` est aussi `null` → `data-eid="null"`.
	4. Donc seuls les titres sont cherchés (côté client) → **« CBR » trouvé (c'est le titre), « ACA » jamais.**

	C'est exactement le symptôme observé. Mon rapport V1 avait raison sur ce point ; le V2 s'est trompé
	en disant que le `.id()` était inutile — **il est indispensable en PF 10.0.0** (preuve ci-dessus).

	### Correctif — UNE ligne dans chacun des 2 `buildEvents` (lignes ~576 et ~814)
							 * 
							 * 
							 * 
							 */

							// removed 21/10/26 pour les raison avant cette ligne addEvent(DefaultScheduleEvent.builder().title(t.getFilename()).startDate(t.getBeginAt())
							
							addEvent(DefaultScheduleEvent.builder().id(String.valueOf(t.getNumUpload())).title(t.getFilename()).startDate(t.getBeginAt())			
									.endDate(t.getBeginAt()).description(t.getDescription()).data(liAgendaLocal) // chaque
																													// event
																													// a
																													// sa
																													// propre
																													// liste
									.display(ScheduleDisplayMode.LIST_ITEM).styleClass(t.getEtatUpload())
									.backgroundColor(t.getEtatUpload()).borderColor(dotColor).textColor("#fff")
									.build());

							

						} // end for

						// removed 01/03/26 }

					}
				};

				// }

				// PrimeFaces.current().ajax().update("schedule");
			} else {
				//System.err.println("date init not null: " + datInit);
				firstDate = LocalDate.parse(datInit);
				//System.err.println("date init not null first date : " + firstDate);

				// liTableUp=tUpService.findAllByOrdAndDestAndDate(orgOrd, orgDest, firstDate);

				// liTableUp=tUpService.findAllByUsername(sessionMB.getCurrentUser());

				liTableUp = tUpService.findAllByOrdAndDestAndDateAndUsername(orgOrd, orgDest, firstDate,sessionMB.getCurrentUser());

				for (TableUpload t : liTableUp) {
					String dotColor = null;
					o = new TableUpload();
					o = t;
					/*
					 * System.err.println("t: "+t.getFilename()+" dat: "+t.getEndsAt()
					 * +" dat convert : "+convertToDateViaSqlTimestamp(t.getEndsAt()));
					 */

					
					if (firstDate == null) {
						firstDate = t.getDateUpload();

					} else if (firstDate.isAfter(t.getDateUpload())) {
						firstDate = t.getDateUpload();
					}

					switch (t.getEtatUpload()) {
					case "green":
						dotColor = "#2cff01";
						break;
					case "red":
						dotColor = "#f08484";
						break;

					case "blue":
						dotColor = "#01acff";
						break;
					default:
						break;
					}

					//System.err.println("dot color: " + dotColor);

					//System.err.println("o: " + o.getImage());
					ScheduleEvent<?> event = DefaultScheduleEvent.builder().editable(true).title(t.getFilename())
							.endDate(t.getEndsAt()).startDate(t.getBeginAt()).description(t.getDescription()).data(o)
							.display(ScheduleDisplayMode.LIST_ITEM).styleClass(t.getEtatUpload())
							.backgroundColor(t.getEtatUpload()).borderColor(dotColor).textColor("#fff").build();

					eventModel.addEvent(event);

				}

			}

		}

		// System.err.println("last first date: "+firstDate);

		// PrimeFaces.current().executeScript("PrimeFaces.widgets.myschedule.calendar.gotoDate("+firstDate+");");
		// PrimeFaces.current().ajax().update("schedule");


	}

	private int selectedYear = LocalDate.now().getYear();
	private int FIRST_YEAR = 2022;
	private String targetDateStr;

	public List<Integer> getAvailableYears() {
		List<Integer> years = new ArrayList<>();
		for (int y = FIRST_YEAR; y <= LocalDate.now().getYear(); y++) {
			years.add(y);
		}
		return years;
	}

	public void gotoYear() {
		// Met firstDate au premier jour de l'année choisie
		//firstDate = LocalDate.of(selectedYear, 1, 1);
		
		// removed 22/05/26 System.err.println("gotoYear: " + firstDate + " cachedBank: " + cachedBank+" , selcted year: "+selectedYear+" , Cashed DEST: "+cachedDest);
		
		LocalDate targetDate = null;
		// CAS 1 : UTILISATEURS INTERNES (DGE, DGIG, BP, etc.)
	    if (contain || containBP || containDGE || containDGIG || containFiles || metier) {
			    //  Chercher la première date disponible pour l'année et la banque
			    if (cachedBank != null) {
			    	System.err.println("cached bank est not  null");
			    	LOGGER.info("Cached Bank est not null ");
			    	if (containFiles) {
			            //System.err.println("go to consult");
			        	targetDate = tUpService.getMaxUploadByYearAndBankAndFile(      selectedYear, cachedBank, liIdFiles);
			        	//System.err.println("target date: "+targetDate);
			        } else if (cachedDest != null) {
			        	//System.err.println("go to cashed dest cashed bank");
			        	targetDate = tUpService.getMaxUploadByYearAndDestAndBank(             selectedYear, cachedDest, cachedBank);
			        	//System.err.println("target date: "+targetDate);
			        } else {
			        	//System.err.println("go to cashed bank");
			        	targetDate = tUpService.getMaxUploadByYearAndBank(         selectedYear, cachedBank);
			        	//System.err.println("target date: "+targetDate);
			        }
			    }else {
			    	System.err.println("cached bank est null");
			    	LOGGER.info("Cached Bank est null ");
			    }
	    }
	 // CAS 2 : BANK MANAGER (Code organisme spécifique)
	    else if (bankManager) { // Remplacez par votre méthode de vérification de rôle
	        //System.err.println("go to Mode: Bank Manager - Bank: " + sessionMB.getCode_organisme());
	        targetDate = tUpService.getMaxUploadByYearAndBank(selectedYear, sessionMB.getCode_organisme());
	    } 
	    // CAS 3 : UTILISATEUR "UPLOAD" (Filtrage par Username)
	    else { 
	        // Par défaut pour les rôles 'upload' ou 'upload+editcomplement'
	        //System.err.println("go to Mode: Utilisateur Standard - User: " + sessionMB.getCurrentUser());
	        targetDate = tUpService.getMaxUploadByYearAndUsername(selectedYear, sessionMB.getCurrentUser());
	    }
	    //  Si aucun upload cette année → aller au 1er janvier quand même
	    if (targetDate == null) {
	       //System.err.println("target date is null");
	    	targetDate = LocalDate.of(selectedYear, 1, 1);
	        FacesContext.getCurrentInstance().addMessage("msgs",
	            new FacesMessage(FacesMessage.SEVERITY_WARN,
	                "Avertissement", 
	                "Aucun fichier téléversé pour l'année " + selectedYear));
	     // rafraîchir le growl msgs
	        PrimeFaces.current().ajax().update("msgs");
	    }
	    
	    firstDate = targetDate;
	    targetDateStr = targetDate.toString();
	    //System.err.println("gotoYear targetDate: " + targetDate);
		// exécuter le script directement — fiable, pas de timing DOM
		// PrimeFaces.current().executeScript("PF('myschedule').calendar.gotoDate('" + firstDate.toString() + "');");
		 PrimeFaces.current().executeScript( "PF('myschedule').calendar.gotoDate('" + targetDateStr + "');"    );
		// Callback param pour JS gotoDate
		// removed 15/03/26
		// PrimeFaces.current().ajax().addCallbackParam("scheduleTargetDate",
		// firstDate.toString());
	}

	
	/** Cartes banques (p:remoteCommand baSelectBank) : équivalent du p:selectOneMenu + p:ajax. */
	public void selectBank() {
		String code = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("bankCode");
		if (code == null || liOrganismes == null) {
			return;
		}
		for (int i = 0; i < liOrganismes.size(); i++) {
			if (code.equals(String.valueOf(liOrganismes.get(i).getCodeNum()))) {
				organisme = liOrganismes.get(i);
				handlevalueChange();          // ton code, avec ton fix gotoDate
				return;
			}
		}
	}

	/** Rail d'années (p:remoteCommand baSelectYear) : équivalent du yearSelector. */
	public void selectYear() {
		String y = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("year");
		try {
			int v = Integer.parseInt(y);
			if (v < FIRST_YEAR || v > LocalDate.now().getYear()) {
				return;
			}
			selectedYear = v;
		} catch (NumberFormatException e) {
			return;
		}
		gotoYear();                            // ton code : dernier mois de téléversement de l'année
	}

	/** Recherche avancée (p:remoteCommand baSearch) : parmi les événements DÉJÀ chargés pour le mois affiché
	 *  (donc uniquement ce que l'utilisateur a le droit de voir). Cherche dans le nom du fichier téléversé
	 *  (titre) et dans la codification newFilename (SFE_001_20102026_001.xlsx : code, banque, date, séquence). */
	
	
	/* ═══════════ recherche agenda v5 ═══════════
	   Cherche dans TOUTE la banque (depuis FIRST_YEAR) sur : nom téléversé, codification (newFilename),
	   code du rapport (Files.codeFile) et nom du rapport (Files.filesname). Casse, accents et séparateurs ignorés ;
	   tous les mots saisis doivent être présents (ordre indifférent).
	   Retourne : q (écho), hits (numUpload visibles dans la vue), titles (noms de ces fichiers),
	   months (« yyyy-MM-01 » des mois qui contiennent un résultat, du plus récent au plus ancien), total. */

	private static final long SEARCH_CACHE_MS = 120_000L;
	private String searchCacheKey;
	private long searchCacheAt;
	private List<SearchRow> searchCache = new ArrayList<>();

	private static final class SearchRow implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		final long id;
		final LocalDate date;
		final String filename;
		final String hay;          // texte normalisé : nom + codification + code + nom du rapport
		SearchRow(long id, LocalDate date, String filename, String hay) {
			this.id = id; this.date = date; this.filename = filename; this.hay = hay;
		}
	}

	public void searchFiles() {
		Map<String, String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
		String q = p.get("q") == null ? "" : p.get("q").trim();
		LocalDate from = searchParseDate(p.get("from"));
		LocalDate to = searchParseDate(p.get("to"));

		List<String> tokens = new ArrayList<>();
		for (String t : searchFold(q).split(" ")) {
			if (!t.isEmpty() && tokens.size() < 6) { tokens.add(t); }
		}

		StringBuilder ids = new StringBuilder();
		StringBuilder titles = new StringBuilder();
		LinkedHashSet<String> months = new LinkedHashSet<>();
		int total = 0, inView = 0;

		if (!tokens.isEmpty()) {
			for (SearchRow r : searchLoadRows()) {            // déjà triées du plus récent au plus ancien
				boolean ok = true;
				for (String t : tokens) {
					if (!r.hay.contains(t)) { ok = false; break; }
				}
				if (!ok) { continue; }
				total++;
				if (r.date != null) {
					months.add(r.date.withDayOfMonth(1).toString());                  // 2026-07-01
					if (from != null && to != null && !r.date.isBefore(from) && r.date.isBefore(to)) {
						if (inView++ > 0) { ids.append(','); titles.append('|'); }
						ids.append(r.id);
						titles.append(r.filename.replace('|', ' '));
					}
				}
			}
		}
		LOGGER.info("searchFiles q='" + q + "' total=" + total + " dansLaVue=" + inView + " mois=" + months.size());

		PrimeFaces.current().ajax().addCallbackParam("q", q);
		PrimeFaces.current().ajax().addCallbackParam("hits", ids.toString());
		PrimeFaces.current().ajax().addCallbackParam("titles", titles.toString());
		PrimeFaces.current().ajax().addCallbackParam("months", String.join(",", months));
		PrimeFaces.current().ajax().addCallbackParam("total", total);
	}

	/** Lignes de recherche du contexte courant, avec la MÊME visibilité que loadEvents (même ordre de tests). */
	private List<SearchRow> searchLoadRows() {
		LocalDate since = LocalDate.of(FIRST_YEAR, 1, 1);
		int mode;
		String key;
		boolean internal = contain || containBP || containDGE || containDGIG || containFiles || metier;

		if (internal) {
			if (cachedBank == null) { return Collections.emptyList(); }
			if (containFiles) {
				if (liIdFiles == null || liIdFiles.isEmpty()) { return Collections.emptyList(); }
				mode = 1; key = "E|" + cachedBank + "|" + new TreeSet<Integer>(liIdFiles);
			} else if (cachedDest != null) {
				mode = 2; key = "D|" + cachedBank + "|" + cachedDest;
			} else if (containBP) {
				if (liIdFiles == null || liIdFiles.isEmpty()) { return Collections.emptyList(); }
				mode = 1; key = "E|" + cachedBank + "|" + new TreeSet<Integer>(liIdFiles);
			} else {
				mode = 3; key = "B|" + cachedBank;
			}
		} else if (bankManager) {
			if (cachedBank == null) { return Collections.emptyList(); }
			mode = 3; key = "B|" + cachedBank;
		} else {
			if (cachedUsername == null) { return Collections.emptyList(); }
			mode = 4; key = "U|" + cachedUsername;
		}

		long now = System.currentTimeMillis();
		if (key.equals(searchCacheKey) && now - searchCacheAt < SEARCH_CACHE_MS) {
			return searchCache;                                // frappes suivantes : aucune requête
		}

		List<Object[]> raw;
		switch (mode) {
			case 1:  raw = tUpService.searchRowsByEnvoiInAndBank(liIdFiles, cachedBank, since); break;
			case 2:  raw = tUpService.searchRowsByBankAndDest(cachedBank, cachedDest, since); break;
			case 3:  raw = tUpService.searchRowsByBank(cachedBank, since); break;
			default: raw = tUpService.searchRowsByUsername(cachedUsername, since); break;
		}

		Map<Integer, String[]> files = new HashMap<>();          // idfiles -> {code, nom}
		for (Object[] f : tUpService.filesLite()) {
			if (f != null && f[0] instanceof Number) {
				files.put(((Number) f[0]).intValue(),
						new String[] { f[1] == null ? "" : f[1].toString(), f[2] == null ? "" : f[2].toString() });
			}
		}

		List<SearchRow> rows = new ArrayList<>(raw.size());
		for (Object[] r : raw) {
			if (r == null || !(r[0] instanceof Number)) { continue; }
			String filename = r[2] == null ? "" : r[2].toString();
			String newName = r[3] == null ? "" : r[3].toString();
			String[] f = (r[4] instanceof Number) ? files.get(((Number) r[4]).intValue()) : null;
			String hay = searchFold(filename) + " " + searchFold(newName)
					+ (f == null ? "" : " " + searchFold(f[0]) + " " + searchFold(f[1]));
			rows.add(new SearchRow(((Number) r[0]).longValue(), searchToLocalDate(r[1]), filename, hay));
		}
		rows.sort((a, b) -> {                                  // plus récent d'abord, dates nulles à la fin
			if (a.date == null) { return b.date == null ? 0 : 1; }
			if (b.date == null) { return -1; }
			return b.date.compareTo(a.date);
		});

		searchCache = rows;
		searchCacheKey = key;
		searchCacheAt = now;
		LOGGER.info("searchLoadRows mode=" + mode + " key=" + key + " -> " + rows.size() + " lignes");
		return rows;
	}

	/** Miroir exact du fold() du JS : minuscules, sans accents, séparateurs (espace _ - .) unifiés. */
	private static String searchFold(String s) {
		if (s == null) { return ""; }
		return java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "")
				.replaceAll("[\\s_\\-.]+", " ")
				.trim();
	}

	private static LocalDate searchParseDate(String s) {
		try { return (s == null || s.length() < 10) ? null : LocalDate.parse(s.substring(0, 10)); }
		catch (Exception e) { return null; }
	}

	private static LocalDate searchToLocalDate(Object o) {
		if (o == null) { return null; }
		if (o instanceof LocalDate) { return (LocalDate) o; }
		if (o instanceof LocalDateTime) { return ((LocalDateTime) o).toLocalDate(); }
		if (o instanceof java.sql.Timestamp) { return ((java.sql.Timestamp) o).toLocalDateTime().toLocalDate(); }
		if (o instanceof java.sql.Date) { return ((java.sql.Date) o).toLocalDate(); }
		if (o instanceof java.util.Date) { return new java.sql.Date(((java.util.Date) o).getTime()).toLocalDate(); }
		return null;
	}
	
	
	
	public void searchFiles_1() {
		String q = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("q");
		List<String> ids = new ArrayList<>();
		String nq = normalizeSearch_1(q);
		if (!nq.isEmpty() && lazyEventModel != null) {
			for (ScheduleEvent<?> ev : lazyEventModel.getEvents()) {
				StringBuilder sb = new StringBuilder(String.valueOf(ev.getTitle()));
				Object data = ev.getData();
				if (data instanceof Collection) {
					for (Object o : (Collection<?>) data) {
						if (o instanceof AgendaShowObject) {
							sb.append(' ').append(((AgendaShowObject) o).getNewFileName());
						}
					}
				}
				if (normalizeSearch_1(sb.toString()).contains(nq)) {
					ids.add(ev.getId());
				}
			}
		}
		PrimeFaces.current().ajax().addCallbackParam("hits", String.join(",", ids));
	}

	private static String normalizeSearch_1(String s) {
		if (s == null) {
			return "";
		}
		String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return n.toLowerCase(java.util.Locale.ROOT).replaceAll("[\\s_\\-\\.]+", " ").trim();
	}
	
	
	public ScheduleJava8View() {
		//System.err.println("schedule view");

	
	}

	public void onEventSelect(SelectEvent<?> selectEvent) {
		// removed 04/06/26 MDC.put("BankName", sessionMB.getOrg_abreviation());  // added 22/05/26
		// removed 04/06/26 MDC.put("UserName", sessionMB.getCurrentUser());
		//System.err.println("on event ");
		// ── RESET all dialog state first — prevents stale values from previous click ──
	    dialogColor = "info"; // safe default
	    showDownload = false;
	    datenewName = null;
	    fileName = null;
		long perfStart = System.currentTimeMillis();

	   // LOGGER.info("onEventSelect START");
		event = (ScheduleEvent<?>) selectEvent.getObject();
		
		// LOGGER.info("STEP event getObject: {} ms", System.currentTimeMillis() - perfStart); 
	
		List<AgendaShowObject> liAgenda = (List<AgendaShowObject>) event.getData();
		// TableUpload tUp = null;
		// Long id = 0l;
	//	LOGGER.info("STEP AgendaShowObject getData() : {} ms",System.currentTimeMillis() - perfStart);
		
		if (liAgenda.size() == 1) {
			 //System.err.println("agenda size 1");
			for (AgendaShowObject a : liAgenda) {
				//LOGGER.info("STEP liAgenda first object: {} ms", System.currentTimeMillis() - perfStart);
				// removed 02/03/26 id = a.getIdTableUp();

				datenewName = a.getDateReception().format(formatterNewName);
				fileName = a.getNewFileName();
				
			//	LOGGER.info("STEP filename extraction: {} ms",  System.currentTimeMillis() - perfStart);

				if (a.getEtatUpload().equalsIgnoreCase("red")) { // added 2_1_23
					 
					showDownload = false;
				} else {
					 //System.err.println("validated"); // added 2_1_23

					if (contain || containBP || containDGE || containDGIG || containFiles || metier) {
						showDownload = true;
					} else {

						if (download.equalsIgnoreCase("o")) {
							 //System.err.println("user show download: "+download);
							showDownload = true;
						} else {
							 //System.err.println("user show download: "+download);
							showDownload = false;
						}
					}

					// showDownload=true; removed 2_1_23
				}
			}
			datenewName = "arc" + datenewName;
			// System.err.println("date :"+datenewName); System.err.println("new file namle:
			// "+fileName);
			// tUp=tUpService.getFileUp(id); // change 8_5_22 from fUpService

			// Load related files automatically added 20/10/25
			// Derive the file code from filename
			if (fileName == null || !fileName.contains("_")) {
				//System.err.println("filename null ou contain _");
				FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Erreur", "Nom de fichier invalide : " + fileName));
				// added 05/03/26 Ne pas ouvrir le dialog
				PrimeFaces.current().ajax().addCallbackParam("showDialog", false);
				return;
			}

			String code_File_Event = fileName.split("_")[0];
			//System.err.println("agenda code file event: " + code_File_Event);
			// LOGGER.info("STEP code_File_Event extraction: {} ms",            System.currentTimeMillis() - perfStart);
			// Retrieve Files entity from DB
			// removed 25/05/26 Files fuzzyFileSelected = fService.getFilesByCode(code_File_Event);
			
			// ✅ AFTER — direct path, no JPA, Windows-safe with Paths.get
		//	long t2 = System.currentTimeMillis();
		//	FilesService.FileRouteInfo routeInfo = fService.getFileRouteInfo(code_File_Event);
		//	LOGGER.info("File Route() took {} ms",System.currentTimeMillis() - t2);
		
		/*
		 * if (routeInfo == null) { // removed 25/05/26 (fuzzyFileSelected == null) {
		 * 
		 * FacesContext.getCurrentInstance().addMessage("msgs", new
		 * FacesMessage(FacesMessage.SEVERITY_ERROR,"Erreur",
		 * "Aucun fichier trouvé en base pour le code : " + code_File_Event)); // added
		 * 05/03/26 mainPath = null; // explicite — évite confusion avec valeur
		 * précédente lastMainPath = null; showDownload = false; // masquer le bouton
		 * download si pas de fichier // Ne pas ouvrir le dialog
		 * PrimeFaces.current().ajax().addCallbackParam("showDialog", false); return;
		 * 
		 * }
		 */

			// Compute main path using same resolver as before
			// Windows server: pathAll + IN + fileName — stable for 5 years
			// Paths.get handles separators correctly on Windows
	//		 long pathStart = System.currentTimeMillis();
			mainPath = Paths.get(pathAll, "IN", fileName);
			
	//		LOGGER.info("STEP build path: {} ms",           System.currentTimeMillis() - pathStart);

	//        LOGGER.info("STEP total after build path: {} ms",     System.currentTimeMillis() - perfStart);
			
		// removed 25/05/26 	mainPath = resolveFilePath(fuzzyFileSelected);
			
			
	        // existence check
	//        long existsStart = System.currentTimeMillis();

	//		boolean exists = java.nio.file.Files.exists(mainPath);

	/*
	 * LOGGER.info("STEP Files.exists ONLY: {} ms", System.currentTimeMillis() -
	 * existsStart);
	 * 
	 * LOGGER.info("STEP total after exists: {} ms", System.currentTimeMillis() -
	 * perfStart);
	 */
			
			// ✅ Vérifier existence et fallback archive AVANT loadRelatedFiles  ************************    added 18/03/26 
			/* removed 25/05/26 
			 * if (!java.nio.file.Files.exists(mainPath)) {
			 * System.err.println("not exist main patrh falbback to archive "); LOGGER.
			 * info("onEventSelect — fichier absent du chemin principal, recherche archive"
			 * ); Path archivePath = resolveArchivePath(); if (archivePath != null &&
			 * java.nio.file.Files.exists(archivePath)) {
			 * LOGGER.info("onEventSelect — trouvé en archive: {}", archivePath);
			 * 
			 * mainPath = archivePath; System.err.println("archive main: "+mainPath); } }
			 */
			// System.err.println("main path: " + mainPath);
			
			lastMainPath = mainPath; // store for download()

			// Load related files for dialog
			if (fileName != null &&  ("ALC".equals(code_File_Event) || "REM".equals(code_File_Event))) {
				long relatedStart = System.currentTimeMillis();
				loadRelatedFiles(fileName);
				
				LOGGER.info("STEP loadRelatedFiles ONLY: {} ms",	                    System.currentTimeMillis() - relatedStart);

	            LOGGER.info("STEP total after related files: {} ms",	                    System.currentTimeMillis() - perfStart);
			}

		}

		// added 05/03/26 Ouvrir le dialog seulement si tout est OK
		PrimeFaces.current().ajax().addCallbackParam("showDialog", true);

		switch (event.getBackgroundColor()) {
		case "blue":
			dialogColor = "info";
			break;

		case "red":
			dialogColor = "danger";
			break;

		case "green":
			dialogColor = "success";
			break;

		default: dialogColor = "info";    break; // ← never leave it stale
			
		}
		
		LOGGER.info("onEventSelect END TOTAL: {} ms",         System.currentTimeMillis() - perfStart);
//System.err.println("end");
	}
	
	public void loadRelatedFiles(String mainFileName) {
		
		
		
		relatedFiles = new ArrayList<>();
//System.err.println("load related ");
		if (lastMainPath == null)
			return;
		Path dir = lastMainPath.getParent();
		if (dir == null || !java.nio.file.Files.isDirectory(dir))
			return;

		String baseName = mainFileName.contains(".") ? mainFileName.substring(0, mainFileName.lastIndexOf('.'))
				: mainFileName;

		// Le pattern "baseName*" permet de filtrer au niveau du système de fichiers
		String globPattern = baseName + "*";

		try (DirectoryStream<Path> stream = java.nio.file.Files.newDirectoryStream(dir, globPattern)) {
			for (Path entry : stream) {
				String name = entry.getFileName().toString();
				// On exclut le fichier principal et on vérifie que c'est un fichier
				if (!name.equals(mainFileName) && java.nio.file.Files.isRegularFile(entry)) {
					relatedFiles.add(name);
				}
			}
			Collections.sort(relatedFiles); // Tri après filtrage
		} catch (IOException e) {
			e.printStackTrace();
		}

		relatedFilesAvailable = !relatedFiles.isEmpty();
	}

	@SuppressWarnings("unchecked")
	public void addEvent() {
		boolean showDownLoadNew = true;
		String code_File_Event = null;
		String messageAfter = null;
		String messageObjet = null;
		String validation = null;
		if (event.isAllDay()) {
			// System.err.println("all day");
			if (event.getStartDate().toLocalDate().equals(event.getEndDate().toLocalDate())) {
				// System.err.println("all day equal");
				event.setEndDate(event.getEndDate().plusDays(1));
			}

		}

		if (event.getId() == null) {
			//System.err.println("event id null");
			eventModel.addEvent(event);

		} else {
			// System.err.println("not null event background: "+event.getBackgroundColor());
			// System.err.println("not null event border color: "+event.getBorderColor());
			// System.err.println("not null event descript: "+event.getDescription());
			// System.err.println("not null event styl class: "+event.getStyleClass());
			// System.err.println("not null event text colo: "+event.getTextColor());
			// System.err.println("not null event title: "+event.getTitle());
			// System.err.println("not null event display: "+event.getDisplay());
			// System.err.println("not null event data: "+event.getData());
			// System.err.println("not null event");
			// TableUpload tUp=(TableUpload) event.getData();
			List<AgendaShowObject> liAgenda = (List<AgendaShowObject>) event.getData();
			TableUpload tUp = null;
			Long id = 0l;
			if (liAgenda.size() == 1) {
				for (AgendaShowObject a : liAgenda) {
					//System.err.println("ds list: id : " + a.getIdTableUp());
					id = a.getIdTableUp();
				}

				// System.err.println("size 1");
				tUp = tUpService.getFileUp(id); // change 8_5_22 from fUpService
			}
			if (tUp != null) {
				// System.err.println("tup image: "+tUp.getImage()+" etat:
				// "+tUp.getEtatUpload()+" id upload: "+tUp.getNumUpload());
				// System.err.println("add event: "+tUp.getNewFilename());
				code_File_Event = tUp.getNewFilename().substring(0, tUp.getNewFilename().indexOf("_"));
				// System.err.println("code file: "+code_File_Event);
				switch (event.getStyleClass()) {
				case "blue":
					// System.err.println("class up blue");
					if (event.getBackgroundColor().equalsIgnoreCase("blue")) {
						//System.err.println("class blue and background blue --> aucune modif");
						
						//  aucune modification nécessaire — sortir proprement
						/*
						 * eventModel.updateEvent(event); event = new DefaultScheduleEvent<>(); return;
						 */ // ← ne pas appeler updateEtatUpload inutilement
					} else if (event.getBackgroundColor().equalsIgnoreCase("red")) {
						// System.err.println("class blue and background red --> de rejeter à
						// televerser");
						tUp.setColor("blue");
						tUp.setImage("b"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("blue"); // removed 4/1/23 tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setDescription(event.getDescription());
						tUp.setServiceErrorDescription(
								"Fichier rejeté vers Téléversé --- " + " Opération réalisée par: "
										+ sessionMB.getCurrentUser() + " ---  le: " + LocalDate.now().toString());
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
										" Le fichier Rejeté est devenu Téléversé"));
						showDownLoadNew = true; // added 27/12/22
						messageAfter = " Le status du fichier a été mis à jour ";
						messageObjet = " Réinitialisation";
						validation = "r";

					} else if (event.getBackgroundColor().equalsIgnoreCase("green")) {
						// System.err.println("class blue and background green --> modif de validé à
						// televerser");
						tUp.setColor("blue");
						tUp.setImage("b"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("blue"); // removed 4/1/23 tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setDescription(event.getDescription());
						tUp.setServiceErrorDescription(
								"Fichier Validé vers Téléversé --- " + " Opération réalisée par: "
										+ sessionMB.getCurrentUser() + " ---  le: " + LocalDate.now().toString());
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
										" Le fichier Validé est devenu Téléversé"));
						showDownLoadNew = true; // added 27/12/22
						messageAfter = " Le status du fichier a été mis à jour ";
						messageObjet = " Réinitialisation";
						validation = "r";
					}
					// tUp.setColor("blue"); tUp.setImage("b");
					// tUp.setEditedBy(sessionMB.getCurrentUser()); tUp.setEtatUpload("blue");
					break;

				case "red":
					// System.err.println("class up red");
					if (event.getBackgroundColor().equalsIgnoreCase("blue")) {
						//System.err.println("class red and background blue --> fichier modifier de televerser a rejete");
						tUp.setColor("red");
						tUp.setImage("r"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("red");
						tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setDescription(event.getDescription());
						tUp.setDateReject(LocalDate.now()); // added 4/1/23
					//	tUp.setDateReject(LocalDate.now()); // added 4/1/23
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_FATAL, "Avertissement",
										" Le fichier Téléversé vient d'etre Rejeté"));
						showDownLoadNew = false; // added 27/12/22
						messageAfter = " Le fichier Téléversé vient d'être Rejeté";
						messageObjet = " REJET";
						validation = "r";

					} else if (event.getBackgroundColor().equalsIgnoreCase("green")) {
						// System.err.println("class red and background green --> fichier modifier de
						// valier a rejeter");
						tUp.setColor("red");
						tUp.setImage("r"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("red");
						tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setDescription(event.getDescription());
						tUp.setDateReject(LocalDate.now()); // added 4/1/23

						FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
								FacesMessage.SEVERITY_FATAL, "Avertissement", " Le fichier validé vient d'etre Rejeté"));

						showDownLoadNew = false; // added 27/12/22
						// messageAfter=" Le fichier Validé vient d'être Rejeté";

						// if(contain || containBP || containDGE || containDGIG || containFiles ||
						// metier) {

						messageAfter = " Le fichier Traité vient d'être Rejeté";
						messageObjet = " TRAITEMENT";

						messageObjet = " REJET";
						validation = "r";

					} else if (event.getBackgroundColor().equalsIgnoreCase("red")) {
						// System.err.println("class red and background red --> reste rejete que la
						// description qui change");
						tUp.setColor("red");
						tUp.setImage("r"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("red");
						tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setDescription(event.getDescription());
						tUp.setDateReject(LocalDate.now()); // added 4/1/23
						FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
								FacesMessage.SEVERITY_WARN, "Avertissement", " La description a été modifiée"));

						showDownLoadNew = false; // added 27/12/22
						messageAfter = " La description du REJET a été modifiée";
						messageObjet = " REJET";
						validation = "r";
					}

					break;

				case "green":
					//System.err.println("class up green");
					if (event.getBackgroundColor().equalsIgnoreCase("blue")) {
						// System.err.println("class green and background blue --> fichier modifier de
						// televerser a valider");
						tUp.setColor("green");
						tUp.setImage("g"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("green"); // tUp.setValidatedBy(sessionMB.getCurrentUser()); removed 4/1/23
						tUp.setDescription(event.getDescription());
						tUp.setValidatedBy(sessionMB.getCurrentUser());
						tUp.setDateValidate(LocalDate.now()); // added 4/1/23
						FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
								FacesMessage.SEVERITY_INFO, "Valider", " Le fichier Téléversé vient d'être Validé"));

						showDownLoadNew = true; // added 27/12/22
						// if(contain || containBP || containDGE || containDGIG || containFiles ||
						// metier) {

						messageAfter = " Le fichier Téléversé vient d'être Traité";
						messageObjet = " TRAITEMENT";

						validation = "o";

					} else if (event.getBackgroundColor().equalsIgnoreCase("red")) {
						// System.err.println("class green and background blue --> fichier modifier de
						// rejeté a valider");
						tUp.setColor("green");
						tUp.setImage("g"); // tUp.setEditedBy(sessionMB.getCurrentUser());
						tUp.setEtatUpload("green");
						tUp.setValidatedBy(sessionMB.getCurrentUser());
						tUp.setDateValidate(LocalDate.now());
						tUp.setDescription(event.getDescription());
						FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
								FacesMessage.SEVERITY_WARN, "Valider", " Le fichier Rejeté vient d'être Validé"));
						showDownLoadNew = true; // added 27/12/22
						// if(contain || containBP || containDGE || containDGIG || containFiles ||
						// metier) {

						messageAfter = " Le fichier rejeté vient d'être Traité";
						messageObjet = " TRAITEMENT";

						validation = "o";
					} else if (event.getBackgroundColor().equalsIgnoreCase("green")) {
			            // [MISSING added 05/06/26 ] 
			            tUp.setColor("green");
			            tUp.setImage("g");
			            tUp.setEtatUpload("green");
			            tUp.setValidatedBy(sessionMB.getCurrentUser());
			            tUp.setDescription(event.getDescription());
			            FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_INFO, "Traitement", "La description a été modifiée"));
			            showDownLoadNew = true;
			            messageAfter = " La description du fichier a été modifiée";
			            messageObjet = " TRAITEMENT";
			            validation = "o";
			        }

					break;
				default:
					break;
				}
				// AVANT — charge et sauvegarde toute l'entité avec ses collections lazy
				// removed 16/03/26 TableUpload tSave = tUpService.saveUp(tUp);
				// APRÈS — UPDATE ciblé sur les colonnes modifiées uniquement added 16/03/26
				int updated = tUpService.updateEtatUpload(tUp.getNumUpload(), tUp.getEtatUpload(), tUp.getColor(),
						tUp.getImage(), tUp.getDescription(), tUp.getEditedBy(), tUp.getValidatedBy(),
						tUp.getDateValidate(), tUp.getDateReject(), tUp.getServiceErrorDescription());
				if (updated > 0) { // removed 16/03/26 (tSave != null) {
					//System.err.println("save with success show download: " + showDownload + "  new show download: "	+ showDownLoadNew);

					showDownload = showDownLoadNew;
					// déléguer au service — plus de logique mail dans le bean
				//	try {
						// removed 16/03/26 mailService.sendValidationNotification(tUp, validation, messageAfter, messageObjet,	code_File_Event, email_address, email_address_to_1, email_valider_sender, mail);
						//System.err.println("avant envoi email, bank Abrev : "+cachedBankAbrev); System.err.println("avant envoi mail username : "+tUp.getUsername());
					 // =========================
				    // 1. PRELOAD ALL EMAIL DATA
				    // =========================

				   

				 
				    
				
				
				    
				 // =====================================================================
				 // 1. EXECUTE DB LOOKUPS & SPLITS (ON MAIN JSF THREAD)
				 // =====================================================================

				 String      userDirectEmail       = mailService.getUserDirectEmail(tUp.getUsername()); // TO
				 Set<String> userEmails            = mailService.getEmailsByUser(tUp.getUsername());    // CC
				 Set<String> fileEmails            = mailService.getEmailsByFile(code_File_Event);      // BCC
				 Set<String> orgEmails             = mailService.getEmailsByOrg(tUp.getUsername());     // BCC
				 Set<String> internalCollaborators = splitEmails(email_address_to_1);                   // BCC (Renamed from senderBcc)

				    Set<String> userEmail1Bcc   = splitEmails(userDirectEmail); // splitEmails(email_address);        // BCC — user's email1 field
				 // =====================================================================
				 // 2. COMPREHENSIVE LOGGING
				 // =====================================================================
				 LOGGER.info("MAIL PREP [user={}] | DirectEmail: [{}] | userEmails(CC): {} | fileEmails(BCC): {} | orgEmails(BCC): {} | internalCollaborators(BCC): {}",
				         tUp.getUsername(),
				         userDirectEmail != null ? userDirectEmail : "NULL",
				         userEmails.size(),
				         fileEmails.size(),
				         orgEmails.size(),
				         internalCollaborators.size());
				 
				// =====================================================================
				// 3. INTERNAL USER UI WARNING (PRIMEFACES GROWL)
				// =====================================================================
				boolean noDirectEmail = (userDirectEmail == null || "n".equalsIgnoreCase(userDirectEmail.trim()) || userDirectEmail.trim().isEmpty());
				boolean noUserEmails  = userEmails.isEmpty();

				// If BOTH the direct email (email1) and the linked user emails (FK_USER) are empty:
				if (noDirectEmail && noUserEmails) {
				    String warningMsg = String.format(
				            "Attention : La banque externe (utilisateur '%s') n'a ni email principal configuré ni emails secondaires. " +
				            "Aucun utilisateur externe ne recevra la notification de validation.", 
				            tUp.getUsername());
				    
				    LOGGER.warn(warningMsg);
				    
				    // Check if FacesContext is available (in case this is triggered by a background scheduler and not a UI click)
				    if (FacesContext.getCurrentInstance() != null) {
				        FacesContext.getCurrentInstance().addMessage(null, 
				                new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement Email", warningMsg));
				    }
				}
				    
						
				    
				 // =====================================================================
				 // 4. BUILD FINAL IMMUTABLE DTO
				 // =====================================================================
				 MailValidationDTO dto = new MailValidationDTO(
				         tUp, 
				         validation, 
				         messageAfter, 
				         messageObjet, 
				         code_File_Event,
				         mail, 
				         email_address, 
				         email_valider_sender,
				         userDirectEmail,
				         userEmails,
				         internalCollaborators, // Maps to emailAddressTo1 in DTO
				         fileEmails,
				         orgEmails,
				         cachedBankAbrev,
				         tUp.getUsername()
				 );
				    // =========================
				    // 5. ASYNC CALL ONLY
				    // =========================

				    mailService.sendValidationNotificationAsyncDTO(dto);
				    
				   // FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("validationMailTUpId", tUp.getNumUpload());
			       // validationMailStatusDisplay = "PENDING";
				    
				// removed 11/06/26 		mailService.sendValidationNotificationAsync(tUp, validation, messageAfter, messageObjet, code_File_Event,email_address, email_address_to_1, email_valider_sender, mail,cachedBankAbrev,tUp.getUsername());
			
						
						//		} catch (Exception e) {
				//		LOGGER.error("Error Agenda sending mail: {}", e.getLocalizedMessage());
				//	}

					// added 2_1_23

					

				}
			} else {
				//System.err.println("tab up not found");
			}

			eventModel.updateEvent(event);
			event = new DefaultScheduleEvent<>(); // reset dialog form
		}
	}

	
	/**
	 * Splits a semicolon-separated email string into a Set.
	 * Guards against null, blank, and the application convention "n".
	 */
	private Set<String> splitEmails(String emails) {
	    if (emails == null
	            || emails.trim().isEmpty()
	            || "n".equalsIgnoreCase(emails.trim())) {
	        return Collections.emptySet();
	    }
	    return Arrays.stream(emails.split(";"))
	            .map(String::trim)
	            .filter(s -> !s.isEmpty())
	            .collect(Collectors.toSet());
	}
	
	
	public void handlevalueChange() {
		System.err.println("schedule change , selected year: "+selectedYear);
		System.err.println("change organisme: " + organisme.getCodeNum());
		// System.err.println("all null lazy : "+sessionMB.getCurrentUser());
		/*
		 * removed 26/02/26 user = uService.getUser1(sessionMB.getCurrentUser(),
		 * Status.ACTIVER); if (user == null) { // System.err.println("user null"); //
		 * throw new viewex("User not found"); return; } String idDirectionOrdonnateur =
		 * null; if (user.getIdDirection() != null) { idDirectionOrdonnateur =
		 * user.getIdDirection().getIddirection(); }
		 */

		// APRÈS — une seule valeur String, aucune entité chargée
		// Peut être null si l'user n'a pas de direction — comportement identique
		
		String idDirectionOrdonnateur =sessionMB.getUserDirectionId();
		System.err.println("handle valu change id direction ordonnateur, cached destionation: "+idDirectionOrdonnateur);
		LOGGER.info("handle valu change id direction ordonnateur, cached destionation: "+idDirectionOrdonnateur);
		// removed 05/04/26 String idDirectionOrdonnateur = uService.getDirectionByUsernameAndStatus(sessionMB.getCurrentUser(),Status.ACTIVER);

		if (organisme == null) {
			liTableUp = new ArrayList<>();
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
					"La Banque ou l'établissement financier est introuvable"));
			return;
		}

		if (organisme != null) {
			System.err.println("org not null");
			LOGGER.info("organisme not null");
			// Stocker les critères pour loadEvents()
			cachedBank = organisme.getCodeNum();
			cachedBankAbrev=organisme.getOrganismeAbreviation();
			cachedDest = idDirectionOrdonnateur;

			// Calculer firstDate avec les requêtes max existantes (inchangées)session non null
		// removed 05/04/26 	int currentYear = LocalDate.now().getYear();

			if (Utils.isUserInRole("ROLE_CONSULTFILES")) {
				//System.err.println("org not null et profile consult files ");
				// System.err.println("set id files user: "+liIdFiles.size());
				// removed 23/02/26 liTableUp =
				// tUpService.findAllByUserFilesInListAndOrganisme(liIdFiles,
				// organisme.getCodeNum());
				//System.err.println("tab up files user: " + liTableUp.size());

			} else {
				//System.err.println("org not null et profile not consult files ");
				if (idDirectionOrdonnateur != null) {
					// System.err.println("id direction not null liTAb");
					// removed 23/02/26 liTableUp =
					// tUpService.getAllUpByBankAndDestAndYear(organisme.getCodeNum(),
					// idDirectionOrdonnateur, currentYear); // removed 23/02/26
					// getAllUpByBankAndDest(organisme.getCodeNum(),
					// idDirectionOrdonnateur);
					// System.err.println("tab up : " + liTableUp.size());
				} else {
					// System.err.println("id direction null liTab");
					// removed 23/02/26 liTableUp =
					// tUpService.getAllUpByBankAndYear(organisme.getCodeNum(), currentYear); //
					// removed
					// 23/02/26
					// getAllUpByBank(organisme.getCodeNum());
					// System.err.println("tab up : " + liTableUp.size());
				}
			}

			// liTableUp=tUpService.findAllByOrdOrDest(organisme.,idDirectionOrdonnateur);
			// System.err.println("li table lazy: "+liTableUp.size());
		} else {
			System.err.println("handle value org null");
			LOGGER.info("Handle value organisme null");
			liTableUp = null;
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
					" la Banque ou l'établissement financier est introuvable"));
		}

		// removed 23/021/26 if (liTableUp.size() == 0) {
		// System.err.println("chang empty : ");
		firstDate = LocalDate.now();

		// removed 23/02/26 FacesContext.getCurrentInstance().addMessage("msgs", new
		// FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement", " aucun fichier
		// téléversé pour : " + organisme.getOrganismename()));

		// removed 23/02/26 } else {
		// System.err.println("chang not empty");
		if (Utils.isUserInRole("ROLE_CONSULTFILES")) {
			System.err.println("handle profile consult files ");
			System.err.println("set id files user: "+liIdFiles.size());
		firstDate = tUpService.getMaxUploadByYearAndBankAndFile(LocalDate.now().getYear(), organisme.getCodeNum(),liIdFiles);

		} else

		if (idDirectionOrdonnateur != null) {
		 	firstDate = tUpService.getMaxUploadByYearAndDestAndBank(LocalDate.now().getYear(), idDirectionOrdonnateur,organisme.getCodeNum());
			System.err.println("handle id direction not null , firstdate: "+firstDate);
		} else {
			//System.err.println("handle id direct null");
		 	firstDate = tUpService.getMaxUploadByYearAndBank(LocalDate.now().getYear(), organisme.getCodeNum());
		 	System.err.println("handle id direction ordo null , firstdate: "+firstDate);
		}

		
		// JSONObject json1=new JSONObject(firstDate);
		// PrimeFaces.current().ajax().addCallbackParam("y", json1);
		// Vider liTableUp — loadEvents() ira chercher en DB selon la plage visible
		liTableUp = new ArrayList<>();
		if (firstDate == null) {
			System.err.println("handle firstDate est null  , firstdate: "+firstDate);
			// removed 05/04/26 firstDate = LocalDate.now();
			// removed 05/04/26 FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,	"Avertissement", "Aucun fichier téléversé pour : " + organisme.getOrganismename()));
			
			// Aucun upload en année courante pour cette banque → mois courant (comportement initial "null")
						firstDate = LocalDate.now();
						FacesContext.getCurrentInstance().addMessage("msgs",
							new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
								"Aucun fichier téléversé en " + LocalDate.now().getYear()
								+ " pour : " + organisme.getOrganismename()));
						PrimeFaces.current().ajax().update("msgs");
		}else {
			System.err.println("handle firstDate est not null  , firstdate: "+firstDate);
			
			// *** FIX 26/10/26 : naviguer le scheduler vers la dernière date de la banque ***
			// refetchEvents() seul ne NAVIGUE PAS : il ne recharge que le mois déjà affiché.
			// Même mécanique que gotoYear() : gotoDate déclenche le rechargement lazy du nouveau mois.
			targetDateStr = firstDate.toString();
			LOGGER.info("handlevalueChange -> bank=" + cachedBank + " firstDate=" + firstDate + " (navigation scheduler)");
			PrimeFaces.current().executeScript("PF('myschedule').calendar.gotoDate('" + targetDateStr + "');");
		}

		// fin de handlevalueChange()
		// removed 24/05/26 PrimeFaces.current().ajax().update("schedule");
	}

	public void prepDownload_old() {  // removed 18/03/26 
		// selectedEvent est l'événement cliqué dans l'agenda
		// TableUpload currentFile = (TableUpload) selectedEvent.getData();
		System.err.println("predowlo fileName : " + fileName);
		String mimeType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(fileName);
		System.err.println("predown mime type: " + mimeType);
		if (mimeType == null) {
			mimeType = "application/octet-stream"; // Type par défaut si inconnu
		}
		try {
			Path path = mainPath; // Paths.get(mainPath.toString(), fileName); // currentFile.getNewFilename());
			InputStream input = java.nio.file.Files.newInputStream(path);

			this.file = DefaultStreamedContent.builder().name(fileName) // currentFile.getFilename())
					.contentType(mimeType).stream(() -> input).build();
		} catch (IOException e) {
			System.err.println("error predownload");
			e.printStackTrace();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Fichier introuvable "));
		}
	}

	public void download() throws IOException {
	    if (mainPath == null) {
	        FacesContext.getCurrentInstance().addMessage("msgs",
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
	                "Chemin non défini — resélectionnez l'événement."));
	        return;
	    }
	    if (fileName == null || !fileName.contains("_")) {
	        FacesContext.getCurrentInstance().addMessage("msgs",
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
	                "Nom de fichier invalide : " + fileName));
	        return;
	    }

	    // ZÉRO Files.exists() — résolution directe par tentative d'ouverture
	    final Path resolvedPath = resolveAccessiblePath(mainPath);

	    if (resolvedPath == null) {
	        LOGGER.warn("Téléchargement échoué — fichier introuvable : {}", fileName);
	        FacesContext.getCurrentInstance().addMessage("msgs",
	            new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
	                "Fichier introuvable : " + fileName));
	        return;
	    }

	    LOGGER.info("Download — envoi fichier : {}", resolvedPath);

	    if (!resolvedPath.equals(mainPath)) {
	        lastMainPath = resolvedPath; // traçabilité archive
	    }

	    Faces.sendFile(resolvedPath.toFile(), true);
	}
	
	public void download_last_old() throws IOException {
//System.err.println("ds download");
		// Guard 1 mainPath null — évite le NPE ligne 1758
		if (mainPath == null) {
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
					"Chemin du fichier non défini — veuillez resélectionner l'événement."));
			return;
		}

		// 1️ Extract code prefix from filename
		if (fileName == null || !fileName.contains("_")) {
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Nom de fichier invalide : " + fileName));
			return;
		}

		// String code_File_Event = fileName.substring(0, fileName.indexOf("_"));
		/// String code_File_Event = fileName.split("_")[0];
		// System.err.println("agenda code file event: "+code_File_Event);
		// 2️ Retrieve Files entity from DB
		// Files fuzzyFileSelected = fService.getFilesByCode(code_File_Event);
		/*
		 * if (fuzzyFileSelected == null) {
		 * FacesContext.getCurrentInstance().addMessage("msgs", new
		 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
		 * "Aucun fichier trouvé en base pour le code : " + code_File_Event)); return; }
		 */

		// mainPath = resolveFilePath(fuzzyFileSelected); // compute full path based on
		// your current rules
		// lastMainPath = mainPath; // remember it for related downloads
		/*
		 * 
		 *   removed 18/03/26 
		 * if (!java.nio.file.Files.exists(mainPath)) { FacesMessage msg = new
		 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Le fichier est introuvable :",
		 * mainPath.toString()); FacesContext.getCurrentInstance().addMessage(null,
		 * msg); return; }
		 * 
		 * // ✅ Cas 1 — fichier présent dans le chemin principal if
		 * (java.nio.file.Files.exists(mainPath)) {
		 * LOGGER.info("Download — fichier trouvé: {}", mainPath);
		 * Faces.sendFile(mainPath.toFile(), true); return; }
		 */
		
		// ✅ UN SEUL appel réseau — résultat réutilisé
		 long existsStart = System.currentTimeMillis();

			boolean exists = java.nio.file.Files.exists(mainPath);

			LOGGER.info("STEP Files.exists : {} ms",	                System.currentTimeMillis() - existsStart);

	   // removed 25/05/26  boolean exists = java.nio.file.Files.exists(mainPath);

	    if (exists) {
	        LOGGER.info("Download exist main path— {}", mainPath);
	        Faces.sendFile(mainPath.toFile(), true);
	        return;
	    } 
		
	 //  Archive — résolution depuis le nom de fichier
	    Path archivePath = resolveArchivePath();
	    if (archivePath != null && java.nio.file.Files.exists(archivePath)) {
	        LOGGER.info("Download archive — {}", archivePath);
	        lastMainPath = archivePath;
	      // removed 18/03/26    loadRelatedFiles(fileName);
	        Faces.sendFile(archivePath.toFile(), true);
	        return;
	    }
	    
	    LOGGER.info("Download introuvable — {}", fileName);
	    FacesContext.getCurrentInstance().addMessage("msgs",
	        new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
	            "Fichier introuvable : " + fileName));
	    
		/*  removed 18/03/26
		 * 
		 * if (java.nio.file.Files.exists(mainPath)) {
		 * 
		 * Faces.sendFile(mainPath.toFile(), true); // loadRelatedFiles(mainPath); //
		 * <── populate related list
		 * 
		 * } else { List<Path> fallbacks = Arrays.asList(Paths.get(pathAll, "IN",
		 * fileName), Paths.get(pathAll, fileName));
		 * 
		 * boolean found = false; for (Path fallback : fallbacks) { if
		 * (java.nio.file.Files.exists(fallback)) { Faces.sendFile(fallback.toFile(),
		 * true); lastMainPath = fallback; // remember fallback path found = true;
		 * break; } }
		 * 
		 * if (!found) { FacesContext.getCurrentInstance().addMessage("msgs", new
		 * FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
		 * "Aucun fichier portant le nom : " + fileName)); return; } }
		 */

		// 3️ Load related files dynamically
		// loadRelatedFilesPath(lastMainPath);

		// 4️ Trigger partial UI update to refresh related links in dialog
		// PrimeFaces.current().ajax().update("eventDialog1:relatedPanel");

	}
	
	//  Nouvelle méthode — résolution du chemin archive
	private Path resolveArchivePath() {
	    if (path_archive == null || fileName == null) return null;

	    try {
	        // Extraire l'année depuis le nom de fichier
	        // Format: ALC_001_18032026_001.xml → segments[2] = "18032026" → "2026"
	        String[] segments = fileName.split("_");
	        if (segments.length >= 3) {
	            String dateSegment = segments[2]; // "18032026"
	            if (dateSegment.length() >= 8) {
	                String year = dateSegment.substring(4, 8); // "2026"
	                Path archivePath = Paths.get(path_archive.replace("\\", "/"),      year,              fileName       );
	                LOGGER.debug("Archive path candidate: {}", archivePath);
	                return archivePath;
	            }
	        }
	    } catch (Exception e) {
	        LOGGER.warn("resolveArchivePath error for {}: {}", fileName, e.getMessage());
	    }
	    return null;
	}
	
	
	public void prepDownload() {
	    if (mainPath == null || fileName == null) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Chemin non défini."));
	        return;
	    }

	    // Résolution du path effectif : principal d'abord, archive en repli
	    // ZÉRO Files.exists() — on tente directement l'ouverture
	    final Path resolvedPath = resolveAccessiblePath(mainPath);

	    if (resolvedPath == null) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
	                "Fichier introuvable : " + fileName));
	        return;
	    }

	    String mimeType = FacesContext.getCurrentInstance()
	        .getExternalContext().getMimeType(fileName);
	    if (mimeType == null) mimeType = "application/octet-stream";

	    final String mimeTypeFinal = mimeType;

	    // Lambda lazy : le flux sera ouvert UNE SEULE FOIS au moment du transfert réel
	    // resolvedPath est déjà validé accessible — risque d'échec ici quasi nul
	    this.file = DefaultStreamedContent.builder()
	        .name(fileName)
	        .contentType(mimeTypeFinal)
	        .stream(() -> {
	            try {
	                return java.nio.file.Files.newInputStream(resolvedPath);
	            } catch (IOException e) {
	                LOGGER.error("Erreur ouverture flux final [{}] : {}", resolvedPath, e.getMessage());
	                return null;
	            }
	        })
	        .build();

	    LOGGER.info("prepDownload OK — path résolu : {}", resolvedPath);
	}
	
	
	public void prepDownload_last_old() {
	    //System.err.println("prepDownload fileName: " + fileName);

	    if (mainPath == null || fileName == null) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
	                "Chemin non défini."));
	        return;
	    }

	    if (!java.nio.file.Files.exists(mainPath)) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
	                "Fichier introuvable."));
	        return;
	    }

	    String mimeType = FacesContext.getCurrentInstance()
	        .getExternalContext().getMimeType(fileName);
	    if (mimeType == null) mimeType = "application/octet-stream";

	    final Path pathToStream = mainPath;
	    final String mimeTypeFinal = mimeType;

	    // ✅ Lambda lazy — InputStream ouvert UNIQUEMENT au moment du téléchargement
	    // PrimeFaces ferme le stream après envoi
	    this.file = DefaultStreamedContent.builder()
	        .name(fileName)
	        .contentType(mimeTypeFinal)
	        .stream(() -> {
	            try {
	                return java.nio.file.Files.newInputStream(pathToStream);
	            } catch (IOException e) {
	                LOGGER.error("prepDownload stream error: {}", e.getMessage());
	                return null;
	            }
	        })
	        .build();
	}
	
	
	/**
	 * Tente d'ouvrir un InputStream sur mainPath (sans Files.exists).
	 * Si inaccessible, bascule sur l'archive résolue depuis le nom de fichier.
	 * Retourne le Path accessible, ou null si introuvable partout.
	 *
	 * IMPORTANT : le flux ouvert pour le test est fermé immédiatement (try-with-resources).
	 * L'appelant devra rouvrir le flux pour le transfert réel — mais sur réseau SMB,
	 * la deuxième ouverture est quasi-instantanée car le chemin est déjà résolu/caché.
	 */
	private Path resolveAccessiblePath(Path candidatePath) {

	    // ✅ Tentative 1 — chemin principal
	    // Si succès → return immédiat, l'archive n'est JAMAIS touchée
	    try (InputStream probe = java.nio.file.Files.newInputStream(candidatePath)) {
	        LOGGER.info("Fichier Principal accessible : {}", candidatePath);
	        return candidatePath; // ← sort de la méthode ici, fin
	    } catch (IOException e) {
	        // Arrive ici SEULEMENT si le fichier principal est inaccessible
	        LOGGER.info("Fichier Principal inaccessible — {}", e.getMessage());
	    }

	    // ✅ Tentative 2 — archive (exécutée SEULEMENT si Tentative 1 a échoué)
	    Path archivePath = resolveArchivePath();
	    if (archivePath == null) {
	        return null; // resolveArchivePath() n'a pas pu construire un chemin valide
	    }

	    try (InputStream probe = java.nio.file.Files.newInputStream(archivePath)) {
	        LOGGER.info("Archive accessible : {}", archivePath);
	        return archivePath;
	    } catch (IOException e) {
	        LOGGER.warn("Archive inaccessible — {}", e.getMessage());
	        return null; // introuvable partout
	    }
	}

	public void loadRelatedFiles_old(String mainFileName) {
		// relatedFiles.clear();
		relatedFiles = new ArrayList<>();

		if (lastMainPath == null || !java.nio.file.Files.exists(lastMainPath)) {
			//System.err.println("loadRelatedFiles: lastMainPath is null or missing");
			relatedFilesAvailable = false;
			return;
		}

		Path dir = lastMainPath.getParent();
		if (dir == null || !java.nio.file.Files.isDirectory(dir)) {
			//System.err.println("loadRelatedFiles: invalid directory for " + lastMainPath);
			relatedFilesAvailable = false;
			return;
		}
		// Safely compute baseName (filename without extension)
		String baseName;
		int dotIndex = mainFileName.lastIndexOf('.');
		if (dotIndex > 0) {
			baseName = mainFileName.substring(0, dotIndex);
		} else {
			// no extension found -> whole name is baseName
			baseName = mainFileName;
		}
		final String finalBaseName = baseName; // effectively final for lambda

		//System.err.println("loadRelatedFiles string baseName: " + finalBaseName);

		try (Stream<Path> stream = java.nio.file.Files.list(dir)) {
			relatedFiles = stream.filter(p -> java.nio.file.Files.isRegularFile(p)).filter(p -> !p.equals(lastMainPath)) // exclude
																															// main
																															// file
					.filter(p -> p.getFileName().toString().startsWith(finalBaseName)) // same prefix
					.map(p -> p.getFileName().toString()).sorted().collect(Collectors.toList());
		} catch (IOException e) {
			e.printStackTrace();
			relatedFiles = new ArrayList<>();
		}
		if (relatedFiles.isEmpty()) {
			relatedFiles = Collections.emptyList(); // always safe and immutable
			relatedFilesAvailable = false;
		} else {
			relatedFilesAvailable = true;
		}

		//System.err.println("loadRelatedFiles found: " + relatedFiles.size() + " related files");

		// relatedFilesAvailable = !relatedFiles.isEmpty();
		// PrimeFaces.current().ajax().update("eventDialog1:relatedPanel");
	}

	// method to populate related files list
	public void loadRelatedFilesPath(Path mainPath) {
		Path dir = mainPath.getParent();
		// Extract base name without extension
		String name = mainPath.getFileName().toString();
		int dotIndex = name.lastIndexOf('.');
		if (dotIndex != -1) {
			name = name.substring(0, dotIndex);
		}
		final String baseName = name; // <-- effectively final now

		relatedFiles = new ArrayList<>();

		try (Stream<Path> stream = java.nio.file.Files.list(dir)) {
			relatedFiles = stream.filter(p -> java.nio.file.Files.isRegularFile(p)) // only files
					.filter(p -> p.getFileName().toString().startsWith(baseName)) // same prefix
					.filter(p -> !p.equals(mainPath)) // exclude the main file itself
					.map(p -> p.getFileName().toString()) // get simple file name
					.sorted() // optional, sorted alphabetically
					.collect(Collectors.toList());
		} catch (IOException e) {
			e.printStackTrace();
		}

		relatedFilesAvailable = !relatedFiles.isEmpty();
	}

	// your downloadRelated() method
	public void downloadRelated(String name) throws IOException {
		if (lastMainPath == null) {
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
					"Aucun fichier principal téléchargé précédemment."));
			return;
		}
		
		// Vérification que le fichier est bien toujours dans le sous-dossier autorisé  // added 07/04/26 
		if (!lastMainPath.startsWith(lastMainPath.getParent())) {
		    throw new SecurityException("Accès non autorisé au chemin de téléchargement! "); // removed must be in log not herer + lastMainPath);
		}

		Path path = lastMainPath.getParent().resolve(name);
		// Path path = Paths.get(lastMainPath.getParent().toString(), name);
		if (java.nio.file.Files.exists(path)) {
			Faces.sendFile(path.toFile(), true);
		} else {
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Fichier introuvable : " + name));
		}
	}

	/*
	 * public void downloadRelated(String name) throws IOException { Path path =
	 * Paths.get(mainPath.getParent().toString(), name); if
	 * (java.nio.file.Files.exists(path)) { Faces.sendFile(path.toFile(), true); } }
	 */

	

	private Path resolveFilePath(Files fuzzyFileSelected) {
		String destination;

		// 1️ If entity has a specific custom path, always prioritize it
		if (fuzzyFileSelected != null && fuzzyFileSelected.getPathEnvoi() != null) {
			destination = fuzzyFileSelected.getPathEnvoi();
		} else {
			// 2️ Otherwise, compute according to path_in_dest
			switch (path_in_dest) {
			case "in":
				destination = pathAll + "IN/";
				break;

			case "dest":
				if (fuzzyFileSelected != null && fuzzyFileSelected.getIdDirection() != null) {
					destination = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
				} else {
					destination = pathAll + "IN/"; // safe fallback
				}
				break;

			case "cat":
				if (fuzzyFileSelected != null && fuzzyFileSelected.getNatureDocument() != null) {
					destination = pathAll + fuzzyFileSelected.getNatureDocument().getAbreviation() + "/";
				} else {
					destination = pathAll + "IN/";
				}
				break;

			default:
				// Handle combined cases like "in;dest"
				if (path_in_dest != null && path_in_dest.contains(";")) {
					String[] parts = path_in_dest.split(";");
					if (parts.length == 2) {
						destination = pathAll + "IN/";
					} else {
						destination = pathAll;
					}
				} else {
					destination = pathAll;
				}
				break;
			}
		}

		// 3️ Build full path (destination + file name) added 19/10/25
		destination = destination.replace("\\", "/");
		return Paths.get(destination, fileName);
		// return Paths.get(destination, fileName);
	}

	public void download_OLD() throws IOException {
		// System.err.println("download"); System.err.println("path all: "+pathAll);
		// System.err.println("path archive: "+path_archive); System.err.println("path
		// archive+file: "+path_archive+"/"+datenewName+"/"); System.err.println("new
		// file name: "+fileName);

		// Path path = Paths.get(path_archive+"/"+datenewName+"/");
		Path path = Paths.get(pathAll); // +"/"+fileName);
		List<Path> result = findByFileName(path, fileName);
		// System.err.println("size: "+result.size());
		if (result.size() != 0) { // removed 24/8/22 if(result.size()==1) {
			// System.err.println("size not 0");
			for (Path p : result) {
				// System.err.println("pp: "+p);
				Faces.sendFile(new File(p.toString()), true);
			}
		} else {
			// System.err.println("list result size est 0");
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
					" aucun fichier portant le nom : " + fileName));
		}

		// Faces.sendFile(new File(path_archive+datenewName), true);
	}

	public List<Path> findByFileName(Path path, String fileName) throws IOException {

		List<Path> result;
		try (Stream<Path> pathStream = java.nio.file.Files.find(path, Integer.MAX_VALUE,
				(p, basicFileAttributes) -> p.getFileName().toString().equalsIgnoreCase(fileName))) {
			result = pathStream.collect(Collectors.toList());
		}
		return result;

	}

	public String checkRole() {
		String ret = null;
		// System.err.println("schedule check role");
		boolean check = Utils.isUserInRole("ROLE_VALIDER_FILES");

		if (check) {
			// System.err.println("valider files");
			ret = "o";
		} else {
			ret = "n";
		}
		// System.err.println("before ret: "+ret);
		PrimeFaces.current().ajax().addCallbackParam("ret", ret);
		return ret;
	}

	// Méthode utilitaire extraite
	private String getDotColor(String etat) {
		switch (etat) {
		case "green":
			return "#2cff01";
		case "red":
			return "#f08484";
		case "blue":
			return "#01acff";
		case "orange":
			return "orange";
		default:
			return null;
		}
	}
	
	
	// Inner static class — no JPA, just the 3 values resolveFilePath needs
	private static class FileRouteInfo {
	    final String pathEnvoi;
	    final String idDirection;       // raw FK = Direction.iddirection
	    //final String natureAbreviation; // may be null
	    
	    FileRouteInfo(String pathEnvoi, String idDirection) {
	        this.pathEnvoi      = pathEnvoi;
	        this.idDirection    = idDirection;
	      //  this.natureAbreviation = natureAbreviation;
	    }
	}

	/*
	 * public void onEventSelect(SelectEvent selectEvent) { event = (ScheduleEvent)
	 * selectEvent.getObject(); }
	 * 
	 * 
	 * public void addEvent() { if (event.getId() == null) eventModel.addEvent(
	 * event ); else eventModel.updateEvent(event); event = new
	 * DefaultScheduleEvent(); //reset dialog form }
	 */
	/*
	 * @PostConstruct public void init() { eventModel = new DefaultScheduleModel();
	 * 
	 * DefaultScheduleEvent event = DefaultScheduleEvent.builder()
	 * .title("Champions League Match") .startDate(previousDay8Pm())
	 * .endDate(previousDay11Pm()) .description("Team A vs. Team B") .build();
	 * eventModel.addEvent(event);
	 * 
	 * event = DefaultScheduleEvent.builder() .title("Birthday Party")
	 * .startDate(today1Pm()) .endDate(today6Pm()) .description("Aragon")
	 * .overlapAllowed(true) .build(); eventModel.addEvent(event);
	 * 
	 * }
	 */
	public Date convertToDateViaSqlDate(LocalDate dateToConvert) {
		return java.sql.Date.valueOf(dateToConvert);
	}

	public Date convertToDateViaSqlTimestamp(LocalDateTime dateToConvert) {
		return java.sql.Timestamp.valueOf(dateToConvert);
	}

	private LocalDateTime today6Pm() {
		// TODO Auto-generated method stub
		return LocalDateTime.now().withHour(18).withMinute(0).withSecond(0).withNano(0);
	}

	private LocalDateTime today1Pm() {
		// TODO Auto-generated method stub
		return LocalDateTime.now().withHour(13).withMinute(0).withSecond(0).withNano(0);
	}

	private LocalDateTime previousDay11Pm() {
		// TODO Auto-generated method stub
		return LocalDateTime.now().minusDays(1).withHour(23).withMinute(0).withSecond(0).withNano(0);
	}

	private LocalDateTime previousDay8Pm() {
		// TODO Auto-generated method stub
		return LocalDateTime.now().minusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0);
	}

	public ScheduleModel getEventModel() {
		return eventModel;
	}

	public void setEventModel(ScheduleModel eventModel) {
		this.eventModel = eventModel;
	}

	public ScheduleModel getLazyEventModel() {
		return lazyEventModel;
	}

	public void setLazyEventModel(ScheduleModel lazyEventModel) {
		this.lazyEventModel = lazyEventModel;
	}

	public boolean isShowWeekends() {
		return showWeekends;
	}

	public void setShowWeekends(boolean showWeekends) {
		this.showWeekends = showWeekends;
	}

	public boolean isTooltip() {
		return tooltip;
	}

	public void setTooltip(boolean tooltip) {
		this.tooltip = tooltip;
	}

	public boolean isAllDaySlot() {
		return allDaySlot;
	}

	public void setAllDaySlot(boolean allDaySlot) {
		this.allDaySlot = allDaySlot;
	}

	public String getTimeFormat() {
		return timeFormat;
	}

	public void setTimeFormat(String timeFormat) {
		this.timeFormat = timeFormat;
	}

	public String getSlotDuration() {
		return slotDuration;
	}

	public void setSlotDuration(String slotDuration) {
		this.slotDuration = slotDuration;
	}

	public String getSlotLabelInterval() {
		return slotLabelInterval;
	}

	public void setSlotLabelInterval(String slotLabelInterval) {
		this.slotLabelInterval = slotLabelInterval;
	}

	public String getScrollTime() {
		return scrollTime;
	}

	public void setScrollTime(String scrollTime) {
		this.scrollTime = scrollTime;
	}

	public String getMinTime() {
		return minTime;
	}

	public void setMinTime(String minTime) {
		this.minTime = minTime;
	}

	public String getMaxTime() {
		return maxTime;
	}

	public void setMaxTime(String maxTime) {
		this.maxTime = maxTime;
	}

	public String getLocale() {
		return locale;
	}

	public void setLocale(String locale) {
		this.locale = locale;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	public String getClientTimeZone() {
		return clientTimeZone;
	}

	public void setClientTimeZone(String clientTimeZone) {
		this.clientTimeZone = clientTimeZone;
	}

	public String getColumnHeaderFormat() {
		return columnHeaderFormat;
	}

	public void setColumnHeaderFormat(String columnHeaderFormat) {
		this.columnHeaderFormat = columnHeaderFormat;
	}

	public List<TableUploadComplement> getLiTableComplement() {
		return liTableComplement;
	}

	public void setLiTableComplement(List<TableUploadComplement> liTableComplement) {
		this.liTableComplement = liTableComplement;
	}

	public ScheduleEvent<?> getEvent() {
		return event;
	}

	public void setEvent(ScheduleEvent<?> event) {
		this.event = event;
	}

	public LocalDate getFirstDate() {
		return firstDate;
	}

	public void setFirstDate(LocalDate firstDate) {
		this.firstDate = firstDate;
	}

	public String getImg() {
		return img;
	}

	public void setImg(String img) {
		this.img = img;
	}

	public TableUpload getO() {
		return o;
	}

	public void setO(TableUpload o) {
		this.o = o;
	}

	public String getDialogColor() {
		return dialogColor;
	}

	public void setDialogColor(String dialogColor) {
		this.dialogColor = dialogColor;
	}

	public Organisme getOrganisme() {
		return organisme;
	}

	public void setOrganisme(Organisme organisme) {
		this.organisme = organisme;
	}

	public List<Organisme> getLiOrganismes() {
		return liOrganismes;
	}

	public void setLiOrganismes(List<Organisme> liOrganismes) {
		this.liOrganismes = liOrganismes;
	}

	public Object getOb() {
		return ob;
	}

	public void setOb(Object ob) {
		this.ob = ob;
	}

	public Set<Integer> getLiIdFiles() {
		return liIdFiles;
	}

	public void setLiIdFiles(Set<Integer> liIdFiles) {
		this.liIdFiles = liIdFiles;
	}

	public String getPath_archive() {
		return path_archive;
	}

	public void setPath_archive(String path_archive) {
		this.path_archive = path_archive;
	}

	public String getDownload() {
		return download;
	}

	public void setDownload(String download) {
		this.download = download;
	}

	public String getPathAll() {
		return pathAll;
	}

	public void setPathAll(String pathAll) {
		this.pathAll = pathAll;
	}

	public boolean isShowDownload() {
		return showDownload;
	}

	public void setShowDownload(boolean showDownload) {
		this.showDownload = showDownload;
	}

	public boolean isShowGreen() {
		return showGreen;
	}

	public void setShowGreen(boolean showGreen) {
		this.showGreen = showGreen;
	}

	public String getEmail_valider_sender() {
		return email_valider_sender;
	}

	public void setEmail_valider_sender(String email_valider_sender) {
		this.email_valider_sender = email_valider_sender;
	}

	public String getGreen() {
		return green;
	}

	public void setGreen(String green) {
		this.green = green;
	}

	public Path getMainPath() {
		return mainPath;
	}

	public void setMainPath(Path mainPath) {
		this.mainPath = mainPath;
	}

	public boolean isRelatedFilesAvailable() {
		return relatedFilesAvailable;
	}

	public void setRelatedFilesAvailable(boolean relatedFilesAvailable) {
		this.relatedFilesAvailable = relatedFilesAvailable;
	}

	public void setRelatedFiles(List<String> relatedFiles) {
		this.relatedFiles = relatedFiles;
	}

	public Path getLastMainPath() {
		return lastMainPath;
	}

	public void setLastMainPath(Path lastMainPath) {
		this.lastMainPath = lastMainPath;
	}

	public List<String> getRelatedFiles() {
		return relatedFiles;
	}

	public StreamedContent getFile() {
		return file;
	}

	public void setFile(StreamedContent file) {
		this.file = file;
	}

	public String getCachedBank() {
		return cachedBank;
	}

	public void setCachedBank(String cachedBank) {
		this.cachedBank = cachedBank;
	}

	public String getCachedDest() {
		return cachedDest;
	}

	public void setCachedDest(String cachedDest) {
		this.cachedDest = cachedDest;
	}

	public String getCachedUsername() {
		return cachedUsername;
	}

	public void setCachedUsername(String cachedUsername) {
		this.cachedUsername = cachedUsername;
	}

	public int getSelectedYear() {
		return selectedYear;
	}

	public void setSelectedYear(int selectedYear) {
		this.selectedYear = selectedYear;
	}

	public int getFIRST_YEAR() {
		return FIRST_YEAR;
	}

	public void setFIRST_YEAR(int fIRST_YEAR) {
		FIRST_YEAR = fIRST_YEAR;
	}

	public String getTargetDateStr() {
		return targetDateStr;
	}

	public void setTargetDateStr(String targetDateStr) {
		this.targetDateStr = targetDateStr;
	}

	public String getCachedBankAbrev() {
		return cachedBankAbrev;
	}

	public void setCachedBankAbrev(String cachedBankAbrev) {
		this.cachedBankAbrev = cachedBankAbrev;
	}

}