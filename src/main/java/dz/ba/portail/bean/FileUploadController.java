package dz.ba.portail.bean;

import java.awt.Color;
//import java.awt.image.BufferedImage;
//import java.io.BufferedInputStream;
//import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
//import java.io.OutputStreamWriter;
//import java.io.Reader;
import java.io.Serializable;
//import java.io.StringWriter;
import java.math.BigDecimal;
//import java.math.MathContext;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.Charset;
//import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.LinkOption;
//import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
//import java.nio.file.StandardOpenOption;
//import java.security.CodeSource;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
//import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
//import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
//import java.time.format.TextStyle;
//import java.time.temporal.ChronoUnit;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
//import java.util.Calendar;
//import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Currency;
import java.util.Date;
//import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
//import java.util.Optional;
import java.util.Set;
//import java.util.UUID;
//import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.activation.DataSource;
//import javax.activation.FileDataSource;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
//import javax.faces.application.FacesMessage.Severity;
//import javax.faces.application.ViewExpiredException;
//import javax.faces.component.UIForm;
//import javax.faces.component.UISelectOne;
//import javax.faces.component.html.HtmlInputHidden;
//import javax.faces.component.html.HtmlInputText;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
//import javax.faces.context.PartialResponseWriter;
//import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.view.ViewScoped;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
//import javax.imageio.ImageIO;
//import javax.inject.Inject;
import javax.mail.internet.MimeMessage;
import javax.mail.util.ByteArrayDataSource;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.catalina.connector.ClientAbortException;
//import org.apache.commons.collections4.map.HashedMap;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.tika.Tika;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.detect.CompositeDetector;
//import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.detect.Detector;
import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.mime.MediaType;
//import org.apache.tika.mime.MimeType;

import org.apache.tika.mime.MimeTypes;
//import org.apache.tika.parser.AutoDetectParser;
//import org.apache.tika.parser.ParseContext;
//import org.apache.tika.parser.Parser;
//import org.apache.tika.parser.ParsingReader;
import org.apache.tika.parser.microsoft.POIFSContainerDetector;
import org.apache.tika.parser.pkg.ZipContainerDetector;
//import org.apache.tika.sax.BodyContentHandler;
//import org.apache.tika.sax.ContentHandlerDecorator;
//import org.apache.tika.sax.ToXMLContentHandler;
//import org.apache.tika.sax.WriteOutContentHandler;
import org.hibernate.TransientPropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
//import org.joinfaces.autoconfigure.butterfaces.ButterfacesProperties.Integration.Primefaces;
import org.primefaces.PrimeFaces;
import org.primefaces.event.FileUploadEvent;
//import org.primefaces.event.SelectEvent;
import org.primefaces.event.TabChangeEvent;
//import org.primefaces.extensions.event.SpeedTestEvent;
//******import org.primefaces.json.JSONObject;
//import org.primefaces.shaded.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.primefaces.model.DefaultStreamedContent;
//import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
//import org.primefaces.model.datepicker.DateMetadataModel;
//import org.primefaces.model.datepicker.DefaultDateMetadata;
//import org.primefaces.model.datepicker.DefaultDateMetadataModel;
//import org.primefaces.model.datepicker.LazyDateMetadataModel;
import org.primefaces.model.file.UploadedFile;
import org.primefaces.model.file.UploadedFiles;
//import org.primefaces.model.tagcloud.DefaultTagCloudItem;
//import org.primefaces.model.tagcloud.DefaultTagCloudModel;
//import org.primefaces.model.tagcloud.TagCloudItem;
//import org.primefaces.model.tagcloud.TagCloudModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.core.io.InputStreamSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.annotation.Secured;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//import org.xml.sax.ContentHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
//import org.springframework.web.context.annotation.SessionScope;
//import org.springframework.web.servlet.support.RequestContext;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
//import com.github.adminfaces.template.exception.AccessDeniedException;
//import com.github.adminfaces.template.exception.BusinessException;
//import com.jhlabs.image.BentleyFilter;
import com.lowagie.text.BadElementException;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
//import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import com.lowagie.text.pdf.PdfWriter;

import dz.ba.portail.dtd.MyResolver;
import dz.ba.portail.dto.ErrorsSnapshot;
import dz.ba.portail.dto.MailNotificationDTO;
import dz.ba.portail.dto.PartialMatchResult;
import dz.ba.portail.dto.RemboursementResult;
import dz.ba.portail.model.ALC_XSD_Errors;
import dz.ba.portail.model.Agence;
//import dz.ba.portail.model.AgenceBanque;
import dz.ba.portail.model.Bank;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.BeneficiaireDiffPayload;
import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.BordereauError;
import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.model.CacheKey;
import dz.ba.portail.model.Declaration;
//import dz.ba.portail.model.DeclarationRequest;
//import dz.ba.portail.model.DeclarationResponse;
import dz.ba.portail.model.DeclarationUpdate;
import dz.ba.portail.model.Detail;
//import dz.ba.portail.model.Direction;
//import dz.ba.portail.model.Envoi;
import dz.ba.portail.model.ErrorList;
import dz.ba.portail.model.FichierXml;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.FormuleError;
import dz.ba.portail.model.Formules;
//import dz.ba.portail.model.Mail_Bean;
import dz.ba.portail.model.Monnaie;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.model.Nature_contrat;
//import dz.ba.portail.model.Organisme;
//import dz.ba.portail.model.Organisme1;
import dz.ba.portail.model.Pay;
//import dz.ba.portail.model.RedComplement;
import dz.ba.portail.model.ReferentielFormule;
import dz.ba.portail.model.RtgsTotal;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TransactionDeclaration;
//import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.model.Tuteur;
import dz.ba.portail.model.Typedeclaration;
import dz.ba.portail.model.Typeoperateur;
import dz.ba.portail.model.User;
import dz.ba.portail.model.ValidationRuleEntity;
//import dz.ba.portail.model.XmlTagChecker;
//import dz.ba.portail.model.XmlTagChecker.TagWarning;
//import dz.ba.portail.model.XmlTagValidator;
//import dz.ba.portail.repo.ALCXSDRepo;
//import dz.ba.portail.repo.BeneficiaireRepository;
import dz.ba.portail.repo.DeclarationRepository;
import dz.ba.portail.repo.TransactionDeclarationRepo;
import dz.ba.portail.service.ALCService;
import dz.ba.portail.service.ALCService.ProgressInfo;
import dz.ba.portail.service.ALCXsdErrorService;
import dz.ba.portail.service.BankService;
//import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.BordereauErrorService;
import dz.ba.portail.service.BordereauInfoService;
import dz.ba.portail.service.BordereauService;
//import dz.ba.portail.service.DeclarationService;
//import dz.ba.portail.service.EnvoiService;
import dz.ba.portail.service.FileUploadService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.MailService;
import dz.ba.portail.service.MediaTypeService;
import dz.ba.portail.service.MonService;
import dz.ba.portail.service.NatureContratService;
import dz.ba.portail.service.NatureDocService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.PayService;
import dz.ba.portail.service.PdfGenerationService;
import dz.ba.portail.service.ReferentialCache;
import dz.ba.portail.service.ReferentialCacheLoader;
//import dz.ba.portail.service.ReferentialCacheLoader;
//import dz.ba.portail.service.RedComplementService;
import dz.ba.portail.service.ReferentielformuleService;
import dz.ba.portail.service.RemboursementALCService;
import dz.ba.portail.service.RemboursementPDFService;
import dz.ba.portail.service.RtgsTotalProcessorService;
import dz.ba.portail.service.TransactionXmlService;
//import dz.ba.portail.service.TableUploadComplementService;
import dz.ba.portail.service.TypeDeclarationService;
import dz.ba.portail.service.TypeOperateurService;
import dz.ba.portail.service.UserSercvice;
import dz.ba.portail.util.BeneficiaireDTO;
import dz.ba.portail.util.BeneficiaireMatchResult;
import dz.ba.portail.util.BeneficiaireMatcher;
import dz.ba.portail.util.BeneficiaryValidationResult;
import dz.ba.portail.util.CharsetDetectorUtils;
import dz.ba.portail.util.DeclarationUpdateHelper;
import dz.ba.portail.util.DeclarationXmlUtils;
import dz.ba.portail.util.EmailParameterCache;
import dz.ba.portail.util.EnhancedXMLValidator;
//import dz.ba.portail.util.EnhancedXMLValidator.ValidationError;
//import dz.ba.portail.util.EnhancedXMLValidator1;
//import dz.ba.portail.util.FontUtil;
import dz.ba.portail.util.PdfDeclarationUtil;
import dz.ba.portail.util.PdfEventHandler;
import dz.ba.portail.util.UpdateValidationResult;
import dz.ba.portail.util.UploadUtility;
//import dz.ba.portail.util.Utils;
import dz.ba.portail.util.XmlReportBuilder;
//import dz.ba.portail.util.XmlTagChecker.MissingAttributeWarning;
//import dz.ba.portail.util.XmlTagChecker.MissingTagWarning;
//import dz.ba.portail.util.XmlTagChecker.TagFormatWarning;
import lombok.Getter;
import lombok.Setter;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
//import javax.xml.stream.XMLInputFactory;
//import javax.xml.transform.TransformerException;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

@Component
@ViewScoped
@Getter
@Setter
//  removed 22/02/26  @Transactional(rollbackFor = Exception.class)
@Secured({ "ROLE_UPLOAD" })
//@PreAuthorize(value = "")
public class FileUploadController implements Serializable {

	private static final Logger LOGGER = LoggerFactory.getLogger(FileUploadController.class);

	// private static final Logger LOGGER= LoggerFactory.getLogger("dz.ba.portail");
	/**
	 * 
	 */
	private static final long serialVersionUID = -4508972966845944634L;

	// private DeclarationService declarationService;
	// private DeclarationRequest declarationRequest;

	/*
	 * public FileUploadController(DeclarationService declarationService,
	 * DeclarationRequest declarationRequest) { // TODO Auto-generated constructor
	 * stub this.declarationService=declarationService;
	 * this.declarationRequest=declarationRequest; }
	 */

	@Autowired
	JavaMailSender javaMailSender;
	private ALCService aLCService;
	private RemboursementALCService remALcService;
	// removed 26/03/26 private ALCXSDRepo alcXsdRepo;
	private TransactionXmlService transactionXmlService;
	private ALCXsdErrorService alcXsdErrorService; // added 26/03/26
	private MailService mailService; // removed 26/03/26 private DeclarationRepository declarationRepository;
	private RtgsTotalProcessorService rtgsService;
	private PdfGenerationService pdfGenerationService;
	private TransactionDeclarationRepo transactionDeclarationRepo;
	private RemboursementPDFService remboursementPDFService;

	public FileUploadController(ALCService aLCService, // removed 26/03/26 ALCXSDRepo alcXsdRepo,
			MailService mailService, DeclarationRepository declarationRepository, RtgsTotalProcessorService rtgsService,
			PdfGenerationService pdfGenerationService, TransactionXmlService transactionXmlService,
			TransactionDeclarationRepo transactionDeclarationRepo, ALCXsdErrorService alcXsdErrorService,RemboursementALCService remALcService,RemboursementPDFService remboursementPDFService) {
		// TODO Auto-generated constructor stub
		this.aLCService = aLCService;
		this.transactionDeclarationRepo = transactionDeclarationRepo; // removed 26/03/26 this.alcXsdRepo=alcXsdRepo;
																		// this.declarationRepository=declarationRepository;
		this.mailService = mailService;
		this.rtgsService = rtgsService;
		this.pdfGenerationService = pdfGenerationService;
		this.transactionXmlService = transactionXmlService;
		this.alcXsdErrorService = alcXsdErrorService;
		this.remALcService=remALcService;
		this.remboursementPDFService =remboursementPDFService;

	}

	private String handleFile;
	private UploadedFile file;

	private UploadedFiles files;

	public UploadedFiles getFiles() {
		return files;
	}

	public void setFiles(UploadedFiles files) {
		this.files = files;
	}

	public UploadedFile getFile() {
		return file;
	}

	public void setFile(UploadedFile file) {
		this.file = file;
	}

	@Autowired
	FileUploadService fileUpService;

	@Autowired
	ReferentielformuleService refForm;

	@Autowired
	TypeDeclarationService typeDeclaration;

	@Autowired
	TypeOperateurService typeOperateur;

	@Autowired
	BankService bService;

	@Autowired
	MonService monService;

	@Autowired
	PayService payService;

	@Autowired
	NatureContratService natureContratService;

	// @Autowired FileUpXMLService fUpXMLService;

	@Autowired
	UserSercvice userService;

	@Autowired
	BordereauErrorService bErrorService;

	@Autowired
	BordereauService bordService;

	@Autowired
	BordereauInfoService bInfoService;

	// removed 23/03/26 @Autowired
	// JdbcTemplate jdbcTemplate;

	@Autowired // removed 22/02/26 @Inject
	SessionMB sessionMB;

	@Autowired
	FilesService fService;
	@Autowired
	MediaTypeService mediaService;

	@Autowired
	OrganismeService oService;

	List<dz.ba.portail.model.MediaType> liMedia = new ArrayList<dz.ba.portail.model.MediaType>();

	private String username;
	private List<TableUpload> listFileUP;
	private TableUpload tableUP;

	private String destination = null;
	private String destination_Secour = null;
	Long filesize = 0L;
	private String filename = null;
	String fileType = null, tikaReturn = null;
	InputStream inputStream = null, in1 = null, in2 = null, in3 = null;
	private Integer progress = 0;

	MyResolver resolve;

	private int pro;

	private List<UploadedFile> uploadedFiles = new ArrayList<UploadedFile>();

	private TableUpload tabUp1;

	String detail1 = null;
	String detail2 = null;
	String detail3 = null;
	private String sig;

	List<ReferentielFormule> liRefFormule = new ArrayList<ReferentielFormule>();
	List<Typedeclaration> liTypeDeclaration = new ArrayList<>();
	List<Typeoperateur> liTypeoperatteur = new ArrayList<>();
	List<String> liWilaya = new ArrayList<>();

	List<Bank> liBank = new ArrayList<Bank>();
	List<Monnaie> liMonn = new ArrayList<Monnaie>();
	List<Pay> liPays = new ArrayList<Pay>();
	List<Nature_contrat> liNContrat = new ArrayList<Nature_contrat>();

	Map<String, Integer> mapDec = new HashMap<>();// removed 29/6/25 HashedMap<>();
	Map<Integer, String> mapTypOP = new HashMap<>();
	Map<Integer, String> mapForm = new HashMap<>();// removed 29/6/25 HashedMap<>();

	// Map<String,String> mapBank=new HashedMap<String, String>();
	List<String> liCodeBank = new ArrayList<String>();
	List<String> liCodeMon = new ArrayList<String>();
	List<String> liNature_contrats = new ArrayList<String>();
	Map<String, String> mapMon = new HashMap<>();// removed 29/6/25 HashedMap<>();
	Map<String, String> mapPays = new HashMap<String, String>();

	LocalDateTime beginAt;
	LocalDateTime endsAt;
	LocalDateTime timeUp;
	private String organismeDest;
	private String organisme;

	private String hideFielSetError;
	private String hideFielSetSuccess;

	private String path = null;

	String idDirectionOrdonnateur = null;

	private User user;

	private List<BordereauError> liBordereauError;
	private BordereauError bordereauError;
	private List<FormuleError> liFormuleError;
	private FormuleError formuleError;
	private ErrorList errorList;
	private List<ErrorList> liErrorList;
	private List<ErrorList> liErrorListF;
	List<Integer> liTypOperateur = new ArrayList<Integer>();

	SimpleDateFormat format = new SimpleDateFormat("MM/yyyy");
	// SimpleDateFormat format2 = new SimpleDateFormat("MM/yyyy");
	SimpleDateFormat format1 = new SimpleDateFormat("dd/MM/yyyy");
	SimpleDateFormat format2 = new SimpleDateFormat("yyyy-MM-dd");
	// Map<String,Integer>typeDecMap=
	// private PDFOptions pdfOption;

	DateTimeFormatter fomatter1 = DateTimeFormatter.ofPattern("ddMMuuuu_HHmmss_SSS_n")
			.withResolverStyle(ResolverStyle.STRICT);

	DateTimeFormatter formatterNewName = DateTimeFormatter.ofPattern("ddMMyyyy");
	private String newFileName = null;

	private String tikaMediaType;
	String retDTD = null;
	List<String> liModeReglement = new ArrayList<String>();

	List<BordereauInfo> liBordInfo;
	int idEnvoi = 0;

	private MediaType mimetypef;
	private String allowType;
	private String pathAll;
	private String sizeLimit;
	private String accept;

	private String tarif_douanier; // add 02/06/2021
	private String beginDate;

	private StreamedContent str;

	private String che;

	Files fil;

	private String controle_file_name;
	private String path_in_dest;

	private List<Nature_Document> listNatureDocument;
	private List<String> listRapport;
	private String nomRapport;

	private List<String> fuzzyList;
	private String fuzzySelected;

	private boolean defProv;
	private String definitive = "Définitif";

	@Autowired
	NatureDocService nService;

	Set<Files> liNatureDocUser = new HashSet<Files>();
	private List<Files> liFuzzyFiles = new ArrayList<Files>();
	private Files fuzzyFileSelected;
	private String renderDefProv;
	private boolean disableTab;

	String mail = null, email_address = null, email_address_to = null, email_address_to_1 = null, mailBP = null,
			mailBP_error = null, mail_service = null, api_chargement = null, alc_xsd_activer = null,
			alc_xsd_activer_save = null, alc_err_gen = null, alc_err_show = null, alc_err_copy = null,
			alc_err_xsd_met = null, alc_On_business = null, alc_verif_before = null, alc_normalize = null,
			alc_dec_copy = null, tr_xsd_show = null, tr_On_business = null,  remALC=null,remInsert=null;

	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	String date_valeur = null;

	ALC_XSD_Errors alcErrors;
	char decimalSeparator = '.';
	String tika_use = null, check_benefID = null, fileHash = null, xsd_error_show = null, critical_fields = null,
			block_hash = null, verif_hash = null, verif_tags = null, block_tags = null, block_tags_alc = null,
			alc_up_block = null, alc_age_mineur = null, alc_alu_blok = null, rtgs_upload = null, alc_dec_async = null,
			alc_err_async = null, alc_start_date = null, useBenefSearchMode = null, tr_blockTrans = null,
			base64SizeStr = null;
	
	private String fileCode = null;
	private String alc_sendBase64 = null;
	private String alc_pdf_after = null;
	private List<BeneficiaireMatchResult> resultBenef = new ArrayList<>(); // added 6/5/25
	private Beneficiaire selectedMatchController = null;

	private int unconfirmedNewCount;
	private List<String> mismatchMessages = new ArrayList<>();

	private UpdateValidationResult validationResult;

//Fields for mismatch dialog
	private Map<String, Boolean> fieldsNeedingDocuments = new LinkedHashMap<>();
	private UploadedFile singlePdf; // the one PDF justification file

	public Map<String, Boolean> getFieldsNeedingDocuments() {
		return fieldsNeedingDocuments;
	}

	public UploadedFile getSinglePdf() {
		return singlePdf;
	}

	List<String> errorMessages = new ArrayList<>();
	private String generatePdfMode = "NONE"; // "ONE" or "TWO"
	private boolean pdfFsVisible = false;
	private Long pdfTrackingDecId = null; // ← AJOUTER : suivi PDF après clearPendingProcessingData
	private boolean pdfDecAsyncLaunched = false; // PDF déclaration @Async lancé
	private boolean pdfErrAsyncLaunched = false; // PDF erreurs @Async lancé
	private boolean processingFailed = false;
	private Long failedUploadId = null; // pour nettoyer progressMap
	private Long failedDecId = null; // pour nettoyer pdf/db maps
	private String failedMailKey = null; // pour nettoyer emailStatus
	private int activeStep = 0; // 0=Upload,1=Validating,2=Processing Complete
	private boolean validating = false;
	private Integer progress1 = 0;
	private Integer progress2 = 0;
	private String progressState = "HIDDEN"; // HIDDEN, SHOW, VISIBLE, HIDE
	TableUpload pendingTableVerif = null;
	InputStream pendingInALC = null;
	boolean asyncProcessingPending = false;
	private final Map<Long, String> progressStateMap = new ConcurrentHashMap<>();
	private List<String> listMediaType;

	@Autowired
	EmailParameterCache paramCache;

	@Autowired
	ReferentialCache referentialCache;
	@Autowired
	ReferentialCacheLoader referentialCacheLoader;

	private Map<String, List<Files>> filesByNature;

	private int base64Size = 0;
	
	private boolean pdfREMgenerated = false; // Flag pour afficher ou masquer le bouton
	private String generatedPdfREMname;

	public List<String> completeText(String query) {
		String queryLowerCase = query.toLowerCase();
		List<String> countryList = new ArrayList<>();

		countryList.add("Rapport sur la conformite du dispositif antiblanchiment d'argent (CAC)");
		countryList.add("Rapports General et Special  des CAC");
		countryList.add("Situation modele 6000");
		countryList.add("SITUATION DE TRESORERIE");
		countryList.add("Depots de SONATRACH");
		countryList.add("Situation Modele 20R");
		countryList.add(
				"Un rapport d'activite annuel appuye des etats financiers d–ment certifies, ainsi que les justificatifs de rapatriement effectif en Algerie des revenus realises par cet investissement");
		countryList.add("Bordereau  E");

		return countryList.stream().filter(t -> t.toLowerCase().startsWith(queryLowerCase))
				.collect(Collectors.toList());
	}

	private void ensureReferentialCacheLoaded(CacheKey key) {
		List<?> cached = referentialCache.get(key);
		if (cached == null || cached.isEmpty()) {
			LOGGER.warn("ReferentialCache [{}] vide — tentative de rechargement", key);
			try {
				referentialCacheLoader.reload(key);
				LOGGER.info("ReferentialCache [{}] rechargé", key);
			} catch (Exception ex) {
				LOGGER.error("Impossible de recharger ReferentialCache [{}] : {}", key, ex.getMessage());
			}
		}
	}
	
	private static final String[] REQUIRED_PARAMS = {
		    "path", "accept", "sizeLimit","allowTypes","tarif_douanier","begin","controle_file_name","path_in_dest","mail","mailBP","email_address","email_address_to","email_address_to_1","mailBP_error","email_service","api_chargement",
		    "alc_xsd_activer", "alc_xsd_activer_save","decimal_separateur","alc_err_gen","alc_err_show","alc_err_copy","alc_err_xsd_met","alc_On_business","tika_use","check_benefID","xsd_err_show","critical_fields","block_hash",
		    "verif_hash", "verif_tags", "block_tags","block_tags_alc","alc_age_mineur","alc_verif_before", "alc_up_block","alc_normalize","alc_dec_copy","alc_alu_blok", "rtgs_upload","alc_dec_async","alc_err_async","alc_start_date",
		    "alc_searchMode",  "alc_sendBase64","alc_pdf_after","tr_blockTrans","tr_xsd_show", "tr_On_business", "base64Size","remALC","remInsert"};

	
	public void onTabChange(TabChangeEvent<?> event) {

		/*
		 * removed 24/03/26
		 * 
		 * String titleTab=event.getTab().getTitle();
		 * 
		 * fuzzyList=new ArrayList<String>(); liFuzzyFiles=new ArrayList<Files>(); //
		 * removed 23/03/26 List<Files> liNewFiles=liNatureDocUser.stream().filter(e->
		 * e.getNatureDocument().getLibNatureDocument()==titleTab).collect(Collectors.
		 * toList());
		 * 
		 * List<Files> liNewFiles=liNatureDocUser.stream().filter(e->
		 * e.getNatureDocument().getLibNatureDocument().equals(titleTab)).collect(
		 * Collectors.toList()); if(liNewFiles.size()!=0) {
		 * //System.err.println("new tab list not empty"); disableTab=false; for(Files
		 * f:liNewFiles) { fuzzyList.add(f.getFilesname()); } // removed 23/03/26
		 * liFuzzyFiles=liNatureDocUser.stream().filter(e->
		 * e.getNatureDocument().getLibNatureDocument()==titleTab).collect(Collectors.
		 * toList()); liFuzzyFiles=liNatureDocUser.stream().filter(e->
		 * e.getNatureDocument().getLibNatureDocument().equals(titleTab)).collect(
		 * Collectors.toList()); }else { //System.err.println("new tab list empty");
		 * disableTab=true; }
		 * 
		 * //} FacesMessage msg = new FacesMessage("Vous avez changer de secteur",
		 * "le nouveau est : " + event.getTab().getTitle());
		 * FacesContext.getCurrentInstance().addMessage("msgs", msg);
		 */

		String titleTab = event.getTab().getTitle();

		liFuzzyFiles = filesByNature.getOrDefault(titleTab, Collections.emptyList());

		if (!liFuzzyFiles.isEmpty()) {
			disableTab = false;
			fuzzyList = liFuzzyFiles.stream().map(Files::getFilesname).collect(Collectors.toList());

		} else {
			disableTab = true;
			fuzzyList = Collections.emptyList();
		}

		FacesMessage msg = new FacesMessage("Vous avez changé de secteur", "le nouveau est : " + titleTab);
		FacesContext.getCurrentInstance().addMessage("msgs", msg);

	}

	@PostConstruct

	public void init() {

		// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
		// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());

		// System.setProperty("UserName", sessionMB.getCurrentUser());
		LOGGER.info("Begin init fileUpload ");
		username = sessionMB.getCurrentUser(); // moved 03/03/26
		listNatureDocument = new ArrayList<Nature_Document>();
		// removed 24/03/26
		// liMedia=mediaService.getAllMediaTypeByStatus(Status.ACTIVER);
		// removed 25/03/26 listMediaType=mediaService.getMediaTypes(Status.ACTIVER);

		user = userService.getUserFilesByUsername(sessionMB.getCurrentUser());
		if (user == null) {
			// System.err.println("user null");
			LOGGER.info("User " + sessionMB.getCurrentUser() + " has no File Associated");
			FacesMessage msg = new FacesMessage(
					sessionMB.getCurrentUser() + " n'a aucun rapport associé, contacter votre interlocuteur");
			FacesContext.getCurrentInstance().addMessage("msgs", msg);
			// 2. Forcer l'update du composant de message en Java (si l'update n'est pas
			// fait côté XHTML)
			PrimeFaces.current().ajax().update("msgs");

			// ******************************************************************************************************
			// ajouter ou non return

			// throw new ViewExpiredException("User not found", "/expired.ba");
		} else {
			// On vérifie si la collection est vide au lieu de vérifier si l'user est null
			if (user.getSetFiles() == null || user.getSetFiles().isEmpty()) {

				String message = "Bienvenue " + sessionMB.getCurrentUser()
						+ ". Aucun document n'est rattaché à votre compte.";
				FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", message);
				FacesContext.getCurrentInstance().addMessage("msgs", msg);
				// On rafraîchit le composant de messages
				PrimeFaces.current().ajax().update("msgs");
				// CRITIQUE : On arrête l'exécution ici pour éviter que le code suivant // (le
				// stream, le groupage par nature) ne plante sur une liste vide.

				// ************************************************************************************
				// ajouter ou non le return;
				return; // added 23/04/26
			}

			liNatureDocUser = user.getSetFiles();

			/* added 23/03/26 */
			boolean hasCopyBP = liNatureDocUser.stream().anyMatch(f -> "copyBP".equals(f.getCopyFunction()));

			if (hasCopyBP) {
				LOGGER.info("User has copyBP file — loading referential data on Post construct");
				// Guard + chargement avec reload automatique si vide
				ensureReferentialCacheLoaded(CacheKey.REF_FORMULE);
				liRefFormule = referentialCache.get(CacheKey.REF_FORMULE);

				if (liRefFormule.isEmpty())
					LOGGER.info("REF_FORMULE toujours vide après reload");
				// removed 22/05/26 System.err.println("li ref formule: " + liRefFormule.size());

				ensureReferentialCacheLoaded(CacheKey.TYPE_DECLARATION);
				liTypeDeclaration = referentialCache.get(CacheKey.TYPE_DECLARATION);
				if (liTypeDeclaration.isEmpty())
					LOGGER.info("REF_liTypeDeclaration toujours vide après reload");
				// removed 22/05/26 System.err.println("li type declaration " + liTypeDeclaration.size());

				ensureReferentialCacheLoaded(CacheKey.TYPE_OPERATEUR);
				liTypeoperatteur = referentialCache.get(CacheKey.TYPE_OPERATEUR);
				if (liTypeoperatteur.isEmpty())
					LOGGER.info("REF_liTypeoperatteur toujours vide après reload");

				liTypOperateur = liTypeoperatteur.stream().map(Typeoperateur::getCodeTypeoperateur)
						.collect(Collectors.toList());
				// removed 22/05/26	System.err.println("list type op: " + liTypOperateur.size());

				ensureReferentialCacheLoaded(CacheKey.BANK);
				liBank = referentialCache.get(CacheKey.BANK);
				if (liBank.isEmpty())
					LOGGER.info("REF_liBank toujours vide après reload");
				// removed 22/05/26	System.err.println("li bank: " + liBank.size());
				liCodeBank = liBank.stream().map(Bank::getAncienCodeNumBank).collect(Collectors.toList());
				//System.err.println("li code ban: " + liCodeBank.size());

				ensureReferentialCacheLoaded(CacheKey.MONNAIE);
				liMonn = referentialCache.get(CacheKey.MONNAIE);
				if (liMonn.isEmpty())
					LOGGER.info("REF_liMonn toujours vide après reload");
				liCodeMon = liMonn.stream().map(Monnaie::getCode).collect(Collectors.toList());
				// removed 22/05/26 	System.err.println("list code monn: " + liCodeMon.size());

				ensureReferentialCacheLoaded(CacheKey.NATURE_CONTRAT);
				liNContrat = referentialCache.get(CacheKey.NATURE_CONTRAT);
				if (liNContrat.isEmpty())
					LOGGER.info("REF_liNContrat toujours vide après reload");
				liNature_contrats = liNContrat.stream().map(Nature_contrat::getCode).collect(Collectors.toList());

				ensureReferentialCacheLoaded(CacheKey.PAYS);
				liPays = referentialCache.get(CacheKey.PAYS);
				if (liPays.isEmpty())
					LOGGER.info("REF_liPays toujours vide après reload");
				/*
				 * liRefFormule = refForm.getRefFormule(); liTypeDeclaration =
				 * typeDeclaration.getTypeDeclaration(); liTypeoperatteur =
				 * typeOperateur.getTypeOperateur(); liTypOperateur = liTypeoperatteur.stream()
				 * .map(Typeoperateur::getCodeTypeoperateur) .collect(Collectors.toList());
				 * liBank = bService.getAllBank(); liCodeBank = liBank.stream()
				 * .map(Bank::getAncienCodeNumBank) .collect(Collectors.toList()); liMonn =
				 * monService.getAllMonnaie(); liCodeMon = liMonn.stream()
				 * .map(Monnaie::getCode) .collect(Collectors.toList()); liNContrat =
				 * natureContratService.getAllContrat(); liNature_contrats = liNContrat.stream()
				 * .map(Nature_contrat::getCode) .collect(Collectors.toList()); liPays =
				 * payService.getAllPays();
				 */
			}

			/*  */

			// System.err.println("li user files size: "+liNatureDocUser.size());

			/*
			 * removed 24/03/26
			 * 
			 * for(Files f:liNatureDocUser) { if(listNatureDocument.size()==0) {
			 * //System.err.println("firset insert list nature");
			 * listNatureDocument.add(f.getNatureDocument()); }else { //
			 * System.err.println("list nature not 0");
			 * if(!(listNatureDocument.contains(f.getNatureDocument())) ) {
			 * listNatureDocument.add(f.getNatureDocument()); } } }
			 * 
			 */
			listNatureDocument = liNatureDocUser.stream().map(Files::getNatureDocument).distinct()
					.sorted(Comparator.comparingInt(n -> Integer.parseInt(n.getCodeNatureDocument())))
					.collect(Collectors.toList());
			// System.err.println("list nature size new for user:
			// "+listNatureDocument.size());
			// listNatureDocument.sort(Comparator.comparing(Nature_Document::getCodeNatureDocument));

			// Comparator<Nature_Document> compareByCode=(Nature_Document n1,
			// Nature_Document n2) ->
			// n1.getCodeNatureDocument().compareTo(n2.getCodeNatureDocument());
			// removed 24/03/26 Comparator<Nature_Document> compareByCode=(Nature_Document
			// n1, Nature_Document n2) ->
			// Integer.parseInt(n1.getCodeNatureDocument())-Integer.parseInt(n2.getCodeNatureDocument());
			Comparator<Nature_Document> compareByCode = Comparator.comparingInt(n -> {
				try {
					return Integer.parseInt(n.getCodeNatureDocument());
				} catch (Exception e) {
					return Integer.MAX_VALUE;
				}
			});
			Collections.sort(listNatureDocument, compareByCode);

			filesByNature = liNatureDocUser.stream() // added 24/03/26
					.filter(f -> f.getNatureDocument() != null).collect(Collectors.groupingBy(f -> {
						String lib = f.getNatureDocument().getLibNatureDocument();
						return lib != null ? lib : "UNKNOWN";
					}));

			Nature_Document nd = listNatureDocument.get(0);
			String lib = nd.getLibNatureDocument();
			liFuzzyFiles = new ArrayList<>();
			fuzzyList = new ArrayList<>();

			for (Files f : liNatureDocUser) {
				if (lib.equals(f.getNatureDocument().getLibNatureDocument())) {
					liFuzzyFiles.add(f);
					fuzzyList.add(f.getFilesname());

				}
			}

			/*
			 * removed 24/03/26 Nature_Document nd=listNatureDocument.get(0);
			 * System.err.println("nd 0 lib: "+nd.getLibNatureDocument()); fuzzyList=new
			 * ArrayList<String>(); // ****************************************** removed
			 * 01/03/26 List<Files> liNewFiles=liNatureDocUser.stream().filter(e->
			 * e.getNatureDocument().getLibNatureDocument()==nd.getLibNatureDocument()).
			 * collect(Collectors.toList()); List<Files>
			 * liNewFiles=liNatureDocUser.stream().filter(e->
			 * e.getNatureDocument().getLibNatureDocument().equals(nd.getLibNatureDocument()
			 * )).collect(Collectors.toList());
			 * //System.err.println("li new files size: "+liNewFiles.size()); for(Files
			 * f:liNewFiles) { //System.err.println("file: "+f.getFilesname());
			 * fuzzyList.add(f.getFilesname()); } // removed 23/03/26
			 * liFuzzyFiles=liNatureDocUser.stream().filter(e->
			 * e.getNatureDocument().getLibNatureDocument()==nd.getLibNatureDocument()).
			 * collect(Collectors.toList());
			 * liFuzzyFiles=liNatureDocUser.stream().filter(e->
			 * e.getNatureDocument().getLibNatureDocument().equals(nd.getLibNatureDocument()
			 * )).collect(Collectors.toList());
			 */

			/*
			 * removed 9/1/22 List<Map<String, Object>> liMapParam = new
			 * ArrayList<Map<String, Object>>();
			 * 
			 * liMapParam = jdbcTemplate.
			 * queryForList("select idparametre,valparametre from portail.parametre");
			 * System.err.println("li map param: " + liMapParam.size()); for (Map<String,
			 * Object> m : liMapParam) {
			 * 
			 * System.err.println("id: " + m.get("idparametre"));
			 * 
			 * System.err.println("id: " + m.get("valparametre")); allowType = (String)
			 * m.get("valparametre"); System.err.println("allow typ: " + allowType);
			 * 
			 * }
			 */

			/*
			 * removed 01/03/26 for the new paramCach
			 * 
			 * Map<String, String> results = new HashMap<String,String>(); //removed 29/6/25
			 * HashedMap<String, String>();
			 * jdbcTemplate.query("select idparametre,valparametre from portail.parametre",
			 * (ResultSet rs) -> {
			 * 
			 * while (rs.next()) { results.put(rs.getString("idparametre"),
			 * rs.getString("valparametre"));
			 * 
			 * } return results; });
			 */

			/*
			 * pathAll = results.get("path"); accept = results.get("accept"); sizeLimit =
			 * results.get("sizeLimit"); allowType = results.get("allowTypes");
			 * tarif_douanier = results.get("tarif_douanier"); beginDate =
			 * results.get("begin"); controle_file_name = results.get("controle_file_name");
			 * 
			 * path_in_dest = results.get("path_in_dest");
			 * 
			 * username = sessionMB.getCurrentUser(); //System.err.println("username: " +
			 * username); mail=results.get("mail"); //System.err.println("mail: "+mail);
			 * mailBP=results.get("mailBP"); //System.err.println("mail bp: "+mailBP);
			 * email_address=results.get("email_address");
			 * email_address_to=results.get("email_address_to");
			 * email_address_to_1=results.get("email_address_to_1");
			 * mailBP_error=results.get("mailBP_error");
			 * mail_service=results.get("email_service");
			 * 
			 * api_chargement=results.get("api_chargement");
			 * alc_xsd_activer=results.get("alc_xsd_activer");
			 * //System.err.println("alc: "+alc_xsd_activer);
			 * alc_xsd_activer_save=results.get("alc_xsd_activer_save");
			 * //System.err.println("alc: "+alc_xsd_activer_save);
			 * 
			 * // Get the decimal separator value String decimalSeparatorStr =
			 * results.get("decimal_separateur"); decimalSeparator = (decimalSeparatorStr !=
			 * null && !decimalSeparatorStr.isEmpty()) ? decimalSeparatorStr.charAt(0) //
			 * Extract first character : '.'; // Default to '.'
			 * //System.err.println("decimal : " + decimalSeparator);
			 * 
			 * alc_err_gen= results.get("alc_err_gen"); alc_err_show=
			 * results.get("alc_err_show"); alc_err_copy= results.get("alc_err_copy");
			 * alc_err_xsd_met= results.get("alc_err_xsd_met"); alc_On_business=
			 * results.get("alc_On_business"); tika_use=results.get("tika_use");
			 * check_benefID=results.get("check_benefID");
			 * xsd_error_show=results.get("xsd_err_show");
			 * critical_fields=results.get("critical_fields");
			 * block_hash=results.get("block_hash"); verif_hash=results.get("verif_hash");
			 * verif_tags=results.get("verif_tags"); block_tags=results.get("block_tags");
			 * block_tags_alc=results.get("block_tags_alc");
			 * alc_age_mineur=results.get("alc_age_mineur");
			 * alc_verif_before=results.get("alc_verif_before");
			 * alc_up_block=results.get("alc_up_block");
			 * alc_normalize=results.get("alc_normalize");
			 * alc_dec_copy=results.get("alc_dec_copy");
			 * alc_alu_blok=results.get("alc_alu_blok");
			 * rtgs_upload=results.get("rtgs_upload");
			 * alc_dec_async=results.get("alc_dec_async");
			 * alc_start_date=results.get("alc_start_date");
			 * useBenefSearchMode=results.get("alc_searchMode");
			 * alc_sendBase64=results.get("alc_sendBase64");
			 * alc_pdf_after=results.get("alc_pdf_after");
			 * tr_blockTrans=results.get("tr_blockTrans");
			 * tr_xsd_show=results.get("tr_xsd_show");
			 * tr_On_business=results.get("tr_On_business");
			 */

			// APRÈS — lecture mémoire, zéro requête DB
			if (!paramCache.ensureParamCacheLoaded(REQUIRED_PARAMS)) {

				FacesContext.getCurrentInstance().addMessage(
					    null,
					    new FacesMessage(
					        FacesMessage.SEVERITY_WARN,
					        "Information système",
					        "Certains paramètres de l'application n'ont pas pu être chargés. "
					        + "Si un dysfonctionnement survient, veuillez contacter votre interlocuteur."
					    )
					);
			    PrimeFaces.current().ajax().update("gr");

			 //   return;
			}
			// removed 20/05/26 ensureParamCacheLoaded();
			pathAll = paramCache.get("path");
			// removed 06/07/26 accept = paramCache.get("accept");
			// removed 06/07/26 allowType = paramCache.get("allowTypes");
			// removed 06/07/26 sizeLimit = paramCache.get("sizeLimit");
			
			tarif_douanier = paramCache.get("tarif_douanier");
			beginDate = paramCache.get("begin");
			controle_file_name = paramCache.get("controle_file_name");
			path_in_dest = paramCache.get("path_in_dest");
			mail = paramCache.get("mail");
			mailBP = paramCache.get("mailBP");
			email_address = paramCache.get("email_address");
			email_address_to = paramCache.get("email_address_to");
			email_address_to_1 = paramCache.get("email_address_to_1");
			mailBP_error = paramCache.get("mailBP_error");
			mail_service = paramCache.get("email_service");
			api_chargement = paramCache.get("api_chargement");
			alc_xsd_activer = paramCache.get("alc_xsd_activer");
			alc_xsd_activer_save = paramCache.get("alc_xsd_activer_save");
			String decimalSeparatorStr = paramCache.get("decimal_separateur");
			decimalSeparator = (decimalSeparatorStr != null && !decimalSeparatorStr.isEmpty())
					? decimalSeparatorStr.charAt(0)
					: '.';
			alc_err_gen = paramCache.get("alc_err_gen");
			alc_err_show = paramCache.get("alc_err_show");
			alc_err_copy = paramCache.get("alc_err_copy");
			alc_err_xsd_met = paramCache.get("alc_err_xsd_met");
			alc_On_business = paramCache.get("alc_On_business");
			tika_use = paramCache.get("tika_use");
			check_benefID = paramCache.get("check_benefID");
			xsd_error_show = paramCache.get("xsd_err_show");
			critical_fields = paramCache.get("critical_fields");
			block_hash = paramCache.get("block_hash");
			verif_hash = paramCache.get("verif_hash");
			verif_tags = paramCache.get("verif_tags");
			block_tags = paramCache.get("block_tags");
			block_tags_alc = paramCache.get("block_tags_alc");
			alc_age_mineur = paramCache.get("alc_age_mineur");
			alc_verif_before = paramCache.get("alc_verif_before");
			alc_up_block = paramCache.get("alc_up_block");
			alc_normalize = paramCache.get("alc_normalize");
			alc_dec_copy = paramCache.get("alc_dec_copy");
			alc_alu_blok = paramCache.get("alc_alu_blok");
			rtgs_upload = paramCache.get("rtgs_upload");
			alc_dec_async = paramCache.get("alc_dec_async");
			alc_err_async = paramCache.get("alc_err_async"); // added 22/04/26
			alc_start_date = paramCache.get("alc_start_date");
			useBenefSearchMode = paramCache.get("alc_searchMode");
			alc_sendBase64 = paramCache.get("alc_sendBase64");
			alc_pdf_after = paramCache.get("alc_pdf_after");
			tr_blockTrans = paramCache.get("tr_blockTrans");
			tr_xsd_show = paramCache.get("tr_xsd_show");
			tr_On_business = paramCache.get("tr_On_business");
			base64SizeStr = paramCache.get("base64Size");
			
			// 1. Fetch the raw value from cache using the key "remALC"
			remALC = paramCache.get("remALC");
			remInsert=paramCache.get("remInsert");
			//System.err.println("rem insert: "+remInsert);
		//	System.err.println("base 64 str db: "+base64SizeStr);
			// removed 06/07/26 base64Size = 200 * 1024; // valeur par défaut = 200 Ko //512 * 1024; // valeur par défaut = 500 Ko
			// INSERT INTO PARAMETRE (IDPARAMETRE, VALPARAMETRE) VALUES ('base64Size',
			// '204800'); -- 200 Ko en octets
//System.err.println("base 64 size int: "+base64Size);
			if (base64SizeStr != null && !base64SizeStr.trim().isEmpty()) {
				try {
					base64Size = Integer.parseInt(base64SizeStr.trim());
	//				System.err.println("base 64 size after parse : "+base64Size);
				} catch (NumberFormatException e) {
					LOGGER.warn(
							"Valeur invalide pour base64Size dans la BD: {}. Utilisation de la valeur par défaut {}",
							base64SizeStr, base64Size);
				}
			} else {
				LOGGER.warn("Paramètre base64Size absent ou null. Utilisation de la valeur par défaut {}", base64Size);
			}
			//System.err.println("init file upload controler direction ID: " + sessionMB.getUserDirectionId());
			//System.err.println("init file upload controler direction name: " + sessionMB.getUserDirection());
			if (sessionMB.getUserDirectionId() != null && !sessionMB.getUserDirectionId().trim().isEmpty()) {
				idDirectionOrdonnateur = sessionMB.getUserDirectionId();
			} else {
				idDirectionOrdonnateur = "none";
			}

			/*
			 * removed 15/04/26 pour eviter le user.getIdDirection() et un appel inutil
			 * Hibernate
			 * 
			 * if(user.getIdDirection()==null) { idDirectionOrdonnateur="none"; }else {
			 * idDirectionOrdonnateur = user.getIdDirection().getIddirection(); }
			 */

			allowType = paramCache.get("allowTypes");
			if (allowType == null || allowType.trim().isEmpty()) {
				allowType = "/(\\.|\\/)(xls|xlsx|xml|txt|xlsm|pdf|doc|docx)$/"; // Valeur par défaut valide pour éviter
																				// le crash JS
			}

			sizeLimit = paramCache.get("sizeLimit");
			if (sizeLimit == null || sizeLimit.trim().isEmpty()) {
				sizeLimit = "5000000000"; // 10 MB par défaut
			}

			accept = paramCache.get("accept");
			if (accept == null || accept.trim().isEmpty()) {
				accept = "application/xml,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel.sheet.macroenabled.12,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/msword,application/vnd.ms-excel";
			}

			ensureReferentialCacheLoaded(CacheKey.MEDIA_TYPE);
			List<dz.ba.portail.model.MediaType> cachedMedia = referentialCache.get(CacheKey.MEDIA_TYPE);
			if (cachedMedia == null || cachedMedia.isEmpty()) {
				LOGGER.warn("Le cache MEDIA_TYPE est vide ou null. Utilisation des valeurs par défaut.");
				// Valeurs par défaut sécurisées pour éviter le crash du widget FileUpload
				accept = "application/xml,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel.sheet.macroenabled.12,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/msword,application/vnd.ms-excel";
			} else {
				accept = cachedMedia.stream().map(dz.ba.portail.model.MediaType::getMediaType)
						.collect(Collectors.joining(","));
			}

			// removed 22/05/26 LOGGER.info("List nature Doc size: " + listNatureDocument.size() + " Liste Media size: " + liMedia.size());

			// System.err.println("id direc: " + idDirectionOrdonnateur);
			// System.err.println("mail user: "+sessionMB.getEmailUser());
			// removed 25/03/26 accept=null;

			// removed 25/03/26 accept = String.join(",", listMediaType);
			// for(dz.ba.portail.model.MediaType m:liMedia) { removed 25/03/26
			// if(accept==null) {
			// System.err.println("ds media accept null");
			// accept=m.getMediaType();
			// }else {
			// System.err.println("ds media acccept not");
			// accept=accept+","+m.getMediaType();
			// }

			// }
			// System.err.println("end accept: "+accept);
			// String idDirectionDest = null;

			// username = sessionMB.getCurrentUser();
			// System.err.println("userrid: " + username);
		} /* end else user not null */

	} /* end Init upload */

	/*
	 * ne pas oublier si aucun fichier na etet choisi if not null upload else faces
	 * message : please selcet file
	 */

	public void addMessage() {
		// System.err.println("ds ajax bool! : "+defProv+" new filename: "+newFileName);
		String def = "ce rapport sera marqué comme Définitif";
		String prov = "ce rapport sera marqué comme Provisoire";
		if (defProv) {
			definitive = "Définitif";
			newFileName = newFileName.substring(0, newFileName.lastIndexOf("_")) + "."
					+ fuzzyFileSelected.getFilestype();
		} else {
			definitive = "Provisoire";
			String nam = newFileName.substring(newFileName.lastIndexOf("_") + 1, newFileName.lastIndexOf("."));
			String nam1 = newFileName.substring(0, newFileName.lastIndexOf("."));
			// removed 29/6/25 System.err.println("nam1: "+nam1);
			newFileName = nam1 + "_P." + fuzzyFileSelected.getFilestype();
		}
		// removed 29/6/25 System.err.println("new file name def prov: "+newFileName);
		String summary = defProv ? def : prov;
		FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(summary));
	}

	@Secured({ "ROLE_UPLOAD" })
	public void upload(FileUploadEvent event) throws InterruptedException {

		try {
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation()); // added 14/4/25
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());
			generatePdfMode = "NONE";

			// Réinitialiser au début — évite l'état résiduel added 25/03/26

			asyncProcessingPending = false; // reset
			pendingTableVerif = null; // reset
			pendingInALC = null; // reset
			//pdfFsVisible =false;
			/*
			 * pdfFsVisible = false; pdfTrackingDecId = null; pdfDecAsyncLaunched = false;
			 * pdfErrAsyncLaunched = false;
			 */

			LOGGER.info("Begin Upload Function");
			LOGGER.info("File Code Selected for Upload is : " + fuzzyFileSelected.getCodeFile());

			Map<String, String> params = FacesContext.getCurrentInstance().getExternalContext()
					.getRequestParameterMap();
			organismeDest = params.get("organisme1");

			switch (path_in_dest) {
			case "in":
				// removed 22/05/26	System.err.println("IN");
				destination = pathAll + "IN/";
				break;

			case "dest":
				// removed 22/05/26	System.err.println("path for dest: " + fuzzyFileSelected.getIdDirection().getIddirection());
				destination = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
				break;

			case "cat":
				// removed 22/05/26 System.err	.println("cat pour chaque fichier selon sa category --> depui le champ cat de chaque fichier : "+ fuzzyFileSelected.getNatureDocument().getAbreviation());
				destination = pathAll + fuzzyFileSelected.getNatureDocument().getAbreviation() + "/";
				break;
			default:
				System.err.println("all");
				if (path_in_dest.contains(";")) {
					String[] destt = path_in_dest.split(";");
					if (destt.length == 2) {
						// removed 22/05/26 System.err.println("destination lent2");

						destination = pathAll + "IN/";

						destination_Secour = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
					}
				} else {
					// removed 22/05/26 System.err.println("path all");
					destination = pathAll;
				}

				break;
			}

			if (fuzzyFileSelected.getPathEnvoi() != null) {
				// removed 22/05/26 System.err.println("file have diferent path");
				LOGGER.info("File Selected has Specific Path");
				destination = fuzzyFileSelected.getPathEnvoi();
			}

			// change 11/7/21 destination = pathAll + organismeDest + "/";

			// 10/03/21 version bensemmen destination = pathAll;
			filesize = event.getFile().getSize();
			filename = event.getFile().getFileName();// 172.21.38.103/app/DCBC/OMR///172.21.38.103/app/DCBC/OMR/;
			fileType = event.getFile().getContentType();

			// inputStream = event.getFile().getInputStream(); all input modified 26/04/26
			// in1 = event.getFile().getInputStream();
			// in2 = event.getFile().getInputStream();
			// in3 = event.getFile().getInputStream();
			// APRÈS — lire une fois, dupliquer en mémoire
			
			// ADD THIS immediately inside "Begin Upload Function" block, before the hash section
			LOGGER.info("Uploaded file name: {}, size: {} bytes",   filename,  filesize);
			
			
			
			byte[] rawBytes;
			try {
				rawBytes = org.apache.commons.io.IOUtils.toByteArray(event.getFile().getInputStream());
			} catch (IOException e) {
				LOGGER.error("upload: impossible de lire le fichier uploadé", e);
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur", "Impossible de lire le fichier."));
				return;
			}
			inputStream = new java.io.ByteArrayInputStream(rawBytes);
			in1 = new java.io.ByteArrayInputStream(rawBytes);
			in2 = new java.io.ByteArrayInputStream(rawBytes);
			in3 = new java.io.ByteArrayInputStream(rawBytes);

			// Temporary: add to upload() after rawBytes is read, for ALC only, remove after use
						LOGGER.info("DEBUG HASH CHECK sent from JS before making it NULL— file='{}', size={}, sha256={}", 
						    event.getFile().getFileName(), 
						    rawBytes.length,
						    fileHash);
						    //hashFileContentStream(new ByteArrayInputStream(rawBytes)));
						
			// Inside your upload method, before the check  added 01/07/26 
						this.fileHash = null; // Clear any stale state from previous selections
			/* added 7/8/25 for hashing files */
			if (fuzzyFileSelected.getCodeFile().equalsIgnoreCase("ALC") || fuzzyFileSelected.getCodeFile().equalsIgnoreCase("TRA") || fuzzyFileSelected.getCodeFile().equalsIgnoreCase("REM")) {

				if ("o".equalsIgnoreCase(verif_hash)) {
					LOGGER.info("UPLOAD Verif Hash is Activated !");
					InputStream hashInputStream = new java.io.ByteArrayInputStream(rawBytes); // removed 01/07/26 event.getFile().getInputStream();
					// Hash the file content (use SHA-256 as an example)
					// byte[] fileBytes = IOUtils.toByteArray(in1);
					// fileHash = hashFileContent(decodedBytes);
					// Check if fileHash was already computed by checkFile()
					if (fileHash == null || fileHash.trim().isEmpty()) {
						LOGGER.info("No hash was previously computed, hashing now in upload()");
						// byte[] fileBytes = IOUtils.toByteArray(event.getFile().getInputStream());
						/*
						 * // Reuse the InputStreams from the byte array in1 = new
						 * ByteArrayInputStream(fileBytes); in2 = new ByteArrayInputStream(fileBytes);
						 * in3 = new ByteArrayInputStream(fileBytes);
						 */
						try {
							fileHash = hashFileContentStream(hashInputStream); /// removed 25/03/26 fileHash =
																				/// hashFileContent(event.getFile().getContent());
							// removed 22/05/26 System.err.println("Upload file hash: " + fileHash);
						} catch (Exception e) {
							LOGGER.info("Hash computation failed, continuing upload without hash check", e);
							fileHash = null;
						}
					} else {
						LOGGER.info("Hash already computed earlier in checkFile(): {}", fileHash);
					}

					// boolean hashExists = isFileHashExists(fileHash);
					if (fileHash != null) { // removed 14/8/25 && isFileHashExists(fileHash)) {

						boolean hashExists = isFileHashExists(fileHash);

						if (hashExists) {
							// removed 22/05/26 System.out.println("File hash already exists.");
							LOGGER.info("Duplicate file detected. Hash already exists: {}", fileHash);
							if (!"o".equalsIgnoreCase(block_hash)) {
								// if(block_hash == null || block_hash.equalsIgnoreCase("n")) {
								LOGGER.info("UPLOAD method, Duplicate file detected. Blocking is NO");
								// Showing a warning message in the JSF UI
								// FacesContext.getCurrentInstance().addMessage("msgs",new
								// FacesMessage(FacesMessage.SEVERITY_WARN,"Attention !","Un fichier avec le
								// même contenu que : " + fuzzyFileSelected.getFilesname() + " a déjà été
								// téléversé."));
								String fileName = fuzzyFileSelected.getFilesname();
								String warningMessage = "Un fichier avec le même contenu que : " + fileName
										+ " a déjà été téléversé. Veuillez vérifier à votre niveau . "
										+ "Si vous êtes certain de votre action, vous pouvez ignorer ce message, "
										+ "sinon, merci de contacter votre interlocuteur.";
								FacesContext.getCurrentInstance().addMessage("gr", new FacesMessage(
										FacesMessage.SEVERITY_WARN, " ⚠️ Attention !", warningMessage));
								LOGGER.info("Fichier en double détecté pour l'utilisateur [{}] : {}",
										sessionMB.getCurrentUser(), warningMessage);
							} else {
								LOGGER.info("UPLOAD method, Duplicate file detected. Blocking the Upload");
								String fileName = fuzzyFileSelected.getFilesname();
								// String fatalMessage = "Un fichier avec le même contenu que : " + fileName + "
								// a déjà été téléversé. Veuillez vérifier à votre niveau avant de procéder. " +
								// "sinon, merci de contacter votre interlocuteur.";
								String fatalMessage = "Le fichier que vous tentez de téléverser (" + fileName + "). "
										+ "possède un contenu identique à un fichier déjà soumis. "
										+ "Par mesure de sécurité, le téléversement a été bloqué. "
										+ "Veuillez vérifier le fichier ou contacter votre interlocuteur pour plus d'informations.";
								FacesContext.getCurrentInstance().addMessage("gr",
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "🛑 Attention !", fatalMessage));

								// Empêcher le JS de déclencher processFileAsync added 25/03/26
								// RESET MÉTIER + UI
								this.generatePdfMode = "NONE";
								this.asyncProcessingPending = false;
								this.pendingTableVerif = null;
								this.pendingInALC = null;
								PrimeFaces.current().ajax().update("gr pdfDownloadPanelFsWrapper pdfDownloadPanel");
								PrimeFaces.current().ajax().addCallbackParam("blockUpload", true);
								// che = "undefined";
								return;
							}
						} else {
							// System.out.println("File hash is unique.");
							LOGGER.info("File hash is unique and will be processed: {}", fileHash);
						}

					} else {
						// System.out.println("File hash is unique.");
						LOGGER.info("File hash is null: {}", fileHash);
					}

				}

			}
			if (tika_use.equalsIgnoreCase("o")) {
				LOGGER.info("Tika use is yes ---> " + tika_use);
				tikaReturn = detectDocTypeUsingFacade(inputStream, fileType, filename, inputStream);
			} else {
				LOGGER.info("Tika use is No ---> " + tika_use);
				tikaReturn = "Valide";
			}

			// tikaReturn = detectDocTypeUsingFacade(inputStream, fileType, filename,
			// inputStream)
			LOGGER.info("Tika Return value is  ---> " + tikaReturn);
			if (tikaReturn == null) {
				LOGGER.info("Tika Return null ---> File is Invalid");
				FacesMessage msg = new FacesMessage("ERROR",event.getFile().getFileName() + " est un Fichier Invalide");
				FacesContext.getCurrentInstance().addMessage(null, msg);
			} else if (tikaReturn.contains("ERROR")) {
				FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",event.getFile().getFileName() + " " + tikaReturn.substring(5));
				FacesContext.getCurrentInstance().addMessage(null, msg);
			} else {
				LOGGER.info("Tika Validation is OK");
				switch (fuzzyFileSelected.getCopyFunction()) {
				case "copy":
					copyFile(event.getFile().getFileName(), event.getFile().getInputStream(), filesize, fileType,mimetypef.toString(), event.getFile().getInputStream());// tikaMediaType);
					break;
				case "copyBP":
					copyFileBP(event.getFile().getFileName(), event.getFile().getInputStream(), filesize, fileType, in3,mimetypef.toString()); // tikaMediaType);
					break;
				case "copyALC_1":
					/*
					 * copyALC(event.getFile().getFileName(), event.getFile().getInputStream(),
					 * filesize, fileType, mimetypef.toString(), event.getFile().getInputStream(),
					 * fuzzyFileSelected.getControleType(),in2,
					 * destination_Secour,destination,newFileName, fuzzyFileSelected);
					 */

					break;
				case "copyALC":
					copyFileALC(event.getFile().getFileName(), event.getFile().getInputStream(), filesize, fileType,mimetypef.toString(), event.getFile().getInputStream(), event.getFile().getInputStream());// tikaMediaType);
					break;
				case "updateALC":
					updateFileALC(event.getFile().getFileName(), event.getFile().getInputStream(), filesize, fileType,mimetypef.toString(), event.getFile().getInputStream(), event.getFile().getInputStream());// tikaMediaType);
					break;
				case "copyTransaction":
					copyTransaction(event.getFile().getFileName(), event.getFile().getInputStream(), filesize, fileType,mimetypef.toString(), event.getFile().getInputStream(), event.getFile().getInputStream());// tikaMediaType);
					break;
				case "rembourserALC":
				    rembourserALC(event.getFile().getFileName(), event.getFile().getInputStream(),filesize, fileType, mimetypef.toString(), event.getFile().getInputStream(), event.getFile().getInputStream());
				    break;
				default:
					break;
				}

			}

		} catch (Exception e) { // (Exception e) {
			// System.err.println("exeption autre message: " + e.getMessage());
			// System.err.println("exeption autre localized: " + e.getLocalizedMessage());
			// System.err.println("exeption autre cause: " + e.getCause());
			// System.err.println("exeption autre class: " + e.getClass());
			String mess = null;
			// System.err.println("EXCEPTION");
			LOGGER.info("Error in File Upload Controller - Upload method -: ");
			LOGGER.info("Error Occured in File Upload Controller - Upload method - for user: " + sessionMB.getCurrentUser(),e);
			if (e.getClass().toString().equals("class java.io.FileNotFoundException")) {
				System.err.println("java.io.FileNotFoundException");

				mess = e.getMessage().substring(e.getMessage().indexOf('('));
				LOGGER.info("Error in Upload function: " + e);
			} else {
				mess = e.getLocalizedMessage(); // changement du 23/05/21
				LOGGER.info("Error in Upload function: " + e);
			}

			if (mess == null) {
				System.err.println("message null");
				LOGGER.info("ERROR in Upload function for user: " + sessionMB.getCurrentUser());
				LOGGER.info(sessionMB.getCurrentUser(), e);
			}
			// e.printStackTrace();
			// throw new BusinessException(mess);
			FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", mess));
			// removed 17/03/26 String errorNotificationBody = "Exception ALC Globale ligne
			// 6682 for file upload ALC" + "<p> for user
			// "+sessionMB.getCurrentUser()+"</p>"+" message Error like for the user : "
			// +e.getMessage()+" et la cause: "+e.getCause()+ " Message: "+mess;
			String errorNotificationBody = MailService.buildErrorNotificationBody(sessionMB.getCurrentUser(),
					sessionMB.getOrg_abreviation(),
					fuzzyFileSelected != null ? fuzzyFileSelected.getFilesname() : "N/A", e.getMessage(),
					e.getCause() != null ? e.getCause().toString() : null, LocalDate.now());
			String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
					+ " --- File Upload Controller An Error Occured ";
			// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
			// email_address_to_1, fuzzyFileSelected, sessionMB,
			// errorNotificationBody,emailSubject,"o","uf");

			mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
					sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
					errorNotificationBody, emailSubject, "o", "uf", null);
			// ✅ String extrait du thread JSF
		} finally {
			// removed 17/07/26 MDC.clear(); // Ensure MDC is cleared after the request
		}
	}

	/*
	 * public Integer getProgress() { //progress=pro;
	 * progress=updateProgress(progress, 0, 0);
	 * System.out.println("ds prog: "+pro+" progress: "+progress); return progress;
	 * }
	 */

	public List<UploadedFile> getUploadedFiles() {
		return uploadedFiles;
	}

	public void setUploadedFiles(List<UploadedFile> uploadedFiles) {
		this.uploadedFiles = uploadedFiles;
	}

	public String detectDocTypeUsingFacade(InputStream stream, String fileType, String filename, InputStream stream1) {
		String content = null;

		try {
			LOGGER.info("File Upload Controller - detectDocTypeUsingFacade - method");

			// Tika tika = new Tika(); removed 04/06/25
			// removed 22/05/26 System.out.println("type: " + tikaMediaType);
			TikaConfig tikaConf = new TikaConfig();
			Detector detector;
			List<Detector> detectors = new ArrayList<>();

			// zip compressed container types
			detectors.add(new ZipContainerDetector());
			// Microsoft stuff
			detectors.add(new POIFSContainerDetector());
			// mime magic detection as fallback
			detectors.add(MimeTypes.getDefaultMimeTypes());

			detector = new CompositeDetector(detectors);

			Metadata metadata = new Metadata(); // System.err.println("tika name: " + filename);
												// System.err.println("tika file type: " + fileType);

			metadata.set(Metadata.RESOURCE_NAME_KEY, filename); // added 06/3/25
			if (fuzzyFileSelected != null && fuzzyFileSelected.getMediaTypeFile() != null) {
				metadata.set(Metadata.CONTENT_TYPE, fuzzyFileSelected.getMediaTypeFile().getMediaType()); // added
																											// 11/5/25
			}
			// metadata.set(Metadata.CONTENT_TYPE,
			// fuzzyFileSelected.getMediaTypeFile().getMediaType()); //fileType);

			MediaType m = detector.detect(TikaInputStream.get(stream), metadata); // removed 2/3/25 new Metadata());
			// System.err.println("detector sub "+m.getSubtype());
			// System.err.println("detector type:
			// "+m.getType());System.err.println("detector to string:
			// "+m.toString());System.err.println("detector: "+m.getBaseType().toString());
			LOGGER.info("detector sub Type: " + m.getSubtype() + " ---- detector type: " + m.getType()
					+ " ----- detector to string: " + m.toString() + "-----  detector get Base Type: "
					+ m.getBaseType().toString());
			mimetypef = tikaConf.getDetector().detect(TikaInputStream.get(stream), metadata);
			// System.err.println("tika conf sub "+mimetypef.getSubtype());
			// System.err.println("tika conf type:
			// "+mimetypef.getType());System.err.println("tika conf to string:
			// "+mimetypef.toString());System.err.println("tika conf:
			// "+mimetypef.getBaseType().toString());
			LOGGER.info("MIME selected file: " + fuzzyFileSelected.getMediaType() + " ----- NEW MIME: "
					+ fuzzyFileSelected.getMediaTypeFile().getMediaType());
			// System.err.println("mime selected file: "+fuzzyFileSelected.getMediaType());
			// System.err.println("new mim:
			// "+fuzzyFileSelected.getMediaTypeFile().getMediaType());

			if (m.toString().equalsIgnoreCase(fuzzyFileSelected.getMediaType())) { // if(mimetypef.toString().equalsIgnoreCase(fuzzyFileSelected.getMediaType()))
																					// {
				// System.err.println("same media from file");
				LOGGER.info("same media from file, MediaType m= detector.detect.ToString(): " + m.toString()
						+ " | and FuzzySelected File Type is ---> " + fuzzyFileSelected.getMediaType());
				content = "";
			} else {
				// System.err.println("not same media");
				LOGGER.info("NOT same media from file, ---- MediaType from Detectot : m.toString() is --> "
						+ m.toString() + " and FuzzySelected File Type is ---> " + fuzzyFileSelected.getMediaType());
				content = "ERRORce fichiers est peut être endommager ou son extension ne correspond pas à son format";
			}
			LOGGER.info("File Upload Controller - detectDocTypeUsingFacade - method ***** END");

		} catch (IOException | TikaException e) { // ***| TikaException e) {

			LOGGER.error("Error in Tika Validation: " + e.getLocalizedMessage());
			// System.err.println("ds exeption tika");
		}

		return content;
	}

	private void copyFile(String fileName, InputStream in, Long filesize, String fileType, String tikaMedia,
			InputStream inTika) throws InterruptedException, Exception {

		// added 29/05/22
		Path path = Paths.get(destination + newFileName);
		// System.err.println("all: "+destination+newFileName);
		if (java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
			// System.err.println("existe");
			if (java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
				// System.err.println("regu");
				String nam = null;

				String withOutExtention = newFileName.substring(0, newFileName.lastIndexOf("."));
				// System.err.println("last: "+withOutExtention);
				String[] spli = withOutExtention.split("_");
				// System.err.println("spli : "+spli.length);
				switch (spli.length) {
				case 4:
					// System.err.println("lenth 4");
					int num = Integer.valueOf(spli[3]) + 1;
					// System.err.println("new num: "+num);
					if (num < 10) {
						// System.err.println("<10");
						nam = "00" + num;
					} else if (num < 100) {
						// System.err.println("<100");
						nam = "0" + num;
					} else {
						// System.err.println("autre");
						nam = String.valueOf(num);
					}
					// System.err.println("nam last: "+nam);
					newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "."
							+ fuzzyFileSelected.getFilestype();
					break;

				case 5:
					// System.err.println("lenth 5");
					int num1 = Integer.valueOf(spli[3]) + 1;
					// System.err.println("new num1: "+num1);
					if (num1 < 10) {
						// System.err.println("<10");
						nam = "00" + num1;
					} else if (num1 < 100) {
						// System.err.println("<100");
						nam = "0" + num1;
					} else {
						// System.err.println("autre");
						nam = String.valueOf(num1);
					}
					// System.err.println("nam last: "+nam);
					newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "_" + spli[4] + "."
							+ fuzzyFileSelected.getFilestype();

					break;
				default:
					break;
				}
				// System.err.println("new new : "+newFileName);
				// File targetFile = new File(this.tempPath, targetFileName);
			}

		} else {
			// System.err.println("nexiste pas");
		}

		OutputStream out = new FileOutputStream(new File(destination + newFileName)); // fileName));

		// System.out.println("file size: " + filesize.byteValue() + " file: " +
		// filesize.intValue());
		// System.err.println("jump: "+filesize.intValue()/4096);
		// siz=filesize.intValue()/4096;
		// int k=100/siz;
		/*
		 * j=siz/100; System.out.println("siz: "+siz+" j: "+j);
		 */

		int read = 0, buffOnce = 4096;
		byte[] bytes = new byte[buffOnce];// [20480]; //[1024];
		// InputStream in1=in; // byte[] buf= new byte[filesize.intValue()];
		int siz = filesize.intValue(), i = 0, j = 0;
		byte byteVal = filesize.byteValue();

		BigDecimal ddb = new BigDecimal(filesize);
		BigDecimal ddb4096 = new BigDecimal(buffOnce);
		BigDecimal nbig = ddb.divide(ddb4096, 2, RoundingMode.HALF_UP);
		// System.err.println("nbig: " + nbig);
		int nbrJump = nbig.intValue();
		// System.err.println("nbig int : " + nbrJump);
		BigDecimal nbig100 = nbig.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

		BigDecimal jump1 = new BigDecimal(String.valueOf(nbig100.intValue()))
				.multiply(new BigDecimal(String.valueOf(buffOnce)));
		// System.err.println("jump1 : " + jump1);
		int valReadFor1 = jump1.intValue();
		pro = 1;
		beginAt = LocalDateTime.now();
		Long startTime = Instant.now().getEpochSecond();
		Long startTimeMillS = Instant.now().toEpochMilli();
		// int idEnvoi=0;
//System.err.println("start time : "+startTime); System.err.println("start mili: "+startTimeMillS);
		idEnvoi = 0;
		String retDTDCheck = null;
		switch (fuzzyFileSelected.getMediaType()) {
		case "application/xml":
			// System.err.println("xml file");
			switch (fuzzyFileSelected.getControleType()) {
			case "DTD":
				// System.err.println("xml file controle dtd");
				try {
					retDTDCheck = validateWithDTDUsingDOM1(in2);
					// System.err.println("r check : " + retDTDCheck);
					if (retDTDCheck.contains("true")) {
						// System.err.println("ret check true dtd");
						// in2.reset();
						LOGGER.info("In Copy Function return DTD Check is true");
						String echeance = retDTDCheck.substring(0, 1);
						// System.err.println("echeance: " + echeance);
						while ((read = in.read(bytes)) != -1) {
							out.write(bytes, 0, read);
							j = j + buffOnce;
							i = i + buffOnce;
							if (i < filesize.intValue() && j == valReadFor1) {
								// progress++;
								// increment();
								progress = updateProgress(progress, siz, 1);
								setProgress(progress);
								pro++;
								j = 0;

							} else if (i >= filesize.intValue()) {
								// System.err.println("i sup");
								pro = 100;
							}

						}

						if (destination_Secour != null) {
							// System.err.println("destination 2 not null");
							LOGGER.info("copy into second folder");
							OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
							ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
							int read_secour = 0, buffOnce_secour = 4096;
							byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
							while ((read_secour = inTika.read(bytes_secours)) != -1) {

								out_secours.write(bytes_secours, 0, read_secour);
								outStream_secour.write(bytes_secours, 0, read_secour);
							}

							inTika.close();
							out_secours.flush();
							out_secours.close();
							outStream_secour.flush();
							outStream_secour.close();
						}

					} else {
						// System.err.println("return dtd false ");
						LOGGER.info("In Copy Function return DTD Check is false");
					}

				} catch (Exception e) {
					// TODO: handle exception
					LOGGER.info("Exception in copy File CASE DTD: " + e);
				}
				break; /* end case dtd */

			case "schema":
				System.err.println("xml file case schema");
				try {
					retDTDCheck = validateAgainstXSDGlobal(in2);
					// System.err.println("r check : " + retDTDCheck);
					if (retDTDCheck.contains("true")) {
						// System.err.println("ret check true schema");
						// in2.reset();
						LOGGER.info("In Copy Function return Schema Check is true");
						// String echeance = retDTDCheck.substring(0, 1);
						// System.err.println("echeance: " + echeance);
						while ((read = in.read(bytes)) != -1) {
							out.write(bytes, 0, read);
							// outStream.write(bytes, 0, read); rem 21/02/24
							// System.err.println("j: " + j + " --- i: " + i + " ----- progresssss: " +
							// progress);
							j = j + buffOnce;
							i = i + buffOnce;
							if (i < filesize.intValue() && j == valReadFor1) {
								// progress++;
								// increment();
								progress = updateProgress(progress, siz, 1);
								setProgress(progress);
								pro++;
								j = 0;

							} else if (i >= filesize.intValue()) {
								// System.err.println("i sup");
								pro = 100;
							}

						}
//System.err.println("traitement destination 2");								
						if (destination_Secour != null) {
							// System.err.println("destination 2 not null");
							LOGGER.info("copy into second folder");
							OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
							ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
							int read_secour = 0, buffOnce_secour = 4096;
							byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
							while ((read_secour = inTika.read(bytes_secours)) != -1) {

								out_secours.write(bytes_secours, 0, read_secour);
								outStream_secour.write(bytes_secours, 0, read_secour);
							}

							inTika.close();
							out_secours.flush();
							out_secours.close();
							outStream_secour.flush();
							outStream_secour.close();
						}

					} else {
						// System.err.println("return Scema false ");
						LOGGER.info("In Copy Function return Schema Check is false");
					}

				} catch (Exception e) {
					LOGGER.info("Exception in copy File CASE SCHEMA: " + e);
				}

				break; /* end case schema */

			default: // rem n 26/02/24
				// System.err.println("xml file case n aucun controle");
				while ((read = in.read(bytes)) != -1) {

					out.write(bytes, 0, read);
					// outStream.write(bytes, 0, read); rem 21/02/24

					// System.err.println("j: " + j + " --- i: " + i + " ----- progresssss: " +
					// progress);
					j = j + buffOnce;
					i = i + buffOnce;
					if (i < filesize.intValue() && j == valReadFor1) {
						// progress++;
						// increment();
						progress = updateProgress(progress, siz, 1);
						setProgress(progress);
						pro++;
						j = 0;
						// PrimeFaces.current().ajax().update("premot");

					} else if (i >= filesize.intValue()) {
						// System.err.println("i sup");
						pro = 100;
					}
				}

				if (destination_Secour != null) {
					// removed 22/05/26 System.err.println("destination 2 not null");
					LOGGER.info("copy into second folder");
					OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
					ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
					int read_secour = 0, buffOnce_secour = 4096;
					byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
					while ((read_secour = inTika.read(bytes_secours)) != -1) {

						out_secours.write(bytes_secours, 0, read_secour);
						outStream_secour.write(bytes_secours, 0, read_secour);
					}

					inTika.close();
					out_secours.flush();
					out_secours.close();
					outStream_secour.flush();
					outStream_secour.close();
				}

				break; /* end case n */

			} /* End xml file controle type */

			break; /* End File Media Type XML */

		default:
			// System.err.println("default file all except xml");
			while ((read = in.read(bytes)) != -1) {
				out.write(bytes, 0, read);

				j = j + buffOnce;
				i = i + buffOnce;
				if (i < filesize.intValue() && j == valReadFor1) {
					// progress++;
					// increment();
					progress = updateProgress(progress, siz, 1);
					setProgress(progress);
					pro++;
					j = 0;
					// PrimeFaces.current().ajax().update("premot");

				} else if (i >= filesize.intValue()) {
					// System.err.println("i sup");
					pro = 100;
				}

			}

			if (destination_Secour != null) {
				System.err.println("destination 2 not null");
				LOGGER.info("copy into second folder");
				OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
				ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
				int read_secour = 0, buffOnce_secour = 4096;
				byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
				while ((read_secour = inTika.read(bytes_secours)) != -1) {

					out_secours.write(bytes_secours, 0, read_secour);
					outStream_secour.write(bytes_secours, 0, read_secour);
				}

				inTika.close();
				out_secours.flush();
				out_secours.close();
				outStream_secour.flush();
				outStream_secour.close();
			}

			break;
		}

		/* added 25/12/24 begin test checkDTD to terminate procees if true */
		// pro = 100;
		if (retDTDCheck == null || retDTDCheck.contains("true")) {

			in.close();
			out.flush();
			out.close();

			// outStream.flush(); rem 21/02/24
			// outStream.close();

			endsAt = LocalDateTime.now();
			timeUp = LocalDateTime.now();
			Long endTime = Instant.now().getEpochSecond();
			Long endTimeMillS = Instant.now().toEpochMilli();

			Long elapsedTime = endTime - startTime;
			Long elapsedTimeMillS = endTimeMillS - startTimeMillS;

			tabUp1 = new TableUpload();

			tabUp1.setBordereau(null);
			tabUp1.setDateUpload(LocalDate.now());
			tabUp1.setDescription("Téléversé avec succès");
			tabUp1.setFilename(filename);
			tabUp1.setNewFilename(newFileName);
			tabUp1.setFiletype(fileType);
			tabUp1.setTimeUpload(timeUp);
			tabUp1.setUsername(username);
			tabUp1.setBeginAt(beginAt);
			tabUp1.setEndsAt(endsAt);
			tabUp1.setEtatUpload("blue");
			tabUp1.setColor("blue");
			// tabUp1.setOrgDestinataire(organismeDest);
			// tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
			if (fuzzyFileSelected.getIdDirection() != null) {
				// System.err.println("file have direction:
				// "+fuzzyFileSelected.getIdDirection().getIddirection());
				tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection().getIddirection());
			} else {
				// System.err.println("file have organisme not direction");
				tabUp1.setOrgDestinataire(null);// organismeDest);
			}

			/*
			 * if(fuzzyFileSelected.getIdDirection().getIddirection()!=null) {
			 * 
			 * }else {
			 * 
			 * }
			 */
			// tabUp1.setOrgDestinataire(organismeDest);
			if (idDirectionOrdonnateur != null) {
				// System.err.println("user have direction");
				tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
			} else {
				// System.err.println("user have organisme not direction");
				tabUp1.setOrgOrdonnateur(sessionMB.getCode_organisme());
			}

			tabUp1.setImage("b");

			tabUp1.setElapsedMillS(elapsedTimeMillS);
			tabUp1.setElapsedSecond(elapsedTime);

			// ***tabUp1.setLiBordereauInfo(null);
			tabUp1.setEnvoi(fuzzyFileSelected.getIdfiles()); // change 4/5/22 from set id envoi

			tabUp1.setBank(sessionMB.getCode_organisme()); // added 25/12/21

			// tabUp1.setServiceError(null); tabUp1.setServiceErrorDescription(null); //
			// added 22/05/22 pour le service de validation/rejet autommatique

			TableUpload tableVerif = fileUpService.saveUp(tabUp1);

			// System.err.println("end upload : ");
			if (tableVerif == null) {
				// System.err.println("tab null");

				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"ERROR",
						" échec de téléversement. Veuillez réessayer. Si le problème persiste contactez votre interlocuteur"));
			} else {
				// System.err.println("tab not null used ");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"Success",
						" le fichier a été téléversé avec Succès. L'exploitation donnera lieu éventuellement à une demande de complément ou de modification"));

				/* API CALL TO PERFORME BUSINESS CONTROLE */

				/*
				 * if(fuzzyFileSelected.getControleType().equalsIgnoreCase("a")) {
				 * System.err.println("control file api");
				 * declarationRequest.setFilePath(destination);
				 * declarationRequest.setDeclarationType(fuzzyFileSelected.getCodeFile());
				 * DeclarationResponse
				 * response=declarationService.makeDeclarationRequest(declarationRequest,
				 * api_chargement);
				 * 
				 * if (response!=null) {
				 * System.err.println("response not null: "+response.isSuccess()); if
				 * (response.isSuccess()) { // Success message
				 * System.err.println("response not null is success");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
				 * "Declaration processed successfully.")); } else { // Failure message
				 * System.err.println("response not null failure");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
				 * "Failed to process declaration.")); } } else { // Error message
				 * System.err.println("response null");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
				 * "An unexpected error occurred.")); }
				 * 
				 * }
				 */
				/*  */
				// removed 17/03/26 String uploadNotificationBody = "<img src='cid:BA'
				// alt='Banque of Algeria'/>" + "<h2>Le fichier : " +
				// fuzzyFileSelected.getFilesname() + " a été téléversé avec succès.</h2>"
				// +"<p>L'exploitation donnera lieu éventuellement à une demande de complément
				// ou de modification.</p>";
				// String uploadNotificationBody =
				// XmlReportBuilder.buildUploadNotificationBody(fuzzyFileSelected, dec);
				String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
						+ " --- notification de téléversement";

				String uploadNotificationBody = MailService.buildUploadSuccessBody(fuzzyFileSelected.getFilesname(),
						sessionMB.getCurrentUser(), sessionMB.getOrg_abreviation(), LocalDate.now());
				// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
				// email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody,
				// emailSubject, "n","ufo") ;

				String trackingId = sessionMB.getCurrentUser() + "_" + System.currentTimeMillis();
				Set<String> fileEmails = Collections.emptySet();
				Set<String> userEmails = Collections.emptySet();
				Set<String> orgEmails  = Collections.emptySet();
				String userFileOrg="ufo";
				if (userFileOrg != null) {
				    if (userFileOrg.contains("f") && fuzzyFileSelected != null) {
				        fileEmails = mailService.getEmailsByFile(fuzzyFileSelected.getCodeFile());
				    }
				    if (userFileOrg.contains("u")) {
				        userEmails = mailService.getEmailsByUser(sessionMB.getCurrentUser());
				    }
				    if (userFileOrg.contains("o")) {
				        orgEmails = mailService.getEmailsByOrg(sessionMB.getCurrentUser());
				    }
				}
				// LOGGER.info("MAIL PREP [user={}] | fileEmails:{} userEmails:{} orgEmails:{}",    sessionMB.getCurrentUser(),     fileEmails.size(), userEmails.size(), orgEmails.size());
				String emailUserRaw = sessionMB.getEmailUser();
				LOGGER.info("MAIL PREP [user={}] | TO(emailUser)=[{}] | fileEmails:{} userEmails:{} orgEmails:{}",
				        sessionMB.getCurrentUser(),
				        emailUserRaw != null ? emailUserRaw : "NULL",
				        fileEmails.size(), userEmails.size(), orgEmails.size());
				
				// removed 12/06/26  mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),	uploadNotificationBody, emailSubject, "n", "ufo", null);
//System.err.println("file upload email user: "+sessionMB.getEmailUser());
				// ── 2. Build DTO — no fuzzyFileSelected, no userFileOrg ──────────────────
//String fileNameDTO = (fuzzyFileSelected != null) ? fuzzyFileSelected.getFilesname() : null;
String fileCode = (fuzzyFileSelected != null) ? fuzzyFileSelected.getCodeFile()  : null;
				MailNotificationDTO dto = new MailNotificationDTO(
				        mail,
				        email_address,
				        email_address_to_1,
				        "n",                            // adminOnly
				        sessionMB.getCurrentUser(),
				        sessionMB.getEmailUser(),
				        uploadNotificationBody,
				        emailSubject,
				        fileEmails,                     // already resolved — empty if "f" not in flag
				        userEmails,                     // already resolved — empty if "u" not in flag
				        orgEmails,                      // already resolved — empty if "o" not in flag
				        null ,                           // trackingId
				        fileName,
				        fileCode
				);

				// ── 3. Dispatch ───────────────────────────────────────────────────────────
				mailService.sendEmailNotificationAsync(dto);
				
				

				boolean noDirectUserEmail =
				        emailUserRaw == null
				        || emailUserRaw.trim().isEmpty()
				        || "n".equalsIgnoreCase(emailUserRaw.trim());

				boolean noUserEmailsConfigured = userEmails == null || userEmails.isEmpty();

				if (noDirectUserEmail && noUserEmailsConfigured) {
LOGGER.info("noDirectUserEmail && noUserEmailsConfigured for this user :"+sessionMB.getCurrentUser());
				    FacesContext.getCurrentInstance().addMessage(null,
				        new FacesMessage(
				            FacesMessage.SEVERITY_WARN,
				            "Aucune adresse e-mail configurée",
				            "Aucune adresse e-mail n'est associée à votre profil utilisateur. "
				            + "Vous ne recevrez pas les notifications relatives à vos déclarations "
				            + "(dépôt, rejet, traitement, etc.). "
				            + "Veuillez contacter votre administrateur pour renseigner une adresse e-mail."
				        )
				    );
				    
				    //PrimeFaces.current().ajax().update("gr");
				}
				/* email , change/email copyfile.txt was here */

			}

			/* handle pdf show */

			/*
			 * removed 9_12_21
			 * 
			 * Tika tika1 = new Tika(); if (fileType.equalsIgnoreCase("application/pdf")) {
			 * handleFile = tika1.parseToString(inTika); System.err.println("rti: " +
			 * handleFile);
			 * 
			 * str = DefaultStreamedContent.builder().stream(() -> inTika).build();
			 * 
			 * PrimeFaces.current().ajax().update("inp"); // change 23/05/21 //
			 * PrimeFaces.current().executeScript("document.getElementById('divBoxSuccess10'
			 * ).style.display // = 'block'");
			 * 
			 * }
			 */

			// fileUpService.saveUp(tabUp);
			/*
			 * }catch (Exception e) { // catch (Exception | IOException | JAXBException e) {
			 * e.printStackTrace();
			 * 
			 * // FacesContext.getCurrentInstance().addMessage(null,new //
			 * FacesMessage("Re-Uploader le Fichier"));fil String summary = "Erreur"; //
			 * String details=e.getMessage()+e. String detail = detail1 + detail2 + detail3;
			 * FacesContext.getCurrentInstance().addMessage(null, new
			 * FacesMessage(FacesMessage.SEVERITY_FATAL, summary, detail)); }
			 */

		} else { /* end check returnDTD final */
			System.err.println("final check DTD SCHEMA false: " + retDTDCheck);
		}
	}

	private void copyFileBP(String fileName, InputStream in, Long filesize, String fileType, InputStream in3,
			String tikaMedia)
			throws InterruptedException, FileNotFoundException, FileAlreadyExistsException, Exception, SAXException {
		// TODO Auto-generated method stub
		try {
			tabUp1 = new TableUpload();

			// liModeReglement=Arrays.asList("RD","CD","LI","AU");
			/*
			 * removed 23/03/26
			 * 
			 * liRefFormule = refForm.getRefFormule(); liTypeDeclaration =
			 * typeDeclaration.getTypeDeclaration(); liTypeoperatteur =
			 * typeOperateur.getTypeOperateur(); liTypOperateur =
			 * liTypeoperatteur.stream().map(Typeoperateur::getCodeTypeoperateur)
			 * .collect(Collectors.toList());
			 * 
			 * liBank = bService.getAllBank(); liCodeBank =
			 * liBank.stream().map(Bank::getAncienCodeNumBank).collect(Collectors.toList());
			 * System.err.println("list code bank: " + liCodeBank.size());
			 * 
			 * liMonn = monService.getAllMonnaie(); liCodeMon =
			 * liMonn.stream().map(Monnaie::getCode).collect(Collectors.toList());
			 * 
			 * liNContrat = natureContratService.getAllContrat(); liNature_contrats =
			 * liNContrat.stream().map(Nature_contrat::getCode).collect(Collectors.toList())
			 * ; System.err.println("list nature contrat: " + liNature_contrats.size());
			 * 
			 * liPays = payService.getAllPays();
			 * 
			 */
			mapDec = liTypeDeclaration.stream().collect(Collectors.toMap(Typedeclaration::getCodeTypedeclaration, Typedeclaration::getCode_Sensflux));
			mapTypOP = liTypeoperatteur.stream().collect(Collectors.toMap(Typeoperateur::getCodeTypeoperateur, Typeoperateur::getCodeoperateur));
			mapForm = liRefFormule.stream().collect(Collectors.toMap(ReferentielFormule::getCode, ReferentielFormule::getConditionFormule));

			// mapBank=liBank.stream().collect(Collectors.toMap(Bank::getCodeNumBank,
			// Bank::getDesignation_bank));
			mapPays = liPays.stream().collect(Collectors.toMap(Pay::getIso_numerique, Pay::getPays));

			liWilaya = Arrays.asList("01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14",
					"15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30",
					"31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46",
					"47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59", "60", "61", "62",
					"63", "64", "65", "66", "67", "68", "69");

			liModeReglement = Arrays.asList("R01", "R02", "R03", "R04", "R05", "R06", "R07", "R08", "R09", "R10");

			int siz = filesize.intValue(), i = 0, j = 0;

			// write the inputStream to a FileOutputStream
			// *******OutputStream out = new FileOutputStream(new File(destination +
			// fileName));

			// progress = i;

			// removed 22/05/26 System.out.println(" BP file size: " + filesize.byteValue() + " file: " + filesize.intValue());
			// System.err.println("jump: "+filesize.intValue()/4096);
			// siz=filesize.intValue()/4096;
			// int k=100/siz;
			/*
			 * j=siz/100; System.out.println("siz: "+siz+" j: "+j);
			 */
			int read = 0;
			byte[] bytes = new byte[4096];// [20480]; //[1024];
			// InputStream in1=in; // byte[] buf= new byte[filesize.intValue()];
			progress = 0;
			pro = 1;
			beginAt = LocalDateTime.now();
			Long startTime = Instant.now().getEpochSecond();
			Long startTimeMillS = Instant.now().toEpochMilli();
			boolean r = true;
			String retDTDCheck = null;
			String message = null;

			String endsATS = LocalDateTime.now().format(fomatter1);

			switch (fuzzyFileSelected.getMediaType()) {
			case "application/xml":

				// removed 22/05/26 System.err.println("with dtd");

				/* WITH DTD */

				switch (fuzzyFileSelected.getControleType()) {
				case "DTD":
					// removed 22/05/26 System.err.println("BP xml with DTD file new name: " + newFileName);
					try {
						// removed 22/05/26 System.err.println("case dtd retcheck: " + retDTDCheck);
						if (retDTDCheck == null) {

							retDTDCheck = validateWithDTDUsingDOM1(in2);
							// removed 22/05/26 System.err.println("r check : " + retDTDCheck);

							String retControleFile = null;
							if (retDTDCheck.contains("true")) {
								// removed 22/05/26 System.err.println("ret check true dtd");
								// in2.reset();
								String echeance = retDTDCheck.substring(0, 1);
								// removed 22/05/26 System.err.println("echeance: " + echeance);

								switch (echeance) {
								case "J":
									retControleFile = controleFile(in3, fileName);
									if (retControleFile == null) {
										// removed 22/05/26 	System.err.println("ret controle file null");
										LOGGER.info("Return Controle File BP NULL");
									} else if (retControleFile != null && retControleFile.equalsIgnoreCase("error")) {
										// fileUpService.saveUp(tabUp1);

										// removed 22/05/26 System.err.println("ret control error");
										// ***errorFileService.saveErrors(errorFile);

										// removed 2/1/21 bErrorService.saveBordereauError(liBordereauError);

										setHideFielSetError("o");
										setHideFielSetSuccess("n");
										// remove 7/12/21
										// PrimeFaces.current().executeScript("document.getElementById('divBoxUpload').style.display
										// = 'none'");
										// PrimeFaces.current().executeScript("document.getElementById('divBoxError').style.display
										// = 'block'");

										FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("er",
												liBordereauError);
										PrimeFaces.current().executeScript("document.getElementById('pdf').click()");

										// change 21/03/2021 PrimeFaces.current().scrollTo("fer:erTable");

										FacesContext.getCurrentInstance().addMessage(null,
												new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur",
														" le Contrôle du fichier a généré des erreurs"));

									} else if (retControleFile != null && retControleFile.equalsIgnoreCase("true")) {
										// removed 22/05/26 System.err.println("ret contr ok");
										// removed 22/05/26 System.err.println("destin: " + organismeDest);
										// *************destination=destination+organismeDest+"/";
										// removed 22/05/26 System.err.println("full: " + destination);
										// destination=destination+"\\"+organismeDest;

										OutputStream out = new FileOutputStream(new File(destination + newFileName));
										while ((read = in.read(bytes)) != -1) {

											// System.err.println("j: "+j+" k: "+k);

											pro++;
											// removed 22/05/26 System.err.println(	"read: " + read + " bytes: " + bytes.length + " pro: " + pro);

											out.write(bytes, 0, read);

										}
										pro = 100;

										in.close();
										out.flush();
										out.close();
										endsAt = LocalDateTime.now();
										timeUp = LocalDateTime.now();

										Long endTime = Instant.now().getEpochSecond();
										Long endTimeMillS = Instant.now().toEpochMilli();

										Long elapsedTime = endTime - startTime;
										Long elapsedTimeMillS = endTimeMillS - startTimeMillS;

										tabUp1.setElapsedMillS(elapsedTimeMillS);
										tabUp1.setElapsedSecond(elapsedTime);

										tabUp1.setTimeUpload(timeUp);
										tabUp1.setEndsAt(endsAt);

										tabUp1.setBank(sessionMB.getCode_organisme()); // added 25/12/21

//												TableUpload tableVerif = fileUpService.saveUp(tabUp1);    //saveUpAndFlush(tabUp1);    //saveUp(tabUp1);

										// removed 30/8/22 TableUpload tableVerif = fileUpService.saveUp(tabUp1);

										TableUpload tableVerif = null; // new added 30/8/22
										try {
											tableVerif = fileUpService.saveUp(tabUp1);
										} catch (Exception e) {
											// TODO: handle exception
											// removed 22/05/26 System.err.println("error save");
											// removed 22/05/26 LOGGER.info("Error save upload BP ---> ");
											LOGGER.error("Error SAVE UPLOAD BP -- ", e);
											// e.printStackTrace();
										}
										if (tableVerif == null) {
											// removed 22/05/26 System.err.println("tab null");

											FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
													FacesMessage.SEVERITY_FATAL, "ERROR",
													" échec de téléversement. Veuillez réessayer. Si le problème persiste contactez votre interlocuteur"));

											/* added 30/8/22 */

											MimeMessage msg = javaMailSender.createMimeMessage();
											// true = multipart message
											// BufferedImage im=ImageIO.read(uba);

											MimeMessageHelper helper = new MimeMessageHelper(msg, true);
											helper.setFrom(email_address);
											helper.setSubject(sessionMB.getOrg_abreviation() + " -- "
													+ sessionMB.getCurrentUser() + " -- " + date_valeur);
											String mailBank = sessionMB.getEmailUser(); // use string builder instead of
																						// string ************
											String[] d = null;
											if (email_address_to != null) {

												if (mail_service != null && !(mail_service.equalsIgnoreCase("n"))) {
													System.err.println("mail service not null not n");
													if (mail_service.contains(";")) {
														d = mail_service.split(";");
														helper.setTo(d);
														helper.setCc(email_address_to);
													} else {
														helper.setTo(mail_service);
														helper.setCc(email_address_to);
													}
													// mailBank=mailBank+";"+email_address_to;

												} else {
													System.err.println("mail service null but bp not null");
													// mailBank=email_address+";";
													helper.setTo(email_address_to);
												}

											}

											helper.setText(" <img src='cid:BA' alt='Banque of Algeria'/>  <h2>"
													+ sessionMB.getOrg_abreviation() + " --- "
													+ fuzzyFileSelected.getFilesname()
													+ " , Error save upload BP </h2>", true);

											// helper.addInline("BA", ds); // new ClassPathResource(uba.toString())) ;
											// //ds);
											helper.addInline("BA", new ClassPathResource("logo_full.png"));

											// removed 22/05/26 System.err.println("before send");
											javaMailSender.send(msg);
											// removed 22/05/26 System.err.println("after send");

										} else {
											// removed 22/05/26 System.err.println("tab not null used 1");

											// change 29/7/21 car bInfo est child of tabUpload
											// bInfoService.saveBordereauInfoList(liBordInfo);

											// change 9/6/21
											// PrimeFaces.current().executeScript("document.getElementById('divBoxSuccess').style.display
											// = 'block'");

											// PrimeFaces.current().executeScript("generatePdf()");
											FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
													.put("suc", tabUp1.getBordereau());

											// change 9/6/21 PrimeFaces.current().scrollTo("displayB");
											PrimeFaces.current()
													.executeScript("document.getElementById('pdfS').click()");

											System.err.println("ok baos :" + baos.size());
											hideFielSetError = "n";
											hideFielSetSuccess = "o";

											FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
													FacesMessage.SEVERITY_INFO, "Success",
													" le fichier a été téléversé avec Succès. L'exploitation donnera lieu éventuellement à une demande de complément ou de modification"));

											/*
											 * ancien mail success if(mailBP!=null && !(mailBP.equalsIgnoreCase("n")) &&
											 * email_address!=null) {
											 * System.err.println("mail BP not null and not n --> envoi mail : "
											 * +email_address+" -->  email _to: "+email_address_to);
											 * LOGGER.info("before sending Mail BP"); SimpleMailMessage msg = new
											 * SimpleMailMessage(); msg.setFrom(email_address); if(email_address_to
											 * !=null) { msg.setTo(email_address_to);
											 * LOGGER.info("Sending Email to: "+email_address_to); }
											 * 
											 * if(sessionMB.getEmailUser()!=null &&
											 * !(sessionMB.getEmailUser().equalsIgnoreCase("n"))) {
											 * System.err.println("mail bank not null not n");
											 * msg.setTo(sessionMB.getEmailUser());
											 * LOGGER.info("Sending Email to: "+sessionMB.getEmailUser()); }
											 * 
											 * msg.setSubject("notification de téléversement");
											 * msg.setText(sessionMB.getOrg_abreviation()+ " --- "+
											 * fuzzyFileSelected.getFilesname()
											 * +" a été téléversé avec Succès. L'exploitation donnera lieu éventuellement à une demande de complément ou de modification"
											 * );
											 * 
											 * javaMailSender.send(msg); System.err.println("after send");
											 * LOGGER.info("Email sent Successfully"); }
											 */

										}

									}

									break;

								default:
									break;
								}

							} else {
								// removed 22/05/26 System.err.println("r false dtd");
								FacesContext.getCurrentInstance().addMessage(null,
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", message));
							}

						}
					} catch (SAXParseException | ParserConfigurationException e1) {
						// TODO Auto-generated catch block
						retDTDCheck = "false";
						message = e1.toString();
						if (message.contains("org.xml.sax.SAXParseException")) {
							System.err.println("message contain");
							message = message.substring(30);
						}
						System.err.println("ds err ret check: " + e1.getMessage());
						System.err.println("ds err string ret check: " + e1.toString());
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", message));
						// e1.printStackTrace();
					}

					break;

				case "n":

					break;

				case "schema":

					break;

				default:
					break;
				}

				// break;

				break;

			}

		} catch (IOException | JAXBException e) { // (Exception e) { // catch (Exception | IOException | JAXBException
													// e) {
			// e.printStackTrace();
			// System.err.println("ds exception: " + e.getMessage());
			// System.err.println("ds excep localized: " + e.getLocalizedMessage());
			// System.err.println("ds excep to string: " + e.toString());
			// System.err.println("ds excep class: " + e.getClass());
			// System.err.println("ds excep cause: " + e.getClass().toString());
			// System.err.println("ds excep localized: "+e.);
			// FacesContext.getCurrentInstance().addMessage(null,new
			// FacesMessage("Re-Uploader le Fichier"));fil
			String mess = null;
			LOGGER.info("Error Occured in Upload function copyBP");
			LOGGER.info(sessionMB.getCurrentUser(), e.toString());
			LOGGER.info(sessionMB.getCurrentUser(), e.getMessage());
			LOGGER.info("Error in Upload function: " + e);

			LOGGER.info("ERROR in Upload function for user: " + sessionMB.getCurrentUser());
			LOGGER.info(sessionMB.getCurrentUser(), e);

			LOGGER.error(sessionMB.getCurrentUser(), e.getMessage());
			// LOGGER.error("z",e.printStackTrace());

			if (e.getClass().toString().equals("class java.io.FileNotFoundException")) {
				System.err.println("java.io.FileNotFoundException");

				mess = e.getMessage().substring(e.getMessage().indexOf('('));

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", mess));
			} else {
				String summary = "Erreur";
				// String details=e.getMessage()+e.
				String detail = detail1 + detail2 + detail3;
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, summary, e.getMessage()));
			}
		}
	}

	@SuppressWarnings("unchecked")
	public void createPDF() {
		// TODO Auto-generated method stub
		try {

			Document document = new Document(PageSize.A4.rotate());
			// if (!document.isOpen()) {
			// document.open();
			System.err.println("create pdfr open");
			// }
			System.err.println("sig: " + sig);
			// ByteArrayOutputStream
			baos = new ByteArrayOutputStream();

			PdfWriter.getInstance(document, baos);
			document.open();
			List<BordereauError> liBr = new ArrayList<BordereauError>();
			System.err.println("create pdfr: ");
			FacesContext context = FacesContext.getCurrentInstance();

			liBr = (List<BordereauError>) context.getExternalContext().getSessionMap().get("er");

			ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			// String logo=servletContext.getRealPath("/")+
			// File.separator+"resources"+File.separator+"images"+File.separator+"banq"+File.separator+"BNA_S32.png";
			// System.err.println("log: "+logo);
			URL ba = servletContext.getResource("/resources/images/banq/BA_S.png");
			URL im = servletContext.getResource("/resources/images/banq/" + sessionMB.getImage_small() + ".png");
			// URL
			// url=this.getClass().getClassLoader().getResource("/resources/images/banq/BNA_S32.png");
			System.err.println("im: " + im);
			/*
			 * pdf.addCreationDate(); pdf.addAuthor("Bank of Algeria");
			 * pdf.addHeader("head", "Bank of Algeria");
			 */

			Image baI = Image.getInstance(ba);
			Image image = Image.getInstance(im);
			// image.scaleAbsolute(150f, 30f);
			PdfPCell c = new PdfPCell();
			c.setBorder(PdfPCell.NO_BORDER);

			PdfPTable pdfT = new PdfPTable(3);
			pdfT.setWidthPercentage(100);
			PdfPCell c1 = new PdfPCell(image, false);
			c1.setPadding(0);
			c1.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
			c1.setBorder(PdfPCell.NO_BORDER);
			pdfT.addCell(c1);

			// ***pdfT.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			// ***pdfT.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
			// pdfT.addCell(new Phrase("Bank of Algeria",new Font(Font.COURIER ,
			// 14,Font.BOLD)));
			PdfPCell cba = new PdfPCell(baI, false);
			cba.setPadding(0);
			cba.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
			cba.setBorder(PdfPCell.NO_BORDER);
			pdfT.addCell(cba);

			// pdfT.addCell(baI);
			pdfT.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			pdfT.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_RIGHT);
			LocalDate ldp = LocalDate.now();
			String dateS = ldp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
			pdfT.addCell(new Phrase("Alger le: " + dateS, new Font(Font.COURIER, 14, Font.BOLD)));
			document.add(pdfT);

			document.add(new Paragraph(" "));
			document.add(new Paragraph(" "));

			// PdfPTable pdfTable = exportPDFTable();
			// document.add(pdfTable);
			PdfPTable table = getTable(liBr);

			System.err.println("create pdfr add parag");
			// Keep modifying your pdf file (add pages and more)

			document.add(table);
			String URL_DATA_PNG_BASE64_PREFIX = "data:image/png;base64,";

			System.err.println("sig: " + sig.length());

			if (sig.length() > 22) {
				System.err.println("sig not null"); // SigGen sigGen=new SigGen(); OutputStream ouS = null;
													// //SigGen.generateSignature(sig, ouS);

				String encoded = sig.substring(URL_DATA_PNG_BASE64_PREFIX.length());
				System.err.println("encod: " + encoded);
				byte[] decoded = Base64.getDecoder().decode(encoded);
				Image sigImage = Image.getInstance(decoded);

				document.add(new Paragraph());
				document.add(new Paragraph());
				PdfPTable pdfTSig = new PdfPTable(3);
				pdfT.setWidthPercentage(100);
				pdfTSig.addCell(c);

				PdfPCell cs = new PdfPCell(new Phrase("Signature: ", new Font(Font.COURIER, 14, Font.BOLD)));
				// cs.setPadding(0);
				cs.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				cs.setBorder(PdfPCell.NO_BORDER);
				pdfTSig.addCell(cs);
				// pdfTSig.addCell(new Phrase("Signature: "));

				PdfPCell csig = new PdfPCell(sigImage, false);
				csig.setPadding(0);
				csig.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				csig.setBorder(PdfPCell.NO_BORDER);

				pdfTSig.addCell(csig);
				document.add(pdfTSig);

			}

			document.close();
			String fileName11 = "ERREUR";

			writePDFToResponse(context.getExternalContext(), baos, fileName11);

			context.responseComplete();

		} catch (Exception e) {
			System.err.println("catch create pdf");
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur Creation PDF", e.getMessage()));
			// e.printStackTrace();
		}

	}

	private PdfPTable getTable(List<BordereauError> liBr) {
		// TODO Auto-generated method stub
		NumberFormat num = NumberFormat.getInstance(java.util.Locale.FRANCE);
		num.setMinimumFractionDigits(2);
		PdfPTable table = new PdfPTable(new float[] { 4, 4, 4, 3, 2 });
		table.setWidthPercentage(100f);

		int borCount = liBr.size();

		PdfPCell c = new PdfPCell();
		c.setBorder(PdfPCell.NO_BORDER);
		int j = 1;
		for (BordereauError br : liBr) {
			// int j=1;

			System.err.println("height:v " + table.getDefaultCell().getHeight());
			table.getDefaultCell().setPadding(5f);
			table.getDefaultCell().setColspan(1);
			table.getDefaultCell().setBackgroundColor(new Color(255, 120, 120));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);

			table.addCell(new Phrase("Bordereau : " + String.valueOf(j), new Font(Font.HELVETICA, 14, Font.BOLD)));

			table.getDefaultCell().setBackgroundColor(null);
			if (br.getTypedeclaration() == null || br.getTypedeclaration().trim().isEmpty()) {
				table.addCell("Type Déclaration Vide");
			} else {
				table.addCell(br.getTypedeclaration());
			}

			if (br.getDatevaleur() == null || br.getDatevaleur().trim().isEmpty()) {
				table.addCell("Date Valeur Vide");
			} else {
				table.addCell(br.getDatevaleur());
			}

			if (br.getMontantglobal() == null) {
				table.addCell(" Montant Vide");
			} else {
				table.addCell(num.format(br.getMontantglobal()));
			}

			if (br.getMonnaie() == null || br.getMonnaie().trim().isEmpty()) {
				table.addCell("Monnaie Vide");
			} else {
				table.addCell(br.getMonnaie().toUpperCase());
			}

			//
			table.getDefaultCell().setColspan(1);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(c);

			//
			table.getDefaultCell().setColspan(2); // (5);
			table.getDefaultCell().setBackgroundColor(new Color(255, 120, 120));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);

			table.addCell(
					new Phrase("Erreur du Bordereau: " + String.valueOf(j), new Font(Font.HELVETICA, 14, Font.BOLD)));

			//
			table.getDefaultCell().setColspan(2);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(c);
			table.addCell(c);
			//

			if (br.getErrorList().isEmpty()) {
				//
				table.getDefaultCell().setColspan(5);
				//
				table.getDefaultCell().setBackgroundColor(new Color(255, 120, 120));
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell("Aucune Erreur pour ce bordereau");
			} else {

				table.getDefaultCell().setColspan(2);
				table.getDefaultCell().setBackgroundColor(new Color(255, 255, 170));
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(new Phrase(("Champs"), new Font(Font.HELVETICA, 14, Font.BOLD)));

				table.getDefaultCell().setColspan(3);
				table.getDefaultCell().setBackgroundColor(new Color(255, 255, 170));
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(new Phrase(("Définition Erreur"), new Font(Font.HELVETICA, 14, Font.BOLD)));

				for (ErrorList el : br.getErrorList()) {
					table.getDefaultCell().setColspan(2);
					table.getDefaultCell().setBackgroundColor(null);
					table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
					table.addCell(el.getFieldName());

					table.getDefaultCell().setColspan(3);
					table.getDefaultCell().setBackgroundColor(null);
					table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
					table.addCell(el.getErrorFound());
				}

			}

			System.err.println("li for: " + br.getFormuleError().size());

			if (br.getFormuleError().isEmpty()) {
				table.getDefaultCell().setColspan(5);
				table.getDefaultCell().setBackgroundColor(new Color(145, 145, 255));
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell("Aucune Erreur dans les Formules du bordereau " + String.valueOf(j));
			} else {
				int f = 1;
				for (FormuleError fr : br.getFormuleError()) {
					// int f=1;
					//
					table.getDefaultCell().setColspan(1);
					table.getDefaultCell().setBackgroundColor(null);
					table.addCell(c);
					//

					table.getDefaultCell().setColspan(2);// (5);
					table.getDefaultCell().setBackgroundColor(new Color(145, 145, 255));
					table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
					table.addCell(new Phrase("Référence opération  :" + fr.getFormuleInfo(), // change
																								// 21/03/2021getFormuleOrder(),
							new Font(Font.HELVETICA, 14, Font.BOLD)));
					// table.addCell(new Phrase("Référence Formule n° :"+f, new Font(Font.HELVETICA,
					// 14,Font.BOLD)));
					table.getDefaultCell().setColspan(1);
					table.getDefaultCell().setBackgroundColor(null);
					table.addCell(c);
					table.addCell(c);

					table.getDefaultCell().setColspan(2);
					table.getDefaultCell().setBackgroundColor(new Color(255, 255, 170));
					table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
					table.addCell(new Phrase(("Champs"), new Font(Font.HELVETICA, 14, Font.BOLD)));

					table.getDefaultCell().setColspan(3);
					table.getDefaultCell().setBackgroundColor(new Color(255, 255, 170));
					table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
					table.addCell(new Phrase("Définition Erreur", new Font(Font.HELVETICA, 14, Font.BOLD)));

					for (ErrorList lif : fr.getErrorListF()) {
						table.getDefaultCell().setColspan(2);
						table.getDefaultCell().setBackgroundColor(null);
						table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
						table.addCell(lif.getFieldName());

						table.getDefaultCell().setColspan(3);
						table.getDefaultCell().setBackgroundColor(null);
						table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
						table.addCell(lif.getErrorFound());
					}

					f++;
				}
			}

			j++;
			PdfPCell cEmpty = new PdfPCell(new Phrase(" "));
			cEmpty.setBorder(PdfPCell.NO_BORDER);
			table.getDefaultCell().setColspan(1);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			// table.setSpacingAfter(1f);
		}

		return table;
	}

	private void writePDFToResponse_last_old_PROD(ExternalContext externalContext, ByteArrayOutputStream baos, String fileName) {
		try {
			// System.err.println("write respons error: "+filename.substring(0,
			// filename.lastIndexOf(".")));
			externalContext.responseReset();
			externalContext.setResponseContentType("application/pdf");
			externalContext.setResponseHeader("Expires", "0");
			externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			externalContext.setResponseHeader("Pragma", "public");
			externalContext.setResponseHeader("Content-disposition", "attachment;filename="	+ filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
			externalContext.setResponseContentLength(baos.size());
			OutputStream out = externalContext.getResponseOutputStream();
			//System.err.println("write befor baos");
			baos.writeTo(out);
			out.flush();
			out.close();
			// System.err.println("not baos :"+baos.size());

			if (mailBP_error.equalsIgnoreCase("o")) {
				//System.err.println("send mail bp on error");
				DataSource attachment = new ByteArrayDataSource(new ByteArrayInputStream(baos.toByteArray()),"application/pdf");

				MimeMessage msg = javaMailSender.createMimeMessage();
				// true = multipart message
				// BufferedImage im=ImageIO.read(uba);

				MimeMessageHelper helper = new MimeMessageHelper(msg, true);
				helper.setFrom(email_address);
				helper.setSubject(sessionMB.getOrg_abreviation() + " -- " + date_valeur);
				String mailBank = sessionMB.getEmailUser(); // use string builder instead of string ************
				String[] d = null;
				if (email_address_to != null) {

					if (mailBank != null && !(mailBank.equalsIgnoreCase("n"))) {
						//System.err.println("mail bank not null not n");
						if (mailBank.contains(";")) {
							d = mailBank.split(";");
							helper.setTo(d);
							helper.setCc(email_address_to);
						} else {
							helper.setTo(mailBank);
							helper.setCc(email_address_to);
						}
						// mailBank=mailBank+";"+email_address_to;

					} else {
						//System.err.println("mail bank null but bp not null");
						// mailBank=email_address+";";
						helper.setTo(email_address_to);
					}

				}

				helper.setText(" <img src='cid:BA' alt='Banque of Algeria'/>  <h2>" + sessionMB.getOrg_abreviation()
						+ " --- " + fuzzyFileSelected.getFilesname()
						+ " , le Contrôle du fichier a généré des erreurs </h2>", true);

				helper.addInline("BA", new ClassPathResource("logo_full.png"));
				helper.addAttachment(filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf",
						attachment);
				// System.err.println("before send");
				javaMailSender.send(msg);
				// System.err.println("after send");
			}

			// DataSource ds=new FileDataSource(new File(uba.toURI()));

			// DataSource ds=new FileDataSource(new File(uba.toURI()));

			// InputStreamSource inUba= new ByteArrayDataSource(uba.openStream(),
			// "image/png");

			// System.err.println("write after");
			// externalContext.responseFlushBuffer();
			// System.err.println("write reponse");
		} catch (Exception e) {
			//System.err.println("write to response");
			LOGGER.error("Write response or Email send failed", e);
			//e.printStackTrace();
		}
	}

	
	private void writePDFToResponse(ExternalContext externalContext, ByteArrayOutputStream baos, String fileName) {
	    try {
	        // 1. Deliver the PDF Response immediately
	        externalContext.responseReset();
	        externalContext.setResponseContentType("application/pdf");
	        externalContext.setResponseHeader("Expires", "0");
	        externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
	        externalContext.setResponseHeader("Pragma", "public");
	        externalContext.setResponseHeader("Content-disposition", "attachment;filename=" 
	                + filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
	        externalContext.setResponseContentLength(baos.size());
	        
	        try (OutputStream out = externalContext.getResponseOutputStream()) {
	            baos.writeTo(out);
	            out.flush();
	        }

	        // 2. Isolated Email Processing 
	        if (mailBP_error != null && mailBP_error.equalsIgnoreCase("o")) {
	            try {
	                List<String> validTos = new ArrayList<>();
	                List<String> validCcs = new ArrayList<>();
	                String mailBank = sessionMB.getEmailUser();

	                if (email_address_to != null) {
	                    if (mailBank != null && !mailBank.equalsIgnoreCase("n")) {
	                        // Process Bank Emails (TO)
	                        for (String email : mailBank.split(";")) {
	                            if (isValidEmail(email)) {
	                                validTos.add(email.trim());
	                            } else {
	                                LOGGER.warn("Skipping invalid Bank TO email (Error Notification): {}", email);
	                            }
	                        }
	                        // Process Fallback/CC Email
	                        if (isValidEmail(email_address_to)) {
	                            validCcs.add(email_address_to.trim());
	                        } else {
	                            LOGGER.warn("Skipping invalid CC email (Error Notification): {}", email_address_to);
	                        }
	                    } else {
	                        if (isValidEmail(email_address_to)) {
	                            validTos.add(email_address_to.trim());
	                        } else {
	                            LOGGER.warn("Skipping invalid fallback TO email (Error Notification): {}", email_address_to);
	                        }
	                    }
	                }

	                if (validTos.isEmpty()) {
	                    LOGGER.error("Email sending skipped (Error Notification): No valid TO recipients found.");
	                    return;
	                }

	                DataSource attachment = new ByteArrayDataSource(new ByteArrayInputStream(baos.toByteArray()), "application/pdf");
	                MimeMessage msg = javaMailSender.createMimeMessage();
	                MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");

	                helper.setFrom(email_address);
	                helper.setSubject(sessionMB.getOrg_abreviation() + " -- " + date_valeur);
	                helper.setTo(validTos.toArray(new String[0]));
	                if (!validCcs.isEmpty()) {
	                    helper.setCc(validCcs.toArray(new String[0]));
	                }

	                // StringBuilder HTML Generation with Slate Gray (#34495e) header
	                StringBuilder html = new StringBuilder();
	                html.append("<div style='font-family:Arial,Helvetica,sans-serif;max-width:600px;margin:0 auto;border:1px solid #ddd;border-radius:6px;overflow:hidden'>")
	                    .append("<div style='background:#34495e;padding:16px 20px;display:flex;align-items:center;gap:12px'>")
	                    .append("<img src='cid:BA' alt='Banque dAlgerie' style='height:36px;vertical-align:middle'/>")
	                    // removed 12/06/26 .append("<span style='color:#ffffff;font-size:15px;font-weight:bold;margin-left:10px'>Portail Déclaratif</span>")
	                    .append("<span style='color:#ffffff;font-size:15px;font-weight:bold;margin-left:10px'>Portail Banque d'Alg&eacute;rie &mdash; Notification</span>")
	                    .append("</div>")
	                    .append("<div style='padding:20px 24px'>")
	                    .append("<div style='background:#fdedec;border-left:4px solid #e74c3c;border-radius:0 6px 6px 0;padding:14px 16px;margin-bottom:18px'>")
	                    .append("<p style='margin:0 0 4px;font-size:13px;font-weight:bold;color:#c0392b'>Erreurs de contrôle détectées</p>")
	                    .append("<p style='margin:0;font-size:13px;color:#c0392b'>Le fichier a été rejeté. Veuillez consulter le rapport joint.</p>")
	                    .append("</div>")
	                    .append("<table style='width:100%;border-collapse:collapse;font-size:13px;margin-bottom:16px'>")
	                    .append("<tr style='background:#f2f3f4'><td style='padding:8px 12px;color:#555;width:38%'>Établissement</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(sessionMB.getOrg_abreviation()).append("</td></tr>")
	                    .append("<tr><td style='padding:8px 12px;color:#555'>Fichier</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(fuzzyFileSelected.getFilesname()).append("</td></tr>")
	                    .append("<tr style='background:#f2f3f4'><td style='padding:8px 12px;color:#555'>Date valeur</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(date_valeur).append("</td></tr>")
	                    .append("<tr><td style='padding:8px 12px;color:#555'>Statut</td><td style='padding:8px 12px'><span style='background:#fdedec;color:#c0392b;padding:3px 10px;border-radius:12px;font-size:12px;font-weight:bold'>Rejeté</span></td></tr>")
	                    .append("</table>")
	                    .append("<p style='font-size:12px;color:#888;margin:0;border-top:1px solid #eee;padding-top:12px'>")
	                    .append("Le rapport détaillant les erreurs est joint à cet email.")
	                    .append("</p>")
	                    .append("</div>")
	                    .append("</div>");

	                helper.setText(html.toString(), true);
	                helper.addInline("BA", new ClassPathResource("logo_full.png"));
	                helper.addAttachment(filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf", attachment);

	                javaMailSender.send(msg);
	                LOGGER.info("After sending Email Error Notification");

	            } catch (Exception mailEx) {
	                LOGGER.error("Email sending encountered a failure but response transmission completed safely.", mailEx);
	            }
	        }
	    } catch (Exception e) {
	        LOGGER.error("Write PDF Error core process failed", e);
	    }
	}
	
	/* Create PDF SUCCESS Upload */

	@SuppressWarnings("unchecked")
	public void createPDFsuccess() {
		// TODO Auto-generated method stub
		try {

			Document document = new Document(PageSize.A4.rotate());
			// if (!document.isOpen()) {
			// document.open();
			// removed 22/05/26 System.err.println("create pdfr open");
			// }
			// removed 22/05/26 System.err.println("sig: " + sig);
			// ByteArrayOutputStream
			baos = new ByteArrayOutputStream();

			PdfWriter.getInstance(document, baos);
			document.open();
			List<Bordereau> liBr = new ArrayList<Bordereau>();
			// removed 22/05/26 System.err.println("create pdfr: ");
			FacesContext context = FacesContext.getCurrentInstance();

			liBr = (List<Bordereau>) context.getExternalContext().getSessionMap().get("suc");

			ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			// String logo=servletContext.getRealPath("/")+
			// File.separator+"resources"+File.separator+"images"+File.separator+"banq"+File.separator+"BNA_S32.png";
			// System.err.println("log: "+logo);
			URL im = servletContext.getResource("/resources/images/banq/" + sessionMB.getImage_small() + ".png");
			URL uba = servletContext.getResource("/resources/images/banq/BA_S.png");
			// URL
			// url=this.getClass().getClassLoader().getResource("/resources/images/banq/BNA_S32.png");
			// removed 22/05/26 System.err.println("im: " + im);
			/*
			 * pdf.addCreationDate(); pdf.addAuthor("Bank of Algeria");
			 * pdf.addHeader("head", "Bank of Algeria");
			 */

			Image image = Image.getInstance(im);
			Image iba = Image.getInstance(uba);
			// image.scaleAbsolute(150f, 30f);
			PdfPCell c = new PdfPCell();
			c.setBorder(PdfPCell.NO_BORDER);

			PdfPTable pdfT = new PdfPTable(3);
			pdfT.setWidthPercentage(100);
			PdfPCell c1 = new PdfPCell(image, false);
			c1.setPadding(0);
			c1.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
			c1.setBorder(PdfPCell.NO_BORDER);
			pdfT.addCell(c1);

			PdfPCell cba = new PdfPCell(iba, false);
			cba.setPadding(0);
			cba.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
			cba.setBorder(PdfPCell.NO_BORDER);
			pdfT.addCell(cba);

			pdfT.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			pdfT.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_RIGHT);
			// pdfT.addCell(new Phrase("Bank of Algeria",new Font(Font.COURIER ,
			// 14,Font.BOLD)));
			LocalDate ldp = LocalDate.now();
			String dateS = ldp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
			pdfT.addCell(new Phrase("Alger le: " + dateS, new Font(Font.COURIER, 14, Font.BOLD)));
			document.add(pdfT);

			document.add(new Paragraph(" "));
			document.add(new Paragraph(" "));

			// PdfPTable pdfTable = exportPDFTable();
			// document.add(pdfTable);
			PdfPTable table = getTableSuccess(liBr);

			// removed 22/05/26 	System.err.println("create pdfr add parag");
			// Keep modifying your pdf file (add pages and more)

			document.add(table);
			String URL_DATA_PNG_BASE64_PREFIX = "data:image/png;base64,";

			// removed 22/05/26 	System.err.println("sig: " + sig.length());

			if (sig.length() > 22) {
				// removed 22/05/26 System.err.println("sig not null"); // SigGen sigGen=new SigGen(); OutputStream ouS = null;
													// //SigGen.generateSignature(sig, ouS);

				String encoded = sig.substring(URL_DATA_PNG_BASE64_PREFIX.length());
				// removed 22/05/26 System.err.println("encod: " + encoded);
				byte[] decoded = Base64.getDecoder().decode(encoded);
				Image sigImage = Image.getInstance(decoded);

				document.add(new Paragraph());
				document.add(new Paragraph());
				PdfPTable pdfTSig = new PdfPTable(3);
				pdfT.setWidthPercentage(100);
				pdfTSig.addCell(c);

				PdfPCell cs = new PdfPCell(new Phrase("Signature: ", new Font(Font.COURIER, 14, Font.BOLD)));
				// cs.setPadding(0);
				cs.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				cs.setBorder(PdfPCell.NO_BORDER);
				pdfTSig.addCell(cs);
				// pdfTSig.addCell(new Phrase("Signature: "));

				PdfPCell csig = new PdfPCell(sigImage, false);
				csig.setPadding(0);
				csig.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				csig.setBorder(PdfPCell.NO_BORDER);

				pdfTSig.addCell(csig);
				document.add(pdfTSig);

			}

			document.close();
			String fileName11 = "Success";

			writePDFToResponseSuccess(context.getExternalContext(), baos, fileName11);

			context.responseComplete();

		} catch (Exception e) {
			//System.err.println("catch create pdf success");
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur Creation PDF", e.getMessage()));
			e.printStackTrace();
		}

	}

	private PdfPTable getTableSuccess(List<Bordereau> liBr) {
		// TODO Auto-generated method stub
		NumberFormat num = NumberFormat.getInstance(java.util.Locale.FRANCE);
		num.setMinimumFractionDigits(2);
		PdfPTable table = new PdfPTable(new float[] { 1, 1, 2, 1, 1, 3, 3, 3, 3, 3, 3, 2, 2, 1, 1 });
		table.setWidthPercentage(100f);

		int borCount = liBr.size();

		PdfPCell c = new PdfPCell();
		c.setBorder(PdfPCell.NO_BORDER);
		int j = 1;
		for (Bordereau br : liBr) {
			// int j=1;
			// j++;
			// System.err.println("height:v "+table.getDefaultCell().getHeight());
			table.getDefaultCell().setPadding(5f);
			table.getDefaultCell().setColspan(4);
			table.getDefaultCell().setBackgroundColor(new Color(206, 239, 107));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);

			table.addCell(new Phrase("Bordereau : " + String.valueOf(j), new Font(Font.HELVETICA, 14, Font.BOLD)));

			table.getDefaultCell().setPadding(5f);
			table.getDefaultCell().setColspan(2);
			table.getDefaultCell().setBackgroundColor(null);
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);

			String dateS = br.getDatevaleur().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

			table.addCell(br.getTypedeclaration());

			table.getDefaultCell().setColspan(2);
			table.addCell(dateS);

			// ****table.getDefaultCell().setColspan(2);

			table.getDefaultCell().setColspan(1);

			table.addCell(num.format(br.getMontantglobal()));

			table.getDefaultCell().setColspan(1);
			table.addCell(br.getMonnaie());

			table.getDefaultCell().setColspan(6);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);

			// change 28/7/21 table.addCell(c);

			// debut ligne formule

			table.getDefaultCell().setColspan(5);// (5);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);

			table.getDefaultCell().setColspan(5);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Formules du Bordereau: " + String.valueOf(j),
					new Font(Font.COURIER, 14, Font.BOLDITALIC)));

			table.getDefaultCell().setColspan(5);// (5);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);
			table.addCell(c);

			// change 28/7/21 table.addCell(c);

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("OP", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Pay", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Des Pay", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Rub", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("TD", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Des Opéra", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("N°Domicil", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Opérateur", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Cod Opéra", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("DOB", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("RB", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Mnt", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("Cr", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			/*
			 * contre val enlever de la DTD table.getDefaultCell().setColspan(1);// (5);
			 * table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			 * table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			 * table.addCell(new Phrase("Valeur", new Font(Font.HELVETICA, 8,
			 * Font.NORMAL)));
			 */

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("F", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			table.getDefaultCell().setColspan(1);// (5);
			table.getDefaultCell().setBackgroundColor(new Color(121, 196, 251));
			table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
			table.addCell(new Phrase("MR", new Font(Font.HELVETICA, 8, Font.NORMAL)));

			// removed 12/06/26 System.err.println("li f: " + br.getFormules().size());
			int f = 0;
			for (Formules fr : br.getFormules()) {
				f++;
				// removed 22/05/26 System.err.println("f int: " + f);
				table.getDefaultCell().setColspan(1);// (5);
				table.getDefaultCell().setBackgroundColor(null);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(new Phrase(String.valueOf(fr.getOperateur()), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.addCell(new Phrase(String.valueOf(fr.getCodepays()), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.addCell(
						new Phrase(fr.getDesignationpays().toUpperCase(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.addCell(new Phrase(fr.getRubrique(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(
						new Phrase(fr.getTarifdouanier().toUpperCase(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(new Phrase(fr.getDesignationoperation().toUpperCase(),
						new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(
						new Phrase(fr.getNumdomiciliation().toUpperCase(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(new Phrase(fr.getDesignationoperateur().toUpperCase(),
						new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(new Phrase(fr.getCodeoperateur(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(
						new Phrase(fr.getDesignationdob().toUpperCase(), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(
						new Phrase(String.valueOf(fr.getReferencebanque()), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(new Phrase(num.format(fr.getMontant()), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				table.addCell(new Phrase(fr.getCoursf().toString(), new Font(Font.HELVETICA, 5, Font.NORMAL)));

				/*
				 * change 28/7/21 car contre val F enlevez de la DTD
				 * table.getDefaultCell().setColspan(1);
				 * table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
				 * table.addCell(new Phrase(num.format(fr.getContrevaleurf()), new
				 * Font(Font.HELVETICA, 6, Font.NORMAL)));
				 */
				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(new Phrase(String.valueOf(fr.getFormule()), new Font(Font.HELVETICA, 6, Font.NORMAL)));

				table.getDefaultCell().setColspan(1);
				table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
				table.addCell(new Phrase(fr.getModeReglement(), new Font(Font.HELVETICA, 6, Font.NORMAL)));
				f++;
			}
			j++;
			PdfPCell cEmpty = new PdfPCell(new Phrase(" "));
			cEmpty.setBorder(PdfPCell.NO_BORDER);
			table.getDefaultCell().setColspan(1);
			table.getDefaultCell().setBackgroundColor(null);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);
			table.addCell(cEmpty);

			// change 28/7/21 table.addCell(cEmpty);
		}

		return table;
	}

	private void writePDFToResponseSuccess_last_old_PROD(ExternalContext externalContext, ByteArrayOutputStream baos,String fileName) {
		try {
			// removed 22/05/26 System.err.println("write respons : " + filename.substring(0, filename.lastIndexOf(".")));
			externalContext.responseReset();
			externalContext.setResponseContentType("application/pdf");
			externalContext.setResponseHeader("Expires", "0");
			externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			externalContext.setResponseHeader("Pragma", "public");
			externalContext.setResponseHeader("Content-disposition", "attachment;filename="
					+ filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
			externalContext.setResponseContentLength(baos.size());
			
			// removed 12/06/26 OutputStream out = externalContext.getResponseOutputStream();
			// removed 22/05/26 	System.err.println("write befor baos");
			// removed 12/06/26 baos.writeTo(out);
			// removed 12/06/26 out.flush();
			// removed 12/06/26 out.close();
			// removed 22/05/26 	System.err.println("write after");
			
			try (OutputStream out = externalContext.getResponseOutputStream()) {
	            baos.writeTo(out);
	            out.flush();
	        }

			LOGGER.info("Before Sending Email Success BP ");
			if (mailBP != null && mailBP.equalsIgnoreCase("o")) {
				// removed 22/05/26 	System.err.println("send mail bp on success");
				LOGGER.info("ON Sending Email Success");
				DataSource attachment = new ByteArrayDataSource(new ByteArrayInputStream(baos.toByteArray()),"application/pdf");

				MimeMessage msg = javaMailSender.createMimeMessage();
				// true = multipart message
				// BufferedImage im=ImageIO.read(uba);

				MimeMessageHelper helper = new MimeMessageHelper(msg, true);
				helper.setFrom(email_address);
				helper.setSubject(sessionMB.getOrg_abreviation() + " -- " + date_valeur);
				String mailBank = sessionMB.getEmailUser(); // use string builder instead of string ************
				String[] d = null;
				if (email_address_to != null) {

					if (mailBank != null && !(mailBank.equalsIgnoreCase("n"))) {
						// removed 22/05/26 System.err.println("mail bank not null not n");
						if (mailBank.contains(";")) {
							LOGGER.info("Email Bank not null contain more than one");
							d = mailBank.split(";");
							helper.setTo(d);
							helper.setCc(email_address_to);
						} else {
							LOGGER.info("Email Bank not null contain one email address");
							helper.setTo(mailBank);
							helper.setCc(email_address_to);
						}
						// mailBank=mailBank+";"+email_address_to;

					} else {
						// removed 22/05/26 	System.err.println("mail bank null but bp not null");
						// mailBank=email_address+";";
						LOGGER.info("Email Bank null send to BP");
						helper.setTo(email_address_to);
					}

				}

				helper.setText(" <img src='cid:BA' alt='Banque of Algeria'/>  <h2>" + sessionMB.getOrg_abreviation()
						+ " --- " + fuzzyFileSelected.getFilesname()
						+ " , le fichier a été téléversé avec Succès. L'exploitation donnera lieu éventuellement à une demande de complément ou de modification </h2>",
						true);

				// helper.addInline("BA", ds); // new ClassPathResource(uba.toString())) ;
				// //ds);
				helper.addInline("BA", new ClassPathResource("logo_full.png"));
				helper.addAttachment(filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf",attachment);
				javaMailSender.send(msg);
				LOGGER.info("After sending Email");
				// System.err.println("after send");
			}

			// externalContext.responseFlushBuffer();
			// removed 22/05/26 System.err.println("write reponse");
		} catch (Exception e) {
			//System.err.println("write to response");
			LOGGER.error("write pdf Success BP or Email send failed", e);
			//e.printStackTrace();
		}
	}

	private void writePDFToResponseSuccess(ExternalContext externalContext, ByteArrayOutputStream baos, String fileName) {
	    try {
	        // 1. Deliver the PDF Response immediately
	        externalContext.responseReset();
	        externalContext.setResponseContentType("application/pdf");
	        externalContext.setResponseHeader("Expires", "0");
	        externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
	        externalContext.setResponseHeader("Pragma", "public");
	        externalContext.setResponseHeader("Content-disposition", "attachment;filename="
	                + filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
	        externalContext.setResponseContentLength(baos.size());
	        
	        try (OutputStream out = externalContext.getResponseOutputStream()) {
	            baos.writeTo(out);
	            out.flush();
	        }

	        // 2. Isolated Email Processing (Synchronous but safe from breaking the UI response)
	        LOGGER.info("Before Sending Email Success BP");
	        if (mailBP != null && mailBP.equalsIgnoreCase("o")) {
	            try {
	                List<String> validTos = new ArrayList<>();
	                List<String> validCcs = new ArrayList<>();
	                String mailBank = sessionMB.getEmailUser();

	                if (email_address_to != null) {
	                    if (mailBank != null && !mailBank.equalsIgnoreCase("n")) {
	                        // Process Bank Emails (TO)
	                        for (String email : mailBank.split(";")) {
	                            if (isValidEmail(email)) {
	                                validTos.add(email.trim());
	                            } else {
	                                LOGGER.warn("Skipping invalid Bank TO email: {}", email);
	                            }
	                        }
	                        // Process Fallback/CC Email
	                        if (isValidEmail(email_address_to)) {
	                            validCcs.add(email_address_to.trim());
	                        } else {
	                            LOGGER.warn("Skipping invalid CC email: {}", email_address_to);
	                        }
	                    } else {
	                        // No Bank email; fallback address becomes primary TO
	                        if (isValidEmail(email_address_to)) {
	                            validTos.add(email_address_to.trim());
	                        } else {
	                            LOGGER.warn("Skipping invalid fallback TO email: {}", email_address_to);
	                        }
	                    }
	                }

	                // If no valid TO recipients exist, do not attempt to send
	                if (validTos.isEmpty()) {
	                    LOGGER.error("Email sending skipped: No valid TO recipients found.");
	                    return; 
	                }

	                LOGGER.info("ON Sending Email Success");
	                DataSource attachment = new ByteArrayDataSource(new ByteArrayInputStream(baos.toByteArray()), "application/pdf");
	                MimeMessage msg = javaMailSender.createMimeMessage();
	                MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");

	                helper.setFrom(email_address);
	                helper.setSubject(sessionMB.getOrg_abreviation() + " -- " + date_valeur);
	                helper.setTo(validTos.toArray(new String[0]));
	                if (!validCcs.isEmpty()) {
	                    helper.setCc(validCcs.toArray(new String[0]));
	                }

	                // StringBuilder HTML Generation with Slate Gray (#34495e) header
	                StringBuilder html = new StringBuilder();
	                html.append("<div style='font-family:Arial,Helvetica,sans-serif;max-width:600px;margin:0 auto;border:1px solid #ddd;border-radius:6px;overflow:hidden'>")
	                    .append("<div style='background:#34495e;padding:16px 20px;display:flex;align-items:center;gap:12px'>")
	                    .append("<img src='cid:BA' alt='Banque dAlgerie' style='height:36px;vertical-align:middle'/>")
	                   // removed 12/06/26  .append("<span style='color:#ffffff;font-size:15px;font-weight:bold;margin-left:10px'>Portail Déclaratif</span>")
	                    .append("<span style='color:#ffffff;font-size:15px;font-weight:bold;margin-left:10px'>Portail Banque d'Alg&eacute;rie &mdash; Notification</span>")
	                    .append("</div>")
	                    .append("<div style='padding:20px 24px'>")
	                    .append("<div style='background:#eafaf1;border-left:4px solid #27ae60;border-radius:0 6px 6px 0;padding:14px 16px;margin-bottom:18px'>")
	                    .append("<p style='margin:0 0 4px;font-size:13px;font-weight:bold;color:#1e8449'>Téléversement réussi</p>")
	                    .append("<p style='margin:0;font-size:13px;color:#1e8449'>Le fichier sera traité.</p>")
	                    .append("</div>")
	                    .append("<table style='width:100%;border-collapse:collapse;font-size:13px;margin-bottom:16px'>")
	                    .append("<tr style='background:#f2f3f4'><td style='padding:8px 12px;color:#555;width:38%'>Établissement</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(sessionMB.getOrg_abreviation()).append("</td></tr>")
	                    .append("<tr><td style='padding:8px 12px;color:#555'>Fichier</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(fuzzyFileSelected.getFilesname()).append("</td></tr>")
	                    .append("<tr style='background:#f2f3f4'><td style='padding:8px 12px;color:#555'>Date valeur</td><td style='padding:8px 12px;font-weight:bold;color:#222'>").append(date_valeur).append("</td></tr>")
	                    .append("<tr><td style='padding:8px 12px;color:#555'>Statut</td><td style='padding:8px 12px'><span style='background:#eafaf1;color:#1e8449;padding:3px 10px;border-radius:12px;font-size:12px;font-weight:bold'>Succès</span></td></tr>")
	                    .append("</table>")
	                    .append("<p style='font-size:12px;color:#888;margin:0;border-top:1px solid #eee;padding-top:12px'>")
	                    .append("L'exploitation de ce fichier donnera lieu éventuellement à une demande de complément ou de modification.")
	                    .append("</p>")
	                    .append("</div>")
	                    .append("</div>");

	                helper.setText(html.toString(), true);
	                helper.addInline("BA", new ClassPathResource("logo_full.png"));
	                helper.addAttachment(filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf", attachment);

	                javaMailSender.send(msg);
	                LOGGER.info("After sending Email Success Notification");

	            } catch (Exception mailEx) {
	                LOGGER.error("Email sending encountered a failure but response transmission completed safely.", mailEx);
	            }
	        }
	    } catch (Exception e) {
	        LOGGER.error("Write PDF Success core process failed", e);
	    }
	}
	
	/* END CREATE PDF SUCCESS UPLOAD */
	
	private boolean isValidEmail(String email) {
	    if (email == null) return false;
	    String trimmed = email.trim();
	    if (trimmed.isEmpty()) return false;
	    try {
	        InternetAddress address = new InternetAddress(trimmed);
	        address.validate();
	        return true;
	    } catch (AddressException ex) {
	        return false;
	    }
	}

	public String controleFile(InputStream in3, String fileName) throws DateTimeParseException, Exception {
		// System.err.println("ds controle file name: " + fileName);
		LOGGER.info("In controle file BP");

		NumberFormat num = NumberFormat.getInstance(java.util.Locale.FRANCE);
		num.setMinimumFractionDigits(2);

		JAXBContext jaxbContext = JAXBContext.newInstance(FichierXml.class);
		// XMLInputFactory xif = XMLInputFactory.newFactory();
		// xif.setProperty(XMLInputFactory.SUPPORT_DTD, true);
		// xif.setProperty("http://javax.xml.XMLConstants/property/accessExternalDTD",
		// "file,http");
		Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();
		// jaxbUnmarshaller.setProperty(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD,
		// Boolean.TRUE);

		//// debut

		SAXParserFactory saxParserFactory = SAXParserFactory.newInstance();
		saxParserFactory.setValidating(true);
		saxParserFactory.setNamespaceAware(true);
		XMLReader reader = saxParserFactory.newSAXParser().getXMLReader();
		reader.setEntityResolver(new EntityResolver() {

			@Override
			public InputSource resolveEntity(final String publicId, final String systemId)
					throws SAXException, IOException {

				// return new InputSource(getClass().getResourceAsStream("/test.dtd")); } });
				if (systemId == null) {
					// removed 22/05/26 System.err.println("system id null jaxb");
					throw new SAXException("Fichier XML Sans DTD ");
				} else {

					if (systemId.contains(fuzzyFileSelected.getDtdName_schemaName())) {
						// removed 22/05/26 System.err.println("ds entity resolver conotain jaxb: " + fuzzyFileSelected.getDtdPath_schemaPath()	+ fuzzyFileSelected.getDtdName_schemaName());

						File file = new File(
								fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName());
						// found="o";
						path = fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName();
						// return new InputSource(new FileInputStream(file));

					} else {
						// found="n";
					}

					if (path == null) {
						// removed 22/05/26 System.err.println("system id fin for null jaxb");
						throw new SAXException("la DTD du fichier XML: est incorrect ");
					} else {
						// removed 22/05/26 System.err.println("system id fin for not null jaxb");
						return new InputSource(new FileInputStream(path));
					}
				}

			}
		});

		//

		ErrorHandler eh1 = new ErrorHandler() {

			public void warning(SAXParseException e) throws SAXException {
				//System.out.println("WARNING 1: " + e.getMessage());
				// do nothing
			}

			public void error(SAXParseException e) throws SAXException {
				//System.out.println("ERROR jaxb: " + e.getMessage());
				LOGGER.info("ERROR jaxb: " + e);
				detail1 = e.getMessage();
				detail2 = String.valueOf(e.getLineNumber());
				detail3 = String.valueOf(e.getColumnNumber());

				throw e;
			}

			public void fatalError(SAXParseException e) throws SAXException {
				// removed 12/06/26 System.out.println("FATAL : " + e.getMessage());
				throw e;
			}
		};
		reader.setErrorHandler(eh1); // reader.parse(new InputSource(in1));

		SAXSource saxSource = new SAXSource(reader, new InputSource(in3));

		//////// fin

		// Person myUser = (Person) jaxbUnmarshaller.unmarshal(in1);

		FichierXml myUser = (FichierXml) jaxbUnmarshaller.unmarshal(saxSource); // (in3);// (saxSource);

		// removed 22/05/26 System.out.println("mu User: " + myUser);
		// removed 22/05/26 	System.out.println("my to string: " + myUser.toString());

		// ***errorFile = new ErreurFile();
		// ***listErrorFilTr = new ArrayList<ErreurFileTransfert>();
		String validate_Bordereau_formules = "true";

		int nbrFil = 0, nbrT = 0, nbrB = 0; // *****nbrF=0;
		if (myUser != null) {
			// removed 22/05/26 System.err.println("xml not null : " + myUser.getDeclaration());

			List<FichierXml.Declaration> li = myUser.getDeclaration();

			if (!(myUser.getDeclaration().isEmpty())) {
				// removed 22/05/26 System.err.println("li: " + li.size() + " empty: " + li.isEmpty());
				// Bordereau bor= myUser.getBordereau();

				List<Bordereau> liBordereau = new ArrayList<Bordereau>();
				Set<BordereauComplement> liBordereauC = new HashSet<BordereauComplement>();
				// List<Formules> liFormules = new ArrayList<Formules>();

				// **************TableUpload tabUp1=new TableUpload();
				// TableUploadComplement tabUpC=new TableUploadComplement();

				nbrFil++;
				LocalDate dateCompare = null;
				liBordInfo = new ArrayList<BordereauInfo>();
				liBordereauError = new ArrayList<BordereauError>();

				for (FichierXml.Declaration tr1 : li) {
					// String validate_Bordereau_formules=null;
					BigDecimal mntF = null;
					nbrT++;
					List<Formules> liFormules = new ArrayList<Formules>();

					liFormuleError = new ArrayList<FormuleError>();

//Set<FormulesComplement> liFormulesC = new HashSet<FormulesComplement>();
					// System.err.println("ban: "+tr1.getBordereau().getBANQUE());

					// TableUpload tabUp=new
					// TableUpload(fileName,"",fileType,LocalDate.now(),LocalDateTime.now(),username
					// );
					// System.err.println("map: "+mapDec.get("TRFT_HDET"));
					// System.err.println("map: "+mapForm.get(1));
					// System.err.println("map: "+mapTypOP.get("01"));

					DateTimeFormatter fomatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
							.withResolverStyle(ResolverStyle.STRICT);
					/*
					 * LocalDate ldt = LocalDate.parse(tr1.getBordereau().getDATEVALEUR(),
					 * fomatter); System.err.println("ldt: "+ldt);
					 */
					BigDecimal mntGlobal = tr1.getBordereau().getMontantglobal();

					bordereauError = new BordereauError();
					liErrorList = new ArrayList<ErrorList>();

					// removed 22/05/26 	System.err.println("sens: " + tr1.getBordereau().getSENSFLUX());

					if (tr1.getBordereau().getSENSFLUX() == 0) {
						// removed 22/05/26 	System.err.println("sens flux 0 ou vide");
						validate_Bordereau_formules = "error";
						ErrorList erList = new ErrorList();
						erList.setFieldName("Sens Flux");
						erList.setErrorFound("Sens Flux ne peut être ni vide ni égale à 0 ");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else if (tr1.getBordereau().getSENSFLUX() != 1 && tr1.getBordereau().getSENSFLUX() != 2) {
						validate_Bordereau_formules = "error";
						// removed 22/05/26 System.err.println("sens flux nonreconnue");
						ErrorList erList = new ErrorList();
						erList.setFieldName("Sens Flux");
						erList.setErrorFound(
								"Sens Flux " + String.valueOf(tr1.getBordereau().getSENSFLUX()) + " n'existe pas");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else {
						/******/
						if (tr1.getBordereau().getTYPEDECLARATION() == null
								|| tr1.getBordereau().getTYPEDECLARATION().trim().isEmpty()) {
							validate_Bordereau_formules = "error";
							// removed 22/05/26 System.err.println("typedeclaration et flux not sync");
							ErrorList erList = new ErrorList();
							erList.setFieldName("TYPEDECLARATION");
							erList.setErrorFound("le Type declaration ne peut être vide");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);

						} else if (!(mapDec
								.containsKey(tr1.getBordereau().getTYPEDECLARATION().trim().toUpperCase()))) { // added
																												// 24/10/21
							// removed 22/05/26 System.err.println("le type declaration not trouvé");
							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("TYPEDECLARATION");
							erList.setErrorFound("le Type declaration : " + tr1.getBordereau().getTYPEDECLARATION()
									+ " n'existe pas, veuillez vous référer au Répertoire type de déclaration");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);
						}

						else if (tr1.getBordereau().getTYPEDECLARATION().trim().equalsIgnoreCase("UMA")
								&& (tr1.getBordereau().getSENSFLUX() == 1 || tr1.getBordereau().getSENSFLUX() == 2)) { // change
																														// 31/10/21
							// !(tr1.getBordereau().getSENSFLUX() == 1 || tr1.getBordereau().getSENSFLUX()
							// == 2)) {

							// removed 22/05/26 System.err.println("UMA typedeclaration et flux sync");
							/*
							 * validate_Bordereau_formules = "error";
							 * System.err.println("UMA typedeclaration et flux not sync"); ErrorList erList
							 * = new ErrorList(); erList.setFieldName("TYPEDECLARATION / SENSFLUX ");
							 * erList.setErrorFound("le Type declaration " +
							 * tr1.getBordereau().getTYPEDECLARATION() + " et le Sens FLux " +
							 * String.valueOf(tr1.getBordereau().getSENSFLUX()) + " sont incorrect");
							 * erList.setBordereauError(bordereauError); erList.setFormuleError(null);
							 * liErrorList.add(erList);
							 */
						} else {

							if (mapDec.get(tr1.getBordereau().getTYPEDECLARATION().trim().toUpperCase()) == tr1
									.getBordereau().getSENSFLUX()) {
								// removed 22/05/26 	System.err.println("typedeclaration et flux sync");
							} else {
								validate_Bordereau_formules = "error";
								// removed 22/05/26 	System.err.println("typedeclaration et flux not sync");

								ErrorList erList = new ErrorList();
								erList.setFieldName("TYPEDECLARATION / SENSFLUX ");
								erList.setErrorFound("le Type declaration " + tr1.getBordereau().getTYPEDECLARATION()
										+ " et le Sens FLux " + String.valueOf(tr1.getBordereau().getSENSFLUX())
										+ " sont incorrect");
								erList.setBordereauError(bordereauError);
								erList.setFormuleError(null);
								liErrorList.add(erList);

							}
						}

						/*****/
					}

					// removed 22/05/26 	System.err.println("code bank user: " + sessionMB.getId_organisme());
					if (tr1.getBordereau().getBANQUE() == null || tr1.getBordereau().getBANQUE().trim().isEmpty()) {
						// removed 22/05/26	System.err.println("code banque vide");
						validate_Bordereau_formules = "error";

						ErrorList erList = new ErrorList();
						erList.setFieldName("Banque");
						erList.setErrorFound("le code Banque n'a pas été spécifié");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else {
						if (!(tr1.getBordereau().getBANQUE().trim().equals(sessionMB.getId_organisme()))) {
							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("Banque");
							erList.setErrorFound("le code Banque est : " + tr1.getBordereau().getBANQUE()
									+ " mais le votre est: " + sessionMB.getId_organisme());
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);
						}
						/*
						 * if (liCodeBank.contains(tr1.getBordereau().getBANQUE())) {
						 * System.err.println("code banque existe ds la list");
						 */
						else if (!(liCodeBank.contains(tr1.getBordereau().getBANQUE().trim()))) {
							validate_Bordereau_formules = "error";
							// removed 12/06/26 System.err.println("le code banque existe pas ds la list");
LOGGER.info("le code banque n'existe pas ds la list: "+tr1.getBordereau().getBANQUE());
							ErrorList erList = new ErrorList();
							erList.setFieldName("Banque");
							erList.setErrorFound("Banque n° " + String.valueOf(tr1.getBordereau().getBANQUE()) + "n'existe pas");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);
						}
					}
					/*
					 * if(liBank.contains(tr1.getBordereau().getBANQUE())) {
					 * System.err.println("code banque existe ds la list"); }else {
					 * validate_Bordereau_formules="error";
					 * System.err.println("le code banque existe pas ds la list");
					 * ErreurFileTransfert errorFilTr=new ErreurFileTransfert();
					 * errorFilTr.setBordereauDate(ldt);//LocalDate.parse(tr1.getBordereau().
					 * getDATEVALEUR())); errorFilTr.setBordereauOrder(nbrT);
					 * errorFilTr.setFieldName("Banque ");
					 * errorFilTr.setErrorFound(String.valueOf(tr1.getBordereau().getBANQUE()) );
					 * errorFilTr.setFormuleOrder(0); errorFilTr.setTransfertOrder(nbrT);
					 * errorFilTr.setErreurFile(errorFile); listErrorFilTr.add(errorFilTr); }
					 */
					BigDecimal res = null;

					/*
					 * if (tr1.getBordereau().getMONNAIE().contains("DZD")) { res =
					 * tr1.getBordereau().getMontantglobal().divide(tr1.getBordereau().getCours(),
					 * 2, RoundingMode.HALF_UP); // result=mnt1.divide(mnt2,2, new MathContext(17));
					 * } else { res =
					 * tr1.getBordereau().getMontantglobal().multiply(tr1.getBordereau().getCours())
					 * .setScale(2, RoundingMode.HALF_UP);
					 * 
					 * }
					 */
					// removed 12/06/26 System.err.println("mnt: " + tr1.getBordereau().getMontantglobal());
					// String monnaiB=null;
					if (tr1.getBordereau().getMONNAIE().trim().isEmpty()) {
						validate_Bordereau_formules = "error";
						ErrorList erList = new ErrorList();
						erList.setFieldName("Monnaie");
						erList.setErrorFound("la Monnaie n'a pas été spécifiée");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else {

						if (liCodeMon.contains(tr1.getBordereau().getMONNAIE().trim())) { // change 29/6/21
							// removed 12/06/26 System.err.println("la mon existe ds la list des monnaies");

							if (tr1.getBordereau().getMontantglobal() != null && tr1.getBordereau().getCours() != null
									&& tr1.getBordereau().getContrevaleur() != null) {

								if (isValidMnt(tr1.getBordereau().getMontantglobal(), tr1.getBordereau().getCours(),
										tr1.getBordereau().getMONNAIE().trim())
										// change 21/03/2021 .compareTo(tr1.getBordereau().getContrevaleur()) ==
										// 0) {
										.compareTo(tr1.getBordereau().getContrevaleur().setScale(2,
												RoundingMode.HALF_UP)) == 0) {
									// removed 12/06/26 System.err.println(		"Montant Globale et la contrevaleur sont equal with cours and monnaie");
								} else {
									validate_Bordereau_formules = "error";
									// removed 12/06/26 System.err.println(	"Montant Globale not valide with cour and contre valeur and monnaie");
LOGGER.info("Montant Globale not valide with cour and contre valeur and monnaie");
									if (tr1.getBordereau().getMONNAIE().trim().contains("DZD")) {
										res = tr1.getBordereau().getMontantglobal()
												.divide(tr1.getBordereau().getCours(), 2, RoundingMode.HALF_UP);
										// result=mnt1.divide(mnt2,2, new MathContext(17));
									} else {
										res = tr1.getBordereau().getMontantglobal()
												.multiply(tr1.getBordereau().getCours())
												.setScale(2, RoundingMode.HALF_UP);

									}

									ErrorList erList = new ErrorList();
									erList.setFieldName("Montantglobal / Cours / Monnaie / Contrevaleur");
									erList.setErrorFound("le montant Global "
											+ num.format(tr1.getBordereau().getMontantglobal()) + " et le Cours "
											+ String.valueOf(tr1.getBordereau().getCours()) + " avec la Monnaie "
											+ tr1.getBordereau().getMONNAIE() + " Résulte à la contre valeur : "
											+ num.format(res) + " qui est different de la contre valeur "
											+ num.format(tr1.getBordereau().getContrevaleur()));
									erList.setBordereauError(bordereauError);
									erList.setFormuleError(null);
									liErrorList.add(erList);
								}

							}

						} else {
							validate_Bordereau_formules = "error";
							// removed 12/06/26 System.err.println("le code monnaie existe pas ds la list");
LOGGER.info("le code monnaie n'existe pas ds la list: "+tr1.getBordereau().getMONNAIE());
							ErrorList erList = new ErrorList();
							erList.setFieldName("Monnaie");
							erList.setErrorFound(
									"la Monnaie " + String.valueOf(tr1.getBordereau().getMONNAIE()) + " n'existe pas");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);
						}
					}

					/*  removed 12/06/26 
					 * 
					 * System.err.println("mnt bord: " + tr1.getBordereau().getMontantglobal());
					 * System.err.println("mnt bord cour: " + tr1.getBordereau().getCours());
					 * System.err.println("mnt bord contre: " +
					 * tr1.getBordereau().getContrevaleur());
					 */

					if (tr1.getBordereau().getMontantglobal() == null) {
						validate_Bordereau_formules = "error";

						ErrorList erList = new ErrorList();
						erList.setFieldName("Montantglobal");
						erList.setErrorFound("le montant Global est vide");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					}
					if (tr1.getBordereau().getCours() == null) {
						validate_Bordereau_formules = "error";

						ErrorList erList = new ErrorList();
						erList.setFieldName("Cours Bordereau");
						erList.setErrorFound("le Cours du Bordereau est vide");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					}
					if (tr1.getBordereau().getContrevaleur() == null) {
						validate_Bordereau_formules = "error";

						ErrorList erList = new ErrorList();
						erList.setFieldName("Contre Valeur");
						erList.setErrorFound("la Contre Valeur du Bordereau est vide");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					}

					if (tr1.getBordereau().getNBRENREGISTREMENT() == 0 && tr1.getFormules().size() != 0) {
						validate_Bordereau_formules = "error";

						ErrorList erList = new ErrorList();
						erList.setFieldName("NBRENREGISTREMENT / NBR Formules ");
						erList.setErrorFound(
								"le nbr d'Enregistrement est soit vide soit égale à 0 et qui est différent du nbr de Formules qui est "
										+ String.valueOf(tr1.getFormules().size()));
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else {

						if (tr1.getBordereau().getNBRENREGISTREMENT() == tr1.getFormules().size()) {
							// removed 12/06/26 System.err.println("le nbr d'enregistrement ds le bordereau est egale au nbr de formule");
						} else {
							validate_Bordereau_formules = "error";
							// removed 12/06/26 System.err.println("le nbr d'enregistrement ds le bordereau est # du nbr de formule");
LOGGER.info("le nbr d'enregistrement ds le bordereau est # du nbr de formule");
							ErrorList erList = new ErrorList();
							erList.setFieldName("NBRENREGISTREMENT / NBR Formules ");
							erList.setErrorFound(
									"le nbr d'Enregistrement est " + tr1.getBordereau().getNBRENREGISTREMENT()
											+ " et différent du nbr Formules qui est "
											+ String.valueOf(tr1.getFormules().size()));
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);

						}

					}
					String validateDate = null;
					// removed 12/06/26 System.err.println("date val: " + tr1.getBordereau().getDATEVALEUR());
					date_valeur = tr1.getBordereau().getDATEVALEUR();
					if (tr1.getBordereau().getDATEVALEUR() == null
							|| tr1.getBordereau().getDATEVALEUR().trim().isEmpty()) {
						validate_Bordereau_formules = "error";

						//removed 12/06/26 System.err.println("valid date est vide");
						LOGGER.info("valid date est vide");
						ErrorList erList = new ErrorList();
						// ErrorList erList1=new ErrorList(fieldName, errorFound, bordereauError,
						// formuleError);
						erList.setFieldName("DATEVALEUR / Format de la date  ");
						erList.setErrorFound("la date valeur ne peut être vide, elle doit être de la forme JJ/MM/YYYY");
						erList.setBordereauError(bordereauError);
						erList.setFormuleError(null);
						liErrorList.add(erList);
					} else {
						validateDate = isValidFormat("dd/MM/uuuu", tr1.getBordereau().getDATEVALEUR().trim());
						// removed 12/06/26 System.err.println("valid date : " + validateDate);
						if (validateDate.equals("true")) {
							// removed 12/06/26	System.err.println("valid date");
						} else {
							validate_Bordereau_formules = "error";
							// removed 12/06/26 System.err.println("date not valide");

							ErrorList erList = new ErrorList();
							// ErrorList erList1=new ErrorList(fieldName, errorFound, bordereauError,
							// formuleError);
							erList.setFieldName("DATEVALEUR / Format de la date  ");
							erList.setErrorFound("la date valeur est: " + tr1.getBordereau().getDATEVALEUR()
									+ " mais elle doit etre de la forme JJ/MM/YYYY, et l'erreur est : " + validateDate);
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);

						}
					}

					Bordereau b = null;
					if (validateDate != null && validateDate.equals("true")) {
						LocalDate ld = LocalDate.parse(tr1.getBordereau().getDATEVALEUR().trim(), fomatter);
						b = new Bordereau(liFormules, tabUp1, tr1.getBordereau().getTYPEDECLARATION().trim(),
								tr1.getBordereau().getSENSFLUX(), String.valueOf(tr1.getBordereau().getBANQUE().trim()),
								tr1.getBordereau().getMONNAIE().trim(), tr1.getBordereau().getMontantglobal(),
								tr1.getBordereau().getNBRENREGISTREMENT(), ld, tr1.getBordereau().getCours(),
								tr1.getBordereau().getContrevaleur());

						liBordereau.add(b);
						BordereauInfo bInfo = null;

						// change 28/7/21 bInfo=new BordereauInfo(1, tr1.getFormules().size(),
						// idDirectionOrdonnateur, organismeDest,dateCompare, LocalDateTime.now(),
						// LocalDate.now(),sessionMB.getId_organisme());
						bInfo = new BordereauInfo(1, tr1.getFormules().size(), idDirectionOrdonnateur, organismeDest,
								ld, LocalDateTime.now(), LocalDate.now(), sessionMB.getId_organisme(),
								tr1.getBordereau().getTYPEDECLARATION().trim(), tr1.getBordereau().getSENSFLUX(),
								tr1.getBordereau().getMONNAIE().trim(), tr1.getBordereau().getMontantglobal(),
								tr1.getBordereau().getCours(), tr1.getBordereau().getContrevaleur(), tabUp1);

						/*
						 * change 28/7/21 add bordere info a table upload if(dateCompare==null ||
						 * !(dateCompare.equals(ld))) { dateCompare=ld;
						 * 
						 * bInfo=new BordereauInfo(1, tr1.getFormules().size(), idDirectionOrdonnateur,
						 * organismeDest,dateCompare, LocalDateTime.now(),
						 * LocalDate.now(),sessionMB.getId_organisme());
						 * 
						 * }else { if(!(liBordInfo.isEmpty())) { for(BordereauInfo bo:liBordInfo) {
						 * if(bo.getDateValeur().equals(ld)) {
						 * bo.setNbrBordereaus(bo.getNbrBordereaus()+1);
						 * bo.setNbrFormules(bo.getNbrFormules()+tr1.getFormules().size()); } } } }
						 */

						liBordInfo.add(bInfo);
					}

					/*
					 * bordereauError.setBanque(tr1.getBordereau().getBANQUE());
					 * bordereauError.setBordereauUploadedOrder(nbrB);
					 * bordereauError.setContrevaleur(tr1.getBordereau().getContrevaleur());
					 * bordereauError.setCours(tr1.getBordereau().getCours());
					 * bordereauError.setDateSys(LocalDate.now());
					 * bordereauError.setDateSysTime(LocalDateTime.now());
					 * bordereauError.setDatevaleur(tr1.getBordereau().getDATEVALEUR());
					 * bordereauError.setDirectionDEST(organismeDest);
					 * bordereauError.setDirectionORD(idDirectionOrdonnateur);
					 * bordereauError.setErrorList(liErrorList);
					 * bordereauError.setFileName(filename);
					 * bordereauError.setFormuleError(liFormuleError);
					 * bordereauError.setMonnaie(tr1.getBordereau().getMONNAIE());
					 * bordereauError.setMontantglobal(tr1.getBordereau().getMontantglobal());
					 * bordereauError.setNbrenregistrement(tr1.getBordereau().getNBRENREGISTREMENT()
					 * ); bordereauError.setSensflux(tr1.getBordereau().getSENSFLUX());
					 * bordereauError.setTypedeclaration(tr1.getBordereau().getTYPEDECLARATION());
					 * bordereauError.setErrorListCount(liErrorList.size());
					 */

					/*  ****************************************************************************/
//	 errorFile.setErrorFound(listErrorFilTr);
//	 errorFileService.saveErrors(errorFile);
					/*  ***************************************************************************/
					// liErrorListF=new ArrayList<ErrorList>();

					// liFormuleError=new ArrayList<FormuleError>();

					List<FichierXml.Declaration.Formules> liFormulesTR = tr1.getFormules();
					int nbrF = 0;
					for (FichierXml.Declaration.Formules varF : liFormulesTR) {
						// Formules f1=new Formules(operateur, codepays, rubrique, designationpays,
						// tarifdouanier, designationoperation, numdomiciliation, designationoperateur,
						// codeoperateur, designationdob, referencebanque, montant, coursf,
						// contrevaleurf, formule);
						// System.err.println("ban: "+varF.getDESIGNATIONDOB()+" :
						// "+varF.getCODEPAYS());
						nbrF++;

						/*
						 * if(mntF==null) { mntF=varF.getMontant(); }else {
						 * mntF=mntF.add(varF.getMontant()); }
						 */

						formuleError = new FormuleError();
						liErrorListF = new ArrayList<ErrorList>();

						// formuleError.setFormuleOrder(nbrF);

						if (varF.getModeReglement() == null || varF.getModeReglement().trim().isEmpty()) {
							validate_Bordereau_formules = "error";
							ErrorList erList = new ErrorList();
							erList.setFieldName("Mode de Réglement");
							erList.setErrorFound("le Mode de Réglement n'a pas été spécifié");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						} else {
							if (!(liModeReglement.contains(varF.getModeReglement().trim()))) {
								validate_Bordereau_formules = "error";
								ErrorList erList = new ErrorList();
								erList.setFieldName("Mode de Réglement");
								erList.setErrorFound(
										"le Mode de Réglement : " + varF.getModeReglement() + " n'est pas reconnu");
								erList.setBordereauError(bordereauError);
								erList.setFormuleError(formuleError);
								liErrorListF.add(erList);
							}
						}

						if (varF.getOPERATEUR() == 0) {
							validate_Bordereau_formules = "error";

							// removed 12/06/26 System.err.println("operateur ==0");
							ErrorList erList = new ErrorList();
							erList.setFieldName("OPERATEUR");
							erList.setErrorFound("l'Opérateur ne peut être ni vide ni egale à 0");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						} else {
							if (!(liTypOperateur.contains(varF.getOPERATEUR()))) {
								validate_Bordereau_formules = "error";

								ErrorList erList = new ErrorList();
								erList.setFieldName("OPERATEUR");
								erList.setErrorFound(
										"l'Opérateur " + String.valueOf(varF.getOPERATEUR()) + " n'existe pas  ");
								erList.setBordereauError(bordereauError);
								erList.setFormuleError(formuleError);

								liErrorListF.add(erList);
							} else {

								if (varF.getCodeoperateur() == null || varF.getCodeoperateur().trim().isEmpty()) {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("Code Operateur ");
									erList.setErrorFound("le Code Opérateur n'a pas été spécifié ");
									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);

									liErrorListF.add(erList);
								} else {

									if (isValideTypeOperateur(varF.getOPERATEUR(), varF.getCodeoperateur().trim(),
											mapTypOP).equalsIgnoreCase("true")) {
										// removed 12/06/26 System.err.println("validate operateur et code operateur sync");
									} else {
										validate_Bordereau_formules = "error";
										// removed 12/06/26 System.err.println("validate operateur et code operateur not sync");

										ErrorList erList = new ErrorList();
										erList.setFieldName("OPERATEUR / Code Operateur ");
										erList.setErrorFound("l'Opérateur " + String.valueOf(varF.getOPERATEUR())
												+ " ne correspond pas au Code Opérateur "
												+ String.valueOf(varF.getCodeoperateur()));
										erList.setBordereauError(bordereauError);
										erList.setFormuleError(formuleError);

										liErrorListF.add(erList);

									}
								}

							}
						}

						if (varF.getCODEPAYS() == 0) {
							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("Code PAYS");
							erList.setErrorFound("le code Pays soit n'a pas été spécificié ou égale à 0");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						} else {
							if (mapPays.containsKey(String.valueOf(varF.getCODEPAYS()))) {
								// removed 12/06/26 System.err.println("code pay est dans la list");

								/*
								 * if(varF.getDESIGNATIONPAYS()==null ||
								 * varF.getDESIGNATIONPAYS().trim().isEmpty()) { ErrorList erList=new
								 * ErrorList(); erList.setFieldName("DESIGNATION_PAYS");
								 * erList.setErrorFound("designation Pays n'a pas été spécificiée ");
								 * erList.setBordereauError(bordereauError);
								 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }else {
								 * if(mapPays.get(String.valueOf(varF.getCODEPAYS())).equalsIgnoreCase(varF.
								 * getDESIGNATIONPAYS()) ) { System.err.
								 * println("code pay est dans la list est il est egale à la designation"); }else
								 * { validate_Bordereau_formules="error";
								 * System.err.println("validate pay et designation pay not sync");
								 * ErreurFileTransfert errorFilTr=new ErreurFileTransfert();
								 * errorFilTr.setBordereauDate(tr1.getBordereau().getDATEVALEUR());//LocalDate.
								 * parse(tr1.getBordereau().getDATEVALEUR()));
								 * errorFilTr.setBordereauOrder(nbrT);
								 * errorFilTr.setFieldName("CODE PAYS / DESIGNATION_PAYS ");
								 * errorFilTr.setErrorFound(String.valueOf(varF.getCODEPAYS()) +" et "+
								 * varF.getDESIGNATIONPAYS() ); errorFilTr.setFormuleOrder(nbrF);
								 * errorFilTr.setTransfertOrder(nbrT); errorFilTr.setErreurFile(errorFile);
								 * listErrorFilTr.add(errorFilTr);
								 * 
								 * ErrorList erList=new ErrorList();
								 * erList.setFieldName("CODE PAYS / DESIGNATION_PAYS");
								 * erList.setErrorFound("le Code Pay "+String.valueOf(varF.getCODEPAYS())
								 * +" ne correspond pas à la Désignation "+ varF.getDESIGNATIONPAYS() );
								 * erList.setBordereauError(bordereauError);
								 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
								 * 
								 * }
								 */

							} else {
								validate_Bordereau_formules = "error";

								// removed 12/06/26 System.err.println("validate code pay");
LOGGER.info("validate code pay : "+varF.getCODEPAYS());
								ErrorList erList = new ErrorList();
								erList.setFieldName("CODE PAYS");
								erList.setErrorFound("le code pays: " + String.valueOf(varF.getCODEPAYS())
										+ " et la designation pays: " + varF.getDESIGNATIONPAYS() + " n'existe pas");
								erList.setBordereauError(bordereauError);
								erList.setFormuleError(formuleError);
								liErrorListF.add(erList);
							}

						}

						if (varF.getDESIGNATIONPAYS() == null || varF.getDESIGNATIONPAYS().trim().isEmpty()) {
							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("DESIGNATION_PAYS");
							erList.setErrorFound("designation Pays n'a pas été spécificiée ");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						if (String.valueOf(varF.getRUBRIQUE().trim()).length() == 3) {
							// removed 12/06/26 System.err.println("rubrique comporte bien 3 caractere");

							if (varF.getRUBRIQUE().trim().matches("[0-9]+")) { /* added 9/10/21 */
								// removed 12/06/26 	System.err.println("rubrique ne contient que des digit");

								if (varF.getTARIFDOUANIER() == null || varF.getTARIFDOUANIER().trim().isEmpty()) { // removed
																													// 24/10/21
																													// ||
																													// !(varF.getTARIFDOUANIER().trim().matches("[0-9]+")))
																													// {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("TARIFDOUANIER");
									erList.setErrorFound(
											"Tarif Douanier non valide, il faut se référer au répertoire des tarifs douaniers");
									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);
									liErrorListF.add(erList);
								} else {
									if (isValideTarifDouanier(varF.getTARIFDOUANIER().trim(),
											varF.getRUBRIQUE().trim())) {
										// removed 12/06/26 System.err.println("tarif douanier et rubrique sont synchro");
									} else {
										// removed 12/06/26 System.err.println("tarif douanier et rubrique not synchro");
										validate_Bordereau_formules = "error";

										ErrorList erList = new ErrorList();
										erList.setFieldName("TARIFDOUANIER / Rubrique");
										erList.setErrorFound("le Tarif Douanier "
												+ String.valueOf(varF.getTARIFDOUANIER()) + " doit être sur : "
												+ tarif_douanier + " chiffres pour correspondre à la Rubrique "
												+ varF.getRUBRIQUE());
										erList.setBordereauError(bordereauError);
										erList.setFormuleError(formuleError);
										liErrorListF.add(erList);
									}
								}

							} else {
								// removed 12/06/26 System.err.println("rubrique contient des caractere autre que digit"); /* added 9/10/21 */

								validate_Bordereau_formules = "error";

								ErrorList erList = new ErrorList();
								erList.setFieldName("Rubrique");
								erList.setErrorFound("la Rubrique " + String.valueOf(varF.getRUBRIQUE())
										+ " n'est pas valide, il faut se référer au répertoire des Rubriques");
								erList.setBordereauError(bordereauError);
								erList.setFormuleError(formuleError);
								liErrorListF.add(erList);
							}

						} else {
							validate_Bordereau_formules = "error";
							// removed 12/06/26 System.err.println("rubrique doit comporter 3 et il est sur : "				+ String.valueOf(varF.getRUBRIQUE()).length());

							ErrorList erList = new ErrorList();
							erList.setFieldName("RUBRIQUE");
							erList.setErrorFound("la Rubrique est sur " + String.valueOf(varF.getRUBRIQUE()).length()
									+ " au lieu de Trois");
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						if (varF.getDESIGNATIONOPERATION() == null || varF.getDESIGNATIONOPERATION().trim().isEmpty()) {
							validate_Bordereau_formules = "error";

							// removed 12/06/26 System.err.println("des operation: " + varF.getDESIGNATIONOPERATION());
							ErrorList erList = new ErrorList();
							erList.setFieldName("Désignation Opération");
							erList.setErrorFound("Désignation Opération n'a pas été spécifiée");

							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						if (varF.getDESIGNATIONOPERATEUR() == null || varF.getDESIGNATIONOPERATEUR().trim().isEmpty()) {
							validate_Bordereau_formules = "error";

							// removed 12/06/26 	System.err.println("des op " + varF.getDESIGNATIONOPERATEUR());
							ErrorList erList = new ErrorList();
							erList.setFieldName("Désignation Opérateur");
							erList.setErrorFound("Désignation Opérateur n'a pas été spécifiée");

							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						if (varF.getDESIGNATIONDOB() == null || varF.getDESIGNATIONDOB().trim().isEmpty()) {
							validate_Bordereau_formules = "error";

							// removed 12/06/26 	System.err.println("des dob: " + varF.getDESIGNATIONDOB());
							ErrorList erList = new ErrorList();
							erList.setFieldName("Désignation DOB");
							erList.setErrorFound("Désignation DOB n'a pas été spécifiée");

							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						String retNdomiciliation = isValidNdomiciliation(varF.getNUMDOMICILIATION().trim(),
								tr1.getBordereau().getMONNAIE().trim(), liWilaya, liCodeBank,
								tr1.getBordereau().getBANQUE().trim(), tr1.getBordereau().getDATEVALEUR().trim(),
								liNature_contrats, fomatter);

						if (retNdomiciliation.equalsIgnoreCase("true")) {
							// removed 12/06/26 System.err.println("n° domiciliation correct");
							if (varF.getNUMDOMICILIATION().trim().length() == 21) {
								// removed 12/06/26 System.err.println("n° domiciliation correct et egale à 21");
								String monnaiFormule = varF.getNUMDOMICILIATION().trim().substring(18, 21); // revoir
								String monnaiB = null; // car si n
								// dom=ND or <21

								if (varF.getMontant() == null) {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("Montant Formule");
									erList.setErrorFound("le montant Formule est vide");

									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);
									liErrorListF.add(erList);
								}

								if (varF.getCoursf() == null) {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("Cours Formule");
									erList.setErrorFound("le Cours Formule est vide");

									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);
									liErrorListF.add(erList);
								}

								/*
								 * change 28/7/21 car contre valeur formule a ete enlkevez de la DTD if
								 * (varF.getContrevaleurf() == null) { validate_Bordereau_formules = "error";
								 * 
								 * ErrorList erList = new ErrorList();
								 * erList.setFieldName("Contre Valeur Formule");
								 * erList.setErrorFound("la Contre Valeur Formule est vide");
								 * 
								 * erList.setBordereauError(bordereauError);
								 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
								 */

								if (varF.getMontant() != null && varF.getCoursf() != null) {
									/*
									 * change 28/7/21 car la contre valeur formule a ete enlever de la DTD if
									 * (isValidMnt(varF.getMontant(), varF.getCoursf(), monnaiFormule) // change
									 * 21/03/2021 .compareTo(varF.getContrevaleurf()) == 0) {
									 * 
									 * .compareTo( varF.getContrevaleurf().setScale(2, RoundingMode.HALF_UP)) == 0)
									 * {
									 */

									// removed 12/06/26 System.err.println("var mnt F and cours F non null");
									if (tr1.getBordereau().getMONNAIE().trim().contains("DZD")) {
										monnaiB = "DZD";
									} else {
										monnaiB = tr1.getBordereau().getMONNAIE().trim();
									}

									if (monnaiFormule.equalsIgnoreCase(monnaiB)) { // removed 30/12/21
																					// tr1.getBordereau().getMONNAIE().trim())))
																					// {
										// removed 12/06/26 System.err.println("monnai F and bordereau equal");
										if (mntF == null) {
											mntF = varF.getMontant();
										} else {
											mntF = mntF.add(varF.getMontant());
										}
									} else {
										validate_Bordereau_formules = "error";
										// removed 12/06/26 System.err.println("monnia bordereau et formule not");
										if (mntF == null) {
											mntF = varF.getMontant();
										} else {
											mntF = mntF.add(varF.getMontant());
										}

										ErrorList erList = new ErrorList();
										erList.setFieldName("NUMDOMICILIATION");
										erList.setErrorFound(" La monnaie formule qui est : " + monnaiFormule
												+ " est différente de celle du bordereau qui est: "
												+ tr1.getBordereau().getMONNAIE());

										erList.setBordereauError(bordereauError);
										erList.setFormuleError(formuleError);
										liErrorListF.add(erList);
									}

									// appartient avec le change suivant}

									/*
									 * change 28/7/21 car mnt contrevaleur formule a ete enlevez de la DTD else {
									 * validate_Bordereau_formules = "error"; System.err.println(
									 * "Montant formule not valide with cour and contre valeur and monnaie");
									 * 
									 * 
									 * change 21/03/2021
									 * 
									 * if (mntF == null) { mntF = varF.getMontant(); } else { mntF =
									 * mntF.add(varF.getMontant()); }
									 * 
									 * 
									 * 
									 * BigDecimal resF = null; if (monnaiFormule.contains("DZD")) { resF =
									 * varF.getMontant().divide(varF.getCoursf(), 2, RoundingMode.HALF_UP); //
									 * result=mnt1.divide(mnt2,2, new MathContext(17)); } else { resF =
									 * varF.getMontant().multiply(varF.getCoursf()).setScale(2,
									 * RoundingMode.HALF_UP);
									 * 
									 * } ErrorList erList = new ErrorList();
									 * erList.setFieldName("Montant Formule / Cours F / Monnaie F / Contrevaleur F"
									 * ); erList.setErrorFound("le montant Formule " + num.format(varF.getMontant())
									 * + " avec le cours " + String.valueOf(varF.getCoursf()) + " et la Monnaie " +
									 * monnaiFormule + " Résulte à la contre valeur " + num.format(resF) +
									 * " mais qui est différente de la contre valeur: " +
									 * num.format(varF.getContrevaleurf()));
									 * 
									 * erList.setBordereauError(bordereauError);
									 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
									 */

								} // end mntF and courF diff de null

							} else {

								/********/
								if (varF.getMontant() == null) {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("Montant Formule");
									erList.setErrorFound("le montant Formule est vide");

									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);
									liErrorListF.add(erList);
								}

								if (varF.getCoursf() == null) {
									validate_Bordereau_formules = "error";

									ErrorList erList = new ErrorList();
									erList.setFieldName("Cours Formule");
									erList.setErrorFound("le Cours Formule est vide");

									erList.setBordereauError(bordereauError);
									erList.setFormuleError(formuleError);
									liErrorListF.add(erList);
								}

								/*
								 * change 28/7/21 car la contre valeur formule a ete enlever de la DTD if
								 * (varF.getContrevaleurf() == null) { validate_Bordereau_formules = "error";
								 * 
								 * ErrorList erList = new ErrorList();
								 * erList.setFieldName("Contre Valeur Formule");
								 * erList.setErrorFound("la Contre Valeur Formule est vide");
								 * 
								 * erList.setBordereauError(bordereauError);
								 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
								 */
								/******/

								// removed 12/06/26 System.err.println(" montant F : " + varF.getMontant());

								if (varF.getMontant() != null) { // added 3/7/23
									// removed 12/06/26 System.err.println(" montant F non null");

									if (mntF == null) {
										mntF = varF.getMontant();
									} else {
										mntF = mntF.add(varF.getMontant());
									}
								} else {
									// removed 12/06/26 System.err.println(" montant F null");
								}

								/*
								 * removed 3/7/23
								 * 
								 * if (mntF == null) { mntF = varF.getMontant(); } else { mntF =
								 * mntF.add(varF.getMontant()); }
								 */
							}

						} else if (retNdomiciliation.contains("false")) {
							// removed 12/06/26 System.err.println("n° dociliation non correct");

							if (varF.getMontant() != null) { // added 3/7/23
								// removed 12/06/26 System.err.println(" montant F non null");

								if (mntF == null) {
									mntF = varF.getMontant();
								} else {
									mntF = mntF.add(varF.getMontant());
								}
							} else {
								// removed 12/06/26 System.err.println(" montant F null");
							}

							/*
							 * removed 3/7/23
							 * 
							 * if (mntF == null) { mntF = varF.getMontant(); } else { mntF =
							 * mntF.add(varF.getMontant()); }
							 */

							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("NUMDOMICILIATION");
							erList.setErrorFound(retNdomiciliation.substring(5));
							erList.setBordereauError(bordereauError);
							erList.setFormuleError(formuleError);
							liErrorListF.add(erList);
						}

						/*
						 * String monnaiFormule=varF.getNUMDOMICILIATION().substring(18, 21); //revoir
						 * car si n dom=ND or <21
						 * 
						 * if (isValidMnt(varF.getMontant(), varF.getCoursf(),
						 * monnaiFormule).compareTo(varF.getContrevaleurf())==0) { System.err.
						 * println("Montant formule et la contrevaleur ara equal with cours and monnaie"
						 * ); if((monnaiFormule.equalsIgnoreCase(tr1.getBordereau().getMONNAIE()))) {
						 * System.err.
						 * println("Montant formule et la contrevaleur ara equal with cours and monnaie and monnai are equal"
						 * ); if(mntF==null) { mntF=varF.getMontant(); }else {
						 * mntF=mntF.add(varF.getMontant()); } }else {
						 * validate_Bordereau_formules="error"; System.err.
						 * println("Montant formule et la contrevaleur ara equal with cours and monnaie but monnia bordereau et formule not"
						 * ); if(mntF==null) { mntF=varF.getMontant(); }else {
						 * mntF=mntF.add(varF.getMontant()); }
						 * 
						 * ErreurFileTransfert errorFilTr=new ErreurFileTransfert();
						 * errorFilTr.setBordereauDate(tr1.getBordereau().getDATEVALEUR());//LocalDate.
						 * parse(tr1.getBordereau().getDATEVALEUR()));
						 * errorFilTr.setBordereauOrder(nbrT); errorFilTr.
						 * setFieldName("Montant Formule / Cours F / Monnaie F / Contrevaleur F / Monnaie B"
						 * ); errorFilTr.setErrorFound(String.valueOf(varF.getMontant()) +" ET "+
						 * String.valueOf( varF.getCoursf())+" ET "+
						 * monnaiFormule+" ET "+String.valueOf(varF.getContrevaleurf())+" ET "+tr1.
						 * getBordereau().getMONNAIE() ); errorFilTr.setFormuleOrder(nbrF);
						 * errorFilTr.setTransfertOrder(nbrT); errorFilTr.setErreurFile(errorFile);
						 * listErrorFilTr.add(errorFilTr);
						 * 
						 * ErrorList erList=new ErrorList(); erList.
						 * setFieldName("Montant Formule / Cours F / Monnaie F / Contrevaleur F / Monnaie B"
						 * );
						 * erList.setErrorFound("le montant Formule "+String.valueOf(varF.getMontant())
						 * +" avec le cours "+ String.valueOf( varF.getCoursf())+" et la Monnaie "+
						 * monnaiFormule+" égale à la contre valeur "+String.valueOf(varF.
						 * getContrevaleurf())
						 * +" mais la monnaie formule est différente de celle du bordereau "+tr1.
						 * getBordereau().getMONNAIE() );
						 * 
						 * erList.setBordereauError(bordereauError);
						 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
						 * 
						 * }else { validate_Bordereau_formules="error"; System.err.
						 * println("Montant formule not valide with cour and contre valeur and monnaie"
						 * ); ErreurFileTransfert errorFilTr=new ErreurFileTransfert();
						 * errorFilTr.setBordereauDate(tr1.getBordereau().getDATEVALEUR());//LocalDate.
						 * parse(tr1.getBordereau().getDATEVALEUR()));
						 * errorFilTr.setBordereauOrder(nbrT); errorFilTr.
						 * setFieldName("Montant Formule / Cours F / Monnaie F / Contrevaleur F");
						 * errorFilTr.setErrorFound(String.valueOf(varF.getMontant()) +" ET "+
						 * String.valueOf( varF.getCoursf())+" ET "+
						 * monnaiFormule+" ET "+String.valueOf(varF.getContrevaleurf()) );
						 * errorFilTr.setFormuleOrder(nbrF); errorFilTr.setTransfertOrder(nbrT);
						 * errorFilTr.setErreurFile(errorFile); listErrorFilTr.add(errorFilTr);
						 * 
						 * ErrorList erList=new ErrorList();
						 * erList.setFieldName("Montant Formule / Cours F / Monnaie F / Contrevaleur F"
						 * );
						 * erList.setErrorFound("le montant Formule "+String.valueOf(varF.getMontant())
						 * +" avec le cours "+ String.valueOf( varF.getCoursf())+" et la Monnaie "+
						 * monnaiFormule+" ne donnent pas la contre valeur "+String.valueOf(varF.
						 * getContrevaleurf()) );
						 * 
						 * erList.setBordereauError(bordereauError);
						 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
						 */

						/*
						 * change 2/6/2021
						 * 
						 * switch (varF.getFORMULE()) { case 5: if ((varF.getOPERATEUR() == 2 &&
						 * (varF.getRUBRIQUE()).equalsIgnoreCase("862") &&
						 * (tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("TRFT_HDET") ||
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("MIB") ||
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("UMA") ||
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("RBA")))
						 * 
						 * ||
						 * 
						 * ((varF.getOPERATEUR() == 2 || varF.getOPERATEUR() == 3 || varF.getOPERATEUR()
						 * == 4) && (tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("RCD") ||
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("UMA") ||
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("TCD")))) {
						 * 
						 * System.err.println("formule 5 et ces param sont correct"); } else {
						 * System.err.println("formule 5 et ces params sont incorrect");
						 * validate_Bordereau_formules = "error";
						 * 
						 * ErrorList erList = new ErrorList(); erList.setFieldName("Type Formule");
						 * erList.setErrorFound("le Type Formule " + varF.getFORMULE() +
						 * " est different");
						 * 
						 * erList.setBordereauError(bordereauError);
						 * erList.setFormuleError(formuleError); liErrorListF.add(erList);
						 * 
						 * } break;
						 * 
						 * case 104: if ((varF.getOPERATEUR() == 1 && tr1.getBordereau().getSENSFLUX()
						 * == 1) || (varF.getOPERATEUR() == 2 &&
						 * !(varF.getRUBRIQUE()).equalsIgnoreCase("862") &&
						 * tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("MIB"))) {
						 * 
						 * System.err.println("formule 104 et ces param sont correct"); } else {
						 * System.err.println("formule 104 et ces param sont incorrect");
						 * validate_Bordereau_formules = "error";
						 * 
						 * ErrorList erList = new ErrorList(); erList.setFieldName("Type Formule");
						 * erList.setErrorFound("le Type Formule " + varF.getFORMULE() +
						 * " est different");
						 * 
						 * erList.setBordereauError(bordereauError);
						 * erList.setFormuleError(formuleError); liErrorListF.add(erList); } break;
						 * 
						 * case 4: if ((varF.getOPERATEUR() == 1 && tr1.getBordereau().getSENSFLUX() ==
						 * 2)
						 * 
						 * || (varF.getOPERATEUR() == 2 && !(varF.getRUBRIQUE().equalsIgnoreCase("862"))
						 * && tr1.getBordereau().getTYPEDECLARATION().equalsIgnoreCase("TRFT_HDET") &&
						 * tr1.getBordereau().getSENSFLUX() == 2)) {
						 * 
						 * System.err.println("formule 4 et ces param sont correct"); } else {
						 * System.err.println("formule 4 et ces param sont incorrect");
						 * validate_Bordereau_formules = "error";
						 * 
						 * ErrorList erList = new ErrorList(); erList.setFieldName("Type Formule");
						 * erList.setErrorFound("le Type Formule " + varF.getFORMULE() +
						 * " est different");
						 * 
						 * erList.setBordereauError(bordereauError);
						 * erList.setFormuleError(formuleError); liErrorListF.add(erList); }
						 * 
						 * break; }
						 * 
						 * change 2/6/2021
						 */

						Formules f = new Formules(b, varF.getOPERATEUR(), varF.getCODEPAYS(), varF.getRUBRIQUE().trim(),
								varF.getDESIGNATIONPAYS().trim(), varF.getTARIFDOUANIER().trim(),
								varF.getDESIGNATIONOPERATION().trim(), varF.getNUMDOMICILIATION().trim(),
								varF.getDESIGNATIONOPERATEUR().trim(), varF.getCodeoperateur().trim(),
								varF.getDESIGNATIONDOB().trim(), varF.getREFERENCEBANQUE().trim(), varF.getMontant(),
								varF.getCoursf(), varF.getFORMULE(), varF.getModeReglement().trim()); // 28/7/21 contre
																										// val formule a
																										// ete enlever
																										// de la DTD
						// removed 12/06/26 System.err.println("formule: " + liFormules.size());
						liFormules.add(f);
						// removed 12/06/26 System.err.println("formule 1: " + liFormules.size());

						// FormuleError fr=new FormuleError();
						// removed 12/06/26 System.err.println("list error formule: " + liErrorListF.size());
						// removed 12/06/26 System.err.println("list error formule count: " + formuleError.getErrorListFcount());
						if (liErrorListF.size() != 0) {
							formuleError.setBordereauError(bordereauError);
							formuleError.setErrorListF(liErrorListF);
							formuleError.setFormuleOrder(nbrF);
							formuleError.setErrorListFcount(liErrorListF.size());
							formuleError.setFormuleInfo(varF.getREFERENCEBANQUE());
							liFormuleError.add(formuleError);
						}
						/*
						 * formuleError.setBordereauError(bordereauError);
						 * formuleError.setErrorListF(liErrorListF); formuleError.setFormuleOrder(nbrF);
						 * formuleError.setErrorListFcount(liErrorListF.size());
						 * 
						 * liFormuleError.add(formuleError);
						 */
					
						// removed 12/06/26 System.err.println("formule err 1 : " + liFormuleError.size());

						// *******************
						/*
						 * if(liErrorList.size()==0 && liErrorListF.size()!=0 || liErrorList.size()!=0
						 * && liErrorListF.size()==0 || liErrorList.size()!=0 && liErrorListF.size()!=0)
						 * { bordereauError.setBanque(tr1.getBordereau().getBANQUE());
						 * bordereauError.setBordereauUploadedOrder(nbrB);
						 * bordereauError.setContrevaleur(tr1.getBordereau().getContrevaleur());
						 * bordereauError.setCours(tr1.getBordereau().getCours());
						 * bordereauError.setDateSys(LocalDate.now());
						 * bordereauError.setDateSysTime(LocalDateTime.now());
						 * bordereauError.setDatevaleur(tr1.getBordereau().getDATEVALEUR());
						 * bordereauError.setDirectionDEST(organismeDest);
						 * bordereauError.setDirectionORD(idDirectionOrdonnateur);
						 * bordereauError.setErrorList(liErrorList);
						 * bordereauError.setFileName(filename);
						 * bordereauError.setFormuleError(liFormuleError);
						 * bordereauError.setMonnaie(tr1.getBordereau().getMONNAIE());
						 * bordereauError.setMontantglobal(tr1.getBordereau().getMontantglobal());
						 * bordereauError.setNbrenregistrement(tr1.getBordereau().getNBRENREGISTREMENT()
						 * ); bordereauError.setSensflux(tr1.getBordereau().getSENSFLUX());
						 * bordereauError.setTypedeclaration(tr1.getBordereau().getTYPEDECLARATION());
						 * bordereauError.setErrorListCount(liErrorList.size());
						 * liBordereauError.add(bordereauError);
						 * 
						 * }
						 */

						// *******************

					}

					// removed 12/06/26 	System.err.println("formule 2: " + liFormules.size());
					// removed 12/06/26 	System.err.println("formule err 2: " + liFormuleError.size());

					if (tr1.getBordereau().getMontantglobal() != null && mntF != null) {
						if (!(tr1.getBordereau().getMontantglobal().compareTo(mntF) == 0)) {
							// removed 12/06/26 	System.err.println("mnt globale et somme mnt formules sont different ");
							validate_Bordereau_formules = "error";

							ErrorList erList = new ErrorList();
							erList.setFieldName("Montantglobal / Somme Montant Formules");
							erList.setErrorFound(
									"le Montant globale " + num.format(tr1.getBordereau().getMontantglobal())
											+ " et différent de la Somme des formules" + num.format(mntF));

							erList.setBordereauError(bordereauError);
							erList.setFormuleError(null);
							liErrorList.add(erList);
						}
					}

					/*
					 * Bordereau b=new Bordereau(liFormules,new
					 * TableUpload(),tr1.getBordereau().getTYPEDECLARATION(),tr1.getBordereau().
					 * getSENSFLUX(), tr1.getBordereau().getBANQUE(),
					 * tr1.getBordereau().getMONNAIE(), tr1.getBordereau().getMontantglobal(),
					 * tr1.getBordereau().getNBRENREGISTREMENT(),
					 * tr1.getBordereau().getDATEVALEUR(), tr1.getBordereau().getCours(),
					 * tr1.getBordereau().getContrevaleur());
					 * 
					 * liBordereau.add(b);
					 */
			
					// removed 12/06/26 System.err.println("bord : " + liBordereau.size());
					// removed 12/06/26 System.err.println("ban 1: " + tr1.getBordereau().getBANQUE());
					
					// TableUpload tabUp1=new TableUpload(liBordereau, fileName, "", fileType,
					// LocalDate.now(),LocalDateTime.now(),username);//fileName,"",fileType,
					// LocalDate.now(),LocalDateTime.now(),username);
				
					// removed 12/06/26 System.err.println("li err bord: " + liErrorList.size());
					// removed 12/06/26 System.err.println("li err formul: " + liErrorListF.size());

					if (liErrorList.size() == 0 && liFormuleError.size() != 0
							|| liErrorList.size() != 0 && liFormuleError.size() == 0
							|| liErrorList.size() != 0 && liFormuleError.size() != 0) {
						bordereauError.setBanque(tr1.getBordereau().getBANQUE());
						bordereauError.setBordereauUploadedOrder(nbrB);
						bordereauError.setContrevaleur(tr1.getBordereau().getContrevaleur());
						bordereauError.setCours(tr1.getBordereau().getCours());
						bordereauError.setDateSys(LocalDate.now());
						bordereauError.setDateSysTime(LocalDateTime.now());
						bordereauError.setDatevaleur(tr1.getBordereau().getDATEVALEUR());
						bordereauError.setDirectionDEST(organismeDest);
						bordereauError.setDirectionORD(idDirectionOrdonnateur);
						bordereauError.setErrorList(liErrorList);
						bordereauError.setFileName(filename);
						bordereauError.setFormuleError(liFormuleError);
						bordereauError.setMonnaie(tr1.getBordereau().getMONNAIE());
						bordereauError.setMontantglobal(tr1.getBordereau().getMontantglobal());
						bordereauError.setNbrenregistrement(tr1.getBordereau().getNBRENREGISTREMENT());
						bordereauError.setSensflux(tr1.getBordereau().getSENSFLUX());
						bordereauError.setTypedeclaration(tr1.getBordereau().getTYPEDECLARATION());
						bordereauError.setErrorListCount(liErrorList.size());
						liBordereauError.add(bordereauError);

					}

					// liBordereauError.add(bordereauError);
				}

				// ***errorFile.setErrorFound(listErrorFilTr);

				// TableUpload tabUp1=new TableUpload(liBordereau, fileName, "", fileType,
				// LocalDate.now(),LocalDateTime.now(),username);
				// TableUpload tabUp1 = new TableUpload(liBordereau, fileName, "", fileType,
				// LocalDate.now(), LocalDateTime.now(), username);

				// removed 12/06/26 System.err.println("ends: " + endsAt);
				tabUp1.setBordereau(liBordereau);
				tabUp1.setDateUpload(LocalDate.now());
				tabUp1.setDescription("Téléversé avec succès");
				tabUp1.setFilename(filename);
				tabUp1.setNewFilename(newFileName);
				tabUp1.setFiletype(fileType);
				tabUp1.setTimeUpload(timeUp);
				tabUp1.setUsername(username);
				tabUp1.setBeginAt(beginAt);
				tabUp1.setEndsAt(endsAt);
				tabUp1.setEtatUpload("blue");
				tabUp1.setColor("blue");
				if (fuzzyFileSelected.getIdDirection() != null) {
					// removed 12/06/26 System.err.println("file have direction: " + fuzzyFileSelected.getIdDirection().getIddirection());
					tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection().getIddirection());
				} else {
					// removed 12/06/26 System.err.println("file have organisme not direction");
					tabUp1.setOrgDestinataire(null);// organismeDest);
				}
				/*
				 * if(fuzzyFileSelected.getIdDirection().getIddirection()!=null) {
				 * 
				 * }else {
				 * 
				 * }
				 */
				// tabUp1.setOrgDestinataire(organismeDest);
				if (idDirectionOrdonnateur != null) {
					// removed 12/06/26 System.err.println("user have direction");
					tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
				} else {
					// removed 12/06/26 System.err.println("user have organisme not direction");
					tabUp1.setOrgOrdonnateur(sessionMB.getId_organisme());
				}

				// tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
				tabUp1.setImage("b");

				// tabUp1.setEnvoi(idEnvoi);
				tabUp1.setEnvoi(fuzzyFileSelected.getIdfiles()); // change 4/5/22 from set id envoi

				tabUp1.setBordInfo(liBordInfo);
				// tabUp1.setElapsedMillS(elapsedMillS);

				// FichierxmlPoJo fi=new FichierxmlPoJo(li);
				
				// removed 12/06/26 System.err.println("tab  : " + tabUp1.getBordereau().size());

				// removed 12/06/26System.err.println("bor err  : " + liBordereauError.size());

				/*
				 * for (BordereauError br : liBordereauError) { System.err.println("br: " +
				 * br.getTypedeclaration()); System.err.println("br: " +
				 * br.getErrorList().size()); }
				 */

				// ********fileUpService.saveUp(tabUp1);

				// ********errorFileService.saveErrors(errorFile);

				// tUpComplementService.saveTableComplement(tabUpC);

				// fUpXMLService.saveUpXML(myUser);

			} else { /* END Transfert ou declaration vide */
				// removed 12/06/26 System.err.println("transfert vide --> bordereau et formule aussi");
				validate_Bordereau_formules = null;
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"Error", " verifier que le fichier n'est pas vide, sinon contacter l'admin"));
			}

		} /* END My User egale or not null */

		// removed 12/06/26 System.err.println("valid bor: " + validate_Bordereau_formules);
		LOGGER.info("Valider _Bordereau_ Formules : "+ validate_Bordereau_formules);

		return validate_Bordereau_formules;
	}

	public String validateWithDTDUsingDOM1(InputStream xml)
			throws ParserConfigurationException, IOException, SAXException {

		// String retDTD;
		try {

			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

			factory.setValidating(true);
			factory.setNamespaceAware(true);

			DocumentBuilder builder = factory.newDocumentBuilder();

			builder.setEntityResolver(new EntityResolver() {

				@Override
				public InputSource resolveEntity(final String publicId, final String systemId)
						throws SAXException, IOException {
					// removed 12/06/26 System.err.println("system: " + systemId);
					if (systemId == null) {
						// removed 12/06/26 System.err.println("system id null");
						throw new SAXException("Fichier XML Sans DTD ");
					} else {

						// for (Envoi en : liEnvoiOrdDest1) {
						// Files f = en.getIdFiles();

						if (systemId.contains(fuzzyFileSelected.getDtdName_schemaName())) {
							// removed 12/06/26 System.err	.println("ds entity resolver conotain: " + fuzzyFileSelected.getDtdPath_schemaPath()			+ fuzzyFileSelected.getDtdName_schemaName());

							File file = new File(fuzzyFileSelected.getDtdPath_schemaPath()
									+ fuzzyFileSelected.getDtdName_schemaName());
							// found="o";
							path = fuzzyFileSelected.getDtdPath_schemaPath()
									+ fuzzyFileSelected.getDtdName_schemaName();
							retDTD = fuzzyFileSelected.getIdEcheancier().getIdecheancier() + "true";
							idEnvoi = 0;
							// removed 12/06/26 System.err.println("ds entity resolver: " + retDTD);
							// return new InputSource(new FileInputStream(file));

						} else {
							// found="n";
						}

						// }

						if (path == null) {
							// removed 12/06/26 System.err.println("system id fin for null");
							throw new SAXException("la DTD du fichier XML est incorrect ");

							// **** + "DTD = \"" + systemId + "\" est incorrect ");
						} else {
							// removed 12/06/26 System.err.println("system id fin for not null");
							return new InputSource(new FileInputStream(path));
						}
					}

				}
			});

			ErrorHandler eh = new ErrorHandler() {
				public void warning(SAXParseException e) throws SAXException {
					// removed 12/06/26 System.out.println("WARNING : " + e.getMessage()); // do nothing
				}

				public void error(SAXParseException e) throws SAXException {
					// removed 12/06/26 System.out.println("ERROR : " + e.getMessage());
					// retDTD=e.getMessage();
					throw e;
				}

				public void fatalError(SAXParseException e) throws SAXException {
					// removed 12/06/26 System.out.println("FATAL : " + e.getMessage());
					// retDTD=e.getMessage();
					throw e;
				}
			};

			builder.setErrorHandler(eh);
			builder.parse(xml);
			return retDTD;

		} catch (ParserConfigurationException pce) {

			throw pce;
		} catch (IOException io) {
			throw io;
		} catch (SAXException se) {
			System.err.println("ds file uplo saxexception: " + se.getMessage());
			throw se;
		}

		// return retDTD;
	}

	public String validateAgainstXSDGlobal_1(InputStream xmlInputStream) {
		List<String> errorMessages = new ArrayList<>();
		try {
			// Dynamically load the XSD schema
			File schemaFile = new File(
					fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName());
			if (!schemaFile.exists()) {
				// removed 12/06/26 System.err.println("schema do not");
				errorMessages.add("Schema file does not exist: " + schemaFile.getAbsolutePath());
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"Validation Error", String.join("\n", errorMessages)));
				return "false";
			}

			// Initialize EnhancedXMLValidator1 with the dynamic schema path
			EnhancedXMLValidator validator = new EnhancedXMLValidator(schemaFile);

			// Validate the XML
			System.out.println("Starting XML validation file uploadf...");
			validator.validate(xmlInputStream, schemaFile);
			System.out.println("Validation complete.");

			// Check if there are validation errors
			/*
			 * if (validator.getErrorMessages().isEmpty()) { // Validation passed return
			 * "true"; } else { // Collect and display validation errors FacesContext
			 * facesContext = FacesContext.getCurrentInstance(); for (ValidationError
			 * errorMessage : validator.getErrorMessages()) { facesContext.addMessage(null,
			 * new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation Error",
			 * errorMessage.)); } return "false"; }
			 */

			// Process validation errors
			List<EnhancedXMLValidator.ValidationError> errors = validator.getErrorMessages();
			System.err.println("file upload after error:  " + errors.size());
			if (errors.isEmpty()) {
				// No errors
				return "true";
			} else {
				// Display errors in JSF messages
				for (EnhancedXMLValidator.ValidationError error : errors) {
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation Error", error.toString()));
				}
				return "false";
			}
		} catch (Exception e) {
			e.printStackTrace();
			// Handle unexpected exceptions
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Validation Error", "An unexpected error occurred during validation."));
			return "false";
		}
	}

	public String validateAgainstXSDGlobal(InputStream xml) {
		List<String> errorMessages = new ArrayList<>();
		List<String> warningMessages = new ArrayList<>();

		alcErrors = new ALC_XSD_Errors();
		alcErrors.setBank(sessionMB.getCode_organisme());
		alcErrors.setUsername(sessionMB.getCurrentUser());
		alcErrors.setTimeUpload(LocalDateTime.now());
		alcErrors.setFilename(filename);
		alcErrors.setNewFilename(newFileName);
		// alcErrors.setNumUpload(numUpload);
		// alcErrors.setIdDeclaration(idDeclaration);

		try {
			// Create the schema factory
			SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

			// Load the XSD schema
			File schemaFile = new File(
					fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName());
			if (!schemaFile.exists()) {
				errorMessages.add("Schema file does not exist: " + schemaFile.getAbsolutePath());

				// addFacesMessage(FacesMessage.SEVERITY_ERROR, "Validation Error",
				// String.join("\n", errorMessages));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"XSD Validation Error", String.join("\n", errorMessages)));
				return String.join("\n", errorMessages);
			}

			File xsd_translate = new File(fuzzyFileSelected.getDtdPath_schemaPath() + "xsd_translations.json");
			final Map<String, String> translations = new HashMap<>();
			if (!xsd_translate.exists()) {
				LOGGER.info("XSD Translation Json file does not exist");
				// removed 24/06/26 System.err.println("XSD translation do not exist");
			} else {
				try {
					ObjectMapper objectMapper = new ObjectMapper();
					Map<String, String> loaded = objectMapper.readValue(xsd_translate,
							new TypeReference<Map<String, String>>() {
							});
					translations.putAll(loaded);
				} catch (IOException e) {
					LOGGER.error("Failed to load XSD translations: " + e.getMessage(), e);
				}
			}

			Schema schema = factory.newSchema(schemaFile);
			Validator validator = schema.newValidator();

			// Perform validation
			validator.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
				@Override
				public void error(org.xml.sax.SAXParseException e) throws SAXException {
					// errorMessages.add("Validation error: " + cleanErrorMessage(e.getMessage()));
					collectError("ERROR", e);
				}

				@Override
				public void fatalError(org.xml.sax.SAXParseException e) throws SAXException {
					// warningMessages.add("Fatal error: " + cleanErrorMessage(e.getMessage()));
					collectError("FATAL", e);
				}

				@Override
				public void warning(org.xml.sax.SAXParseException e) throws SAXException {
					warningMessages.add("Warning: " + cleanErrorMessage(e.getMessage()));
				}

				private void collectError(String severity, SAXParseException exception) {
					String message = String.format("%s at line %d, column %d: %s", severity, exception.getLineNumber(),
							exception.getColumnNumber(), cleanErrorMessage(exception.getMessage())

					);
					errorMessages.add(message);
				}
			});

			// Validate the XML against the XSD
			validator.validate(new StreamSource(xml));

			if (errorMessages.isEmpty()) {
				return "true XML is valid.";
			} else {
				alcErrors.setErrors(errorMessages);
				// FacesContext.getCurrentInstance().addMessage(null,new
				// FacesMessage(FacesMessage.SEVERITY_FATAL, "Validation Error",
				// String.join("\n", errorMessages)));
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "⚠️ Erreur de validation XSD", "<html>"
								+ "<p>Si aucun message de confirmation indiquant que le fichier a été téléversé avec succès n’apparaît et que vous voyez uniquement <strong>Erreur de validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
								+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises .</p>"
								+ "<p>Vous pouvez ignorer ce message si vous jugez que ces erreurs ne sont pas valides, sinon veuillez contacter votre interlocuteur .</p>"
								+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));
				return String.join("\n", errorMessages);
			}
		} catch (IOException | SAXException ex) {
			errorMessages.add("Error occurred during validation: " + ex.getMessage());
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
					"Error occurred during XSD validation ", String.join("\n", errorMessages)));
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "⚠️ Erreur de validation XSD", "<html>"
							+ "<p> <strong>Erreur de validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
							+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises .</p>"
							+ "<p>Si vous ne parvenez pas à corriger ces erreurs, veuillez contacter votre interlocuteur .</p>"
							+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));
			// ex.printStackTrace();
			return String.join("\n", errorMessages);
		} finally {
			try {
				if (xml != null) {
					xml.close(); // Ensure the input stream is closed
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	// Utility method to clean error messages
	private String cleanErrorMessage(String rawMessage) {
		// Regex to remove unwanted prefixes like 'cvc-datatype-valid.1.2.1' or
		// 'cvc-complex-type.*'
		// return rawMessage.replaceAll("^(cvc-[^:]+: )", "");
		// rawMessage.replaceAll("^(cvc-[^:]+: )", "");

		if (rawMessage.contains("minInclusive")) {
			rawMessage += " Assurez-vous que la valeur respecte le nombre minimum de chiffres requis.";
		} else if (rawMessage.contains("maxInclusive")) {
			rawMessage += " Assurez-vous que la valeur ne dépasse pas le nombre maximum de chiffres autorisé.";
		}

		return rawMessage.replaceAll("^(cvc-[^:]+: )", "");
	}

	public String validateAgainstXSDGlobal_ALC(InputStream xml) {
		// removed 15/08/25 List<String> errorMessages = new ArrayList<>();
		errorMessages.clear();
		List<String> warningMessages = new ArrayList<>();

		alcErrors = new ALC_XSD_Errors();
		alcErrors.setBank(sessionMB.getCode_organisme());
		alcErrors.setUsername(sessionMB.getCurrentUser());
		alcErrors.setTimeUpload(LocalDateTime.now());
		alcErrors.setFilename(filename);
		alcErrors.setNewFilename(newFileName);
		// alcErrors.setNumUpload(numUpload);
		// alcErrors.setIdDeclaration(idDeclaration);

		try {
			// Create the schema factory
			SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

			// Load the XSD schema
			File schemaFile = new File(
					fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName());
			if (!schemaFile.exists()) {
				errorMessages.add("Schema file does not exist: " + schemaFile.getAbsolutePath());

				// addFacesMessage(FacesMessage.SEVERITY_ERROR, "Validation Error",
				// String.join("\n", errorMessages));
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"XSD Validation Error", String.join("\n", errorMessages)));
				return String.join("\n", errorMessages);
			}
			File xsd_translate = new File(fuzzyFileSelected.getDtdPath_schemaPath() + "xsd_translations.json");
			final Map<String, String> translations = new HashMap<>();
			if (!xsd_translate.exists()) {
				LOGGER.info("XSD Translation Json file does not exist");
				//System.err.println("XSD translation do not exist");
			} else {
				try {
					ObjectMapper objectMapper = new ObjectMapper();
					Map<String, String> loaded = objectMapper.readValue(xsd_translate,
							new TypeReference<Map<String, String>>() {
							});
					translations.putAll(loaded);
				} catch (IOException e) {
					LOGGER.error("Failed to load XSD translations: " + e.getMessage(), e);
				}
			}
			List<String> fields = new ArrayList<>();
			if (critical_fields != null && !critical_fields.trim().isEmpty()) {
				try {
					ObjectMapper mapper = new ObjectMapper();
					JsonNode root = mapper.readTree(critical_fields);
					if (root.has("criticalFields")) {
						for (JsonNode node : root.get("criticalFields")) {
							fields.add(node.asText());
						}
					}
				} catch (Exception e) {
					LOGGER.error("Failed to parse criticalFields JSON from PARAMETRE", e);
				}
			} else {
				LOGGER.warn("No criticalFields found in PARAMETRE (null or empty).");
			}

			Schema schema = factory.newSchema(schemaFile);
			Validator validator = schema.newValidator();

			// Perform validation
			validator.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
				private final Map<Integer, List<String>> groupedErrors = new HashMap<>();
				private final Pattern prefixPattern = Pattern.compile(
						"cvc-(?:pattern-valid|type\\.3\\.1\\.3|complex-type\\.[^:]+|minInclusive-valid|maxInclusive-valid|[^:]+):\\s*");
				// private final Pattern anonTypePattern = Pattern.compile("'#AnonType_[^']*'");
				private final Pattern anonTypeWithPrefixPattern = Pattern.compile("for type\\s*'#AnonType_[^']*'\\s*");
				private final Pattern anonTypeAlonePattern = Pattern.compile("'#AnonType_[^']+'"); // NEW
				private final Pattern typePhrasePattern = Pattern
						.compile("is not valid with respect to its type,?\\s*");

				// Pattern.compile("cvc-(pattern-valid|type\\.3\\.1\\.3):\\s*"); removed
				// 23/02/25
				@Override
				public void error(org.xml.sax.SAXParseException e) throws SAXException {
					// errorMessages.add("Validation error: " + cleanErrorMessage(e.getMessage()));
					collectError("ERROR", e, translations);
				}

				@Override
				public void fatalError(org.xml.sax.SAXParseException e) throws SAXException {
					// warningMessages.add("Fatal error: " + cleanErrorMessage(e.getMessage()));
					collectError("FATAL", e, translations);
				}

				@Override
				public void warning(org.xml.sax.SAXParseException e) throws SAXException {
					warningMessages.add("Warning: " + cleanErrorMessage(e.getMessage()));
				}

				/*
				 * private void collectError(String severity, SAXParseException exception) {
				 * String message = String.format( "%s at line %d, column %d: %s", severity,
				 * exception.getLineNumber(), exception.getColumnNumber(),
				 * //cleanErrorMessage(exception.getMessage()) exception.getMessage() );
				 * errorMessages.add(message); }
				 */

				private void collectError(String severity, SAXParseException exception,
						Map<String, String> translations) {
					int lineNumber = exception.getLineNumber();
					int columnNumber = exception.getColumnNumber();
					String message = exception.getMessage();
//System.err.println("messages: "+message);
					// Remove unwanted prefixes (cvc-pattern-valid, cvc-type.3.1.3, etc.)
					Matcher matcher = prefixPattern.matcher(message);
					message = matcher.replaceAll("").trim();

					/* added 13/4/25 */
					// Remove "for type '#AnonType_...'"
					message = anonTypeWithPrefixPattern.matcher(message).replaceAll("").trim();

					// Remove remaining '#AnonType_...' if still present
					message = anonTypeAlonePattern.matcher(message).replaceAll("").trim();
					message = typePhrasePattern.matcher(message).replaceAll("ne respecte pas le format attendu. ")
							.trim();
					// Traductions simples EN ➜ FR

					// Appliquer les traductions automatiquement
					if (translations != null && !translations.isEmpty()) {
						for (Map.Entry<String, String> entry : translations.entrySet()) {
							message = message.replace(entry.getKey(), entry.getValue());
						}
					} else {
						message = message.replace("Invalid content was found starting with element",
								"Contenu invalide trouvé à partir de l'élément");
						message = message.replace("One of", "Un des éléments suivants est attendu");
						message = message.replace("Value", "La valeur");
						message = message.replace("is not facet-valid with respect to pattern",
								"ne respecte pas le format attendu selon le motif");
						message = message.replace("The value", "La valeur");
						message = message.replace("of attribute", "de l’attribut");
						message = message.replace("on element", "dans l’élément");
						message = message.replace("is expected", "est attendu");
						message = message.replace("Invalid content", "Contenu invalide");
						message = message.replace("element", "élément");
					}
					// Store messages grouped by line number
					groupedErrors.computeIfAbsent(lineNumber, k -> new ArrayList<>()).add("XSD: " + message);
					// System.err.println("collect line: "+lineNumber+" group size:
					// "+groupedErrors.size());

					// Immediately format the grouped errors
					List<String> messages = groupedErrors.get(lineNumber);
					String combinedMessage = "Ligne " + lineNumber + ", Colonne " + columnNumber + ": "
							+ String.join(" | ", messages);

					// Store formatted errors in the final list
					errorMessages.removeIf(msg -> msg.startsWith("Ligne " + lineNumber + ",")); // Remove old entry if
																								// it exists

					// Check length before splitting
					if (combinedMessage.length() <= 2000) {
						errorMessages.add(combinedMessage);
					} else {
						errorMessages.addAll(splitMessageByPipe(combinedMessage, 2000));
					}

					// errorMessages.add(combinedMessage); removed 16/02/25

					// Debugging output
					// System.err.println(combinedMessage);
				}

			});

			// Validate the XML against the XSD
			validator.validate(new StreamSource(xml));

			if (errorMessages.isEmpty()) {
				// System.err.println("errmessa true");
				LOGGER.info(
						"ALC/Transaction xsd validation ErrorMessages is empty - return TRUE  without errors for user: "
								+ sessionMB.getCurrentUser());
				return "true XML is valid.";
			} else {
				// added 27/01/25
				// System.err.println("errmessa false: "+errorMessages.size());
				LOGGER.info("Global ALC/Transaction, errorMessages not EMPTY with size " + errorMessages.size());
				alcErrors.setErrors(errorMessages);
				if (alc_xsd_activer.equalsIgnoreCase("n")) {
					// System.err.println("in global xsd alc xsd validatio equal n:
					// "+alc_xsd_activer+" for user: "+sessionMB.getCurrentUser());
					LOGGER.info(
							"Global ALC/Transaction xsd validation equal n, parameter - alc_xsd_activer - return TRUE but XSD errors exists for user: "
									+ sessionMB.getCurrentUser());

					// Check if critical fields are found first (shared logic)
					boolean criticalFieldsFound = false;
					if (fields != null && !fields.isEmpty()) {
						criticalFieldsFound = checkForCriticalFields(errorMessages, fields);
						// criticalFieldsFound = checkForCriticalFields(errorMessages, fields);
						if (criticalFieldsFound) {
							List<String> filteredMessages = errorMessages.stream()
									.filter(msg -> fields.stream().anyMatch(msg::contains))
									.collect(Collectors.toList());

							FacesContext.getCurrentInstance().addMessage("grALC", new FacesMessage(
									FacesMessage.SEVERITY_FATAL, "🛑 Erreur de validation XSD - Champs critiques",
									"<html>" + "<p>Certains champs critiques présentent des erreurs de structure XML :</p>"
											+ "<ul style='margin-left: 15px;'>"
											+ formatErrorMessagesAsHtml(filteredMessages) + "</ul>" + "<hr/>"
											+ "<p>Veuillez corriger ces champs pour que le fichier puisse être accepté.</p>"
											+ "</html>"));

							LOGGER.error("Critical ALC/Transaction XSD errors found and filtered: " + filteredMessages);
							LOGGER.error("CriticalALC/Transaction XSD errors found ALL: " + errorMessages);
							return "false but xsd errors - Critical fields found";
						}

					} else {
						LOGGER.info("No critical fields defined, skipping critical field check.");
					}

					/*
					 * removed 15/8/25 // Now handle remaining non-critical XSD errors if
					 * (xsd_error_show.equalsIgnoreCase("o")) { LOGGER.
					 * info("Global xsd alc Show XSD Message - xsd_err_show - exists for user: " +
					 * sessionMB.getCurrentUser());
					 * LOGGER.info("XSD errors found and displayed as xsd_error_show is 'o' : " +
					 * errorMessages);
					 * 
					 * FacesContext.getCurrentInstance().addMessage("grALC", new FacesMessage(
					 * FacesMessage.SEVERITY_WARN, "⚠️ Avertissement: validation XSD", "<html>" +
					 * "<p>Si aucun message de confirmation indiquant que le fichier a été téléversé avec succès n’apparaît et que vous voyez uniquement <strong>Avertissement: validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
					 * +
					 * "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises ou des données mal formatées.</p>"
					 * +
					 * "<p>Vous pouvez ignorer ce message si vous jugez que ces erreurs ne sont pas valides, sinon veuillez contacter votre interlocuteur .</p>"
					 * + "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>" ) ); } else
					 * { LOGGER.
					 * info("XSD errors found but not displayed as xsd_error_show is  'n' for user: "
					 * + sessionMB.getCurrentUser());
					 * LOGGER.info("XSD errors found but not displayed as xsd_error_show is  'n' : "
					 * + errorMessages); }
					 */

					return "true but xsd ALC/Transaction errors exist";

				} else {
					System.err.println("in global xsd alc xsd validatio not equal n: " + alc_xsd_activer);
					LOGGER.info(
							"Global ALC/Transaction xsd validation equal o, parameter - alc_xsd_activer - return XSD FALSE file not accepted for user: "
									+ sessionMB.getCurrentUser());
					// FacesContext.getCurrentInstance().addMessage(null, new
					// FacesMessage(FacesMessage.SEVERITY_FATAL, "XSD Validation Error",
					// String.join("\n", errorMessages)));
					FacesContext.getCurrentInstance().addMessage("grALC",
							new FacesMessage(FacesMessage.SEVERITY_FATAL, "🛑 Erreur de validation XSD", "<html>"
									+ "<p>Si aucun message de confirmation indiquant que le fichier a été téléversé avec succès n’apparaît et que vous voyez uniquement <strong>Erreur de validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
									+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises .</p>"
									+ "<p>Si vous ne parvenez pas à corriger ces erreurs, veuillez contacter votre interlocuteur .</p>"
									+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));

					return String.join("\n", errorMessages);

				}

			}
		} catch (IOException | SAXException ex) {
			errorMessages.add("Error occurred during validation ALC/Transaction: " + ex.getMessage());
			LOGGER.info("Global ALC/Transaction XSD validation, Error occurred during XSD validation for user:  "
					+ sessionMB.getCurrentUser(), ex);
			// FacesContext.getCurrentInstance().addMessage(null,new
			// FacesMessage(FacesMessage.SEVERITY_FATAL, "Error occurred during XSD
			// validation ", String.join("\n", errorMessages)));
			FacesContext.getCurrentInstance().addMessage("grALC",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "⚠️ Erreur de validation XSD", "<html>"
							+ "<p><strong>Erreur de validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
							+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises .</p>"
							+ "<p>Si vous ne parvenez pas à corriger ces erreurs, veuillez contacter votre interlocuteur .</p>"
							+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));

			// ex.printStackTrace();
			return String.join("\n", errorMessages);
		} finally {
			try {
				if (xml != null) {
					xml.close(); // Ensure the input stream is closed
				}
			} catch (IOException e) {
				LOGGER.info(
						"Global ALC/Transaction XSD validation, Error occurred during XSD validation in finally XML close for user:  "
								+ sessionMB.getCurrentUser(),
						e);
			}
		}
	}

	private String formatErrorMessagesAsHtml(List<String> errors) {
		String allErrors = String.join(" ", errors);
		return Arrays.stream(allErrors.split("(?=Ligne \\d+, Colonne \\d+: XSD:)")).map(msg -> "• " + msg.trim())
				.collect(Collectors.joining("<br/>"));
	}

	private String formatBusinessErrorsAsHtml(List<String> errors) {
		return errors.stream().map(err -> "• " + err).collect(Collectors.joining("<br/>"));
	}

	// Method to check if any error message involves a critical field
	private boolean checkForCriticalFields(List<String> errorMessages, List<String> criticalFields) {
		for (String errorMessage : errorMessages) {
			for (String criticalField : criticalFields) {
				if (errorMessage.contains(criticalField)) {
					return true;
				}
			}
		}
		return false;
	}

	private String formatErrorMessages(List<String> errors) {
		return String.join("\n", errors).replaceAll("(\\s*)Line", "\nLine") // ensures new line before each "Line"
				.trim(); // optional: remove leading/trailing whitespace
	}

	/**
	 * Splits a message into chunks of a given max length using ' | ' as a
	 * delimiter.
	 */
	private List<String> splitMessageByPipe(String message, int maxLength) {
		List<String> result = new ArrayList<>();
		String[] parts = message.split(" \\| "); // Split by ' | '

		StringBuilder currentPart = new StringBuilder();
		for (String part : parts) {
			if (currentPart.length() + part.length() + 3 <= maxLength) { // +3 for " | "
				if (currentPart.length() > 0) {
					currentPart.append(" | ");
				}
				currentPart.append(part);
			} else {
				result.add(currentPart.toString());
				currentPart = new StringBuilder(part);
			}
		}

		if (currentPart.length() > 0) {
			result.add(currentPart.toString());
		}

		return result;
	}

	public String validateAgainstXSD(InputStream xml) throws ParserConfigurationException, IOException, SAXException {
		try {
			SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
			Schema schema = factory.newSchema(
					new File(fuzzyFileSelected.getDtdPath_schemaPath() + fuzzyFileSelected.getDtdName_schemaName()));
			Validator validator = schema.newValidator();
			validator.validate(new StreamSource(xml));
			return "true";
		} catch (Exception ex) {
			System.err.println("valid xsd error");
			ex.printStackTrace();
			return "false";
		}
	}

	public String isValidFormat(String format, String value) {
		LocalDate ldt = null;
		String ret = null, ret1 = null;
		DateTimeFormatter fomatter = DateTimeFormatter.ofPattern(format).withResolverStyle(ResolverStyle.STRICT);

		try {
			ldt = LocalDate.parse(value, fomatter);
			String result = ldt.format(fomatter);
			if (result.equals(value)) {
				ret = "true";
			}
			// return result.equals(value);
		} catch (DateTimeParseException e) {
			// e.printStackTrace();
			// System.err.println("date time parser");
			// return false;
			if (e.getErrorIndex() == 0) {
				// System.err.println("erro index ==0");
				if (e.getMessage() != null) {
					// System.err.println("erro index ==0 message not null: "+e.getMessage());
					ret = e.getMessage();
				}
			} else {
				// System.err.println("erro index not 0");
				// System.err.println("erro index not 0 : "+e.getErrorIndex());
				// System.err.println("erro index not 0 : "+e.getMessage());
				// System.err.println("erro index not 0 : "+e.getLocalizedMessage());
				// ret=value.substring(0, e.getErrorIndex()+1);
				ret = e.getLocalizedMessage();
			}
		}
		return ret;
	}

	public BigDecimal isValidMnt(BigDecimal mnt1, BigDecimal mnt2, String mon) {
		BigDecimal result = null;
		if (mon.contains("DZD")) {
			result = mnt1.divide(mnt2, 2, RoundingMode.HALF_UP);
			// result=mnt1.divide(mnt2,2, new MathContext(17));
		} else {
			result = mnt1.multiply(mnt2).setScale(2, RoundingMode.HALF_UP);
			// removed 12/06/26 System.err.println("result: " + result);
			// result.setScale(2);
			// removed 12/06/26 System.err.println("result 2 : " + result);
		}
		// System.err.println("res: "+result);
		// System.err.println("res: "+result.setScale(17, RoundingMode.HALF_UP));
		return result;// .setScale(17, RoundingMode.HALF_UP);
	}

	public String isValideTypeOperateur(int code, String codeOperateur, Map<Integer, String> map1) {
		String resOp = null;
		String g = map1.get(code);
		// removed 12/06/26 System.err.println("code op: " + codeOperateur);
		switch (g) {
		case "15":
			if (codeOperateur.length() == 15) {
				resOp = "true";
			} else {
				resOp = "false";
			}
			break;

		case "0":
			if (codeOperateur.equals("0") || codeOperateur.length() == 15) { // change 11/8/21
				resOp = "true";
			} else {
				resOp = "false";
			}
			break;
		case "1":
			if (codeOperateur.equals("1") || codeOperateur.length() == 15) { // change 11/8/21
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
			// removed 12/06/26 System.err.println("is valid tarif: " + tarif_douanier);
			if (tarif.length() == Integer.valueOf(tarif_douanier)) {// 4 //8
				if (tarif.matches("[0-9]+")) { // added 24/10/21
					// removed 12/06/26 System.err.println("tarif douaniers sur 4 est que des digit");
					return true;
				}

				// return true;
			}
			break;

		case "":
		case " ":
			return false;
		default:
			// removed 12/06/26 System.err.println("default: " + tarif + " " + rubrique);
			if (tarif.equalsIgnoreCase("STD"))
				return true;
			break;
		}
		return false;
	}

	public String isValidNdomiciliation(String nDomiciliation, String mon, List<String> liWilaya, List<String> liBank,
			String codeBank, String ldt, List<String> liNatureContrat, DateTimeFormatter fomatter)
			throws Exception, DateTimeParseException {
		String retNdom = null, monnai = null;
		boolean traitDate = true;
		LocalDate localDate = null;
		try {
			localDate = LocalDate.parse(ldt, fomatter);

			// String result = ldt.format(fomatter);

		} catch (DateTimeParseException e) {
			traitDate = false;
		}

		if (nDomiciliation.length() == 21) {
			String wilaya = nDomiciliation.substring(0, 2);

			String bank = nDomiciliation.substring(2, 4);
			char trimestre = nDomiciliation.charAt(10);
			String tr = String.valueOf(trimestre);
			// removed 12/06/26 System.err.println("trimestre dom: " + trimestre);
			String natureContrat = nDomiciliation.substring(11, 13);

			String annne = nDomiciliation.substring(6, 10);

			retNdom = "true";
			if (mon.contains("DZD")) {
				monnai = "DZD";
			} else {
				monnai = mon;
			}

			if (!(liWilaya.stream().filter(i -> i.equalsIgnoreCase(wilaya)).findAny().isPresent())) {
				// removed 12/06/26 System.err.println("le code wilaya existe ds la list");
				if (retNdom.contains("false")) {
					retNdom = retNdom + " le code Wilaya est faux";
				} else {
					retNdom = "falsele code Wilaya est faux";
				}

			}

			if ((liBank.contains(bank))) {
				if (!(bank.equalsIgnoreCase(codeBank))) {
					if (retNdom.contains("false")) {
						retNdom = retNdom + " code Bank Bordereau est : " + codeBank
								+ " qui est different du code Bank N° domiciliation qui est: " + bank;
					} else {
						retNdom = "falsecode Bank Bordereau est :" + codeBank
								+ " qui est different du code Bank N° domiciliation qui est: " + bank;
					}
				}
			} else {
				if (retNdom.contains("false")) {
					retNdom = retNdom + " le code Bank est faux";
				} else {
					retNdom = "falsele code Bank est faux";
				}
			}

			if (traitDate) {
				int year1 = localDate.getYear();
				int trimestre1 = localDate.get(IsoFields.QUARTER_OF_YEAR);
				/* // removed 12/06/26
				 * 
				 * System.err.println("trimestre 1: " + trimestre1);
				 * System.err.println("trimestre dom: " + trimestre);
				 * System.err.println("anné bordereau: " + year1);
				 * System.err.println("anné dom: " + annne);
				 */
				if (year1 < Integer.valueOf(annne)) {
					if (retNdom.contains("false")) {
						retNdom = retNdom + " Année N° domiciliation ne peut etre supérieur à celle du bordereau";
					} else {
						retNdom = "falseAnnée N° domiciliation ne peut etre supérieur à celle du bordereau";
					}
				} else if (year1 == Integer.valueOf(annne)) {
					if (trimestre1 < Integer.valueOf(tr)) {
						// removed 12/06/26 System.err.println(	"trimestre border < trimestre dom: " + (trimestre1 < Integer.valueOf(trimestre)));
						if (retNdom.contains("false")) {
							retNdom = retNdom + " Trimestre N° domiciliation est supérieur à celui du bordereau";
						} else {
							retNdom = "falseTrimestre N° domiciliation est supérieur à celui du bordereau";
						}
					}

				}

				/* change 21/03/2021 */
				/*
				 * if (year1 != Integer.valueOf(annne)) { if (retNdom.contains("false")) {
				 * retNdom = retNdom + " Année N° domiciliation diff de celle du bordereau"; }
				 * else { retNdom = "falseAnnée N° domiciliation diff de celle du bordereau"; }
				 * }
				 */

				/*
				 * if (trimestre1 < Integer.valueOf(tr)) {
				 * System.err.println("trimestre 1 < trimestre: " + (trimestre1 <
				 * Integer.valueOf(trimestre))); if (retNdom.contains("false")) { retNdom =
				 * retNdom + " Trimestre N° domiciliation est inferieur à celui du bordereau"; }
				 * else { retNdom =
				 * "falseTrimestre N° domiciliation est inferieur à celui du bordereau"; } }
				 */

				/*           */
			} else {
				if (retNdom.contains("false")) {
					retNdom = retNdom
							+ " Année N° domiciliation est Trimestre ne peuvent etre valider car la date valeur est incorrect";
				} else {
					retNdom = "falseAnnée N° domiciliation est Trimestre ne peuvent etre valider car la date valeur est incorrect";
				}
			}

			if (!(liNatureContrat.contains(natureContrat))) {
				if (retNdom.contains("false")) {
					retNdom = retNdom + " la Nature du contrat est introuvable ";
				} else {
					retNdom = "falsela Nature du contrat est introuvable";
				}
			}
			/*// removed 12/06/26
			 * 
			 * System.err.println("nd mon: " + nDomiciliation.substring(18, 21));
			 * System.err.println("mon bordereau: " + mon); System.err.println("mon new : "
			 * + monnai);
			 */
			if (!(nDomiciliation.substring(18, 21).equalsIgnoreCase(monnai))) {
				// removed 12/06/26 System.err.println("n domiciliation et monnaie non synchro");
				if (retNdom.contains("false")) {
					retNdom = retNdom + " la Monnaie Bordereau " + monnai
							+ " est différente de celle du N°domiciliation qui est :"
							+ nDomiciliation.substring(18, 21);
				} else {
					retNdom = "falsela Monnaie Bordereau " + monnai
							+ " est différente de celle du N°domiciliation qui est :"
							+ nDomiciliation.substring(18, 21);
				}

				// retNdom="false+Monnaie diff";
				// retNdom="true";

			} /*
				 * else { System.out.
				 * println("les trois dernier -->mon non synchro avec monnaie bordereau");
				 * retNdom="mon non synchro avec monnaie bordereau;false";
				 * 
				 * }
				 */

		} else if (nDomiciliation.equalsIgnoreCase("ND")) {
			// removed 12/06/26 System.err.println("n°domiciliation est non domicilier");
			retNdom = "true";
		} else {
			// removed 12/06/26 System.err.println("n°domiciliation n'est pas en 21 position et non égale à ND");

			retNdom = "falsen°domiciliation n'est pas en 21 position et non egale à ND";
		}

		return retNdom;
	}

	public void onComplete() {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Progress Completed"));
	}

	private Integer updateProgress(Integer progress, int siz, int k) {
		if (progress == null) {
			progress = 0;
			// System.err.println("up: null" + progress);
		} else {
			// System.err.println("up: k " + k + " progress: +progress");
			progress = progress + k; // (int)(Math.random() * 35);

			if (progress > 100)
				progress = 100;
		}
		// System.out.println("up: " + progress);
		return progress;
	}

	public void preProcessPDF(Object document) throws IOException, BadElementException, DocumentException {

		// Document pdf=new Document(PageSize.A4.rotate(), 0, 0, 0, 0) ;

		Document pdf = (Document) document;
		pdf.setPageSize(PageSize.A4.rotate());
		pdf.open();

		// pdf.newPage();
		// Rectangle r=new Rectangle(595 , 842);
		// pdf.setPageSize(PageSize.A4.rotate());
		// pdf.setMargins(0f, 0f, 0f, 0f);
		// pdf.setMargins(0, 0, 0, 0);
		ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
				.getContext();
		// change 21/03/2021 String logo = servletContext.getRealPath("/") +
		// File.separator + "resources" + File.separator + "images"+ File.separator +
		// "banq" + File.separator + "BNA_S32.png";
		// System.err.println("log: " + logo);
		URL im = servletContext.getResource("/resources/images/banq/BNA_S32.png");
		// URL
		// url=this.getClass().getClassLoader().getResource("/resources/images/banq/BNA_S32.png");
		// removed 12/06/26 System.err.println("im: " + im);
		/*
		 * pdf.addCreationDate(); pdf.addAuthor("Bank of Algeria");
		 * pdf.addHeader("head", "Bank of Algeria");
		 */
		Image image = Image.getInstance(im);
		// image.scaleAbsolute(150f, 30f);
		PdfPCell c = new PdfPCell();
		c.setBorder(PdfPCell.NO_BORDER);

		PdfPTable pdfT = new PdfPTable(3);
		pdfT.setWidthPercentage(100);
		PdfPCell c1 = new PdfPCell(image, false);
		c1.setPadding(0);
		c1.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
		c1.setBorder(PdfPCell.NO_BORDER);
		pdfT.addCell(c1);

		pdfT.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		pdfT.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
		pdfT.addCell(new Phrase("Bank of Algeria"));

		pdfT.addCell(new Phrase("Alger le: " + LocalDate.now()));
		pdf.add(pdfT);

		// pdf.add(Image.getInstance(im));

		/*
		 * Paragraph p=new Paragraph(); p.setAlignment(Element.ALIGN_CENTER); Chunk
		 * c=new Chunk("Banque of Algeria"); p.add(c);
		 * 
		 * pdf.add(p);
		 */
	}

	public void preProSuccessPDF(Object document) throws IOException, BadElementException, DocumentException {

		// Document pdf=new Document(PageSize.A4.rotate(), 0, 0, 0, 0) ;

		Document pdf = (Document) document;
		pdf.setPageSize(PageSize.A4.rotate());
		pdf.setMargins(0f, 0f, 0f, 0f);
		pdf.open();

		ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
				.getContext();
		// change 21/03/2021 String logo = servletContext.getRealPath("/") +
		// File.separator + "resources" + File.separator + "images"+ File.separator +
		// "banq" + File.separator + "BNA_S32.png";
		// System.err.println("log: " + logo);
		URL im = servletContext.getResource("/resources/images/banq/BNA_S32.png");
		// URL
		// url=this.getClass().getClassLoader().getResource("/resources/images/banq/BNA_S32.png");
		// removed 12/06/26 System.err.println("im: " + im);
		/*
		 * pdf.addCreationDate(); pdf.addAuthor("Bank of Algeria");
		 * pdf.addHeader("head", "Bank of Algeria");
		 */
		Image image = Image.getInstance(im);
		// image.scaleAbsolute(150f, 30f);
		PdfPCell c = new PdfPCell();
		c.setBorder(PdfPCell.NO_BORDER);

		PdfPTable pdfT = new PdfPTable(3);
		pdfT.setWidthPercentage(100);
		PdfPCell c1 = new PdfPCell(image, false);
		// c1.setPadding(0);
		c1.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
		c1.setBorder(PdfPCell.NO_BORDER);
		pdfT.addCell(c1);

		pdfT.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		pdfT.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
		pdfT.addCell(new Phrase("Bank of Algeria"));

		pdfT.addCell(new Phrase("Alger le: " + LocalDate.now()));
		pdf.add(pdfT);

		// pdf.add(Image.getInstance(im));

		/*
		 * Paragraph p=new Paragraph(); p.setAlignment(Element.ALIGN_CENTER); Chunk
		 * c=new Chunk("Banque of Algeria"); p.add(c);
		 * 
		 * pdf.add(p);
		 */
	}

	public void increment() {
		// removed 12/06/26 System.err.println("increm: " + progress);
		// progress++;
		// removed 12/06/26 System.err.println("increm 1: " + progress);
	}

	public String checkFile() {
		// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation()); // added 14/4/25
		// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());
		String realName = null, dateArret = null;
		che = "n";
		defProv = true; // showHide=true;
		// setDefProv(true); setShowHide(true);
		definitive = "Définitif";
		fileHash = null; // added 14/8/25		
		String checkName = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("filenameCheck");
		LOGGER.info("ds check -- name: " + checkName); // System.err.println("ds check -- name: " + checkName);
		String type = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("type");
		LOGGER.info("ds check -- type: " + type); // System.err.println("ds check -- type: " + type);
		String lastModified = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("lastM");
		// removed 03/06/26 System.err.println("ds check -- last m: " + lastModified);
		if (fuzzyFileSelected.getCodeFile().equalsIgnoreCase("ALC")|| fuzzyFileSelected.getCodeFile().equalsIgnoreCase("ALU")) {
			// System.err.println("alc || ALU ");
			activeStep          = 0;     generatePdfMode     = "NONE";       pdfFsVisible        = false;       pdfDecAsyncLaunched = false;       pdfErrAsyncLaunched = false;    progressState       = "HIDDEN";
	        progressStateMap.clear();	        progress2           = 0;	        cleanUploadSession();
	        LOGGER.info("checkFile: reset état serveur ALC pour user: {}", sessionMB.getCurrentUser());
			String fileResult = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap()	.get("result");
			if (fileResult == null || fileResult.trim().isEmpty()) {
				LOGGER.info("Base64 content is empty. File could not be read on client side with name: " + checkName);
				// System.err.println("file base");
			} else {

				try {
					filename = checkName;
					// Decode the Base64 content from the client
					byte[] decodedBytes = Base64.getDecoder().decode(fileResult);
					// removed 25/03/26 String debugXml = new String(decodedBytes,
					// StandardCharsets.UTF_8);
					// System.out.println(debugXml);
					if (decodedBytes.length > 3 && decodedBytes[0] == (byte) 0xEF && decodedBytes[1] == (byte) 0xBB
							&& decodedBytes[2] == (byte) 0xBF) {
						// removed 08/07/26 System.err.println("decod");
						LOGGER.info("UTF-8 BOM detected");
					}

					InputStream decodedXmlInputStreamCharset = new ByteArrayInputStream(decodedBytes);
					String detectedCharset = CharsetDetectorUtils.detectCharset(decodedXmlInputStreamCharset);
					LOGGER.info("Detected CharSet: " + detectedCharset);
					String xmlDeclaredEncoding = CharsetDetectorUtils
							.detectXmlDeclaredEncoding(decodedXmlInputStreamCharset, detectedCharset);
					LOGGER.info("Encodage déclaré dans l'en-tête XML : " + xmlDeclaredEncoding); // System.out.println("Encodage
																									// déclaré dans
																									// l'en-tête XML : "
																									// +
																									// xmlDeclaredEncoding);

					String charSetMessage = null;
					if (xmlDeclaredEncoding != null && detectedCharset != null
							&& !xmlDeclaredEncoding.equalsIgnoreCase(detectedCharset)) {
						LOGGER.info(
								"xmlDeclaredEncoding != null && detectedCharset != null && !xmlDeclaredEncoding.equalsIgnoreCase(detectedCharset)");
						charSetMessage = "⚠️ Incohérence détectée : l'encodage réel est " + detectedCharset
								+ " alors que le XML annonce " + xmlDeclaredEncoding + ".\n"
								+ "➡️ Il est préférable de déclarer et d'utiliser UTF-8 pour une meilleure compatibilité.";
					} // charSetMessage = "Attention : le fichier XML est déclaré en UTF-8 mais encodé
						// en UTF-16 LE BOM.";

					if (charSetMessage != null) {
						LOGGER.info("charSetMessage not null show message"); // System.err.println("charset not null
																				// show message");
						FacesContext.getCurrentInstance().addMessage("msgs",
								new FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !", charSetMessage));
					}
					if ("o".equalsIgnoreCase(verif_hash) && decodedBytes.length <= base64Size) {
						LOGGER.info("Verif Hash is Activated et && decodedBytes.length <= base64Size: " + base64Size);
						// Hash the file content (use SHA-256 as an example)
						fileHash = hashFileContent(decodedBytes);
						boolean hashExists = isFileHashExists(fileHash);
						if (hashExists) {
							// System.out.println("File hash already exists.");
							LOGGER.info("Duplicate file detected. Hash already exists: {}", fileHash);

							if (!"o".equalsIgnoreCase(block_hash)) {
// if(block_hash == null || block_hash.equalsIgnoreCase("n")) {
								LOGGER.info("Duplicate file detected. Blocking is NO");
								// Showing a warning message in the JSF UI
								// FacesContext.getCurrentInstance().addMessage("msgs",new
								// FacesMessage(FacesMessage.SEVERITY_WARN,"Attention !","Un fichier avec le
								// même contenu que : " + fuzzyFileSelected.getFilesname() + " a déjà été
								// téléversé."));
								String fileName = fuzzyFileSelected.getFilesname();
								String warningMessage = "Un fichier avec le même contenu que : " + fileName
										+ " a déjà été téléversé. Veuillez vérifier à votre niveau avant de procéder. "
										+ "Si vous êtes certain de votre action, vous pouvez ignorer ce message, "
										+ "sinon, merci de contacter votre interlocuteur.";
								FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
										FacesMessage.SEVERITY_WARN, " ⚠️ Attention !", warningMessage));
								LOGGER.info("Fichier en double détecté pour l'utilisateur [{}] : {}",
										sessionMB.getCurrentUser(), warningMessage);
							} else {
								LOGGER.info("Duplicate file detected. Blocking is YES and return che as undefined");
								String fileName = fuzzyFileSelected.getFilesname();
								// String fatalMessage = "Un fichier avec le même contenu que : " + fileName + "
								// a déjà été téléversé. Veuillez vérifier à votre niveau avant de procéder. " +
								// "sinon, merci de contacter votre interlocuteur.";
								String fatalMessage = "Le fichier que vous tentez de téléverser (" + fileName + "). "
										+ "possède un contenu identique à un fichier déjà soumis. "
										+ "Par mesure de sécurité, le téléversement a été bloqué. "
										+ "Veuillez vérifier le fichier ou contacter votre interlocuteur pour plus d'informations.";
								FacesContext.getCurrentInstance().addMessage("msgs",
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "🛑 Attention !", fatalMessage));
								che = "undefined";
								return che;
							}

						} else {
							// System.out.println("File hash is unique.");
							LOGGER.info("File hash is unique and will be processed: {}", fileHash);
						}

					}

					if ("o".equalsIgnoreCase(verif_tags)) {
						LOGGER.info("Verif TAGS is Activated !");
						// Convert byte array to String (raw XML)
						String rawXml = new String(decodedBytes, Charset.forName(detectedCharset)); // StandardCharsets.UTF_8);
																									// removed 5/6/25
						LOGGER.info(" Raw XML preview:\n" + rawXml.substring(0, Math.min(rawXml.length(), 200)));
						// 2. Log
						// LOGGER.info("Raw XML preview:\n" + new String(decodedBytes,
						// Charset.forName(detectedCharset)));
						// Map<String, String> tagMap = new HashMap<>(); tagMap.put("nomBeneficiaire",
						// "NomBeneficiaire"); tagMap.put("prenomBeneficiaire", "PrenomBeneficiaire");
						// tagMap.put("NumeroPasseport", "NumeroPassport");
						// tagMap.put("DateNaissanceBeneficiare", "DateNaissanceBeneficiaire");
						// Create the validator instance with the tag map
						// XmlTagValidator validator = new XmlTagValidator(tagMap); //
						// ******************************** removed all map 11/6/25

						// Validate and fix the XML
						// XmlTagValidator.XmlTagValidationResult validationResult =
						// validator.validateAndFixXmlTags(rawXml);

						// Check if there are warnings
						/*
						 * if (validationResult.hasWarnings()) {
						 * LOGGER.info("Tag casing/wrong tag warnings:");
						 * validationResult.getWarnings().forEach(LOGGER::warn); }
						 */

						// Get the fixed XML
						// String fixedXml = validationResult.getFixedXml();
						// Load valid tags from JSON config
						String json = "{\"compareFields\": [\"NinBeneficiaire\", \"NumeroPassport\", \"NomBeneficiaire\", \"PrenomBeneficiaire\", \"DateNaissanceBeneficiaire\", \"CodeMoyenTransport\", \"MoyenTransport\", \"CodePostFrontalier\", \"DesignationPosteFrontalier\", \"DateAllez\", \"DateRetour\", \"CodePaysVisiter\", \"PaysVisiter\", \"Monnaie\", \"Montant\", \"ContreValeur\", \"Cours\", \"NINTuteur\", \"NomTuteur\", \"PrenomTuteur\"]}";
						// ObjectMapper mapper = new ObjectMapper(); JsonNode node =
						// mapper.readTree(json); JsonNode compareFields = node.get("compareFields");
						// Set<String> validTags = new HashSet<>(); compareFields.forEach(f ->
						// validTags.add(f.asText())); // *************** removed 11/6/25

						Set<String> expectedTags = new LinkedHashSet<>(Arrays.asList( // new HashSet<>(Arrays.asList(
								"Declaration", "CodeDeclaration", "Entete", "DateArrete", "EtablissementDeclarant",
								"Details", "Agence", "Beneficiaires"// removed 23/4/25 , "DateOctroiChange",
																	// "NomBeneficiaire",
						// "PrenomBeneficiaire", "NumeroPassport", "DateNaissanceBeneficiaire",
						// "CodeMoyenTransport", "MoyenTransport", "CodePostFrontalier",
						// "DesignationPosteFrontalier", "DateAllez", "DateRetour", "CodePaysVisiter",
						// "PaysVisiter", "Monnaie", "Montant", "ContreValeur", "Cours"
						// ,"Tuteur","NINTuteur", "NomTuteur", "PrenomTuteur"
						));

						Map<String, Set<String>> expectedAttributes = new HashMap<>();
						expectedAttributes.put("Agence", new HashSet<>(Arrays.asList("CodeAgence")));
						expectedAttributes.put("Beneficiaires", new HashSet<>(Arrays.asList("NINBeneficiaire")));

						if (fuzzyFileSelected.getCodeFile().equalsIgnoreCase("ALU")) {
							System.err.println("yes alu add id");
							expectedAttributes.put("Declaration", new HashSet<>(Arrays.asList("id")));
						}

						// List<TagWarning> tagWarnings =XmlTagChecker.getUnknownTagsWithValues(rawXml,
						// validTags);
						dz.ba.portail.util.XmlTagChecker checker = new dz.ba.portail.util.XmlTagChecker();
						// List<XmlTagChecker.TagWarning> warnings = checker.checkUnknownTags(rawXml,
						// validTags);
						Integer ageMineur = 19; // default fallback
						try {
							if (alc_age_mineur != null && !alc_age_mineur.trim().isEmpty()) {
								ageMineur = Integer.parseInt(alc_age_mineur.trim());
							}
						} catch (NumberFormatException e) {
							LOGGER.info("Paramètre 'alc_age_mineur' invalide : fallback 18"); // System.err.println("Paramètre
																								// 'alc_age_mineur'
																								// invalide : fallback
																								// 18");
						}
						dz.ba.portail.util.XmlTagChecker.XmlCheckResult result = checker
								.checkUnknownTagsAndAttributes(rawXml, expectedTags, expectedAttributes, ageMineur);

						boolean hasWarnings = !result.tagWarnings.isEmpty() || !result.attributeWarnings.isEmpty()
								|| !result.missingTagWarnings.isEmpty() || !result.missingAttributeWarnings.isEmpty()
								|| !result.tagFormatWarning.isEmpty();
//						if (!result.tagWarnings.isEmpty() || !result.attributeWarnings.isEmpty() || !result.missingTagWarnings.isEmpty() || !result.missingAttributeWarnings.isEmpty() || !result.tagFormatWarning.isEmpty()) {
						if (hasWarnings) {
							LOGGER.info("Tag warnings: " + result.tagWarnings.size());// System.err.println("Tag
																						// warnings: " +
																						// result.tagWarnings.size());
							// result.tagWarnings.forEach(System.out::println);
							result.tagWarnings.forEach(w -> LOGGER.info(w.toString()));
							LOGGER.info("Attribute warnings: " + result.attributeWarnings.size()); // System.err.println("
																									// Attribute
																									// warnings: " +
																									// result.attributeWarnings.size());
							// result.attributeWarnings.forEach(System.out::println);
							result.attributeWarnings.forEach(w -> LOGGER.info(w.toString()));

							LOGGER.info("Missing tag warnings: " + result.missingTagWarnings.size()); // System.err.println("
																										// Missing tag
																										// warnings: " +
																										// result.missingTagWarnings.size());
							// result.missingTagWarnings.forEach(w -> System.err.println(w.tag));
							result.missingTagWarnings.forEach(w -> LOGGER.info("Missing tag: " + w.tag));

							LOGGER.info("Missing attribute warnings: " + result.missingAttributeWarnings.size()); // System.err.println("
																													// Missing
																													// attribute
																													// warnings:
																													// "
																													// +
																													// result.missingAttributeWarnings.size());
							// result.missingAttributeWarnings.forEach(System.err::println);
							result.missingAttributeWarnings.forEach(w -> LOGGER.info(w.toString()));

							LOGGER.info("Tag format warnings: " + result.tagFormatWarning.size()); // System.err.println("
																									// Tag format
																									// warnings: " +
																									// result.tagFormatWarning.size());
							// result.tagFormatWarning.forEach(System.out::println);
							result.tagFormatWarning.forEach(w -> LOGGER.info(w.toString()));

							// String errorNotificationBody = "Check Tags Alert" + "<p> for user
							// "+sessionMB.getCurrentUser()+"</p>"+" Error like for the user :
							// "+userErrorMessage;
							/* emailBody begin */

							// String errorNotificationBody = emailBody.toString();

							/* email Body END */
							// removed 19/6/25 String errorNotificationBody =
							// XmlReportBuilder.buildEmailBody(result, checkName);

							String errorNotificationBody = XmlReportBuilder.buildEmailHtmlBody(result, checkName);
//System.err.println("email error notif new : "+errorNotificationBody);
							// removed
							String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
									+ " --- TAGS ";
							// System.err.println("emai: "+email_address+" ema_1: "+email_address_to_1);

							// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
							// email_address_to_1, fuzzyFileSelected, sessionMB,
							// errorNotificationBody,emailSubject,"o","x");
							mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1,
									fuzzyFileSelected, sessionMB.getCurrentUser(), sessionMB.getEmailUser(),
									sessionMB.getOrg_abreviation(), errorNotificationBody, emailSubject, "o", "x",
									null);
							// removed 17/7/25 if ("o".equalsIgnoreCase(block_tags) ||
							// "ALU".equalsIgnoreCase(fuzzyFileSelected.getCodeFile())) {
							if ("ALU".equalsIgnoreCase(fuzzyFileSelected.getCodeFile())) {
								if ("o".equalsIgnoreCase(block_tags)) {
									LOGGER.info(
											"Des balises ou attributs XML inconnus, manquants, avec des valeurs incorrect ont été détectés et le mode BLOCK est Activé et un UPDATE -- ALU -- et return che as undefined");
									FacesContext.getCurrentInstance().addMessage("grALC",
											XmlReportBuilder.buildFatalReportMessage(result));
									che = "undefined";
									return che;
								} else { // addded 17/7/25
									LOGGER.info(
											"Des balises ou attributs XML inconnus, manquants, avec des valeurs incorrect ont été détectés et le mode BLOCK est DESActivé et un UPDATE -- ALU -- Continue");
									FacesContext.getCurrentInstance().addMessage("grALC",
											XmlReportBuilder.buildFatalReportMessage(result));
								}

							} else {
								LOGGER.info(
										"Des balises ou attributs XML inconnus, manquants, avec des valeurs incorrect ont été détectés et le mode BLOCK n'est pas Activé ou non un UPDATE -- ALU -- ");
								FacesContext.getCurrentInstance().addMessage("grALC",
										XmlReportBuilder.buildWarningReportMessage(result, checkName));

								/* added 2/7/25 */
								if ("ALC".equalsIgnoreCase(fuzzyFileSelected.getCodeFile())
										&& "o".equalsIgnoreCase(alc_verif_before)) { // removed 2/7/25 block_tags_alc))
																						// {
									LOGGER.info(
											"Vérification ALC spécifique avant upload activée dans TAGS HasWarning.");

									if ("o".equalsIgnoreCase(block_tags_alc)) {
										LOGGER.info(
												"ALC TAGS HasWarning, and block_tags_alc is Activated return che = undefined");
										FacesContext.getCurrentInstance().addMessage("grALC",
												XmlReportBuilder.buildFatalReportMessage(result));
										che = "undefined";
										return che;
									} else {
										LOGGER.info(
												"ALC TAGS HasWarning, and block_tags_alc is Desactivated continue Business Check");
										// ===> Ton code de parsing+check ALC <===
										InputStream decodedXmlInputStream1 = new ByteArrayInputStream(decodedBytes);
										List<String> businessErrors = new ArrayList<>();
										List<String> lowErrors = new ArrayList<>();
										Declaration declaration_ALC = aLCService.parseAndSaveXml(decodedXmlInputStream1,
												null, businessErrors, sessionMB.getCode_organisme(), lowErrors,
												check_benefID, sessionMB.getId_organisme(), fileHash,
												sessionMB.getCurrentUser(), sessionMB.getOrg_abreviation(),
												fuzzyFileSelected.getCodeFile(), alc_normalize, alc_start_date,
												useBenefSearchMode);
										/*
										 * added 8/7/25
										 * *****************************************************************************
										 * ** ----------------------------
										 */
										Long xmlProvidedId = declaration_ALC.getXmlProvidedId(); // This comes from
																									// @XmlAttribute
										if (xmlProvidedId != null) {
											System.err.println("ALC but id found");
											FacesContext.getCurrentInstance().addMessage("grALC", new FacesMessage(
													FacesMessage.SEVERITY_FATAL, "Attention !",
													"Veuillez vérifier le fichier XML sélectionné : il ne correspond pas à celui attendu. "
															+ "Fichier actuel : " + fuzzyFileSelected.getFilesname()
															+ " | ID présent dans la déclaration : " + xmlProvidedId
															+ "."));

											che = "undefined";
											return che;
										}
										/* end added 8/7/25 */
										if ((businessErrors != null && !businessErrors.isEmpty())
												|| (lowErrors != null && !lowErrors.isEmpty())) {
											String errorNotificationBodyTagALC = XmlReportBuilder
													.buildEmailBodyForErrors(businessErrors, lowErrors, checkName);
											String emailSubjectTagALC = !businessErrors.isEmpty()
													? sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
															+ " --- ERREURS CRITIQUES DÉTECTÉES"
													: sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
															+ " --- REMARQUES MINEURES";

											// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
											// email_address_to_1, fuzzyFileSelected, sessionMB, errorNotificationBody,
											// emailSubject, "o", "x");
											mailService.sendEmailNotificationAsync(mail, email_address,
													email_address_to_1, fuzzyFileSelected, sessionMB.getCurrentUser(),
													sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
													errorNotificationBodyTagALC, emailSubjectTagALC, "o", "x", null);
											FacesContext.getCurrentInstance().addMessage("grALC",
													XmlReportBuilder.buildErrorLevelReportMessage(businessErrors,
															lowErrors, checkName));
										}
									}

								} else {

								}
							}
						} else {
							// System.err.println("no warning tag");
							LOGGER.info("No WARNING TAGS");
							/* begin ALC Verif Before Upload */
							if ("o".equalsIgnoreCase(alc_verif_before)
									&& !"ALU".equalsIgnoreCase(fuzzyFileSelected.getCodeFile())) {
								// System.err.println("Verifier Declaration before Upload");
								LOGGER.info("Verification de la declaration before uploading, ACTIVER ------> "
										+ alc_verif_before);
								// 2. Convert to InputStream
								InputStream decodedXmlInputStream1 = new ByteArrayInputStream(decodedBytes);
								Declaration declaration_ALC = null;
								// 3. Nouvelle instance pour JAXB
								try (InputStreamReader reader = new InputStreamReader(
										new ByteArrayInputStream(decodedBytes), StandardCharsets.UTF_8)) {
									JAXBContext context = JAXBContext.newInstance(Declaration.class);
									Unmarshaller unmarshaller = context.createUnmarshaller();
									Declaration declaration = (Declaration) unmarshaller.unmarshal(reader);
									// 3. Unmarshal
									// Declaration declaration_ALC = (Declaration)
									// unmarshaller1.unmarshal(decodedXmlInputStream1);
									List<String> businessErrors = new ArrayList<>();
									List<String> lowErrors = new ArrayList<>();
									declaration_ALC = aLCService.parseAndSaveXml(decodedXmlInputStream1, null,
											businessErrors, sessionMB.getCode_organisme(), lowErrors, check_benefID,
											sessionMB.getId_organisme(), fileHash, sessionMB.getCurrentUser(),
											sessionMB.getOrg_abreviation(), fuzzyFileSelected.getCodeFile(),
											alc_normalize, alc_start_date, useBenefSearchMode);

									if (declaration_ALC != null) {
										// System.err.println("file upload declaration not null, business size:
										// "+businessErrors.size()+" low err size: "+lowErrors.size());
										LOGGER.info("File Check Name OnAddHandler declaration not null, for user : "
												+ sessionMB.getCurrentUser() + " with: businessErrors size: "
												+ businessErrors.size() + " lowErrors size: " + lowErrors.size());
										if (declaration_ALC.getDetail() != null) {
											// System.err.println("declaration.getdetails not null:
											// "+declaration_ALC.getDetail());
											// System.err.println("declaration.getdetails not null size:
											// "+declaration_ALC.getDetail().size());
											declaration_ALC.setNbrBeneficiaire(declaration_ALC.getDetail().size());
											for (Detail detail : declaration_ALC.getDetail()) {
												if (detail.getAgences() != null) {
													// System.err.println("detail.getAjence not null");
													for (Agence agence : detail.getAgences()) {
														if (agence.getBeneficiaires() != null) {
															for (Beneficiaire beneficiaire : agence
																	.getBeneficiaires()) {
																// System.err.println("new code moyen:
																// "+beneficiaire.getCodeMoyenTransport());
															}
														}
													}
												}

											}
										}

										Long xmlProvidedId = declaration_ALC.getXmlProvidedId(); // This comes from
																									// @XmlAttribute
										if (xmlProvidedId != null) {
											System.err.println("ALC but id found");
											FacesContext.getCurrentInstance().addMessage("grALC", new FacesMessage(
													FacesMessage.SEVERITY_FATAL, "Attention !",
													"Veuillez vérifier le fichier XML sélectionné : il ne correspond pas à celui attendu. "
															+ "Fichier actuel : " + fuzzyFileSelected.getFilesname()
															+ " | ID présent dans la déclaration : " + xmlProvidedId
															+ "."));
											che = "undefined";
											return che;
										}

									} /* End Verifier Declaration ALC Service Before Upload */

									if ((businessErrors != null && !businessErrors.isEmpty())
											|| (lowErrors != null && !lowErrors.isEmpty())) {
										String errorNotificationBody = XmlReportBuilder
												.buildEmailBodyForErrors(businessErrors, lowErrors, checkName);
										LOGGER.info("Email Error notif business: " + errorNotificationBody); // System.err.println("email
																												// error
																												// notif
																												// business:
																												// " +
																												// errorNotificationBody);
										// String emailSubject = sessionMB.getOrg_abreviation() + " --- " +
										// LocalDate.now() + " --- ERREURS MÉTIER";
										String emailSubject;
										if (businessErrors != null && !businessErrors.isEmpty()) {
											emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
													+ " --- ERREURS CRITIQUES DÉTECTÉES";
										} else {
											emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
													+ " --- REMARQUES MINEURES";
										}
										// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
										// email_address_to_1, fuzzyFileSelected, sessionMB,
										// errorNotificationBody,emailSubject,"o","x");
										mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1,
												fuzzyFileSelected, sessionMB.getCurrentUser(), sessionMB.getEmailUser(),
												sessionMB.getOrg_abreviation(), errorNotificationBody, emailSubject,
												"o", "x", null);
										FacesContext.getCurrentInstance().addMessage("grALC", XmlReportBuilder
												.buildErrorLevelReportMessage(businessErrors, lowErrors, checkName));
										/*
										 * if(businessErrors != null && !businessErrors.isEmpty() &&
										 * "o".equalsIgnoreCase(alc_up_block)) { LOGGER.
										 * info("businessErrors not empty est le blocage alc_up_block est activer");
										 * FacesContext.getCurrentInstance().addMessage("msgs",new
										 * FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !",
										 * "La déclaration a été bloquée en raison d’erreurs critiques.")); che =
										 * "undefined"; return che; }
										 */
									}
								} catch (Exception e) {
									// TODO: handle exception
									// System.err.println("Exception verif alc before upload ");
									LOGGER.info("Exception verif alc before upload : " + e);
									// e.printStackTrace();
								}

							} /* end if o.equal alc_verif_before */

							if ("ALU".equalsIgnoreCase(fuzzyFileSelected.getCodeFile())) {
								LOGGER.info("NO Warning ALU");
								JAXBContext context = JAXBContext.newInstance(Declaration.class);
								Unmarshaller unmarshaller = context.createUnmarshaller();
								// 2. Convert to InputStream
								InputStream decodedXmlInputStream = new ByteArrayInputStream(decodedBytes);

								/* verification declaration ALU before updates */
								// Declaration declaration_ALC = (Declaration)
								// unmarshaller1.unmarshal(decodedXmlInputStream1);
								List<String> businessErrors = new ArrayList<>();
								List<String> lowErrors = new ArrayList<>();
								Declaration declaration_ALU = aLCService.parseAndSaveXml(decodedXmlInputStream, null,
										businessErrors, sessionMB.getCode_organisme(), lowErrors, check_benefID,
										sessionMB.getId_organisme(), fileHash, sessionMB.getCurrentUser(),
										sessionMB.getOrg_abreviation(), fuzzyFileSelected.getCodeFile(), alc_normalize,
										alc_start_date, useBenefSearchMode);

								if (declaration_ALU != null) {
									// System.err.println("file upload declaration not null, business size:
									// "+businessErrors.size()+" low err size: "+lowErrors.size());
									LOGGER.info("File Check Name OnAddHandler declaration not null, for user : "
											+ sessionMB.getCurrentUser() + " with: businessErrors size: "
											+ businessErrors.size() + " lowErrors size: " + lowErrors.size());
									if (declaration_ALU.getDetail() != null) {
										// System.err.println("declaration.getdetails not null:
										// "+declaration_ALC.getDetail()); System.err.println("declaration.getdetails
										// not null size: "+declaration_ALC.getDetail().size());
										declaration_ALU.setNbrBeneficiaire(declaration_ALU.getDetail().size());
										for (Detail detail : declaration_ALU.getDetail()) {
											if (detail.getAgences() != null) {
												// System.err.println("detail.getAjence not null");
												for (Agence agence : detail.getAgences()) {
													if (agence.getBeneficiaires() != null) {
														for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
															// System.err.println("new code moyen:
															// "+beneficiaire.getCodeMoyenTransport());
														}
													}
												}
											}

										}
									}

								} /* End Verifier Declaration ALC Service Before Upload */

								/* end verif ALU */

								if ((businessErrors != null && !businessErrors.isEmpty())
										|| (lowErrors != null && !lowErrors.isEmpty())) {
									String errorNotificationBody = XmlReportBuilder
											.buildEmailBodyForErrors(businessErrors, lowErrors, checkName);
									LOGGER.info("Email Error notif business: " + errorNotificationBody); // System.err.println("email
																											// error
																											// notif
																											// business:
																											// " +
																											// errorNotificationBody);
									String emailSubject;
									if (businessErrors != null && !businessErrors.isEmpty()) {
										emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
												+ " --- ERREURS CRITIQUES DÉTECTÉES";
									} else {
										emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now()
												+ " --- REMARQUES MINEURES";
									}
									// String emailSubject = sessionMB.getOrg_abreviation() + " --- " +
									// LocalDate.now() + " --- ERREURS MÉTIER";
									// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
									// email_address_to_1, fuzzyFileSelected, sessionMB,
									// errorNotificationBody,emailSubject,"o","x");
									mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1,
											fuzzyFileSelected, sessionMB.getCurrentUser(), sessionMB.getEmailUser(),
											sessionMB.getOrg_abreviation(), errorNotificationBody, emailSubject, "o",
											"x", null);
									FacesContext.getCurrentInstance().addMessage("grALC", XmlReportBuilder
											.buildErrorLevelReportMessage(businessErrors, lowErrors, checkName));

									if (businessErrors != null && !businessErrors.isEmpty()
											&& "o".equalsIgnoreCase(alc_up_block)) {
										LOGGER.info("businessErrors not empty est le blocage alc_up_block est activer");
										FacesContext.getCurrentInstance()
												.addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL,
														"Attention !",
														"La déclaration a été bloquée en raison d’erreurs critiques."));
										che = "undefined";
										return che;
									}

								}

								if (businessErrors != null) { // removed 26/09/25 && businessErrors.isEmpty()) {
									LOGGER.info("ALU, businessErrors is EMPTY ? ------> " + (businessErrors.isEmpty())
											+ " , perform UPDATE");
									InputStream decodedXmlInputStreamNew = new ByteArrayInputStream(decodedBytes);
									Declaration declaration = (Declaration) unmarshaller
											.unmarshal(decodedXmlInputStreamNew);
									if (declaration_ALU != null) { // removed 30/6/25
																	// ************************************************************declaration!=null)
																	// {
										Long xmlProvidedId = declaration_ALU.getXmlProvidedId(); // removed 30/6/25
																									// *****************************************declaration.getXmlProvidedId();
																									// // This comes
																									// from
																									// @XmlAttribute
										if (xmlProvidedId != null) {
											List<Beneficiaire> dbBeneficiaires = aLCService
													.getBeneficiairesByDeclarationId(xmlProvidedId);
											// System.err.println("db benef: "+dbBeneficiaires.size());
											if (dbBeneficiaires.isEmpty()) {
												LOGGER.info("ALU UPDATE, no Beneficiaire found for declaration id: "
														+ xmlProvidedId);
												List<Beneficiaire> xmlBeneficiaires = DeclarationXmlUtils
														.extractAllXmlBeneficiaires(declaration_ALU);
												if (xmlBeneficiaires.isEmpty()) {
													FacesContext.getCurrentInstance().addMessage("msgs",
															new FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !",
																	"Aucun bénéficiaire trouvé dans le XML."));
													che = "undefined";
													PrimeFaces.current().ajax().update("msgs");
													return che;
												}
												// For each XML benef → query DB by code_org_real
												List<Beneficiaire> fallbackDbBenefs = new ArrayList<>();
												for (Beneficiaire xmlB : xmlBeneficiaires) {
													List<Beneficiaire> candidates = aLCService
															.searchByCodeOrgAndAttributes(xmlB,
																	sessionMB.getCode_organisme());
//beneficiaireRepository.searchByCodeOrgAndAttributes( sessionMB.getCode_organisme(), xmlB.getNinBeneficiaire(),xmlB.getNumeroPassport(),xmlB.getNomBeneficiaire(),xmlB.getPrenomBeneficiaire(),xmlB.getDateNaissanceBeneficiaire(), xmlB.getDateOctroiChange());
													fallbackDbBenefs.addAll(candidates);
												}
												if (fallbackDbBenefs.isEmpty()) {
													FacesContext.getCurrentInstance().addMessage("msgs",
															new FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !",
																	"Aucun bénéficiaire trouvé pour cette banque (Bank = "
																			+ sessionMB.getOrg_abreviation() + ")"));
													che = "undefined";
													PrimeFaces.current().ajax().update("msgs");
													return che;
												}

												/*
												 * revoir ce code removed 26/09/25
												 * *************************---------------------------
												 *******************************************/

												// FacesContext.getCurrentInstance().addMessage("msgs",new
												// FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !", "Aucun
												// Beneficiaire trouvé dans la Base de Donnée pour la declaration ID du
												// fichier XML: "+xmlProvidedId));
												// che = "undefined";
												// PrimeFaces.current().ajax().update("msgs");
												// return che;
											}

											// Proceed with your matching or update logic
											List<Beneficiaire> xmlBeneficiaires = DeclarationXmlUtils
													.extractAllXmlBeneficiaires(declaration);
											List<Beneficiaire> benef_alu = declaration_ALU.getDetail().stream()
													.filter(Objects::nonNull)
													.flatMap(detail -> detail.getAgences().stream())
													.filter(Objects::nonNull)
													.flatMap(agence -> agence.getBeneficiaires().stream())
													.collect(Collectors.toList());
											// System.err.println("xml benef size: "+xmlBeneficiaires.size());
											// System.err.println("alu dec benef size :"+benef_alu.size());
											if (xmlBeneficiaires.isEmpty()) {
												LOGGER.info(
														"ALU UPDATE, no Beneficiaire found from XML for declaration id: "
																+ xmlProvidedId);
												FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
														FacesMessage.SEVERITY_FATAL, "Attention !",
														"Aucun Beneficiaire trouvé dans le XML pour la declaration ID du fichier : "
																+ xmlProvidedId));
												che = "undefined";
												PrimeFaces.current().ajax().update("msgs");
												return che;
											}
											// List<BeneficiaireMatchResult> resultBenef = new ArrayList<>();

											this.resultBenef = new ArrayList<>();
											List<Beneficiaire> matches = new ArrayList<Beneficiaire>();
											for (Beneficiaire xmlB : xmlBeneficiaires) {
												matches = BeneficiaireMatcher.findMatches(xmlB, dbBeneficiaires);

												// System.err.println("matches file uplioad: "+matches.size());
												BeneficiaireMatchResult resultMatch = new BeneficiaireMatchResult(xmlB,
														matches);
												// System.err.println("result matc sum:
												// "+resultMatch.getMatchSummary()+" selec:
												// "+resultMatch.getSelectedMatchB());
												this.resultBenef.add(resultMatch);// new BeneficiaireMatchResult(xmlB,
																					// matches));
											}
											if (matches.isEmpty()) {
												// System.err.println("no database MATCH");
												/*
												 * removed 21/8/25 LOGGER.
												 * info("BeneficiaireMatcher.findMatches(xmlB, dbBeneficiaires) , no Match Found on DB ---> return Undefined"
												 * ); FacesContext.getCurrentInstance().addMessage("msgs",new
												 * FacesMessage(FacesMessage.SEVERITY_FATAL, "Attention !",
												 * "Aucun Beneficiaire trouvé correpondant pour la declaration ID du fichier XML, <Declaration id = "
												 * +xmlProvidedId+">")); che = "undefined";
												 * PrimeFaces.current().ajax().update("msgs"); return che;
												 */
											}
											// System.err.println("result benef: "+resultBenef.size());
											boolean hasMismatch = false;
											List<String> mismatches = new ArrayList<>();
											if (resultBenef.size() != 0) {
												// System.err.println("result benef is not empty");
												for (BeneficiaireMatchResult b : resultBenef) {
													Beneficiaire ben = b.getSelectedMatchB();
													// String benefRembourssement=b.get
													if (ben != null) {
														LocalDate octroiDB = ben.getDateOctroiChange();
														LocalDate arreterXML = declaration_ALU.getEntete()
																.getDateArrete();
														// On vérifie le DateOctroiChange du Beneficiaire vs DateArrete
														// XML
														if (octroiDB != null && arreterXML != null
																&& !octroiDB.equals(arreterXML)) {
															hasMismatch = true;
															LOGGER.info(String.format(
																	"Mismatch Octroi: Benef ID=%d, NIN=%s, Octroi=%s <> DateArrete XML=%s",
																	ben.getIdBenef(), ben.getNinBeneficiaire(),
																	octroiDB, arreterXML));
															// mismatches.add(String.format("⚠️ Mismatch Octroi: Benef
															// ID=%d, NIN=%s, Octroi=%s <> DateArrete XML=%s",
															// ben.getIdBenef(), ben.getNinBeneficiaire(), octroiDB,
															// arreterXML));
															mismatches.add(String.format(
																	"Bénéficiaire ID %d (NIN %s) : la date d’octroi du bénéficiaire (%s) diffère de la date d’arrêt "
																			+ "fournie par le fichier XML (%s). Veuillez vérifier cette incohérence.",
																	ben.getIdBenef(), ben.getNinBeneficiaire(),
																	octroiDB, arreterXML));

														}
														// On vérifie la cohérence entre Déclaration DB et Déclaration
														// XML
														if (ben.getAgence() != null
																&& ben.getAgence().getDetail() != null) {
															Declaration declarationDB = ben.getAgence().getDetail()
																	.getDeclaration();
															if (declarationDB != null
																	&& declarationDB.getEntete() != null) {
																LocalDate arreterDB = declarationDB.getEntete()
																		.getDateArrete();
																if (arreterDB != null && arreterXML != null
																		&& !arreterDB.equals(arreterXML)) {
																	hasMismatch = true;
																	LOGGER.info(String.format(
																			"Mismatch Déclaration: Benef ID=%d, NIN=%s, DateArrete DB=%s <> DateArrete XML=%s",
																			ben.getIdBenef(), ben.getNinBeneficiaire(),
																			arreterDB, arreterXML));
																	// mismatches.add(String.format("⚠️ Mismatch
																	// Déclaration: Benef ID=%d, NIN=%s, DateArrete
																	// DB=%s <> DateArrete XML=%s",ben.getIdBenef(),
																	// ben.getNinBeneficiaire(), arreterDB,
																	// arreterXML));
																	mismatches.add(String.format(
																			"Vérification : Le bénéficiaire ID %d (NIN %s) est rattaché à une déclaration "
																					+ "dont la date d'arrêt en base de données est %s, mais le fichier XML fourni indique %s. "
																					+ "Merci de vérifier cette incohérence.",
																			ben.getIdBenef(), ben.getNinBeneficiaire(),
																			arreterDB, arreterXML));
																	b.setDeclarationMismatch(true);
																	b.setDeclarationDB(declarationDB);
																}
															} else {
																LOGGER.info(
																		"Declaration DB is null for Beneficiaire ID="
																				+ ben.getIdBenef());
															}
														}

													}
												}
												// removed 12/8/25 this.mismatchMessages = mismatches;
											} else {
												LOGGER.info(
														"resultBenef is Empty , no Match Found on DB ---> return Undefined");
												FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
														FacesMessage.SEVERITY_FATAL, "Attention !",
														"Aucun Beneficiaire trouvé correpondant pour la declaration ID du fichier XML, <Declaration id = "
																+ xmlProvidedId + ">"));
												che = "undefined";
												PrimeFaces.current().ajax().update("msgs");
												return che;
											}

											/*
											 * this benefMatcResult is for test only
											 ************************************************************************/
											List<BeneficiaireMatchResult> benefMatcResult = new ArrayList<>();
											List<Beneficiaire> matchesALU = new ArrayList<>();
											for (Beneficiaire xmlB : benef_alu) {
												matchesALU = BeneficiaireMatcher.findMatches(xmlB, dbBeneficiaires);

												// System.err.println("matches file ALU: "+matchesALU.size());
												BeneficiaireMatchResult resultMatch = new BeneficiaireMatchResult(xmlB,
														matchesALU);
												// System.err.println("result matc sum:
												// "+resultMatch.getMatchSummary()+" selec:
												// "+resultMatch.getSelectedMatchB());
												benefMatcResult.add(resultMatch);// new BeneficiaireMatchResult(xmlB,
																					// matches));
											}
											// System.err.println("result benef ALU: "+benefMatcResult.size());
											// Only allow auto-processing if NO match selection is needed
											// boolean needUserSelection = resultBenef.stream().anyMatch(r ->
											// r.getDbMatches().size() > 1 || r.getDbMatches().isEmpty());
											List<ValidationRuleEntity> updateRules = aLCService
													.getValidationRulesUpdate(); // validationRuleRepository.findByStatus("UPDATE");
											// System.err.println("list update rule size: "+updateRules.size());
											validationResult = aLCService.validateUpdateRulesNoReflection(resultBenef,
													updateRules);

											// this.fieldsNeedingDocuments.clear();
											// this.fieldsNeedingDocuments.putAll(validationResult.getFieldsRequiringDocs());
											this.mismatchMessages.clear();
											// System.err.println("mismatch date arreter: "+mismatches.size());
											this.mismatchMessages.addAll(mismatches);
											// System.err.println("violation message:
											// "+validationResult.getViolationMessages().size());
											// this.mismatchMessages.addAll(validationResult.getViolationMessages());
											// System.err.println("hasmismatch: "+hasMismatch);
											// System.err.println("mismatch message: "+mismatches.size());
											if (hasMismatch || !mismatchMessages.isEmpty()) {
												// System.err.println("has mismatch date arrete ou mismatch message");
												FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(
														FacesMessage.SEVERITY_WARN, "Attention !",
														"Une ou plusieurs dates octroi ≠ date arrêter. Vérifiez avant de confirmer."));
												// PrimeFaces.current().ajax().update("msgs");
												PrimeFaces.current().ajax().update("mismatchDialog");
												PrimeFaces.current().executeScript("PF('mismatchDialog').show();");
											} else {
												// System.err.println("no mismatch");
												PrimeFaces.current().ajax().update("matchDialogForm");
												PrimeFaces.current().executeScript("PF('matchConfirmDialog').show();");
											}

											// if (needUserSelection) {
											// ************************************* removed 8/7/25
											// PrimeFaces.current().ajax().update("matchDialogForm");
											// //matchDialogForm"); // :matchTable");

											// ************************************* removed 8/7/25
											// PrimeFaces.current().executeScript("PF('matchConfirmDialog').show();");

											// RequestContext.getCurrentInstance().addCallbackParam("ret", null); //
											// will be 'undefined' in JS
											// } else {
											// RequestContext.getCurrentInstance().addCallbackParam("ret", "n"); //
											// allow upload to proceed
											// }
										} else {
											LOGGER.info("ALU, NO id found in the xml declaration"); // System.err.println("no
																									// id found in the
																									// xml");
											FacesContext.getCurrentInstance()
													.addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL,
															"Attention !",
															"Aucun ID declaration trouver dans le fichier XML"));
											che = "undefined";
											PrimeFaces.current().ajax().update("msgs");
											return che;
										}
									} /* END declaration not null */
								} /* business empty */

							} /* END ALU No Warning */

						} /* end else */
					}
				} catch (IllegalArgumentException e) {
					// Handle errors if Base64 decoding fails
					// e.printStackTrace();
					// Log the error with user and file name
					// String username = sessionMB.getCurrentUser(); // Get the username from
					// session
					String message = String.format(
							"File Check before upload Error while processing the file Hash: %s for user: %s. Error: %s",
							checkName, sessionMB.getCurrentUser(), e.getMessage());
					LOGGER.info(message); // Log the message with additional details
					FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,
							"Attention !", "File Check Error: " + message));
					if ("o".equalsIgnoreCase(alc_alu_blok)) {
						LOGGER.info("ALC ALU BLOK param is activated on CheckFile, IllegalArgumentException");
						che = "undefined";
						return che;
					}
					// removed 27/7/25 che = "undefined";
					// removed 27/7/25 return che;
				} catch (Exception e) {
					LOGGER.error("❌ Unexpected error while checking file: " + e.getMessage(), e);
					FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_WARN,
							"Attention !", "Unexpected error while checking file: " + e.getMessage()));
					if ("o".equalsIgnoreCase(alc_alu_blok)) {
						LOGGER.info("ALC ALU BLOK param is activated on CheckFile, Exception");
						che = "undefined";
						return che;
					}

					// removed 27/7/25 che = "undefined";
					// removed 27/7/25 return che;
					// return "false - general error";
				}

			} /* end file result != null */
		} /* end ALC */

		String datenewName = null, nam = null;
		TableUpload tNew = null;
		if (fuzzyFileSelected.getDateDebut().equalsIgnoreCase("n")	&& fuzzyFileSelected.getDateFin().equalsIgnoreCase("n")) {
			// System.err.println("ds check file not have date debut and date fin ---> date = localdate Now");
			datenewName = LocalDate.now().format(formatterNewName);
			if (fuzzyFileSelected.getDefProvNone().equalsIgnoreCase("n")) {
				//System.err.println("def prov n ");
				tNew = fileUpService.findTopByNewFileNameStartWith(fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_" + datenewName);
				if (tNew == null) {
					//System.err.println("def prov n file not existe: ");
					newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"+ datenewName + "_001" + "." + fuzzyFileSelected.getFilestype();
				} else {
					//System.err.println("def prov n file existe add 1: " + tNew.getNewFilename());

					nam = tNew.getNewFilename().substring(tNew.getNewFilename().lastIndexOf("_") + 1,tNew.getNewFilename().lastIndexOf("."));

					if (datenewName.equalsIgnoreCase(nam) && nam.length() == 8) {
						//System.err.println("last _ is same as date now and equal to 8 digit");
						newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"+ datenewName + "_1" + "." + fuzzyFileSelected.getFilestype();
					} else {
						//System.err.println("nam not equal date now or < 8 ----> nam: " + nam);
						int num = Integer.valueOf(nam) + 1;
						//System.err.println("new nam: " + num);
						if (num < 10) {
							//System.err.println("<10");
							nam = "00" + num;
						} else if (num < 100) {
							//System.err.println("<100");
							nam = "0" + num;
						} else {
							//System.err.println("autre");
							nam = String.valueOf(num);
						}
						//System.err.println("nam last: " + nam);

						newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
								+ datenewName + "_" + nam + "." + fuzzyFileSelected.getFilestype();

					}
					// removed 16/02/25 FacesContext.getCurrentInstance().addMessage("msgs",new
					// FacesMessage(FacesMessage.SEVERITY_WARN, "Attention !","un fichier du meme
					// nom que: " + fuzzyFileSelected.getFilesname() + " a été Téléversé"));
					// PrimeFaces.current().ajax().update("msgs");

				}

			} else {
				//System.err.println("def prov not n");
				String etat = null;
				if (defProv) {
					//System.err.println("def true ---> definitive ---> ne pas ajouter D");
					// tNew =
					// fileUpService.findTopByNewFileNameStartWith(fuzzyFileSelected.getCodeFile()+"_"+
					// sessionMB.getCode_organisme()+"_"+datenewName+"_D");
					tNew = fileUpService.findTopByNewFileNameStartWith(
							fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_" + datenewName);
					if (tNew == null) {
						//System.err.println("def true n file not existe: ");
						newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
								+ datenewName + "_001" + "." + fuzzyFileSelected.getFilestype();
					} else {
						//System.err.println("def true file existe increment: " + tNew.getNewFilename());

						// nam=tNew.getNewFilename().substring(tNew.getNewFilename().lastIndexOf("_") +
						// 1, tNew.getNewFilename().lastIndexOf("."));

						String withOutExtention = tNew.getNewFilename().substring(0,
								tNew.getNewFilename().lastIndexOf("."));
						//System.err.println("last: " + withOutExtention);
						String[] spli = withOutExtention.split("_");
						//System.err.println("spli : " + spli.length);
						switch (spli.length) {
						case 4:
							//System.err.println("lenth 4");
							int num = Integer.valueOf(spli[3]) + 1;
							//System.err.println("new num: " + num);
							if (num < 10) {
								//System.err.println("<10");
								nam = "00" + num;
							} else if (num < 100) {
								//System.err.println("<100");
								nam = "0" + num;
							} else {
								//System.err.println("autre");
								nam = String.valueOf(num);
							}
							//System.err.println("nam last: " + nam);
							break;

						case 5:
							//System.err.println("lenth 5");
							int num1 = Integer.valueOf(spli[3]) + 1;
							//System.err.println("new num1: " + num1);
							if (num1 < 10) {
								//System.err.println("<10");
								nam = "00" + num1;
							} else if (num1 < 100) {
								//System.err.println("<100");
								nam = "0" + num1;
							} else {
								//System.err.println("autre");
								nam = String.valueOf(num1);
							}
							//System.err.println("nam last: " + nam);

							break;
						default:
							break;
						}

						switch (tNew.getEtatUpload()) {
						case "blue":
							etat = "est en attente de validation";

							break;
						case "green":
							etat = "à déja été validé";

							break;
						default:
							break;
						}

						// FacesContext.getCurrentInstance().addMessage("msgs",new
						// FacesMessage(FacesMessage.SEVERITY_WARN, "Attention !", "un fichier du meme
						// nom que: " + fuzzyFileSelected.getFilesname() + " " + etat ));

						// removed 16/02/25 PrimeFaces.current().ajax().update("msgs");

						// newFileName=fuzzyFileSelected.getCodeFile()+"_"+
						// sessionMB.getCode_organisme()+"_"+datenewName+"D_001"+"."+fuzzyFileSelected.getFilestype();

						newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
								+ datenewName + "_" + nam + "." + fuzzyFileSelected.getFilestype();
						//System.err.println("new name check: " + newFileName);

					} // end file existe

					// newFileName=fuzzyFileSelected.getCodeFile()+"_"+
					// sessionMB.getCode_organisme()+"_"+datenewName+"_D"+"."+fuzzyFileSelected.getFilestype();
				} else {
					//System.err.println("def prov false");
					// newFileName=fuzzyFileSelected.getCodeFile()+"_"+
					// sessionMB.getCode_organisme()+"_"+datenewName+"_P"+"."+fuzzyFileSelected.getFilestype();
					tNew = fileUpService.findTopByNewFileNameStartWith(fuzzyFileSelected.getCodeFile() + "_"
							+ sessionMB.getCode_organisme() + "_" + datenewName + "_P");
					if (tNew == null) {
						//System.err.println("Prov true n file not existe: ");
						newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
								+ datenewName + "_P" + "_001" + "." + fuzzyFileSelected.getFilestype();
					} else {
						//System.err.println("Prov true file existe increment: " + tNew.getNewFilename());
						nam = tNew.getNewFilename().substring(tNew.getNewFilename().lastIndexOf("_") + 1,
								tNew.getNewFilename().lastIndexOf("."));
						int num = Integer.valueOf(nam) + 1;
						//System.err.println("new nam: " + num);
						if (num < 10) {
							//System.err.println("<10");
							nam = "00" + num;
						} else if (num < 100) {
							//System.err.println("<100");
							nam = "0" + num;
						} else {
							//System.err.println("autre");
							nam = String.valueOf(num);
						}
						//System.err.println("nam last: " + nam);
						if ("P".equalsIgnoreCase(nam)) {
							//System.err.println("last _ is same as P");
							newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
									+ datenewName + "P_001" + "." + fuzzyFileSelected.getFilestype();
						} else {
							//System.err.println("nam not equal D ----> nam: " + nam);

							newFileName = fuzzyFileSelected.getCodeFile() + "_" + sessionMB.getCode_organisme() + "_"
									+ datenewName + "_P" + "_" + nam + "." + fuzzyFileSelected.getFilestype();

						}
						switch (tNew.getEtatUpload()) {
						case "blue":
							etat = "est en attente de validation";
							break;
						case "green":
							etat = "à déja été validé";
							break;
						default:
							break;
						}
						// removed 16/02/25 FacesContext.getCurrentInstance().addMessage("msgs",new
						// FacesMessage(FacesMessage.SEVERITY_WARN, "Attention !", "un fichier du meme
						// nom que: " + checkName + " " + etat));
						// PrimeFaces.current().ajax().update("msgs");

					}
				}
			}
		} else {
			//System.err.println("file have date debut and date fin");
			int quarter = LocalDate.now().get(IsoFields.DAY_OF_QUARTER);
			int dayOfQuarter = LocalDate.now().get(IsoFields.DAY_OF_QUARTER);
			int year = LocalDate.now().get(IsoFields.WEEK_BASED_YEAR);
			int weekOfWeek = LocalDate.now().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

		}
		//System.err.println("check new file name : " + newFileName);

		// TableUpload tNew =
		// fileUpService.findByNewfileNameAndDateAndNotEtatUp(newFileName,LocalDate.now(),
		// "red");
		// TableUpload tNew =
		// fileUpService.findTopByNewFileNameStartWith(fuzzyFileSelected.getCodeFile()+"_"+
		// sessionMB.getCode_organisme()+"_"+datenewName);

		String currentUser = null;
		SecurityContext context = SecurityContextHolder.getContext();
		if (context == null) {
			//System.err.println("check file context null");
		} else {
			Authentication authentication = context.getAuthentication();
			if (authentication == null) {
				//System.err.println("check file auth null");
			} else {
				//System.err.println("check file auth not");
				HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext()
						.getRequest();
				HttpServletResponse response = (HttpServletResponse) FacesContext.getCurrentInstance()
						.getExternalContext().getResponse();
				String ajaxHeader = ((HttpServletRequest) request).getHeader("X-Requested-With");
				//System.err.println("ds check file: " + ajaxHeader);
				currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
				if (currentUser.equalsIgnoreCase("anonymousUser")) {
					System.err.println("check anonyme");
					// new AjaxAwareAuthenticationEntryPoint("login.xhtml");
					che = "undefined";
					//System.err.println("che anonyme : " + che);
				} else {
					if (!(controle_file_name.equalsIgnoreCase("o"))) {
						che = "n";
						//System.err.println("che controle not: " + che);
					} else if (controle_file_name.equalsIgnoreCase("o")) {
						//System.err.println("debut controle");

						String[] spliPoint = checkName.split("\\.");
						//System.err.println("pli point size: " + spliPoint.length);
						int spliPoint1 = spliPoint.length;
						String codeUsed = null;
						if (spliPoint.length == 2) {
							//System.err.println("ok un seul point");
							String[] spli = checkName.split("_");
							//System.err.println("pli size: " + spli.length);
							int spli1 = spli.length;
							if (spli1 < 3) {
								//System.err.println("not taille minimal requi");
								che = "o";
								FacesContext.getCurrentInstance().addMessage("msgs",
										new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", "le fichier: "
												+ checkName + " n'est pas normalisé, verifier le puis réessayer"));
							} else {
								//System.err.println("taille mini requi");
								fil = fService.getFilesByNameAndExtentionAndStatus(spli[0],
										checkName.substring(checkName.lastIndexOf(".") + 1, checkName.length()),
										Status.ACTIVER);
								if (fil == null) {
									//System.err.println("file not found");
									che = "o";
									FacesContext.getCurrentInstance().addMessage("msgs",
											new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", "le fichier: "
													+ spli[0]
													+ " n'existe pas dans la liste d'envoi, verifier son NOM puis réessayer"));

								} else {

									/* verifier le code banque */

									if (spli[1].equals(sessionMB.getCode_organisme())
											|| spli[1].equals(sessionMB.getOrg_abreviation())) {
										//System.err.println("ok code org");
										//System.err.println("real : " + checkName.substring(checkName.lastIndexOf(".") + 1, checkName.length()));
										codeUsed = null;
										if (spli[1].equals(sessionMB.getCode_organisme())) {
											codeUsed = "code";
										} else if (spli[1].equals(sessionMB.getOrg_abreviation())) {
											codeUsed = "org";
										}

										/* verifier que le fichier existe ds upload ou non */

										String newName = null;
										switch (codeUsed) {
										case "code":
											newName = checkName.replace(spli[1], sessionMB.getOrg_abreviation());
											break;

										case "org":
											newName = checkName.replace(spli[1], sessionMB.getCode_organisme());
											break;
										default:
											break;
										}
										TableUpload t = fileUpService.findByfileNameAndDateAndNotEtatUp(checkName,
												LocalDate.now(), "red");
										if (t != null) {
											che = "o";
											//System.err.println("t not null");
											//System.err.println("etat file: " + t.getEtatUpload());
											//System.err.println("etat file: " + t.getFilename());
											String etat = null;
											switch (t.getEtatUpload()) {
											case "blue":
												etat = "est en attente de validation";
												break;
											case "green":
												etat = "à déja été validé";
												break;
											default:
												break;
											}
											FacesContext.getCurrentInstance().addMessage("msgs",
													new FacesMessage(FacesMessage.SEVERITY_ERROR, "ERROR",
															"le fichier: " + checkName + "  " + etat
																	+ " veuillez lui ajouter un N° seqentiel"));

										} else {
											//System.err.println("file upload not found -- new file test with new name: "										+ newName + " because old name: " + checkName);

											TableUpload t1 = fileUpService.findByfileNameAndDateAndNotEtatUp(newName,
													LocalDate.now(), "red");
											if (t1 != null) {
												che = "o";
												//System.err.println("t1 not null");
												//System.err.println("etat file: " + t1.getEtatUpload());
												//System.err.println("etat file: " + t1.getFilename());
												String etat = null;
												switch (t1.getEtatUpload()) {
												case "blue":
													etat = "est en attente de validation";
													break;
												case "green":
													etat = "à déja été validé";
													break;
												default:
													break;
												}
												FacesContext.getCurrentInstance().addMessage("msgs",
														new FacesMessage(FacesMessage.SEVERITY_ERROR, "ERROR",
																" le fichier: " + checkName + "  existe avec le nom "
																		+ newName + " et il " + etat
																		+ " veuillez lui ajouter un N° seqentiel"));

											} else {
												//System.err.println("file upload not found -- new file");

											}
										}

										/* upload */

									} else {
										//System.err.println("not ok code org donc non permi");
										che = "o";
										FacesContext.getCurrentInstance().addMessage("msgs",
												new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
														"le Code : " + spli[1] + " dans le nom du fichier " + checkName
																+ " est faux, verifier le puis réessayer"));
									}

									/* code banque */

								} // end file found

							}

						} else {
							//System.err.println("plusieur point donc not permitted");
							che = "o";

							FacesContext.getCurrentInstance().addMessage("msgs",
									new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", "le nom du fichier: "
											+ checkName + " n'est pas normalisé, verifier le puis réessayer"));
						}

					}
				}
			}
		}

		/*
		 * if(checkName.contains("_")) { System.err.println("contain inderscore");
		 * 
		 * realName=checkName.substring(0, checkName.lastIndexOf("_")); }else {
		 * realName=checkName.substring(0, checkName.lastIndexOf(".")); }
		 */

		// change 22/06/21 System.err.println("new : "+new String(fileResult.getBytes(),
		// StandardCharsets.UTF_8));

		// removed 9/4/25 *********************
		// FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("resultat",
		// fileResult);
		// removed 15/4/25 Metadata mt = new Metadata();

		/*
		 * removed 9/4/25 *********
		 * 
		 * ToXMLContentHandler bcRes = new ToXMLContentHandler(); AutoDetectParser
		 * parserRes = new AutoDetectParser();
		 */
		// byte[] fileByte = fileResult.getBytes();
		// System.err.println("byte: " + fileByte.length);

		// try { *********************************************************** removed
		// 15/4/25

		// change 22/06/21 parserRes.parse(new ByteArrayInputStream(fileByte), bcRes,
		// mt, new ParseContext());
		// p.parse(in, bc1, mt,pc);
		// System.err.println("handl: "+bc1.toString());
		// change 22/06/21 System.err.println("parse: "+bcRes.toString());
		// } catch (Exception e) {
		// TODO: handle exception

		// e.printStackTrace();
		// }

		// System.err.println("real : " + realName);
		// Files f=fService.getFilesByName(checkName);
		// fil=fService.getFilesByNameAndExtentionAndStatus(realName.substring(0,
		// realName.lastIndexOf(".")), realName.substring(realName.lastIndexOf(".")+1,
		// realName.length()),Status.ACTIVER);

		// System.err.println("real check substring : " +
		// checkName.substring(checkName.lastIndexOf(".") + 1, checkName.length()));

		// System.err.println("befor ret che: " + che);
		LOGGER.info("Before return che : " + che);
		PrimeFaces.current().ajax().addCallbackParam("ret", che);
		PrimeFaces.current().ajax().update("che");
		// fileCode=fuzzyFileSelected.getCodeFile();
		return che;
	}

	public boolean isFieldForbidden(BeneficiaireMatchResult result, String fieldName) {
		BeneficiaryValidationResult vr = validationResult.getResultsByBenef().get(result);
		return vr != null && vr.getForbiddenFields().contains(fieldName.toLowerCase());
	}

	public List<String> getForbiddenFields(BeneficiaireMatchResult result) {
		BeneficiaryValidationResult vr = validationResult.getResultsByBenef().get(result);
		if (vr == null)
			return Collections.emptyList();
		return new ArrayList<>(vr.getForbiddenFields());
	}

	public Beneficiaire findBeneficiaireById(Long id) {
		// System.err.println("find by id: "+id);
		if (resultBenef == null) {
			// System.err.println("find by id resulbenf null");
			return null;
		}

		for (BeneficiaireMatchResult result : resultBenef) {
			for (Beneficiaire b : result.getDbMatches()) {
				// System.err.println("b: "+b.getIdBenef()+" id: "+id);
				if (id.equals(b.getIdBenef())) {
					// System.err.println("id and b equal");
					return b;
				}
			}
		}
		return null;
	}

	public void confirmMismatchContinue() {
		// Optionnel : log ou ajustements.
		System.err.println("confirmMismatchContinue");
		/*
		 * boolean requiresDoc =
		 * fieldsNeedingDocuments.values().stream().anyMatch(Boolean::booleanValue);
		 * System.err.println("required doc: "+requiresDoc); if (requiresDoc &&
		 * singlePdf == null) { FacesContext.getCurrentInstance().addMessage( "msgs",
		 * new FacesMessage(FacesMessage.SEVERITY_ERROR, "Document manquant",
		 * "Vous devez fournir un document justificatif avant de continuer.") );
		 * PrimeFaces.current().ajax().update("msgs"); return; }
		 */

		// LOGGER.info("Mismatch confirmed by user, continuing to match dialog.");
		System.err.println("before showing dialog");
		PrimeFaces.current().ajax().update("matchDialogForm");
		PrimeFaces.current().executeScript("PF('matchConfirmDialog').show();");
		LOGGER.info("Mismatch confirmed by user, continuing to match dialog.");
	}

	public void handleSinglePdfUpload(FileUploadEvent event) {
		this.singlePdf = event.getFile();
		// LOGGER.info("Uploaded global mismatch document: {}",
		// singlePdf.getFileName());
		// this.singlePdf = event.getFile();
//System.err.println("inside handle single");
//Retrieve current benef from the <f:attribute>
		BeneficiaireMatchResult benef = (BeneficiaireMatchResult) event.getComponent().getAttributes().get("benef");
		try (InputStream in = singlePdf.getInputStream()) {
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());
			LOGGER.info("Uploading mismatch PDF: {}", singlePdf.getFileName());
			String destination = UploadUtility.resolveDestination(path_in_dest, pathAll, fuzzyFileSelected);
			// System.err.println("inside handle single destination: "+destination);
			String newPdfName = UploadUtility.buildMismatchFileName(newFileName, destination, singlePdf.getFileName());
			// System.err.println("inside handle single newPdfName: "+newPdfName);
			TableUpload tabUp = UploadUtility.uploadMismatchPdf(destination, destination_Secour,
					singlePdf.getFileName(), singlePdf.getSize(), in, sessionMB.getOrg_abreviation(),
					sessionMB.getCurrentUser(), sessionMB.getCode_organisme(), fuzzyFileSelected.getIdfiles(),
					newPdfName);

			TableUpload tabJustif = fileUpService.saveUp(tabUp);
			// On stocke dans le matchResult
			if (benef != null) {
				// System.err.println("benef uploade doc not null ");
				LOGGER.info("Uploaded Justification file {} for benef {}", event.getFile().getFileName(),
						benef.getXmlBeneficiaire().getNinBeneficiaire() + " | "
								+ benef.getXmlBeneficiaire().getNumeroPassport());
				if (tabJustif != null && tabJustif.getNumUpload() != null) {
					benef.setJustificatifOriginalName(event.getFile().getFileName());
					benef.setJustificatifRenamed(newPdfName);
					benef.setJustificatifUploadId(tabJustif.getNumUpload());
					LOGGER.info("Justificatif OK: {} stored as {} with uploadId={}",
							benef.getJustificatifOriginalName(), benef.getJustificatifRenamed(),
							benef.getJustificatifUploadId());
				} else {
					// On note que le fichier existe physiquement mais pas en DB
					benef.setJustificatifOriginalName(event.getFile().getFileName());
					benef.setJustificatifRenamed(newPdfName);
					benef.setJustificatifUploadId(null);
					LOGGER.info("Justificatif {} not saved in DB (tabJustif null)",
							benef.getJustificatifOriginalName());
				}
			} else {
				LOGGER.info("No benef found for uploaded Justification file {}", event.getFile().getFileName());
			}

		} catch (Exception e) {
			LOGGER.error("Error during Justification PDF upload", e);
			e.printStackTrace();
		} finally {
			// removed 17/07/26 MDC.clear();
		}
	}

	public void applySelectedMatches() {

		try { // 3/7/25 17h30

			final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation()); // added 10/6/25
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());

			Declaration declaration = null;
			Declaration dUP = null;
			BeneficiaireDTO oldCopyDTD = null, newCopyDTO = null;
			boolean anySelectionMade = resultBenef.stream()
					.anyMatch(match -> match.getSelectedMatchId() != null || match.isUserConfirmedNew());
			// System.err.println("any selection mode: "+anySelectionMade);
			if (!anySelectionMade) {
				FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Aucune action",
						"Aucun bénéficiaire sélectionné ou confirmé. Veuillez en choisir au moins un.");
				FacesContext.getCurrentInstance().addMessage("msgs", msg);
				return;
			}
			// System.err.println("benf size: "+resultBenef.size());
			List<String> applyErrors = new ArrayList<>();
			List<BeneficiaireDiffPayload> successfulDiffs = new ArrayList<>();
			List<DeclarationUpdate> savedDeclarationUpdates = new ArrayList<>();
			// Keep generated per-benef PDF bytes (for merging afterwards)
			List<byte[]> perBenefPdfBytes = new ArrayList<>();
			for (BeneficiaireMatchResult match : resultBenef) {
				try {

					// System.err.println("match summary: "+match.getMatchSummary());
					// System.err.println("match: "+match.getDbMatches().size());
					Beneficiaire selected = match.getSelectedMatch(); // getSelectedMatchB();
					/*
					 * System.err.println("Match debug: xml nin=" +
					 * match.getXmlBeneficiaire().getNinBeneficiaire() + " dbMatches size=" +
					 * match.getDbMatches().size() + " autoSelected? " + match.isAutoSelected() +
					 * " selectedMatchB=" + match.getSelectedMatchB() + " getSelectedMatch()=" +
					 * match.getSelectedMatch());
					 */

					Beneficiaire oldCopy = null;
					// Beneficiaire selectedNew = match.getSelectedMatch();
					// System.err.println("selected New: "+selectedNew.getNinBeneficiaire());
					// System.err.println("selected: "+selected.getNinBeneficiaire());
					// System.err.println("inside for selcted controller:
					// "+selectedMatchController);
					Long selectedId = match.getSelectedMatchId();
					// System.err.println("apply selected id: "+selectedId);

					Beneficiaire selected1 = null;
					if (selectedId != null) {
						selected1 = match.getDbMatches().stream().filter(b -> selectedId.equals(b.getIdBenef()))
								.findFirst().orElse(null);
						match.setSelectedMatchB(selected1);

					}
					// System.err.println("apply after: "+selected1);

					if (match.isUserConfirmedNew()) {
						System.err.println("isUserConfirmedNew ok");
						Beneficiaire newBenef = match.getXmlBeneficiaire();
						// newBenef.setDeclaration(currentDeclaration); // link to Declaration
						Beneficiaire saved = aLCService.saveBenef(newBenef);
						System.err.println("New Beneficiaire saved: " + saved.getNomBeneficiaire());
					}

					if (selected != null) {
						// Apply update logic or log selection
						// System.out.println("Selected match for: " +
						// match.getXmlBeneficiaire().getNomBeneficiaire());
						// System.err.println("selected not null: "+selected.getNinBeneficiaire()+" nom:
						// "+selected.getNomBeneficiaire());
						// Backup before update
						// Beneficiaire oldCopy = new Beneficiaire();
						// removed 3/7/25 oldCopy = DeclarationUpdateHelper.deepCopy(selected,
						// Beneficiaire.class);
						// === 1) COPY AVANT UPDATE ===
						// removed 3/7/25oldCopyDTD = OBJECT_MAPPER.convertValue(selected,
						// BeneficiaireDTO.class);
						// oldCopyDTD = DeclarationUpdateHelper.deepCopyJackson(selected,
						// BeneficiaireDTO.class);
						// oldCopy = DeclarationUpdateHelper.deepCopyJackson(selected,
						// Beneficiaire.class);

						oldCopy = DeclarationUpdateHelper.shallowCopyBeneficiaire(selected);
						LOGGER.info("Before update: {}", oldCopy);
						// LOGGER.info("Before update: {}", selected);
						Beneficiaire xml = match.getXmlBeneficiaire();
						DeclarationUpdateHelper.applyBeneficiaireUpdates(selected, xml);
						selected.setStatusBenef("UP"); // selected.setStatusBenefDesc("Updated via XML");
						selected.setColorBenef("purple");
						// addStatus(beneficiaire, "O");
						selected.setStatusBenefDesc(
								aLCService.appendToStatusDesc(selected.getStatusBenefDesc(), "Updated via XML"));
						Tuteur resolved = xml.getTuteur() != null ? aLCService.findOrCreateTuteur(xml.getTuteur())
								: null;
						DeclarationUpdateHelper.updateIfChanged(selected::setTuteur, selected.getTuteur(), resolved);
						// === 3) COPIE APRÈS ===
						// removed 3/7/25 newCopy = OBJECT_MAPPER.convertValue(selected,
						// BeneficiaireDTO.class);
						// removed 3/7/25 newCopyDTO = DeclarationUpdateHelper.deepCopyJackson(selected,
						// BeneficiaireDTO.class);
						// selected =DeclarationUpdateHelper.deepCopyJackson(xml, Beneficiaire.class);
						// === 4) DIFF ===
						// String diffs = DeclarationUpdateHelper.generateBeneficiaireDiffJson(oldCopy,
						// selected); removed 22/8/25
						// System.err.println("diffs: "+diffs);
						// LOGGER.info("diffs OldCopy and Selected: "+diffs);
						/*
						 * if (xml.getTuteur() != null) { Tuteur resolved =
						 * aLCService.findOrCreateTuteur(xml.getTuteur());
						 * 
						 * if (resolved != null) { System.err.println("Using resolved Tuteur: " +
						 * resolved.getNinTuteur()); selected.setTuteur(resolved); } else {
						 * System.err.println("Invalid or missing NIN — removing Tuteur");
						 * selected.setTuteur(null); } } else {
						 * System.err.println("No Tuteur tag — removing Tuteur");
						 * selected.setTuteur(null); }
						 */
						LOGGER.info("After update before save: {}", selected);
						Agence agence = selected.getAgence();
						String codeAgence = null;
						// removed 3/7/25 Agence agenceXML=xml.getAgence();
						String codeAgenceXML = xml.getCode_agence_use(); // added 3/7/25
						boolean agenceBankXML = false;
						// if(agenceXML!=null) {
						// codeAgenceXML=agenceXML.getCodeAgence();
						System.err.println("code agence xml: " + codeAgenceXML);
						if (codeAgenceXML != null) {
							System.err.println("code agence xml != null: " + codeAgenceXML);
							agenceBankXML = aLCService.validateAgenceBanqueDB(codeAgenceXML);
						} else {
							System.err.println("code agence XML null");
							codeAgenceXML = "000000";
						}

						System.err.println("agence xml trouver: " + agenceBankXML);
						if (agence != null && agence.getDetail() != null
								&& agence.getDetail().getDeclaration() != null) {
							System.err.println("agence not null");
							codeAgence = agence.getCodeAgence();
							declaration = agence.getDetail().getDeclaration();
							Detail detail = agence.getDetail();
							if (agenceBankXML) {
								// String oldCodeAgence = oldCopy.getAgence() != null ?
								// oldCopy.getAgence().getCodeAgence() : null;
								// String newCodeAgence = agenceXML != null ? agenceXML.getCodeAgence() : null;
								if (!Objects.equals(codeAgence, codeAgenceXML)) {
									// Always resolve existing agence from DB!
									// AgenceBanque resolvedAgence = aLCService.findAgenceBankByID(codeAgenceXML);

									// removed 3/7/25 selected.setAgence(agenceXML);
									System.err.println("code agence different");
									// ***************** revoir comment affecter cette nouvelle entite Agence
									LOGGER.info("Ancien code Agence: " + codeAgence
											+ ", est different du XML code Agence: " + codeAgenceXML);
									Agence newAgence = new Agence();
									newAgence.setCodeAgence(codeAgenceXML);
									Agence savedAgence = aLCService.saveAgence(newAgence);
									if (savedAgence != null) {
										System.err.println("saved agence not null");
										LOGGER.info("saved Agence: " + savedAgence.getCodeAgence()
												+ ", will be affected to the updated Beneficiaire");
										savedAgence.setDetail(detail);
										selected.setAgence(savedAgence);
									}

								}
							} else {
								System.err.println("not agence bank xml");
							}
						}
						// System.err.println("oldcopy: "+oldCopy);
						// System.err.println("selected: "+selected);
						if (declaration != null) {
							LOGGER.info("Declaration from selected beneficiaire is not null");

							if (match.isDeclarationMismatch()) {
								System.err.println(
										"selected match has declaration mistmatch -- > must change declaration of selected to use the declaration XML");
								LOGGER.info(
										"Selected match has declaration mistmatch , match.isDeclarationMismatch() is TRUE -- > must change declaration of selected to use the declaration XML");
							} else {
								System.err.println(
										"selected match has not declaration mistmatch -- > use declaration of selected and not declaration XML");
								LOGGER.info(
										"Selected match has not declaration mistmatch , match.isDeclarationMismatch() is FALSE -- > use declaration of selected and not declaration XML");
							}

							DeclarationUpdateHelper.applyBeneficiaireUpdateToDeclaration(declaration, oldCopy, selected,
									sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser());
						}

						Beneficiaire b = aLCService.saveBenef(selected);
						LOGGER.info("After Update and save Beneficiare: {}", b);
						dUP = aLCService.saveDeclarationWithoutFlush(declaration);
						// LOGGER.info("After Update and save Declaration: {}", dUP.getId());
						if (dUP != null) {
							LOGGER.info("After Update and save Declaration not null: {}", dUP.getId());
						} else {
							LOGGER.info("After Update and save Declaration is NULL");
						}
					}

					if (selected == null && match.isSelectionRequired()) {
						// Required selection not made — stop process
						FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Aucune sélection",
								"Vous devez sélectionner un bénéficiaire correspondant.");
						FacesContext.getCurrentInstance().addMessage("msgs", msg);
						return;
					}

					if (selected == null && !match.isSelectionRequired()) {
						// This is a new Beneficiaire (no match found, and none required)
						System.err.println("selected null and not selction required, normally new benef");
						System.out.println(
								"No match available for XML entry: " + match.getXmlBeneficiaire().getNomBeneficiaire());

						// Optionally: Add a flag in `BeneficiaireMatchResult` like `isNewBeneficiaire =
						// true;`
						match.setNewBeneficiaire(true);
						List<BeneficiaireMatchResult> toProcess = resultBenef.stream().filter(result -> {
							if (!result.isNewBeneficiaire()) {
								return true; // matched
							}
							return result.isUserConfirmedNew(); // confirmed new only
						}).collect(Collectors.toList());
						System.err.println("to process: " + toProcess.size());
					}

					if (selected == null) {
						applyErrors.add("Aucun match sélectionné pour le bénéficiaire XML NIN="
								+ match.getXmlBeneficiaire().getNinBeneficiaire() + " | Num Passeport= "
								+ match.getXmlBeneficiaire().getNumeroPassport());
						LOGGER.info("Aucun match sélectionné pour le bénéficiaire XML NIN="
								+ match.getXmlBeneficiaire().getNinBeneficiaire() + " | Num Passeport= "
								+ match.getXmlBeneficiaire().getNumeroPassport());
						continue;
					}

					// 1. Générer le diff
					// removed 28/09/25 String diffs =
					Map<String, Object> diffs = DeclarationUpdateHelper.generateBeneficiaireDiffJson(oldCopy, selected);
					LOGGER.info("diffs OldCopy and Selected MAP: " + diffs);
					// Save to DB as JSON string
					String diffJson = OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
							.writeValueAsString(Collections.singletonMap("changes", diffs));
					LOGGER.info("diff JSON OldCopy and Selected : " + diffJson);
					boolean noChanges = diffJson.equals("{}") || diffJson.trim().isEmpty();
					// ObjectNode commentsJson = OBJECT_MAPPER.createObjectNode();
					BeneficiaryValidationResult vr = validationResult.getResultsByBenef().get(match);
					boolean hasDocRequirement = vr != null && !vr.getFieldsRequiringDocs().isEmpty();
					boolean docUploaded = match.getJustificatifUploadId() != null;
					if (vr != null && vr.isBlockUpdate()) {
						applyErrors.add("Bénéficiaire " + match.getXmlBeneficiaire().getNinBeneficiaire() + " bloqué : "
								+ String.join(", ", vr.getViolationMessages()));
						LOGGER.info("Benef bloqué: " + match.getXmlBeneficiaire().getNinBeneficiaire() + " : "
								+ String.join(", ", vr.getViolationMessages()));
						continue; // ne pas update ce benef
					}
					// 2. Chercher si update déjà existant
					DeclarationUpdate up = null;
					String pdfFileName = newFileName.substring(0, newFileName.lastIndexOf(".")) + "_DECL_UP_"
							+ dUP.getId() + ".pdf";
					if (noChanges) {
						System.err.println("no changes");
						LOGGER.info("No changes for benef, serach for Declaration Update in DB");
						up = aLCService.findDeclarationUpdate(dUP.getId(), match.getSelectedMatchId());
					}
					if (up == null) {
						System.err.println("dec up is null");
						LOGGER.info("UP is null , create a new One");
						up = new DeclarationUpdate();
						up.setDeclarationId(dUP.getId());
						// String diffs=DeclarationUpdateHelper.generateBeneficiaireDiffJson(oldCopy,
						// selected); //removed 3/7/25 selected);
						// LOGGER.info("diffs OldCopy and Selected: "+diffs);
						up.setDiffDescription(diffJson);
						up.setDateUpdate(LocalDate.now());
						up.setDateTimeUpdate(LocalDateTime.now());
						up.setUsername(sessionMB.getCurrentUser());
						up.setNewFileName(newFileName);
						System.err.println("up file name: " + filename);
						up.setFileName(filename);
						up.setCodeBank(sessionMB.getCode_organisme());
						up.setPdfFileName(pdfFileName);
						up.setIdBenef(selected.getIdBenef());
						up.setNinBeneficiaire(match.getXmlBeneficiaire().getNinBeneficiaire());
						up.setNumeroPassport(match.getXmlBeneficiaire().getNumeroPassport());
						up.setOrganisme(sessionMB.getOrg_abreviation());
					} else {
						// update existing up fields if needed
						up.setDiffDescription(diffJson);
						up.setDateUpdate(LocalDate.now());
						up.setDateTimeUpdate(LocalDateTime.now());
						up.setUsername(sessionMB.getCurrentUser());
					}

					// build per-benef comment
					// 3. Fusion des comments existants avec nouveaux
					ObjectNode commentsJson;
					try {
						if (up.getComments() != null && !up.getComments().trim().isEmpty()) {
							commentsJson = (ObjectNode) OBJECT_MAPPER.readTree(up.getComments());
						} else {
							commentsJson = OBJECT_MAPPER.createObjectNode();
						}
					} catch (Exception e) {
						commentsJson = OBJECT_MAPPER.createObjectNode();
					}

					// STATUS LOGIC
					if (hasDocRequirement && !docUploaded) {
						up.setStatus("PENDING");
						commentsJson.put("Reason", "Champs modifiés nécessitant un justificatif non fourni");
						commentsJson.put("FieldsRequiringDocs", vr.getFieldsRequiringDocs().toString());
					} else {
						up.setStatus("DONE");
					}
					Beneficiaire xml = match.getXmlBeneficiaire();
					if (xml != null) {
						commentsJson.put("NIN", xml.getNinBeneficiaire());
						commentsJson.put("Pass", xml.getNumeroPassport());
						commentsJson.put("Nom", xml.getNomBeneficiaire());
						commentsJson.put("Prenom", xml.getPrenomBeneficiaire());
					}
					if (hasDocRequirement) {
						commentsJson.put("RequireDocsFor", vr.getFieldsRequiringDocs().toString());
					}
					if (docUploaded) {
						commentsJson.put("JustifOrig", match.getJustificatifOriginalName());
						commentsJson.put("JustifRenomme", match.getJustificatifRenamed());
						commentsJson.put("JustifID", match.getJustificatifUploadId());
					}
					String commentStr = commentsJson.toString();
					// Oracle COMMENTS column = VARCHAR2(255), tronquer si nécessaire
					if (commentStr.length() > 3500) {
						commentStr = commentStr.substring(0, 3500) + "...";
					}
					up.setComments(commentStr);
					// up.setStatus("o");
					DeclarationUpdate up1 = aLCService.saveDeclarationUpdate(up);

					// === 4 Add payload for successful updates ===
					BeneficiaireDiffPayload payload = new BeneficiaireDiffPayload();
					payload.setIdBeneficiaire(selected.getIdBenef());
					payload.setNinBeneficiaire(selected.getNinBeneficiaire());
					payload.setNumeroPassport(selected.getNumeroPassport());
					payload.setNom(selected.getNomBeneficiaire());
					payload.setPrenom(selected.getPrenomBeneficiaire());
					payload.setAgenceCode(
							selected.getAgence() != null ? selected.getAgence().getOriginCodeAgence() : null);
					payload.setChanges(diffs); // JSON diff as-is
					payload.setUpdateTime(LocalDateTime.now());
					successfulDiffs.add(payload);
					if (up1 != null) {
						savedDeclarationUpdates.add(up1);
						System.err.println("declara up not null : " + up1.getId());
						if (path_in_dest != null) {
							System.err.println("path in dest ok");
							switch (path_in_dest) { // revoir ca lundi
							case "in":
								// System.err.println("IN");
								destination = pathAll + "IN/";
								break;

							case "dest":
								// System.err.println("path for dest:
								// "+fuzzyFileSelected.getIdDirection().getIddirection());
								destination = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
								break;

							case "cat":
								// System.err.println("cat pour chaque fichier selon sa category --> depui le
								// champ cat de chaque fichier :
								// "+fuzzyFileSelected.getNatureDocument().getAbreviation());
								destination = pathAll + fuzzyFileSelected.getNatureDocument().getAbreviation() + "/";
								break;
							default:
								// System.err.println("all");
								if (path_in_dest.contains(";")) {
									String[] destt = path_in_dest.split(";");
									if (destt.length == 2) {
										// System.err.println("destination lent2");

										destination = pathAll + "IN/";

										destination_Secour = pathAll
												+ fuzzyFileSelected.getIdDirection().getIddirection() + "/";
									}
								} else {
									// System.err.println("path all");
									destination = pathAll;
								}

								break;
							}
						} else {
							// System.err.println("path in dest is nuull");
						}

						if (fuzzyFileSelected.getPathEnvoi() != null) {
							// System.err.println("file have diferent path");
							LOGGER.info("File Selected has Specific Path");
							destination = fuzzyFileSelected.getPathEnvoi();
						}
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idDecUP",
								up1.getId());

						// removed 22/8/25 FacesContext.getCurrentInstance().addMessage("msgs",new
						// FacesMessage(FacesMessage.SEVERITY_INFO, "GOOD", "Correspondances appliquées
						// avec succès."));
						ByteArrayOutputStream baos = new ByteArrayOutputStream();
						try {
							// remopve 3/7/25 DeclarationUpdateHelper.generateDiffPdf(oldCopy, selected,
							// baos);
							// removed 7/7/25 DeclarationUpdateHelper.generateDiffPdfFromDiffMap(diffs,
							// baos,sessionMB.getImage_small());
							Map<String, Map<String, Object>> fullDiff = new LinkedHashMap<>();
							fullDiff = DeclarationUpdateHelper.generateFullDiffMapForPdf(oldCopy, selected);
							DeclarationUpdateHelper.generateDiffPdfFromFullMap(fullDiff, baos,
									sessionMB.getImage_small(), up1, validationResult);
							System.err
									.println("after DeclarationUpdateHelper.generateDiffPdf(oldCopy, selected, baos);");
							// Sauvegarde le diff PDF sur ton shared server
							Path dest = Paths.get(destination, pdfFileName);
							try (InputStream pdfInputStream = new ByteArrayInputStream(baos.toByteArray())) {
								java.nio.file.Files.copy(pdfInputStream, dest, StandardCopyOption.REPLACE_EXISTING);
								LOGGER.info("PDF successfully copied to: " + dest);
							} catch (Exception e) {
								// TODO: handle exception
								System.err.println("error copy pdf alu");
								// e.printStackTrace();
								LOGGER.info("PDF ALU Error copied : " + e.getMessage());
							}
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							System.err.println(
									"error in try apply DeclarationUpdateHelper.generateDiffPdf(oldCopy, selected, baos);");
							LOGGER.info("PDF ALU ERRORS: " + e1);
							// e1.printStackTrace();
						}

					}
					LOGGER.info("After save Declaration UPDATE Entity");
					// Optionnel : garde le nom ou chemin du PDF
				} catch (Exception ex) {
					applyErrors.add("Erreur lors du traitement du bénéficiaire NIN="
							+ match.getXmlBeneficiaire().getNinBeneficiaire() + " : " + ex.getMessage());
					LOGGER.error("Erreur pour benef {}", match.getXmlBeneficiaire().getNinBeneficiaire(), ex);
					String errorNotificationBody = "UPDATE Erreur lors du traitement du bénéficiaire NIN="
							+ match.getXmlBeneficiaire().getNinBeneficiaire() + " : " + ex.getMessage();
					String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- "
							+ LocalDate.now().toString() + " --- Apply Selected ";
					// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
					// email_address_to_1, fuzzyFileSelected, sessionMB,
					// errorNotificationBody,emailSubject,"o","uf");
					mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
							sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
							errorNotificationBody, emailSubject, "o", "uf", null);
				}
			} // END Benef Match Result

			// Send only the successful ones
			if (!successfulDiffs.isEmpty()) {
				System.err.println("succes fuldif benef is not EMPTY");
				// alcCentralUpdateNotifier.notifyCentralSystem(successfulDiffs);
			} else {
				System.err.println("succes fuldif benef is EMPTY");
				LOGGER.info("No successful updates to send to central system.");
			}
			// Après la boucle : feedback global
			if (!applyErrors.isEmpty()) { // used msgs to test becaus enull will use one that diseappear but i think gr
											// or grALC is better ****************************
				System.err.println("exist apply error");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
						"Certains bénéficiaires n’ont pas pu être mis à jour", String.join("\n", applyErrors)));
				LOGGER.error("Certains bénéficiaires n’ont pas pu être mis à jour {}: ",
						String.join("\n", applyErrors));
				String uploadNotificationBody = "Certains bénéficiaires n’ont pas pu être mis à jour : "
						+ String.join("\n", applyErrors);
				String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- "
						+ LocalDate.now().toString() + " --- ";
				// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
				// email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody,
				// emailSubject, "n","uf") ;
				mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
						sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
						uploadNotificationBody, emailSubject, "n", "uf", null);
			} else {
				System.err.println("no Apply ERROR");
				LOGGER.info("no Apply ERROR");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "GOOD",
						"Correspondances appliquées avec succès."));
				String uploadNotificationBody = "Correspondances appliquées avec succès.";
				String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- "
						+ LocalDate.now().toString() + " --- ";
				// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
				// email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody,
				// emailSubject, "n","uf") ;
				mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
						sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
						uploadNotificationBody, emailSubject, "n", "uf", null);
			}

			// removed 2/7/25 FacesMessage success = new FacesMessage("Correspondances
			// appliquées avec succès.");
			// FacesContext.getCurrentInstance().addMessage(null, success);
		} catch (Exception e) {
			// TODO: handle exception
			System.err.println("apply exception");
			LOGGER.info("Apply exception: " + e);
			String uploadNotificationBody = "Apply exception, Certains bénéficiaires n’ont pas pu être mis à jour : "
					+ e;
			String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
					+ " --- EXCEPTION ";
			// removed 16/03/26 mailService.sendEmailNotification(mail, email_address,
			// email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody,
			// emailSubject, "o","uf") ;
			mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
					sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
					uploadNotificationBody, emailSubject, "o", "uf", null);
			e.printStackTrace();
		}
	}

	public void onCheckboxToggle() {
		this.unconfirmedNewCount = (int) resultBenef.stream()
				.filter(match -> match.isNewBeneficiaire() && !match.isUserConfirmedNew()).count();
	}

	public boolean allNewBeneficiairesConfirmed() {
		return resultBenef.stream().filter(BeneficiaireMatchResult::isNewBeneficiaire)
				.allMatch(BeneficiaireMatchResult::isUserConfirmedNew);
	}

	public boolean allNewBeneficiairesNotConfirmed() {
		return resultBenef.stream().filter(BeneficiaireMatchResult::isNewBeneficiaire)
				.allMatch(BeneficiaireMatchResult::isUserConfirmedNew);
	}

	public long getUnconfirmedNewCount() {
		return resultBenef.stream().filter(r -> r.isNewBeneficiaire()) // && !r.isUserConfirmedNew())
				.count();
	}

	public boolean datesEqual(LocalDate d1, LocalDate d2) {
		return Objects.equals(d1, d2);
	}

	public boolean isHasMissingSelections() {
		return resultBenef != null && resultBenef.stream().anyMatch(r -> r.getSelectedMatchB() == null);
	}

	public String getMatchReason(BeneficiaireMatchResult result, Beneficiaire dbMatch) {
		int index = result.getDbMatches().indexOf(dbMatch);
		if (index >= 0 && index < result.getReasons().size()) {
			return result.getReasons().get(index);
		}
		return "N/A";
	}

	public String formatDate(LocalDate date) {
		return date != null ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : " ";
	}

	public String formatCurrency(BigDecimal amount, String currencyCode) {
		if (amount == null || currencyCode == null || currencyCode.isEmpty())
			return "";
		NumberFormat format = NumberFormat.getCurrencyInstance(Locale.FRANCE); // or a more neutral Locale
		Currency currency = Currency.getInstance(currencyCode);
		format.setCurrency(currency);
		return format.format(amount);
	}

	public boolean amountsEqual(BigDecimal a, BigDecimal b) {
		if (a == null || b == null)
			return false;
		if (a == null && b == null)
			return true;
		return a.compareTo(b) == 0;
	}

	// Method to hash the file content (using SHA-256)
	public static String hashFileContent(byte[] fileContent) {
		try {
			// Get an instance of SHA-256 hash algorithm
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			// Compute the hash of the file content
			byte[] hashBytes = digest.digest(fileContent);

			// Convert hash bytes to a hexadecimal string
			StringBuilder hexString = new StringBuilder();
			for (byte b : hashBytes) {
				hexString.append(String.format("%02x", b));
			}

			return hexString.toString(); // Return the hexadecimal hash
		} catch (NoSuchAlgorithmException e) {
			// e.printStackTrace();
			LOGGER.info("Hash file Content Error NoSuchAlgorithmException", e);
			return null;
		}
	}

	public boolean isFileHashExists(String fileHash) {
		// Optional<Declaration> declaration =
		// declarationRepository.findByHashCode(fileHash); return
		// declaration.isPresent();
		// removed 25/03/26 List<Declaration> declarations =
		// declarationRepository.findAllByHashCode(fileHash); return
		// !declarations.isEmpty();

		// removed 26/03/26 return declarationRepository.existsByHashCode(fileHash);
		return aLCService.isFileHashExists(fileHash); // délègue au service @Transactional
	}

	public static String hashFileContentStream(InputStream is) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] buffer = new byte[8192]; // 8 KB buffer
			int bytesRead;

			while ((bytesRead = is.read(buffer)) != -1) {
				digest.update(buffer, 0, bytesRead);
			}

			byte[] hashBytes = digest.digest();

			StringBuilder hexString = new StringBuilder();
			for (byte b : hashBytes) {
				hexString.append(String.format("%02x", b));
			}

			return hexString.toString();

		} catch (Exception e) {
			LOGGER.error("Hash computation failed", e);
			return null;
		}
	}

	public void handlevalueChange() {
		// System.err.println("handle change : "+fuzzySelected);
		// System.err.println("handle change new: "+fuzzyFileSelected);
		// System.err.println("allowed type: "+allowType); System.err.println("accept
		// type: "+accept);
		// System.err.println("handle media: "+fuzzyFileSelected.getMediaType());
		// System.err.println("handle type: "+fuzzyFileSelected.getFilestype());
		setAllowType("/(\\.|\\/)(" + fuzzyFileSelected.getFilestype() + ")$/");
		setAccept(fuzzyFileSelected.getMediaType());
		// System.err.println("handle def prov none:
		// "+fuzzyFileSelected.getDefProvNone());
		if (fuzzyFileSelected.getDefProvNone().equalsIgnoreCase("n")) {
			// setShowHide(false);
			// showHide=false;
		} else if (fuzzyFileSelected.getDefProvNone().equalsIgnoreCase("d")) {
			System.err.println("def");
			// setDefProv(true); setShowHide(true);
			defProv = true; // showHide=true;
		} else if (fuzzyFileSelected.getDefProvNone().equalsIgnoreCase("p")) {
			defProv = false; // showHide=true;
			// setDefProv(false); setShowHide(true);
		} else if (fuzzyFileSelected.getDefProvNone().equalsIgnoreCase("o")) {
			defProv = true; // showHide=true;
			// setDefProv(true); setShowHide(true);
			definitive = "Définitif";
		}
		PrimeFaces.current().ajax().update("outPanel");
		PrimeFaces.current().ajax().update("outPanel1");

		fileCode = fuzzyFileSelected.getCodeFile();

	}

	public Date convertToDateViaSqlDate(LocalDate dateToConvert) {
		return java.sql.Date.valueOf(dateToConvert);
	}

	public LocalDate convertDateTolocalDate(Date d) {
		return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
	}

	public void downloadPayloadFile() {
		System.err.println("ds down pay load: " + filesize + "   " + filename);

		final String payloadString = filesize.toString();// generatePayloadFile();
		try {
			final FacesContext facesContext = FacesContext.getCurrentInstance();
			final HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
			response.reset();
			response.setHeader("Content-Type", "application/octet-stream");
			response.setHeader("Content-Disposition", "attachment;filename=" + filename);
			response.getWriter().write(payloadString);
			response.getWriter().flush();
			facesContext.responseComplete();
		} catch (final Exception e) {
			// ignore
		}
	}

	/* Copy ALC */

	// À appeler au tout début de la méthode upload() dans le controller  added 06/05/26
	private void cleanUploadSession() {
	    ExternalContext ext = FacesContext.getCurrentInstance().getExternalContext();
	    ext.getSessionMap().remove("decPdfPath");
	    ext.getSessionMap().remove("errPdfPath");
	    ext.getSessionMap().remove("idDec");
	    ext.getSessionMap().remove("idALCErrID");
	    ext.getSessionMap().remove("alcErrorsTemp");
	    ext.getSessionMap().remove("generatePdfMode");
	    LOGGER.info("Upload session cleaned for user: {}", sessionMB.getCurrentUser());
	}
	public void resetUploadState() {  // added 06/05/26
	    
		System.err.println("resetUploadState appeler");
		activeStep      = 0;        // ← p:steps revient à "Téléversement"
	    generatePdfMode = "NONE";   // ← boutons Générer PDF disparaissent
	    pdfFsVisible    = false;    // ← panel download FS masqué
	    pdfDecAsyncLaunched = false;
	    pdfErrAsyncLaunched = false;
	    cleanUploadSession();
	    LOGGER.info("Upload state reset for: {}", sessionMB.getCurrentUser());
	}
	private void copyFileALC(String fileName, InputStream in, Long filesize, String fileType, String tikaMedia,	InputStream inTika, InputStream inALC) throws InterruptedException, Exception {

		// removed 26/04/26 activeStep = 1; // added 23/04/26
		// Reset pour nouveau upload
		activeStep = 0;  // added 06/05/26
		// removed 06/05/26 cleanUploadSession();
		processingFailed = false;
		failedUploadId = null;
		failedDecId = null;
		failedMailKey = null;
		generatePdfMode = "NONE";
		pdfFsVisible = false;
		pdfTrackingDecId = null;
		pdfDecAsyncLaunched = false;
		pdfErrAsyncLaunched = false;

		LOGGER.info("In Copy ALC Function upload full path ALC: " + destination + " for user: "	+ sessionMB.getCurrentUser());
		this.pendingInALC = inALC;
// added 29/05/22
		Path path = Paths.get(destination + newFileName);
//System.err.println("all: "+destination+newFileName);
		if (java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
//System.err.println("existe");
			if (java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
				// System.err.println("regu");
				String nam = null;
				String withOutExtention = newFileName.substring(0, newFileName.lastIndexOf("."));
				// System.err.println("last: "+withOutExtention);
				String[] spli = withOutExtention.split("_");
				// System.err.println("spli : "+spli.length);
				switch (spli.length) {
				case 4:
					// System.err.println("lenth 4");
					int num = Integer.valueOf(spli[3]) + 1;
					// System.err.println("new num: "+num);
					if (num < 10) {
						// System.err.println("<10");
						nam = "00" + num;
					} else if (num < 100) {
						// System.err.println("<100");
						nam = "0" + num;
					} else {
						// System.err.println("autre");
						nam = String.valueOf(num);
					}
					// System.err.println("nam last: "+nam);
					newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "."
							+ fuzzyFileSelected.getFilestype();
					break;

				case 5:
					// System.err.println("lenth 5");
					int num1 = Integer.valueOf(spli[3]) + 1;
					// System.err.println("new num1: "+num1);
					if (num1 < 10) {
						// System.err.println("<10");
						nam = "00" + num1;
					} else if (num1 < 100) {
						// System.err.println("<100");
						nam = "0" + num1;
					} else {
						// System.err.println("autre");
						nam = String.valueOf(num1);
					}
					// System.err.println("nam last: "+nam);
					newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "_" + spli[4] + "."	+ fuzzyFileSelected.getFilestype();

					break;
				default:
					break;
				}
				// System.err.println("new new : "+newFileName);
				// File targetFile = new File(this.tempPath, targetFileName);
			}

		} else {
//System.err.println("nexiste pas");
		}
		OutputStream out = new FileOutputStream(new File(destination + newFileName)); // fileName)); //
																						// ByteArrayOutputStream
																						// outStream = new
																						// ByteArrayOutputStream(); rem
																						// 21/02/24

		int read = 0, buffOnce = 4096;
		byte[] bytes = new byte[buffOnce];// [20480]; //[1024];
// InputStream in1=in; // byte[] buf= new byte[filesize.intValue()];
		int siz = filesize.intValue(), i = 0, j = 0;
		byte byteVal = filesize.byteValue();
		BigDecimal ddb = new BigDecimal(filesize);
		BigDecimal ddb4096 = new BigDecimal(buffOnce);
		BigDecimal nbig = ddb.divide(ddb4096, 2, RoundingMode.HALF_UP);
		int nbrJump = nbig.intValue();
		BigDecimal nbig100 = nbig.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

		BigDecimal jump1 = new BigDecimal(String.valueOf(nbig100.intValue())).multiply(new BigDecimal(String.valueOf(buffOnce)));
//System.err.println("jump1 : " + jump1);
		int valReadFor1 = jump1.intValue();
		pro = 1;
		beginAt = LocalDateTime.now();
		Long startTime = Instant.now().getEpochSecond();
		Long startTimeMillS = Instant.now().toEpochMilli();
		idEnvoi = 0;
		String retDTDCheck = null;
		switch (fuzzyFileSelected.getMediaType()) {
		case "application/xml":
			// removed 14/06/26 System.err.println("xml file");
			switch (fuzzyFileSelected.getControleType()) {

			case "schema":
				// System.err.println("xml file case schema");
				try {
					retDTDCheck = validateAgainstXSDGlobal_ALC(in2);
					// System.err.println("r check : " + retDTDCheck);

					if (retDTDCheck.contains("true")) {
						// System.err.println("ret check true schema");
						// in2.reset();
						LOGGER.info("In Copy ALC Function return Schema Check is TRUE");
						// String echeance = retDTDCheck.substring(0, 1);
						// System.err.println("echeance: " + echeance);
						while ((read = in.read(bytes)) != -1) {

							out.write(bytes, 0, read);

							// outStream.write(bytes, 0, read); rem 21/02/24

							j = j + buffOnce;
							i = i + buffOnce;
							if (i < filesize.intValue() && j == valReadFor1) {
								// progress++;
								// increment();
								progress = updateProgress(progress, siz, 1);
								setProgress(progress);
								pro++;
								j = 0;
								// PrimeFaces.current().ajax().update("premot");

							} else if (i >= filesize.intValue()) {
								// System.err.println("i sup");
								pro = 100;
							}

						}

						if (destination_Secour != null) {
							// System.err.println("destination 2 not null");
							LOGGER.info("copy into second folder");
							OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
							ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
							int read_secour = 0, buffOnce_secour = 4096;
							byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
							while ((read_secour = inTika.read(bytes_secours)) != -1) {

								out_secours.write(bytes_secours, 0, read_secour);
								outStream_secour.write(bytes_secours, 0, read_secour);
							}

							inTika.close();
							out_secours.flush();
							out_secours.close();
							outStream_secour.flush();
							outStream_secour.close();
						}

					} else {
						// System.err.println("return Scema false ");
						LOGGER.info("In Copy ALC Function return Schema Check is FALSE");
					}

				} catch (Exception e) {
					// TODO: handle exception
					LOGGER.info("In Copy ALC Function Exception: " + e.getMessage());
					// System.err.println("ds error ");
				}

				break; /* end case schema */

			default: // rem n 26/02/24
				// System.err.println("xml file case n aucun controle");
				while ((read = in.read(bytes)) != -1) {

					out.write(bytes, 0, read);

					// outStream.write(bytes, 0, read); rem 21/02/24

					// System.err.println("j: " + j + " --- i: " + i + " ----- progresssss: " +
					// progress);
					j = j + buffOnce;
					i = i + buffOnce;
					if (i < filesize.intValue() && j == valReadFor1) {
						// progress++;
						// increment();
						progress = updateProgress(progress, siz, 1);
						setProgress(progress);
						pro++;
						j = 0;

					} else if (i >= filesize.intValue()) {
						// System.err.println("i sup");
						pro = 100;
					}

				}

				// System.err.println("traitement destination 2");

				if (destination_Secour != null) {
					// System.err.println("destination 2 not null");
					LOGGER.info("copy into second folder");
					OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
					ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
					int read_secour = 0, buffOnce_secour = 4096;
					byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
					while ((read_secour = inTika.read(bytes_secours)) != -1) {

						out_secours.write(bytes_secours, 0, read_secour);
						outStream_secour.write(bytes_secours, 0, read_secour);
					}

					inTika.close();
					out_secours.flush();
					out_secours.close();
					outStream_secour.flush();
					outStream_secour.close();
				}

				break; /* end case n */

			} /* End xml file controle type */

			break; /* End File Media Type XML */

		}

		/* added 25/12/24 begin test checkDTD to terminate procees if true */

		if (retDTDCheck == null || retDTDCheck.contains("true")) {

			in.close();
			out.flush();
			out.close();
//	outStream.flush();  rem 21/02/24
//	outStream.close();

			/* begin checking retCheck Test */

			endsAt = LocalDateTime.now();
			timeUp = LocalDateTime.now();
			Long endTime = Instant.now().getEpochSecond();
			Long endTimeMillS = Instant.now().toEpochMilli();

			Long elapsedTime = endTime - startTime;
			Long elapsedTimeMillS = endTimeMillS - startTimeMillS;

// ********TableUpload tabUp1=new TableUpload();
//System.err.println("elapsed: "+elapsedTime);System.err.println("elapsed mili: "+elapsedTimeMillS);
//System.err.println("new file name before up: "+newFileName);

			tabUp1 = new TableUpload();

			tabUp1.setBordereau(null);
			tabUp1.setDateUpload(LocalDate.now());
			tabUp1.setDescription("Téléversé avec succès");
			tabUp1.setFilename(filename);
			tabUp1.setNewFilename(newFileName);
			tabUp1.setFiletype(fileType);
			tabUp1.setTimeUpload(timeUp);
			tabUp1.setUsername(username);
			tabUp1.setBeginAt(beginAt);
			tabUp1.setEndsAt(endsAt);
			tabUp1.setEtatUpload("blue");
			tabUp1.setColor("blue");
//tabUp1.setOrgDestinataire(organismeDest);
//tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
			if (fuzzyFileSelected.getIdDirection() != null) {
//System.err.println("file have direction: "+fuzzyFileSelected.getIdDirection().getIddirection());
				tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection().getIddirection());
			} else {
//System.err.println("file have organisme not direction");
				tabUp1.setOrgDestinataire(null);// organismeDest);
			}

//tabUp1.setOrgDestinataire(organismeDest);
			if (idDirectionOrdonnateur != null) {
//System.err.println("user have direction");
				tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
			} else {
//System.err.println("user have organisme not direction");
				tabUp1.setOrgOrdonnateur(sessionMB.getCode_organisme());
			}

			tabUp1.setImage("b");

			tabUp1.setElapsedMillS(elapsedTimeMillS);
			tabUp1.setElapsedSecond(elapsedTime);

// ***tabUp1.setLiBordereauInfo(null);
			tabUp1.setEnvoi(fuzzyFileSelected.getIdfiles()); // change 4/5/22 from set id envoi

			tabUp1.setBank(sessionMB.getCode_organisme()); // added 25/12/21

// tabUp1.setServiceError(null);  tabUp1.setServiceErrorDescription(null);   //   added 22/05/22  pour le service de validation/rejet autommatique

			pendingTableVerif = fileUpService.saveUp(tabUp1);

			if (pendingTableVerif == null) {
//System.err.println("tab null");
				LOGGER.info("Save UPLOAD, pendingTableVerif is null");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"ERROR",
						" échec de téléversement. Veuillez réessayer. Si le problème persiste contactez votre interlocuteur"));
			} else {
//System.err.println("tab not null used ");

				// Store data in instance variables for async processing

				activeStep = 1; // added 22/04/26

				if (isALCFile()) { // added 23/04/26
					progressState = "SHOW";
					progressStateMap.put(pendingTableVerif.getNumUpload(), "SHOW");
					// removed 14/06/26 System.err.println("processUploadedFileAsync , progressStat, : " + progressState);
				}

				storePendingProcessingData(pendingTableVerif, inALC);
				// Show immediate success message for upload phase
				// removed 22/04/26 FacesContext.getCurrentInstance().addMessage(null, new
				// FacesMessage(FacesMessage.SEVERITY_INFO, "Upload Successful", "Fichier
				// téléversé avec succès. Traitement des données en cours..."));

				LOGGER.info("File uploaded successfully, business processing will continue asynchronously for user: "
						+ sessionMB.getCurrentUser());

				if ("o".equalsIgnoreCase(xsd_error_show) && errorMessages != null && !errorMessages.isEmpty()) {
					LOGGER.info("Global xsd alc Show XSD Message - xsd_err_show - exists for user: "
							+ sessionMB.getCurrentUser());
					LOGGER.info("XSD errors found and displayed as xsd_error_show is 'o' : " + errorMessages);

					FacesContext.getCurrentInstance().addMessage("",
							new FacesMessage(FacesMessage.SEVERITY_WARN, "⚠️ Avertissement: validation XSD", "<html>"
									+ "<p>Si aucun message de confirmation indiquant que le fichier a été téléversé avec succès n’apparaît et que vous voyez uniquement <strong>Avertissement: validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
									+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises ou des données mal formatées.</p>"
									+ "<p>Vous pouvez ignorer ce message si vous jugez que ces erreurs ne sont pas valides, sinon veuillez contacter votre interlocuteur .</p>"
									+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));
				} else {
					LOGGER.info("XSD errors found but not displayed as xsd_error_show is  'n' for user: "
							+ sessionMB.getCurrentUser());
					LOGGER.info("XSD errors found but not displayed as xsd_error_show is  'n' : " + errorMessages);
				}

				/* API CALL TO PERFORME BUSINESS CONTROLE */

				/*
				 * if(fuzzyFileSelected.getControleType().equalsIgnoreCase("a")) {
				 * System.err.println("control file api");
				 * declarationRequest.setFilePath(destination);
				 * declarationRequest.setDeclarationType(fuzzyFileSelected.getCodeFile());
				 * DeclarationResponse
				 * response=declarationService.makeDeclarationRequest(declarationRequest,
				 * api_chargement);
				 * 
				 * if (response!=null) {
				 * System.err.println("response not null: "+response.isSuccess()); if
				 * (response.isSuccess()) { // Success message
				 * System.err.println("response not null is success");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
				 * "Declaration processed successfully.")); } else { // Failure message
				 * System.err.println("response not null failure");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
				 * "Failed to process declaration.")); } } else { // Error message
				 * System.err.println("response null");
				 * FacesContext.getCurrentInstance().addMessage(null, new
				 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
				 * "An unexpected error occurred.")); }
				 * 
				 * }
				 */
				/*  */

			}

		} else { /* end check returnDTD final */
			LOGGER.info("Final check DTD SCHEMA false: " + retDTDCheck); // System.err.println("final check DTD SCHEMA
																			// false: "+retDTDCheck);
		}
	}

	private void storePendingProcessingData(TableUpload tableVerif, InputStream inALC) {
		// byte[] data = IOUtils.toByteArray(inALC);
		// this.pendingInALC = new ByteArrayInputStream(data);

		// AJOUT CRITIQUE : Informe immédiatement le Poll que le traitement a commencé
		aLCService.initProgress(tableVerif.getNumUpload());

		this.pendingTableVerif = tableVerif;
		byte[] alcData = null;
		try {
			alcData = org.apache.commons.io.IOUtils.toByteArray(inALC);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			LOGGER.error("storePendingProcessingData: impossible de lire inALC", e);
			this.pendingInALC = null;
			e.printStackTrace();
		} finally {
			try {
				inALC.close();
			} catch (IOException e) {
				LOGGER.warn("storePendingProcessingData: close inALC failed", e);
			}
		}

		this.pendingInALC = new ByteArrayInputStream(alcData);
		// removed 26/04/26 this.pendingInALC = inALC;
		/*
		 * this.pendingFileName = this.filename; this.pendingNewFileName =
		 * this.newFileName; this.pendingFuzzyFileSelected = this.fuzzyFileSelected;
		 * this.pendingFileHash = this.fileHash; this.pendingCheckBenefID =
		 * this.check_benefID; this.pendingAlcNormalize = this.alc_normalize;
		 */
		this.asyncProcessingPending = true;
	}

	private void clearPendingProcessingData() {
		this.asyncProcessingPending = false;
		this.pendingTableVerif = null;
		// this.processingFailed = false; a confirmer
		// this.pdfFsVisible = false; // added 27/04/26 et les trois prochain aussi
		// this.pdfTrackingDecId = null;
		// this.pdfDecAsyncLaunched = false; // ← AJOUTER
		// this.pdfErrAsyncLaunched = false;

		// Close the InputStream if it's still open
		if (this.pendingInALC != null) {
			try {
				this.pendingInALC.close();
			} catch (IOException e) {
				LOGGER.warn("Failed to close pending InputStream", e);
				// removed 14/06/26 System.err.println("clear pending error close pendingInALC");
				e.printStackTrace();
			}
			this.pendingInALC = null;
		}

		/*
		 * this.pendingFileName = null; this.pendingNewFileName = null;
		 * this.pendingFuzzyFileSelected = null; this.pendingFileHash = null;
		 * this.pendingCheckBenefID = null; this.pendingAlcNormalize = null;
		 */

	}

	public void processUploadedFileAsync() {
		// removed 14/06/26 System.err.println("processUploadedFileAsync");
		try {

			if (!asyncProcessingPending || pendingTableVerif == null || pendingInALC == null) {
				LOGGER.error("No pending processing data found or async processing not pending");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,	"Error", " processUploadedFile: aucune donnée en attente de traitement"));
				// removed 23/04/26 return;
				throw new IllegalStateException("Données de tableVerif manquantes.");
			}

// removed 23/04/26 	    try {
			// removed 22/05/26 	System.err.println("processUploadedFileAsync try");
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());
			// removed 26/04/26 activeStep = 2; // removed 22/04/26 1;
			// //PrimeFaces.current().executeScript("PF('stepVar').select(1);");
			validating = true;
			// progressState = "SHOW";
			// //PrimeFaces.current().executeScript("showProgressBar();");
			if (isALCFile()) {
				// removed 23/04/26 progressState = "SHOW";
				// removed 23/04/26 progressStateMap.put(pendingTableVerif.getNumUpload(),
				// "SHOW");
				// System.err.println("processUploadedFileAsync , progressStat, :
				// "+progressState);
			}
			LOGGER.info("Starting asynchronous business logic processing for user: " + sessionMB.getCurrentUser());

			// Execute the business logic using instance variables
			// removed 22/05/26 	System.err.println("processUploadedFileAsync before calling processBusinessLogicAsync");

			processBusinessLogicAsync();
			// removed 22/05/26 	System.err.println("after processBusinessLogicAsync ");
			if (pendingTableVerif != null && pendingTableVerif.getNumUpload() != null) {
				// removed 22/05/26 	System.err.println("processUploadedFileAsync calling aLCService.finishProgress");
				aLCService.finishProgress(pendingTableVerif.getNumUpload());
			}
			// Clear pending data after successful processing
			// removed 22/05/26 	System.err.println("processUploadedFileAsync before calling clearPendingProcessingData");
			clearPendingProcessingData();

			LOGGER.info("Async processing completed successfully for user: " + sessionMB.getCurrentUser());

		} catch (Exception e) {
			LOGGER.error("Error in async file processing for user: " + sessionMB.getCurrentUser() + e);
			// SÉCURITÉ : Communiquer l'erreur au client
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",	"Erreur lors du traitement des données du fichier"));
			// Clear pending data even on error to prevent retry issues
			clearPendingProcessingData();
			// SÉCURITÉ : Forcer l'arrêt du Poll JS immédiatement added 23/04/26
			PrimeFaces.current().executeScript("PF('myPoll').stop(); hideBar();");
			// Réinitialisation des drapeaux added 23/04/26
			validating = false;
			asyncProcessingPending = false;
			// removed 14/06/26 System.err.println("error in processUploadedFileAsync");
			e.printStackTrace();
		} finally {
			// removed 17/07/26 MDC.clear();
		}
	}

	// removed 19/04/26 @Async("uploadExecutor")
	/*
	 * appelle directement processBusinessLogicAsync() sur la même instance Spring.
	 * * Le proxy AOP de Spring ne peut pas intercepter les appels internes à la
	 * même * classe. @Async ne fait absolument rien. Le traitement est 100%
	 * synchrone dans le thread HTTP du remoteCommand.
	 */
	public void processBusinessLogicAsync() {

		try {
			// removed 22/05/26	System.err.println("processBusinessLogicAsync");
			// removed 22/05/26 	System.err.println("processBusinessLogicAsync , progressStat, : " + progressState);
			LOGGER.info("File Upload after save Uploads ---> tableVerif not null with Num Upload : "
					+ pendingTableVerif.getNumUpload());
			List<String> businessErrors = new ArrayList<>();
			List<String> lowErrors = new ArrayList<>();
			Instant startD = Instant.now();
			Declaration declaration = aLCService.parseAndSaveXml(pendingInALC, pendingTableVerif.getNumUpload(),
					businessErrors, sessionMB.getCode_organisme(), lowErrors, check_benefID,
					sessionMB.getId_organisme(), fileHash, sessionMB.getCurrentUser(), sessionMB.getOrg_abreviation(),
					fuzzyFileSelected.getCodeFile(), alc_normalize, alc_start_date, useBenefSearchMode);
			// System.err.println("file upload after parse and save XML: " +
			// declaration.getId());
			Instant endD = Instant.now();
			Duration elapsedD = Duration.between(startD, endD);
			long totalSecondsD = elapsedD.getSeconds();
			long minutesD = totalSecondsD / 60;
			long secondsPartD = totalSecondsD % 60;
			long millisD = elapsedD.toMillis();
			LOGGER.info("Parse And Save XML Processing took {} min {} sec ({} ms)", minutesD, secondsPartD, millisD);
			LOGGER.info("File Upload after aLCService.parseAndSaveXml for user : " + sessionMB.getCurrentUser());
			// System.err.println("business error size: "+businessErrors.size()+" ----> Low
			// Error size "+lowErrors.size());
			// System.err.println("business error ------>");
			Declaration dec = null; // added 15/8/25
			if (declaration != null) {
				// removed 22/05/26 	System.err.println("file upload declaration not null, business size: " + businessErrors.size()+ " low err size: " + lowErrors.size());

				activeStep = 2; // PrimeFaces.current().executeScript("PF('stepVar').select(2);");
				// removed 22/05/26 	System.err.println("processBusinessLogicAsync , progressStat, : " + progressState + " , active steps: "	+ activeStep);
				LOGGER.info("File Upload declaration not null, for user : " + sessionMB.getCurrentUser()
						+ " with: businessErrors size: " + businessErrors.size() + " lowErrors size: "
						+ lowErrors.size());
				declaration.setEnvoi(pendingTableVerif.getEnvoi());
				declaration.setFilename(filename);
				declaration.setNewFilename(newFileName);
				declaration.setCodeDeclaration(fuzzyFileSelected.getCodeFile());
				// declaration.setNumUpload(tableVerif.getNumUpload());
				// boolean hasErrors = false;
				if (businessErrors != null && businessErrors.size() == 0) {
					// System.err.println("business error list is not null et vide donc pas derreur
					// metier donc save");
					LOGGER.info("File Upload declaration business error list is not null but empty so no business errors ----> save for user : "+ sessionMB.getCurrentUser());
					Instant start = Instant.now();
					dec = aLCService.saveDeclaration(declaration);
					pdfTrackingDecId = dec.getId();
					LOGGER.info("Save DECLARATIOn OK, with ID: " + dec.getId()); // System.err.println("file upload
																					// after save dec : "+dec.getId());
					Instant end = Instant.now();
					Duration elapsed = Duration.between(start, end);
					long totalSeconds = elapsed.getSeconds();
					long minutes = totalSeconds / 60;
					long secondsPart = totalSeconds % 60;
					long millis = elapsed.toMillis();

					LOGGER.info("Save Declaration Processing took {} min {} sec ({} ms)", minutes, secondsPart, millis);
					FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idDec", dec.getId()); // added
																														// here
																														// 7/9/25
					LOGGER.info("Stored declaration ID in session: " + dec.getId());
					// Default: ONE PDF (the declaration itself)
					generatePdfMode = "ONE";
					PrimeFaces.current().ajax().update("generatePdfMode");
					PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
					// removed 21/04/26
					// PrimeFaces.current().ajax().update("pdfFormALCDfs:pdfPanelFs");
					if ("o".equalsIgnoreCase(alc_dec_async)) {
						LOGGER.info("Asynch PDF in File upload controller is ACTIVATED");
						DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRANCE);
						symbols.setGroupingSeparator(' '); // Espace pour milliers
						symbols.setDecimalSeparator(decimalSeparator); // Point pour décimal
						ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
						pdfGenerationService.generateDeclarationPdfToFileAsync(dec, symbols, decimalSeparator, filename,sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(), sessionMB.getImage_small(),	destination, servletContext);
						pdfDecAsyncLaunched = true;
						String decPdfPath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_DEC.pdf")).toString();
						// removed 22/05/26 	System.err.println("decpath: "+decPdfPath);
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("decPdfPath", decPdfPath);
					}

					if ("o".equalsIgnoreCase(rtgs_upload)) {
						LOGGER.info("Process RTGS check is activated");
						RtgsTotal rtgsResult = null;
						try {
							rtgsResult = rtgsService.processRtgsForDeclaration(dec);
							if (rtgsResult != null) {
								// System.err.println("rtgs result not null");
								LOGGER.info("rtgsResult non NULL, RTGS traité avec succès pour la RtgsTotal ID: "
										+ rtgsResult.getId());
								// facesContext.addMessage(null, new FacesMessage("RTGS traité avec succès pour
								// la déclaration ID: " + savedDeclaration.getId()));
								addMessage(FacesMessage.SEVERITY_INFO, "","La comparaison entre les données RTGS et les Déclarations a été réalisée avec succès -  "+ rtgsResult.getStatus());
								// Or use the processedRtgs info in your email / log / UI
							} else {
								// System.err.println("rtgs result null");
								LOGGER.info("rtgsResult null, le traitement du RTGS Total à été reporter");
								// facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
								// "Aucun RTGS à traiter ou erreur détectée.", null));
								// removed 7/6/25 addMessage(FacesMessage.SEVERITY_WARN, "", "La comparaison
								// entre les données RTGS et les Déclarations vous sera communiquée
								// ultérieurement. ");
							}
						} catch (Exception e) {
							// TODO: handle exception
							LOGGER.error("Erreur lors du traitement RTGS pour la déclaration ID: " + dec.getId(), e);
						}
					}

					// removed 4/9/25 Declaration d1=aLCService.getDeclarationById(dec.getId());
					// LOGGER.info("DECLARATION savedfrom DB: "+dec.getId()); //
					// System.err.println("dec from db: "+d1.getId());
					// removed 4/9/25
					// FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idD",d1);
					// // added 16/02/25

					/* added if we generate error pdf file for low errors if business is empty */

					// Handle errors (XSD, Business, Warning) based on parameter `alc_err_xsd_met`
					boolean hasErrors = false;
					String pdfMode = "NONE";
					List<String> allErrors = new ArrayList<>();
					if ("o".equalsIgnoreCase(alc_err_gen)) {
						// Évaluation rapide des erreurs SANS sauvegarde lourde
						if (alc_err_xsd_met == null) {
							LOGGER.warn("alc_err_xsd_met is null; defaulting to handling all errors.");

							if (alcErrors.getErrors() != null) {
								// System.err.println("alc get error (null param) is not null, size: " +
								// alcErrors.getErrors().size());
								allErrors.addAll(alcErrors.getErrors());
							}

							if (businessErrors != null) {
								allErrors.addAll(businessErrors);
							}

							if (lowErrors != null) {
								allErrors.addAll(lowErrors);
							}

						} else if ("xsd".equalsIgnoreCase(alc_err_xsd_met)) {
							// Only XSD errors
							LOGGER.info("Handling XSD Errors: " + alc_err_xsd_met);
							if (alcErrors.getErrors() != null) {
								allErrors.addAll(alcErrors.getErrors());
							}

						} else if ("metier".equalsIgnoreCase(alc_err_xsd_met)) {
							// Only Business errors (should be empty here)
							LOGGER.info("Handling Business Errors is not permitted because Business Errors is empty: "
									+ alc_err_xsd_met);
							if (businessErrors != null) {
								allErrors.addAll(businessErrors);
							}

						} else if ("warning".equalsIgnoreCase(alc_err_xsd_met)) {
							// Only Low Errors (Warnings)
							LOGGER.info("Handling Warning Errors: " + alc_err_xsd_met);
							if (lowErrors != null) {
								allErrors.addAll(lowErrors);
							}

						} else if ("xsd,metier".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
							// XSD + Business Errors
							LOGGER.info("Handling XSD & Business Errors: " + alc_err_xsd_met);
							if (alcErrors.getErrors() != null) {
								allErrors.addAll(alcErrors.getErrors());
							}
							allErrors.addAll(businessErrors);

						} else if ("xsd,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
							// XSD + Warning Errors
							LOGGER.info("Handling XSD & Warning Errors: " + alc_err_xsd_met);
							if (alcErrors.getErrors() != null) {
								allErrors.addAll(alcErrors.getErrors());
							}
							allErrors.addAll(lowErrors);

						} else if ("metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
							// Business Errors + Warnings
							LOGGER.info("Handling Business & Warning Errors: " + alc_err_xsd_met);
							allErrors.addAll(businessErrors);
							allErrors.addAll(lowErrors);

						} else if ("xsd,metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
							// XSD + Business + Warning Errors
							LOGGER.info("Handling ALL Errors: " + alc_err_xsd_met);
							if (alcErrors.getErrors() != null) {
								allErrors.addAll(alcErrors.getErrors());
							}
							allErrors.addAll(businessErrors);
							allErrors.addAll(lowErrors);
						}
						hasErrors = !allErrors.isEmpty();
						pdfMode = hasErrors ? "TWO" : "ONE";
						LOGGER.info("PDF mode determined: {} (hasErrors: {})", pdfMode, hasErrors);

					} else { // added 12/03/25
						// removed 22/05/26 	System.err.println("not generate error, alc_err_gen is either -- n -- or Null");
						LOGGER.info("ALC Error Generation is DESACTIVATED --> , alc_err_gen is either -- n -- or Null");
						addMessage(FacesMessage.SEVERITY_WARN, "",	"Le fichier a été téléversé avec succès , mais des irrégularités ont été détectées, mais un seul PDF sera généré");
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("generatePdfMode","ONE");
						pdfMode = hasErrors ? "TWO" : "ONE"; // ----------------------------------------- a revoir la
																// logic ************************* removed 22/04/26
																// generatePdfMode = "ONE" ; // removed 8/9/25
																// !alc_xsd_errors.getErrors().isEmpty() ? "TWO" :
																// "ONE";
						PrimeFaces.current().ajax().update("generatePdfMode");
						PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
						// removed 21/04/26
						// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
						// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
					}
					// Préparer l'objet erreurs pour la session SI nécessaire
					if (hasErrors) { // ce code ne sera jamais atteni car c'est dans un else ne pas generer des
										// erreur donc hasErrors normalemnt est toujours a false ici
										// ************************* à revoir
						// Préparer l'objet ALC_XSD_Errors avec toutes les données nécessaires
						alcErrors.setNumUpload(pendingTableVerif.getNumUpload());
						alcErrors.setIdDeclaration(dec.getId());
						alcErrors.setEnvoi(pendingTableVerif.getEnvoi());
						alcErrors.setNbrBeneficiaire(dec.getNbrBeneficiaire());
						alcErrors.setErrors(allErrors);
						// Stocker l'objet complet en session pour génération PDF immédiate
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("alcErrorsTemp",	alcErrors);

						if ("o".equalsIgnoreCase(alc_err_async)) { // added 12/10/25
							LOGGER.info("Asynch PDF ERRORS in File upload controller is ACTIVATED");
							// ✅ Snapshot AVANT tout appel JPA — protégé contre saveErrorParentOnly
					        ErrorsSnapshot snapshot = new ErrorsSnapshot(alcErrors, allErrors);
					        LOGGER.info("Snapshot created: {} errors", snapshot.getErrors().size()); 
							ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
							// removed 05/05/26 et utiliser snapshot error pdfGenerationService.generateErrorsPdfToFileAsync(alcErrors, alcErrors.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
							pdfGenerationService.generateErrorsPdfToFileAsync(snapshot, snapshot.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
							pdfErrAsyncLaunched = true;
							String errPdfPath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_IRREGULARITE.pdf")).toString();
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("errPdfPath", errPdfPath);
						}
						// activeStep = 3;
					}
					generatePdfMode = pdfMode;
					// Messages utilisateur IMMÉDIATS
					PrimeFaces.current().ajax().update("generatePdfMode");
					PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
					// removed 21/04/26
					// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
					// activeStep = 3;

					/*
					 * if ("TWO".equals(generatePdfMode)) { addMessage(FacesMessage.SEVERITY_INFO,
					 * "",
					 * "Le fichier a été téléversé avec succès, mais des irrégularités ont été détectées. Deux rapports PDF seront générés."
					 * ); } else if ("ONE".equals(generatePdfMode)) {
					 * addMessage(FacesMessage.SEVERITY_INFO, "",
					 * "Le fichier a été téléversé avec succès. Un rapport PDF sera généré."); }
					 * else { addMessage(FacesMessage.SEVERITY_INFO, "",
					 * "Le fichier a été téléversé avec succès."); }
					 * 
					 * PrimeFaces.current().ajax().update("msgs");
					 */
					// removed 22/04/26 activeStep = 3;

					// System.err.println("error message xsd: "+errorMessages.size());
					// System.err.println("xsd_error_show is: "+xsd_error_show);
					// ÉTAPE 4: Processing lourd des erreurs EN ARRIÈRE-PLAN (si nécessaire)
					if ("o".equalsIgnoreCase(alc_xsd_activer_save) && hasErrors) { // ******************* see dimanche
																					// if we do not save ?
						LOGGER.info("Starting background error processing ALC XSD, Business- saving to database...");
						// Instant startr = Instant.now();
						try {
							// removed 30/04/26 ALC_XSD_Errors alc_xsd_errors=
							// alcXsdErrorService.saveError(alcErrors); // removed 26/03/26 removed the repo
							// alcXsdRepo.save(alcErrors); // removed 9/9/25 saveAndFlush(alcErrors);
							Long decIdForTracking = dec.getId();
							// dbErrorTrackingDecId = decIdForTracking
							Instant startr = Instant.now();
							ALC_XSD_Errors alc_xsd_errors = alcXsdErrorService.saveErrorSync(alcErrors);
							// long ms = Duration.between(startr, Instant.now()).toMillis();
							// LOGGER.info("saveErrorSync terminé en {} ms pour {} erreurs", ms,
							// alcErrors.getErrors().size());
							Instant endr = Instant.now();
							Duration elapsedr = Duration.between(startr, endr);
							long totalSecondsr = elapsedr.getSeconds();
							long minutesr = totalSecondsr / 60;
							long secondsPartr = totalSecondsr % 60;
							long millisr = elapsedr.toMillis();
							LOGGER.info("Save ERRORS Processing took {} min {} sec ({} ms)", minutesr, secondsPartr,
									millisr);
							// Remplacer l'objet temporaire par l'ID de l'objet sauvé
							if (alc_xsd_errors != null) {
								FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("alcErrorsTemp");
								FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idALCErrID",alc_xsd_errors.getId());
								LOGGER.info("Stored saved error ID in session: {}", alc_xsd_errors.getId());
							}
						} catch (Exception e) {
							LOGGER.error("Error saving ALC errors to database: {}", e.getMessage(), e);
							// En cas d'erreur de sauvegarde, on garde l'objet temporaire // Garder
							// alcErrorsTemp en session pour génération PDF depuis l'objet temporaire
						}
						// System.err.println("ALC XSD ERROR: "+alc_xsd_errors);
						// if(alc_xsd_errors!=null && alc_xsd_errors.getErrors().size() != 0) {
						LOGGER.info("ALC XSD Errors was saved for User: " + sessionMB.getCurrentUser());

						// }
					} else { // added 12/03/25
						// removed 22/05/26 System.err.println("not save error or has not error");
						LOGGER.info("not save error or has not error ! ...");
						
						// removed 24/05/26 */*******************************************************************addMessage(FacesMessage.SEVERITY_WARN, "","Le fichier a été téléversé avec succès , mais des irrégularités ont été détectées");
						
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("generatePdfMode","ONE");
						generatePdfMode = "ONE"; // removed 8/9/25 !alcErrors.getErrors().isEmpty() ? "TWO" : "ONE";
						PrimeFaces.current().ajax().update("generatePdfMode");
						// removed 8/9/25
						// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
						PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
						// removed 21/04/26
						// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
						// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
					}
					
					if ("TWO".equals(generatePdfMode)) {  // a ete deplacer ici le 05/05/26 
						addMessage(FacesMessage.SEVERITY_INFO, "",
								"Le fichier a été téléversé avec succès, mais des irrégularités ont été détectées. Deux rapports PDF seront générés.");
					} else if ("ONE".equals(generatePdfMode)) {
						addMessage(FacesMessage.SEVERITY_INFO, "",
								"Le fichier a été téléversé avec succès. Un rapport PDF sera généré.");
					} else {
						addMessage(FacesMessage.SEVERITY_INFO, "", "Le fichier a été téléversé avec succès.");
					}
					PrimeFaces.current().ajax().update("gr"); // removed 05/05/26 update("msgs");
					
					activeStep = 3; // added 22/04/26
					// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
					// addMessage(FacesMessage.SEVERITY_WARN, "", "Le fichier a été téléversé avec
					// succès , mais des avertissements ont été détectés"); // added 26/02/25 and
					// removed 12/03/25
					Instant end1 = Instant.now();
					Duration elapsed1 = Duration.between(start, end1);
					long totalSeconds1 = elapsed1.getSeconds();
					long minutes1 = totalSeconds1 / 60;
					long secondsPart1 = totalSeconds1 % 60;
					long millis1 = elapsed1.toMillis();
					LOGGER.info("Boucle Processing took {} min {} sec ({} ms)", minutes1, secondsPart1, millis1);

				} else {
					// System.err.println("business error non vide donc voir paramettre
					// alc_On_business");
					LOGGER.info("File Upload declaration not null and business error not empty ---> see param ** alc_On_business ** for user : "+ sessionMB.getCurrentUser());

					if (alc_On_business.equalsIgnoreCase("o")) {
						// System.err.println("business error yes ,alc on business is o save declaration
						// : "+alc_On_business);
						LOGGER.info("Save declaration even that business error not empty ---> param ** alc_On_business ** is --->: "+ alc_On_business + " for user : " + sessionMB.getCurrentUser());
						Instant start = Instant.now();
						dec = aLCService.saveDeclaration(declaration);
						pdfTrackingDecId = dec.getId();
						LOGGER.info("Save DECLARATIOn OK, with ID: " + dec.getId()); // System.err.println("file upload			// after save dec :	// "+dec.getId());
						Instant end = Instant.now();
						Duration elapsed = Duration.between(start, end);
						long totalSeconds = elapsed.getSeconds();
						long minutes = totalSeconds / 60;
						long secondsPart = totalSeconds % 60;
						long millis = elapsed.toMillis();
						LOGGER.info("Save declaration business error not empty Processing took {} min {} sec ({} ms)", minutes, secondsPart,	millis);
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idDec",	dec.getId()); // added here 7/9/25
						LOGGER.info("Stored declaration ID in session business error not empty: " + dec.getId());
						// Default: ONE PDF (the declaration itself)
						generatePdfMode = "ONE";
						PrimeFaces.current().ajax().update("generatePdfMode");
						PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
						// removed 21/04/26
						// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
						if ("o".equalsIgnoreCase(alc_dec_async)) {
							LOGGER.info("Asynch PDF in File upload controller is ACTIVATED");
							DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRANCE);
							symbols.setGroupingSeparator(' '); // Espace pour milliers
							symbols.setDecimalSeparator(decimalSeparator); // Point pour décimal
							ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance()	.getExternalContext().getContext();
							pdfGenerationService.generateDeclarationPdfToFileAsync(dec, symbols, decimalSeparator,filename, sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),	sessionMB.getImage_small(), destination, servletContext);
							pdfDecAsyncLaunched = true;
							String decPdfPath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_DEC.pdf")).toString();
							// removed 22/05/26 System.err.println("decpath 1 : "+decPdfPath);
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("decPdfPath", decPdfPath);
						}
						// System.err.println("file upload after save dec : "+dec.getId());
						if ("o".equalsIgnoreCase(rtgs_upload)) {
							LOGGER.info("Process RTGS check is activated");
							RtgsTotal rtgsResult = null;
							try {
								rtgsResult = rtgsService.processRtgsForDeclaration(dec);
								if (rtgsResult != null) {
									// System.err.println("rtgs result not null");
									LOGGER.info("rtgsResult non NULL, RTGS traité avec succès pour la RtgsTotal ID: "
											+ rtgsResult.getId());
									// facesContext.addMessage(null, new FacesMessage("RTGS traité avec succès pour
									// la déclaration ID: " + savedDeclaration.getId()));
									addMessage(FacesMessage.SEVERITY_INFO, "",
											"La comparaison entre les données RTGS et les Déclarations a été réalisée avec succès -  "
													+ rtgsResult.getStatus());
									// Or use the processedRtgs info in your email / log / UI
								} else {
									// System.err.println("rtgs result null");
									LOGGER.info("rtgsResult null, le traitement du RTGS Total à été reporter ");
									// facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
									// "Aucun RTGS à traiter ou erreur détectée.", null));
									// removed 14/7/25 addMessage(FacesMessage.SEVERITY_WARN, "", "La comparaison
									// entre les données RTGS et les Déclarations vous sera communiquée
									// ultérieurement");
								}
							} catch (Exception e) {
								// TODO: handle exception
								LOGGER.error("Erreur lors du traitement RTGS pour la déclaration ID: " + dec.getId(),
										e);
							}
						}

						// removed 8/9/25 Declaration d1=aLCService.getDeclarationById(dec.getId());
						// System.err.println("dec from db: "+d1.getId()); LOGGER.info("Get ID
						// Declaration from DB: "+d1.getId());
						// FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idD",d1);
						// // added 16/02/25
						// System.err.println("file upload after save dec : "+dec.getId());
						// System.err.println("ALC ERROR: "+alcErrors.getErrors().size());
						// Combiner les erreurs XSD et métier
						boolean hasErrors = false;
						String pdfMode = "NONE";
						List<String> allErrors = new ArrayList<>();
						if ("o".equalsIgnoreCase(alc_err_gen)) {
							// Évaluation rapide des erreurs SANS sauvegarde lourde
							if (alc_err_xsd_met == null) {
								LOGGER.warn("alc_err_xsd_met is null; defaulting to handling all errors.");

								if (alcErrors.getErrors() != null) {
									// System.err.println("alc get error (null param) is not null, size: " +
									// alcErrors.getErrors().size());
									allErrors.addAll(alcErrors.getErrors());
								}

								if (businessErrors != null) {
									allErrors.addAll(businessErrors);
								}

								if (lowErrors != null) {
									allErrors.addAll(lowErrors);
								}

							} else if ("xsd".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only XSD errors
								LOGGER.info("Handling XSD Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}

							} else if ("metier".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only Business errors (should be empty here) voir dimanche
								// *************************************************************************************************
								// why also the log is wrong why empty
								LOGGER.info("Handling Business Errors is not permitted because Business Errors is empty: "	+ alc_err_xsd_met);
								if (businessErrors != null) {
									allErrors.addAll(businessErrors);
								}

							} else if ("warning".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only Low Errors (Warnings)
								LOGGER.info("Handling Warning Errors: " + alc_err_xsd_met);
								if (lowErrors != null) {
									allErrors.addAll(lowErrors);
								}

							} else if ("xsd,metier".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Business Errors
								LOGGER.info("Handling XSD & Business Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(businessErrors);

							} else if ("xsd,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Warning Errors
								LOGGER.info("Handling XSD & Warning Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(lowErrors);

							} else if ("metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// Business Errors + Warnings
								LOGGER.info("Handling Business & Warning Errors: " + alc_err_xsd_met);
								allErrors.addAll(businessErrors);
								allErrors.addAll(lowErrors);

							} else if ("xsd,metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Business + Warning Errors
								LOGGER.info("Handling ALL Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(businessErrors);
								allErrors.addAll(lowErrors);
							}
							hasErrors = !allErrors.isEmpty();
							pdfMode = hasErrors ? "TWO" : "ONE";
							LOGGER.info("PDF mode determined: {} (hasErrors: {})", pdfMode, hasErrors);

						} else { // added 12/03/25
							// removed 22/05/26 	System.err.println("not generate error");
							addMessage(FacesMessage.SEVERITY_WARN, "","Le fichier a été téléversé avec succès , mais des irrégularités ont été détectées, PDF 1");
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("generatePdfMode", "ONE");
							generatePdfMode = "ONE"; // removed 8/9/25 !alc_xsd_errors.getErrors().isEmpty() ? "TWO" :
														// "ONE";
							PrimeFaces.current().ajax().update("generatePdfMode");
							PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
							// removed 21/04/26
							// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
							// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
						}
						// generatePdfMode = !allErrors.isEmpty() ? "TWO" : "ONE";
						// ÉTAPE 3: MISE À JOUR IMMÉDIATE de l'UI et session
						FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("generatePdfMode",pdfMode);

						// Préparer l'objet erreurs pour la session SI nécessaire
						if (hasErrors) {
							// Préparer l'objet ALC_XSD_Errors avec toutes les données nécessaires
							alcErrors.setNumUpload(pendingTableVerif.getNumUpload());
							alcErrors.setIdDeclaration(dec.getId());
							alcErrors.setEnvoi(pendingTableVerif.getEnvoi());
							alcErrors.setNbrBeneficiaire(dec.getNbrBeneficiaire());
							alcErrors.setErrors(allErrors);
							// Stocker l'objet complet en session pour génération PDF immédiate
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("alcErrorsTemp",	alcErrors);

							if ("o".equalsIgnoreCase(alc_err_async)) { // added 12/10/25
								LOGGER.info("Asynch PDF ERRORS in File upload controller is ACTIVATED");
								ErrorsSnapshot snapshot = new ErrorsSnapshot(alcErrors, allErrors);
								ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
							// removed 05/05/26 	pdfGenerationService.generateErrorsPdfToFileAsync(alcErrors, alcErrors.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
								pdfGenerationService.generateErrorsPdfToFileAsync(snapshot, snapshot.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
								pdfErrAsyncLaunched = true;
								String errPdfPath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_IRREGULARITE.pdf")).toString();
								FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("errPdfPath", errPdfPath);
							}
							// activeStep = 3;
						}
						generatePdfMode = pdfMode;
						// Messages utilisateur IMMÉDIATS
						PrimeFaces.current().ajax().update("generatePdfMode");
						PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
						// removed 21/04/26
						// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
						// activeStep = 3;

						if ("TWO".equals(generatePdfMode)) {
							addMessage(FacesMessage.SEVERITY_INFO, "",
									"Le fichier a été téléversé avec succès, mais des irrégularités ont été détectées. Deux rapports PDF seront générés.");
						} else if ("ONE".equals(generatePdfMode)) {
							addMessage(FacesMessage.SEVERITY_INFO, "",
									"Le fichier a été téléversé avec succès. Un rapport PDF sera généré.");
						} else {
							addMessage(FacesMessage.SEVERITY_INFO, "", "Le fichier a été téléversé avec succès.");
						}
						PrimeFaces.current().ajax().update("gr");// removed 05/05/26 update("msgs");

						// *********************************************************** removed 22/04/26
						// activeStep = 3;

						// System.err.println("error message xsd: "+errorMessages.size());
						// System.err.println("xsd_error_show is: "+xsd_error_show);
						// ÉTAPE 4: Processing lourd des erreurs EN ARRIÈRE-PLAN (si nécessaire)
						if ("o".equalsIgnoreCase(alc_xsd_activer_save) && hasErrors) { // ******************* see
																						// dimanche if we do not save ?
							// removed 22/05/26 System.err.println("alc_xsd_activer_save : " + alc_xsd_activer_save);
							// removed 22/05/26 	System.err.println(" haserror: " + hasErrors);
							// removed 22/05/26	System.err.println("alcErrors : " + alcErrors);
							// removed 22/05/26 	System.err.println("business not empty et alc_xsd_activer_save et haserror");
							LOGGER.info("Starting background error processing ALC XSD, Business- saving to database...");
							Instant startr = Instant.now();
							try {
								// removed 22/05/26System.out.println("alcErrors = " + alcErrors);
								// removed 22/05/26	System.out.println("numUpload = " + pendingTableVerif);
								// removed 22/05/26System.out.println("dec = " + dec);
								// removed 22/05/26 System.out.println("errors size = " + (allErrors == null ? "null" : allErrors.size()));
								
								// removed 30/04/26 ALC_XSD_Errors alc_xsd_errors=
								// alcXsdErrorService.saveError(alcErrors); // removed 26/03/26
								// alcXsdRepo.save(alcErrors); // removed 9/9/25 saveAndFlush(alcErrors);
								ALC_XSD_Errors alc_xsd_errors = alcXsdErrorService.saveErrorSync(alcErrors);
								Instant endr = Instant.now();
								Duration elapsedr = Duration.between(startr, endr);
								long totalSecondsr = elapsedr.getSeconds();
								long minutesr = totalSecondsr / 60;
								long secondsPartr = totalSecondsr % 60;
								long millisr = elapsedr.toMillis();
								LOGGER.info("Save ERRORS Processing took {} min {} sec ({} ms)", minutesr, secondsPartr,
										millisr);
								// Remplacer l'objet temporaire par l'ID de l'objet sauvé
								if (alc_xsd_errors != null) {
									FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("alcErrorsTemp");
									FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idALCErrID", alc_xsd_errors.getId());
									LOGGER.info("Stored saved error ID in session: {}", alc_xsd_errors.getId());
								}
							} catch (Exception e) {
								LOGGER.error("Error saving ALC errors to database: {}", e.getMessage(), e);
								// En cas d'erreur de sauvegarde, on garde l'objet temporaire
								e.printStackTrace();
							}
							// System.err.println("ALC XSD ERROR: "+alc_xsd_errors);
							// if(alc_xsd_errors!=null && alc_xsd_errors.getErrors().size() != 0) {
							LOGGER.info("ALC XSD Errors was saved for User: " + sessionMB.getCurrentUser());

							// }
						} else { // added 12/03/25
							System.err.println("not save error or has not error");
							addMessage(FacesMessage.SEVERITY_WARN, "","Le fichier a été téléversé avec succès , mais des irrégularités ont été détectées");
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("generatePdfMode", "ONE");
							generatePdfMode = "ONE"; // removed 8/9/25 !alcErrors.getErrors().isEmpty() ? "TWO" : "ONE";
							PrimeFaces.current().ajax().update("generatePdfMode");
							// removed 8/9/25
							// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
							PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
							// removed 21/04/26
							// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
							// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
						}

						activeStep = 3; // ******************************************************************* added
										// 22/04/26
						// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");
						// addMessage(FacesMessage.SEVERITY_WARN, "", "Le fichier a été téléversé avec
						// succès , mais des avertissements ont été détectés"); // added 26/02/25 and
						// removed 12/03/25
						Instant end1 = Instant.now();
						Duration elapsed1 = Duration.between(start, end1);
						long totalSeconds1 = elapsed1.getSeconds();
						long minutes1 = totalSeconds1 / 60;
						long secondsPart1 = totalSeconds1 % 60;
						long millis1 = elapsed1.toMillis();
						LOGGER.info("Boucle Processing took {} min {} sec ({} ms)", minutes1, secondsPart1, millis1);

					} else {
						// System.err.println("business error yes ,alc on business is n ---> not save
						// declaration : "+alc_On_business);
						LOGGER.info("Not save declaration and business error not empty and param ** alc_On_business ** is ---> : "+ alc_On_business + " for user : " + sessionMB.getCurrentUser());

						// Prepare errors for PDF generation without saving declaration
						List<String> allErrors = new ArrayList<>();
						boolean hasErrors = false;
						if ("o".equalsIgnoreCase(alc_err_gen)) {
							// Combiner les erreurs XSD et métier
							LOGGER.info("Prepare errors for PDF generation, alc_err_gen Param  is activated ");

							if (alc_err_xsd_met == null) {
								LOGGER.warn("alc_err_xsd_met is null; defaulting to handling all errors.");
								if (alcErrors.getErrors() != null) {
									// System.err.println("alc get error (null param) is not null, size: " +
									// alcErrors.getErrors().size());
									allErrors.addAll(alcErrors.getErrors());
								}

								if (businessErrors != null) {
									allErrors.addAll(businessErrors);
								}

								if (lowErrors != null) {
									allErrors.addAll(lowErrors);
								}

							} else if ("xsd".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only XSD errors
								LOGGER.info("Handling XSD Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}

							} else if ("metier".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only Business errors (should be empty here)
								LOGGER.info(
										"Handling Business Errors is not permitted because Business Errors is empty: "
												+ alc_err_xsd_met);
								if (businessErrors != null) {
									allErrors.addAll(businessErrors);
								}

							} else if ("warning".equalsIgnoreCase(alc_err_xsd_met)) {
								// Only Low Errors (Warnings)
								LOGGER.info("Handling Warning Errors: " + alc_err_xsd_met);
								if (lowErrors != null) {
									allErrors.addAll(lowErrors);
								}

							} else if ("xsd,metier".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Business Errors
								LOGGER.info("Handling XSD & Business Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(businessErrors);

							} else if ("xsd,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Warning Errors
								LOGGER.info("Handling XSD & Warning Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(lowErrors);

							} else if ("metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// Business Errors + Warnings
								LOGGER.info("Handling Business & Warning Errors: " + alc_err_xsd_met);
								allErrors.addAll(businessErrors);
								allErrors.addAll(lowErrors);

							} else if ("xsd,metier,warning".equalsIgnoreCase(alc_err_xsd_met.toLowerCase())) {
								// XSD + Business + Warning Errors
								LOGGER.info("Handling ALL Errors: " + alc_err_xsd_met);
								if (alcErrors.getErrors() != null) {
									allErrors.addAll(alcErrors.getErrors());
								}
								allErrors.addAll(businessErrors);
								allErrors.addAll(lowErrors);
							}
							hasErrors = !allErrors.isEmpty();
						} else {
							LOGGER.info("Errors for PDF  alc_err_gen Param  is Not activated : " + alc_err_gen);
							// à voir le cas ou les erreur ne sont pas enregistrer ajouter seulkement un
							// message comme qoi contacter votre interlocuteur
							addMessage(FacesMessage.SEVERITY_FATAL, "",	"Le fichier n'a pas été téléversé en raison d'erreurs détectées, contacter votre interlocuteur  "); // added// 26/02/25

						}

						// Préparer l'objet erreurs pour la session SI nécessaire
						if (hasErrors) {
							// Préparer l'objet ALC_XSD_Errors avec toutes les données nécessaires
							alcErrors.setNumUpload(pendingTableVerif.getNumUpload());
							alcErrors.setIdDeclaration(pendingTableVerif.getNumUpload()) ;   // removed 05/05/26 because dec is not saved  (dec.getId());
							alcErrors.setEnvoi(pendingTableVerif.getEnvoi());
							alcErrors.setNbrBeneficiaire(declaration.getNbrBeneficiaire());  // removed 05/05/26 dec and replaced by declaration from alcservice 
							alcErrors.setErrors(allErrors);
							// Stocker l'objet complet en session pour génération PDF immédiate
							FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("alcErrorsTemp",	alcErrors);
							if ("o".equalsIgnoreCase(alc_err_async)) { // added 12/10/25
								LOGGER.info("Asynch PDF ERRORS in File upload controller is ACTIVATED");
								ErrorsSnapshot snapshot = new ErrorsSnapshot(alcErrors, allErrors);
								ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
							// removed 05/05/26 	pdfGenerationService.generateErrorsPdfToFileAsync(alcErrors, alcErrors.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
								pdfGenerationService.generateErrorsPdfToFileAsync(snapshot, snapshot.getFilename(),sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(),sessionMB.getImage_small(), destination, servletContext);
								pdfErrAsyncLaunched = true;
								String errPdfPath = Paths.get(destination, snapshot.getFilename().replace(".xml", "_IRREGULARITE.pdf")).toString();
								FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("errPdfPath", errPdfPath);
							}
							addMessage(FacesMessage.SEVERITY_FATAL, "",	"Le fichier n'a pas été téléversé en raison d'erreurs détectées. Le rapports PDF des IRRÉGULARITÉS sera généré.");
							PrimeFaces.current().ajax().update("generatePdfMode");
							PrimeFaces.current().ajax().update("pdfFormALCD:pdfPanel");
							// removed 21/04/26
							// PrimeFaces.current().ajax().update("pdfFormALCDFs:pdfPanelFs");
							// PrimeFaces.current().ajax().update("msgs");
						}
						PrimeFaces.current().ajax().update("gr");   // removed 05/05/26 ("msgs");

						if ("o".equalsIgnoreCase(alc_xsd_activer_save) && hasErrors) { // ******************* see
																						// dimanche if we do not save ?
							LOGGER.info("Starting background error processing ALC XSD, Business- saving to database...");
							try {
								// removed 30/04/26 ALC_XSD_Errors alc_xsd_errors=
								// alcXsdErrorService.saveError(alcErrors);// removed 26/03/26
								// alcXsdRepo.save(alcErrors); // removed 9/9/25 saveAndFlush(alcErrors);
								ALC_XSD_Errors alc_xsd_errors = alcXsdErrorService.saveErrorSync(alcErrors);
								// Remplacer l'objet temporaire par l'ID de l'objet sauvé
								if (alc_xsd_errors != null) {
									FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("alcErrorsTemp");
									FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idALCErrID", alc_xsd_errors.getId());
									LOGGER.info("Stored saved error ID in session: {}", alc_xsd_errors.getId());
								}
							} catch (Exception e) {
								LOGGER.error("Error saving ALC errors to database: {}", e.getMessage(), e);
								// En cas d'erreur de sauvegarde, on garde l'objet temporaire
							}

						}

						activeStep = 3;
						// PrimeFaces.current().executeScript("document.getElementById('pdfALC').click()");

					} /* END alc_on_business is n */

				}

				/* begin email sending */

				// String uploadNotificationBody = "<img src='cid:BA' alt='Banque of Algeria'/>"
				// + "<h2>Le fichier : " + fuzzyFileSelected.getFilesname() + " a été téléversé
				// avec succès.</h2>" +"<p>L'exploitation donnera lieu éventuellement à une
				// demande de complément ou de modification.</p>";
				String uploadNotificationBody = XmlReportBuilder.buildUploadNotificationBody(fuzzyFileSelected, dec);
				String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
						+ " --- notification de téléversement";

				// removed 19/04/26
				// mailService.sendEmailNotification(mail,email_address,email_address_to_1,fuzzyFileSelected,sessionMB.getCurrentUser(),sessionMB.getEmailUser(),sessionMB.getOrg_abreviation(),uploadNotificationBody,emailSubject,"o","uf");
				String trackingId = sessionMB.getCurrentUser() + "_" + System.currentTimeMillis();
				// Générer un trackingId et le stocker en session pour que le poll puisse le
				// lire
				String mailTrackingKey = sessionMB.getCurrentUser() + "_mail_" + pendingTableVerif.getNumUpload();
				FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("mailTrackingKey",mailTrackingKey);
				mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,	sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),uploadNotificationBody, emailSubject, "n", "uf", mailTrackingKey);

				// removed 17/03/26 mailService.sendEmailNotification(mail, email_address,
				// email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody,
				// emailSubject, "n","uf") ;

				/* end sending mail */

			} else {
				LOGGER.info("File Upload Declaration is null");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,						"Error", "Failed to upload the Declaration. Please try again."));
				// removed 17/03/26 String errorNotificationBody = "La declaration est null
				// ligne 8069 for file upload ALC" + "<p> for user
				// </p>"+sessionMB.getCurrentUser();
				String errorNotificationBody = MailService.buildErrorNotificationBody(sessionMB.getCurrentUser(),
						sessionMB.getOrg_abreviation(),
						fuzzyFileSelected != null ? fuzzyFileSelected.getFilesname() : "N/A",
						" La declaration est null ", " Allocation Touristique 8249 ", LocalDate.now());
				String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
						+ " --- Declaration null";
				// removed 19/04/26
				// mailService.sendEmailNotification(mail,email_address,email_address_to_1,fuzzyFileSelected,sessionMB.getCurrentUser(),sessionMB.getEmailUser(),sessionMB.getOrg_abreviation(),errorNotificationBody,emailSubject,"o","uf");

				mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),	errorNotificationBody, emailSubject, "o", "uf", null);
				// removed 17/03/26 mailService.sendEmailNotification(mail, email_address,
				// email_address_to_1, fuzzyFileSelected, sessionMB,
				// errorNotificationBody,emailSubject,"o","uf");
			}

		} catch (TransientPropertyValueException e) {
			LOGGER.info("File Upload Controller processBusinessLogicAsync Transient property value issue : ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,	"Transient Property Error", "A transient property was not saved."));
		} catch (DataIntegrityViolationException e) {
			LOGGER.info("File Upload Controller processBusinessLogicAsync Data integrity violation : ", e);
			FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_FATAL, "Database Error", "Data integrity error occurred."));
		} catch (ConstraintViolationException e) {
			LOGGER.info("File Upload Controller processBusinessLogicAsync Constraint violation: ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,		"Constraint Error", "A constraint violation occurred."));
		} catch (javax.persistence.PersistenceException e) { // Handles Hibernate/JPA SQL-related issues
			LOGGER.info("File Upload Controller processBusinessLogicAsync javax.persistence.PersistenceException : ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,		"Persistence Error", "A database persistence error occurred."));

		} catch (java.sql.SQLException e) { // Catches the raw SQL exception
			LOGGER.info("File Upload Controller processBusinessLogicAsync java.sql.SQLException : ", e);
			FacesContext.getCurrentInstance().addMessage(null,		new FacesMessage(FacesMessage.SEVERITY_FATAL, "SQL Error", "A SQL error occurred: "));
		} catch (Exception e) {
			processingFailed = true; // added 29/04/26
			// ─── Capturer les IDs pour nettoyage par le poll ─────────────────
			failedUploadId = (pendingTableVerif != null) ? pendingTableVerif.getNumUpload() : null;
			failedDecId = pdfTrackingDecId; // peut être null si échec avant saveDeclaration
			try {
				failedMailKey = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
						.get("mailTrackingKey");
			} catch (Exception ignored) {
				failedMailKey = null;
			}
			LOGGER.info("File Upload Controller processBusinessLogicAsync An Error Occured for user :" + sessionMB.getCurrentUser(), e);

			String userErrorMessage = null;
			if (!(e.getMessage().toLowerCase().contains("mail") || e.getMessage().toLowerCase().contains("smtp"))) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,	"ERROR", "Une erreur s'est produite lors de l'enregistrement. Veuillez réessayer."));
				// Extract meaningful error message
				userErrorMessage = "Une erreur s'est produite lors de l'enregistrement. Veuillez réessayer.";
				if (e.getMessage() != null) {
					userErrorMessage += " Détail : " + e.getMessage();
				}
				if (e.getCause() != null) {
					userErrorMessage += " Cause : " + e.getCause().getMessage();
				}

				// Show a short error message to the user
				FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", userErrorMessage));
				PrimeFaces.current().ajax().update("gr"); // added 04/05/26
				PrimeFaces.current().executeScript("PF('growlWV').renderMessage({summary:'Erreur', detail:'Traitement échoué', severity:'error'});"); // added 04/05/26
			}

			// removed 17/03/26 String errorNotificationBody = "Exception ALC Globale ligne
			// 8311 for file upload ALC" + "<p> for user
			// "+sessionMB.getCurrentUser()+"</p>"+" Error like for the user :
			// "+userErrorMessage;
			String errorNotificationBody = MailService.buildErrorNotificationBody(sessionMB.getCurrentUser(),
					sessionMB.getOrg_abreviation(),
					fuzzyFileSelected != null ? fuzzyFileSelected.getFilesname() : "N/A", e.getMessage(),
					e.getCause() != null ? e.getCause().toString() : null, LocalDate.now());
			String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()	+ " --- processBusinessLogicAsync";
			// removed 19/04/26
			// mailService.sendEmailNotification(mail,email_address,email_address_to_1,fuzzyFileSelected,sessionMB.getCurrentUser(),sessionMB.getEmailUser(),sessionMB.getOrg_abreviation(),errorNotificationBody,emailSubject,"o","uf");
			mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,
					sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),
					errorNotificationBody, emailSubject, "o", "uf", null);
			// removed 17/03/26 **/*** mailService.sendEmailNotification(mail,
			// email_address, email_address_to_1, fuzzyFileSelected, sessionMB,
			// errorNotificationBody,emailSubject,"o","uf");

			// Prevent the automatic click behavior if an error occurs
			// PrimeFaces.current().executeScript("alert('An error occurred: " +
			// e.getMessage() + "');"); removed 13/02/25
		}

	}

	public void generatePdfFromDeclaration() {

		try {

			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation()); // added 11/6/25
			// System.setProperty("UserName", sessionMB.getCurrentUser());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser()); // added 11/6/25
			LOGGER.info("Starting PDF generation for declaration.");
			// Document document = new Document(PageSize.A4.rotate());
			DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRANCE);
			symbols.setGroupingSeparator(' '); // Espace pour milliers
			symbols.setDecimalSeparator(decimalSeparator); // Point pour décimal

			DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", symbols);
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

			FacesContext context = FacesContext.getCurrentInstance();
			LOGGER.info("generatePdfFromDeclaration BEFORE get id dec from session"); // System.err.println("before get
																						// id dec from session");
			Long idD = (Long) context.getExternalContext().getSessionMap().get("idDec"); // added 4/9/25
			// removed 4/9/25 Declaration declaration= (Declaration)
			// context.getExternalContext().getSessionMap().get("idD");
			LOGGER.info("generatePdfFromDeclaration AFTER get id dec from session: " + idD); // System.err.println("pdf
																								// alc id declaration
																								// session : "+idD);
			if (idD == null) {
				LOGGER.error("No declaration ID found in session. Cannot proceed with PDF generation.");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur lors de la génération du PDF",
								"Impossible de poursuivre : identifiant de la Déclaration introuvable."));
				return; // stop here
			}
			// Retrieve the declaration object based on the ID
			Declaration declaration = aLCService.getDeclarationById(idD);

			if (declaration == null) {
				LOGGER.error("Declaration object is null. Cannot proceed with PDF generation."); // System.err.println("dec
																									// null");
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur lors de la génération du PDF",
								"Impossible de poursuivre : l'objet Déclaration est introuvable."));
			} else {
				// System.err.println("dec not null"); // removed 7/6/25
				// PdfDeclarationUtil.generateDeclarationPdf(declaration, sessionMB, symbols,
				// decimalSeparator,filename );
				PdfDeclarationUtil.generateDeclarationPdf(declaration, symbols, decimalSeparator, filename,
						sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(), sessionMB.getImage_small(),
						destination, alc_dec_copy);
				context.responseComplete();
			}
		} catch (Exception e) {
			// System.err.println("catch create pdf success");
			LOGGER.info("Erreur Creation PDF de la declaration for user :" + sessionMB.getCurrentUser(), e);
			FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(FacesMessage.SEVERITY_FATAL,
					"Erreur lors de la génération du PDF de la déclaration !", e.getMessage()));
			// e.printStackTrace();
		} finally {
			// removed 17/07/26 MDC.clear(); // added 11/6/25
		}

	}

	private String formatDate(LocalDate date, DateTimeFormatter formatter) {
		try {
			return date != null ? date.format(formatter) : "N/A";
		} catch (Exception e) {
			return "N/A"; // Fallback in case of any unexpected format issues
		}
	}

	public void addMessage(FacesMessage.Severity severity, String summary, String detail) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
	}

	public void generatePdfErrorsDeclaration() {

		try {
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation()); // added 11/6/25
			// System.setProperty("UserName", sessionMB.getCurrentUser());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser()); // added 11/6/25

			Document document = new Document(PageSize.A4.rotate());
			LOGGER.info("PDF ERRORS document creation started.");
			baos = new ByteArrayOutputStream();

			PdfWriter writer = PdfWriter.getInstance(document, baos);

			ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			URL im = servletContext.getResource("/resources/images/banq/" + sessionMB.getImage_small() + ".png");
			writer.setPageEvent(new PdfEventHandler(servletContext, im));
			document.open();
			FacesContext context = FacesContext.getCurrentInstance();
			// Font arial12 = FontUtil.getSafeFont(servletContext, 12, Font.NORMAL); Font
			// arial12Bold = FontUtil.getSafeFont(servletContext, 12, Font.BOLD);
			System.err.println("before get id dec errors from session");
			// NOUVELLE LOGIQUE: Essayer d'abord de récupérer l'ID sauvé, sinon utiliser
			// l'objet temporaire
			ALC_XSD_Errors alc_xsd_errors = null;
			Long idDError = (Long) context.getExternalContext().getSessionMap().get("idALCErrID");
			System.err.println("after get id declaration errors from session: " + idDError);
			if (idDError == null) {
				LOGGER.info("idALCErrID not found in session, unable to generate PDF.");
				// FacesContext.getCurrentInstance().addMessage(null, new
				// FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur: aucun identifiant trouvé
				// pour les irrégularités.", null));
				// return; // stop here
			}
			if (idDError != null) {
				LOGGER.info("Found saved error ID in session: {}", idDError);
				// removed 26/03/26 alc_xsd_errors = alcXsdRepo.findById(idDError).orElse(null);
				// alc_xsd_errors = alcXsdErrorService.findById(idDError);
				Optional<ALC_XSD_Errors> errOpt = alcXsdErrorService.findByIdWithErrors(idDError);

				if (errOpt.isPresent()) {
					alc_xsd_errors = errOpt.get();
				}
				if (alc_xsd_errors != null) {
					LOGGER.info("Successfully loaded ALC_XSD_Errors from database, ID: {}", idDError);
				}
			}

			// removed 4/9/25 ALC_XSD_Errors alc_xsd_errors= (ALC_XSD_Errors)
			// context.getExternalContext().getSessionMap().get("idALCErr");
			// removed 4/9/25 LOGGER.info("PDF generation - ALC_XSD_Errors found: {}",
			// alc_xsd_errors);
			// Retrieve the declaration object based on the ID
			// removed 23/12/25 Declaration declaration =
			// aLCService.getDeclarationById(idD);
			// Option 2: Récupérer l'objet temporaire (si pas sauvé en base)
			if (alc_xsd_errors == null) {
				LOGGER.info("No saved error ID found, checking for temporary error object...");
				alc_xsd_errors = (ALC_XSD_Errors) context.getExternalContext().getSessionMap().get("alcErrorsTemp");
				if (alc_xsd_errors != null) {
					LOGGER.info("Successfully loaded temporary ALC_XSD_Errors from session");
				}
			}

			// Vérification finale
			if (alc_xsd_errors == null) {
				LOGGER.info("No ALC_XSD_Errors found in session (neither saved ID nor temporary object)");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"Erreur: aucune donnée d'irrégularités trouvée pour générer le PDF.", null));
				return;
			}

			// Vérifier que la liste d'erreurs n'est pas vide
			if (alc_xsd_errors.getErrors() == null || alc_xsd_errors.getErrors().isEmpty()) {
				LOGGER.info("ALC_XSD_Errors found but error list is empty");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
						"Aucune irrégularité à afficher dans le PDF.", null));
				return;
			}

			LOGGER.info("ALC_XSD_Errors found, proceeding with PDF generation. Errors size: {}",
					alc_xsd_errors.getErrors() != null ? alc_xsd_errors.getErrors().size() : 0);
			document.add(new Paragraph(" "));
			document.add(new Paragraph(" "));

			document.add(new Paragraph("Upload ID: " + alc_xsd_errors.getNumUpload()));
			// Gérer le cas où la déclaration n'est pas sauvée (ID null)
			if (alc_xsd_errors.getIdDeclaration() != null) {
				document.add(new Paragraph("Declaration ID: " + alc_xsd_errors.getIdDeclaration()));
			} else {
				document.add(new Paragraph("Declaration ID: Non sauvée (erreurs critiques détectées)"));
			}
			// removed 9/9/25 document.add(new Paragraph("Declaration ID: " +
			// alc_xsd_errors.getIdDeclaration()));
			// removed 9/9/25 document.add(new Paragraph("Identified By: " +
			// alc_xsd_errors.getId()));
			// Gérer le cas où l'objet n'est pas sauvé en base (pas d'ID)
			if (alc_xsd_errors.getId() != null) {
				document.add(new Paragraph("Identified By: " + alc_xsd_errors.getId()));
			} else {
				document.add(new Paragraph("Identified By: Session temporaire"));
			}
			document.add(new Paragraph("File Name: " + alc_xsd_errors.getFilename()));
			// document.add(new Paragraph("Portal File Name: " +
			// alc_xsd_errors.getNewFilename()));
			document.add(new Paragraph("Uploaded By: " + alc_xsd_errors.getUsername()));
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			// removed 9/9/25 document.add(new Paragraph("Uploaded At: " +
			// alc_xsd_errors.getTimeUpload().format(formatter)));
			// Gérer le cas où la date pourrait être nulle
			if (alc_xsd_errors.getTimeUpload() != null) {
				// formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
				document.add(new Paragraph("Uploaded At: " + alc_xsd_errors.getTimeUpload().format(formatter)));
			} else {
				document.add(new Paragraph("Uploaded At: "
						+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));
			}

			Font cellFont = new Font(Font.HELVETICA, 10);
			Font cellTuteur = new Font(Font.HELVETICA, 12);
			Font cellBenef = new Font(Font.HELVETICA, 12, Font.BOLD);
			Font agenceFont = new Font(Font.HELVETICA, 14, Font.BOLD);
			document.add(new Paragraph(" "));
			document.add(new Paragraph("List des IRRÉGULARITÉS : "));
			document.add(new Paragraph(" "));
			int x = 1;
			int previousPageNumber = writer.getPageNumber(); // int previousPageNumber = document.getPageNumber(); //
																// Track the current page
			// System.err.println("previous page: "+previousPageNumber);
			// System.err.println("before boucle writer current page number:
			// "+writer.getCurrentPageNumber());System.err.println("before boucle writer
			// page number: "+writer.getPageNumber());
			for (String alc_errors : alc_xsd_errors.getErrors()) {
				// int currentPageNumber = document.getPageNumber();
				int currentPageNumber = writer.getCurrentPageNumber();
				// removed 8/4/25 LOGGER.info("Initial page number: {}", previousPageNumber);

				// If a new page starts, add blank spaces to prevent header overlap
				if (currentPageNumber != previousPageNumber) {
					// removed 8/4/25 LOGGER.info("Page break detected, adding blank spaces.");
					// document.add(new Paragraph(" ")); document.add(new Paragraph(" ")); removed
					// 13/03/25
					document.add(Chunk.NEWLINE);
					document.add(Chunk.NEWLINE); // added 13/03/25
				}

				previousPageNumber = currentPageNumber; // Update the page number tracker

				Chunk boldChunk = new Chunk(x + "-: ", cellBenef);
				// Create the normal text part (e.g., "bad value of date")
				Chunk normalChunk = new Chunk(alc_errors, cellTuteur);
				// Combine both into a single Paragraph
				Paragraph paragraph = new Paragraph();
				paragraph.add(boldChunk);
				paragraph.add(normalChunk);
				document.add(paragraph);
				document.add(new Paragraph(" ")); // new parag 12/03/25
				x++;
			}

			document.close();
			String fileName11 = "IRREGULARITE";

			if (alc_err_show.equalsIgnoreCase("o")) {
				LOGGER.info("write PDF IRREGULARITE To Response ALC Show to User");
				// writePDFToResponseErALC(context.getExternalContext(), baos, fileName11);
				writePDFToResponseErrorsALC(context.getExternalContext(), baos, fileName11);
				context.responseComplete();
			}

			if (alc_err_copy.equalsIgnoreCase("o")) {
				// LOGGER.info("Copy PDF ALC IRREGULARITE to File Systeme");

				// Construct the new PDF file name
				String pdfFileName = alc_xsd_errors.getNewFilename().substring(0,
						alc_xsd_errors.getNewFilename().lastIndexOf(".")) + "_" + fileName11 + ".pdf";
				// System.err.println("copy er: "+pdfFileName);
				// System.err.println("copy er dest: "+destination);
				Path destinationPath = Paths.get(destination, pdfFileName);

				// Convert ByteArrayOutputStream to InputStream
				try (InputStream pdfInputStream = new ByteArrayInputStream(baos.toByteArray())) {
					// Use Files.copy() to copy the InputStream to the destination path
					java.nio.file.Files.copy(pdfInputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
					LOGGER.info("PDF IRREGULARITE successfully copied to: " + destinationPath);
				} catch (IOException e) {
					LOGGER.info("Error copying PDF IRREGULARITE file: " + e.getMessage(), e);
				}
			}

		} catch (Exception e) {
			LOGGER.info("PDF IRREGULARITE creation Exception ", e);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erreur Creation PDF Errors", e.getMessage()));
			// e.printStackTrace();
		} finally {
			// removed 17/07/26 MDC.clear(); // added 11/6/25
		}

	}

	private void writePDFToResponseSuccessALC(ExternalContext externalContext, ByteArrayOutputStream baos,
			String fileName) {
		try {
			// System.err.println("write respons : "+filename.substring(0,
			// filename.lastIndexOf(".")));
			// System.err.println("baos size: "+baos.size());
			externalContext.responseReset();
			externalContext.setResponseContentType("application/pdf");
			externalContext.setResponseHeader("Expires", "0");
			externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			externalContext.setResponseHeader("Pragma", "public");
			externalContext.setResponseHeader("Content-disposition", "attachment;filename="
					+ filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
			externalContext.setResponseContentLength(baos.size());
			// OutputStream out = externalContext.getResponseOutputStream();
			// System.err.println("write befor baos");

			try (OutputStream out = externalContext.getResponseOutputStream()) {
				baos.writeTo(out);
				out.flush();
				// removed 29/6/25 out.close();
			}
			LOGGER.info("write PDF To Response Success ALC");

		} catch (Exception e) {
			// System.err.println("write to response");
			// removed 29/6/25 LOGGER.info("Write PDF To Response success exception ",e);
			// e.printStackTrace();
			if (e instanceof ClientAbortException) {
				LOGGER.info("Client aborted download while writing PDF.");
			} else {
				LOGGER.info("Write PDF To Response failed", e);
			}
		}
	}

	private void writePDFToResponseErrorsALC(ExternalContext externalContext, ByteArrayOutputStream baos,
			String fileName) {
		try {
			// System.err.println("write respons error : "+filename.substring(0,
			// filename.lastIndexOf(".")));
			// System.err.println("baos size: "+baos.size());
			externalContext.responseReset();
			externalContext.setResponseContentType("application/pdf");
			externalContext.setResponseHeader("Expires", "0");
			externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			externalContext.setResponseHeader("Pragma", "public");
			externalContext.setResponseHeader("Content-disposition", "attachment;filename="
					+ filename.substring(0, filename.lastIndexOf(".")) + "_" + fileName + ".pdf");
			externalContext.setResponseContentLength(baos.size());
			// OutputStream out = externalContext.getResponseOutputStream();
			try (OutputStream out = externalContext.getResponseOutputStream()) {
				baos.writeTo(out);
				out.flush();
				// removed 29/6/25 out.close();
			}
			LOGGER.info("write PDF To Response Error ALC");

		} catch (Exception e) {
			// removed 29/6/25 LOGGER.info("PDF Error Exception ",e);
			// e.printStackTrace();
			if (e instanceof ClientAbortException) {
				LOGGER.info("Client aborted download while writing PDF.");
			} else {
				LOGGER.info("Write PDF To Response failed", e);
			}
		}
	}

	private void rembourserALC(String fileName, InputStream in, Long filesize,
	        String fileType, String tikaMedia, InputStream inTika, InputStream inALC)
	        throws Exception {
	    try {
	       // MDC.put("BankName", sessionMB.getOrg_abreviation());
	       // MDC.put("UserName", sessionMB.getCurrentUser());
	        LOGGER.info("Inside REMBOURSER ALC");

	        byte[] rawBytes = org.apache.commons.io.IOUtils.toByteArray(inALC);

	        // Guard type="REM"
	        JAXBContext ctxCheck = JAXBContext.newInstance(Declaration.class);
	        Declaration declCheck = (Declaration) ctxCheck.createUnmarshaller()   .unmarshal(new ByteArrayInputStream(rawBytes));
	        if (!"REM".equals(declCheck.getDeclarationType())) {
	            LOGGER.warn("RALC rejeté: attribut type='{}' ≠ 'REM'",
	                    declCheck.getDeclarationType());
	            addMessage(FacesMessage.SEVERITY_ERROR, "",
	                    "Ce fichier n'est pas une déclaration de remboursement "
	                    + "(attribut type=\"REM\" absent ou incorrect). "
	                    + "Veuillez sélectionner le bon fichier.");
	            return;
	        }

	        // Sauvegarde disque + table_uploads
	        TableUpload tabUp1 = UploadUtility.updateFileALC(
	                destination, destination_Secour, newFileName, fileName,
	                fileType, filesize, in, inTika,
	                fuzzyFileSelected.getFilestype(),
	                fuzzyFileSelected.getControleType(),
	                fuzzyFileSelected.getMediaType(),
	                sessionMB.getOrg_abreviation(),
	                sessionMB.getCurrentUser(),
	                sessionMB.getCode_organisme(),
	                fuzzyFileSelected.getIdfiles());

	        tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection() != null
	                ? fuzzyFileSelected.getIdDirection().getIddirection() : null);
	        tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur != null
	                ? idDirectionOrdonnateur : sessionMB.getCode_organisme());

	        TableUpload tabVerif = fileUpService.saveUp(tabUp1);
	        if (tabVerif == null) {
	            LOGGER.warn("rembourserALC: tabVerif null — abandon");
	            addMessage(FacesMessage.SEVERITY_ERROR, "","Erreur lors de l'enregistrement du téléversement.");
	            return;
	        }

	        // Traitement métier
	        RemboursementResult result = remALcService.processRemboursementALC(
	                rawBytes,
	                tabVerif.getNumUpload(),
	                sessionMB.getCurrentUser(),
	                sessionMB.getCode_organisme());

	        // Session — plus de rembPartials : les partials sont en DB
	        Map<String, Object> session =
	                FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
	        session.put("rembResult",      result);
	        session.put("numUploadRembALC", tabVerif.getNumUpload());

	        // removed 17/07/26 addMessage(FacesMessage.SEVERITY_INFO, "",  "Remboursements traités. Génération du rapport PDF en cours...");
	        PrimeFaces.current().executeScript(
	                "setTimeout(function() { "
	                + "document.getElementById('pdfRALC').click(); }, 1000);");

	    } catch (Exception e) {
	        LOGGER.error("rembourserALC EXCEPTION: {}", e.getMessage(), e);
	        addMessage(FacesMessage.SEVERITY_ERROR, "",
	                "Erreur lors du traitement du remboursement.");
	    } finally {
	        //MDC.clear();
	    }
	}

	/** Action du bouton pdfRALC */
	public void generatePdfAndSendEmailRembALC() {
	    try {
	        Map<String, Object> session =
	                FacesContext.getCurrentInstance().getExternalContext().getSessionMap();

	        RemboursementResult result = (RemboursementResult) session.get("rembResult");
	        if (result == null) {
	            LOGGER.warn("generatePdfAndSendEmailRembALC: rembResult absent de session");
	            return;
	        }

	        // Les partials sont chargés depuis DB dans generateAndSend — pas besoin de les passer
	       // mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,	sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation(),uploadNotificationBody, emailSubject, "n", "uf", mailTrackingKey);
	        String pdfName = remboursementPDFService.generateAndSend(result, destination,newFileName,mail, email_address, email_address_to_1, fuzzyFileSelected,	sessionMB.getCurrentUser(), sessionMB.getEmailUser(), sessionMB.getOrg_abreviation());

	        if (pdfName != null) {
	            LOGGER.info("RALC PDF+email OK: {}", pdfName);
	            session.put("pdfNameRembALC", pdfName);	            
	         // --- NEW CODE HERE ---
	            this.generatedPdfREMname = pdfName; // On garde le nom en mémoire
	            this.pdfREMgenerated = true;        // On active l'affichage du bouton de téléchargement            
	            addMessage(FacesMessage.SEVERITY_INFO, "",  "Remboursements traités. Génération du rapport PDF en cours...");
	         // Tell PrimeFaces to update the specific UI components
	            PrimeFaces.current().ajax().update("gr", "downloadPanelREM");    
	        }
	        // Nettoyage session
	        session.remove("rembResult");
	        session.remove("numUploadRembALC");

	    } catch (Exception e) {
	        LOGGER.error("generatePdfAndSendEmailRembALC EXCEPTION: {}", e.getMessage(), e);
	        addMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Le PDF n'a pas pu être généré.");
	        PrimeFaces.current().ajax().update("gr");
	    }
	}
	
	public StreamedContent getYourPdfStream() {
	    if (!pdfREMgenerated || generatedPdfREMname == null) {
	        LOGGER.warn("getYourPdfStream appelé alors que le PDF n'est pas encore prêt.");
	        return null;
	    }

	    try {
	        // Cibler le fichier généré sur le disque (dans le dossier destination)
	        File file = new File(destination, generatedPdfREMname);	        
	        if (!file.exists()) {
	            LOGGER.error("Le fichier PDF n'existe pas physiquement sur le disque : {}", file.getAbsolutePath());
	            return null;
	        }
	        // PrimeFaces 10 Builder Pattern
	        return DefaultStreamedContent.builder()
	                .name(generatedPdfREMname)
	                .contentType("application/pdf")
	                .stream(() -> {
	                    try {
	                        return new FileInputStream(file);
	                    } catch (Exception e) {
	                        LOGGER.error("Erreur lors de la lecture du fichier PDF", e);
	                        return null;
	                    }
	                })
	                .build();
	    } catch (Exception e) {
	        LOGGER.error("Erreur fatale dans getYourPdfStream : {}", e.getMessage(), e);
	        return null;
	    }
	}
	
	private void updateFileALC(String fileName, InputStream in, Long filesize, String fileType, String tikaMedia,
			InputStream inTika, InputStream inALC) throws InterruptedException, Exception {

		try {
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());

			LOGGER.info("Inside UPDATE ALC");
			System.err.println("inside update");
			TableUpload tabUp1 = UploadUtility.updateFileALC(destination, destination_Secour, newFileName, fileName,
					fileType, filesize, in, inTika, fuzzyFileSelected.getFilestype(),
					fuzzyFileSelected.getControleType(), fuzzyFileSelected.getMediaType(),
					sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser(), sessionMB.getCode_organisme(),
					fuzzyFileSelected.getIdfiles());
			if (fuzzyFileSelected.getIdDirection() != null) {
				// System.err.println("file have direction:
				// "+fuzzyFileSelected.getIdDirection().getIddirection());
				tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection().getIddirection());
			} else {
				// System.err.println("file have organisme not direction");
				tabUp1.setOrgDestinataire(null);// organismeDest);
			}
			// tabUp1.setOrgDestinataire(organismeDest);
			if (idDirectionOrdonnateur != null) {
				// System.err.println("user have direction");
				tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
			} else {
				// System.err.println("user have organisme not direction");
				tabUp1.setOrgOrdonnateur(sessionMB.getCode_organisme());
			}
			// Save to DB
			TableUpload tabVerif = fileUpService.saveUp(tabUp1);
			if (tabVerif != null) {
				System.err.println("tab verif not null");
				Long idDecUP = (Long) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
						.get("idDecUP");
				DeclarationUpdate decUp = aLCService.findDeclarationUpdateById(idDecUP);
				decUp.setNumUpload(tabVerif.getNumUpload());
				// decUp.setStatus("o"); removed 25/8/25
				aLCService.saveDeclarationUpdate(decUp);
				System.err.println("after dec save");
			} else {
				System.err.println("tab verif is null");
				LOGGER.info("Update ALU, TabVerif is null");
			}

			addMessage(FacesMessage.SEVERITY_INFO, "",
					"Correspondances appliquées et fichier téléversé avec succès. Un rapport PDF sera généré");
			// removed 7/6/25
			// PrimeFaces.current().executeScript("document.getElementById('pdfALU').click()");
			PrimeFaces.current()
					.executeScript("setTimeout(function() { document.getElementById('pdfALU').click(); }, 1000);");

		} catch (Exception e) {
			// TODO: handle exception
			System.err.println("inside update file alc exception");
			LOGGER.info("updateFileALC EXCEPTION: " + e);
			e.printStackTrace();
		} finally {
			// removed 17/07/26 MDC.clear(); // added 3/7/25
		}

	}

	private void copyTransaction(String fileName, InputStream in, Long filesize, String fileType, String tikaMedia,
			InputStream inTika, InputStream inALC) throws InterruptedException, Exception {

		LOGGER.info("In copyTransaction Function upload full path : " + destination + " for user: "
				+ sessionMB.getCurrentUser());
		// this.pendingInALC = inALC;
		// added 29/05/22

		try {
			Path path = Paths.get(destination + newFileName);
			// System.err.println("all: "+destination+newFileName);
			if (java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
				// System.err.println("existe");
				if (java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
					// System.err.println("regu");
					String nam = null;

					String withOutExtention = newFileName.substring(0, newFileName.lastIndexOf("."));
					// System.err.println("last: "+withOutExtention);
					String[] spli = withOutExtention.split("_");
					// System.err.println("spli : "+spli.length);
					switch (spli.length) {
					case 4:
						// System.err.println("lenth 4");
						int num = Integer.valueOf(spli[3]) + 1;
						// System.err.println("new num: "+num);
						if (num < 10) {
							// System.err.println("<10");
							nam = "00" + num;
						} else if (num < 100) {
							// System.err.println("<100");
							nam = "0" + num;
						} else {
							// System.err.println("autre");
							nam = String.valueOf(num);
						}
						// System.err.println("nam last: "+nam);
						newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "."
								+ fuzzyFileSelected.getFilestype();
						break;

					case 5:
						// System.err.println("lenth 5");
						int num1 = Integer.valueOf(spli[3]) + 1;
						// System.err.println("new num1: "+num1);
						if (num1 < 10) {
							// System.err.println("<10");
							nam = "00" + num1;
						} else if (num1 < 100) {
							// System.err.println("<100");
							nam = "0" + num1;
						} else {
							// System.err.println("autre");
							nam = String.valueOf(num1);
						}
						// System.err.println("nam last: "+nam);
						newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "_" + spli[4] + "."
								+ fuzzyFileSelected.getFilestype();

						break;
					default:
						break;
					}

				}
			} else {
				// System.err.println("nexiste pas");
			}

			// rem 05/01/2026 OutputStream out = new FileOutputStream(new File(destination
			// +newFileName)); //fileName)); // ByteArrayOutputStream outStream = new
			// ByteArrayOutputStream(); rem 21/02/24
			int read = 0, buffOnce = 4096;
			byte[] bytes = new byte[buffOnce];// [20480]; //[1024];
			// InputStream in1=in; // byte[] buf= new byte[filesize.intValue()];
			int siz = filesize.intValue(), i = 0, j = 0;
			byte byteVal = filesize.byteValue();
			BigDecimal ddb = new BigDecimal(filesize);
			BigDecimal ddb4096 = new BigDecimal(buffOnce);
			BigDecimal nbig = ddb.divide(ddb4096, 2, RoundingMode.HALF_UP);
			int nbrJump = nbig.intValue();

			BigDecimal nbig100 = nbig.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

			BigDecimal jump1 = new BigDecimal(String.valueOf(nbig100.intValue()))
					.multiply(new BigDecimal(String.valueOf(buffOnce)));
			// System.err.println("jump1 : " + jump1);
			int valReadFor1 = jump1.intValue();
			pro = 1;
			beginAt = LocalDateTime.now();
			Long startTime = Instant.now().getEpochSecond();
			Long startTimeMillS = Instant.now().toEpochMilli();
			idEnvoi = 0;
			String retDTDCheck = null;
			TransactionDeclaration trBank = null;
			List<String> businessErrors = new ArrayList<>();
			List<String> lowErrors = new ArrayList<>();
			switch (fuzzyFileSelected.getMediaType()) {
			case "application/xml":
				System.err.println("xml file");

				switch (fuzzyFileSelected.getControleType()) {

				case "schema":
					// System.err.println("xml file case schema");
					try {
						retDTDCheck = validateAgainstXSDGlobal_ALC(in2);
						// System.err.println("r check : " + retDTDCheck);

						if (retDTDCheck.contains("true")) {
							// System.err.println("ret check true schema");
							// in2.reset();
							LOGGER.info("In Copy Transaction Function return Schema Check is TRUE");

							trBank = transactionXmlService.parseAndValidateXMLTransaction(inALC, businessErrors,
									sessionMB.getCode_organisme(), lowErrors, sessionMB.getId_organisme(), fileHash,
									sessionMB.getCurrentUser(), sessionMB.getOrg_abreviation(), fileName); // ,pendingTableVerif.getNumUpload());
							if (businessErrors != null && !businessErrors.isEmpty()) {
								LOGGER.info("Business validation errors found: {}", businessErrors);
								System.err.println("business error not empty after ret dtd check");
								FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
										FacesMessage.SEVERITY_ERROR, "⚠️ Erreurs de validation métier", "<html>"
												+ "<p>Le fichier XML a été traité, mais il contient des valeurs invalides pour certains paramètres </p>"
												+ "<p>Ces erreurs concernent des codes ou valeurs non reconnus par le système.</p>"
												+ "<p>Si aucun message n’indique que le téléversement a été bloqué, veuillez simplement prendre note de ces anomalies et contacter votre interlocuteur si nécessaire.</p>"
												+ "<hr/>" + formatBusinessErrorsAsHtml(businessErrors) + "</html>"));
								// PrimeFaces.current().ajax().update("msgs");
								// return null; // empêcher la sauvegarde en DB
								if ("o".equalsIgnoreCase(tr_blockTrans)) {
									LOGGER.info(
											"Upload BLOCKED by parameter blockTrans=o — business errors detected for file {}",
											fileName);
									System.err.println("business error not empty and block upload");
									FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
											FacesMessage.SEVERITY_FATAL, "⛔ Téléversement bloqué",
											"Le téléversement a été bloqué par la configuration de la plateforme ."
													+ "Veuillez corriger les erreurs et re-téléverser le fichier."));
									// Ensure streams are closed if already used
									try {
										in.close();
										inALC.close();
										inTika.close();
									} catch (Exception e) {
										LOGGER.info("Stream already closed or not initialized", e);
									}
									return; // ⛔ STOP HERE
								}
							} else {
								try (OutputStream out = new FileOutputStream(new File(destination + newFileName))) {
									while ((read = in.read(bytes)) != -1) {

										out.write(bytes, 0, read);
										// outStream.write(bytes, 0, read); rem 21/02/24

										j = j + buffOnce;
										i = i + buffOnce;
										if (i < filesize.intValue() && j == valReadFor1) {
											// progress++;
											// increment();
											progress = updateProgress(progress, siz, 1);
											setProgress(progress);
											pro++;
											j = 0;
											// PrimeFaces.current().ajax().update("premot");

										} else if (i >= filesize.intValue()) {
											// System.err.println("i sup");
											pro = 100;
										}
									}
								}
								if (destination_Secour != null) {
									// System.err.println("destination 2 not null");
									LOGGER.info("copy into second folder");
									OutputStream out_secours = new FileOutputStream(
											new File(destination_Secour + newFileName));
									ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
									int read_secour = 0, buffOnce_secour = 4096;
									byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
									while ((read_secour = inTika.read(bytes_secours)) != -1) {

										out_secours.write(bytes_secours, 0, read_secour);
										outStream_secour.write(bytes_secours, 0, read_secour);
									}

									inTika.close();
									out_secours.flush();
									out_secours.close();
									outStream_secour.flush();
									outStream_secour.close();
								}

							}

						} else {
							// System.err.println("return Scema false ");
							LOGGER.info("In Copy Transaction Function return Schema Check is FALSE");
						}
						/* SHowing XSD ERRORS */
						if ("o".equalsIgnoreCase(tr_xsd_show) && errorMessages != null && !errorMessages.isEmpty()) {
							// LOGGER.info("Copy Transaction Show XSD Message - xsd_err_show - exists for
							// user: " + sessionMB.getCurrentUser());
							LOGGER.info("Transaction XSD errors found and displayed as xsd_error_show is 'o' : "
									+ errorMessages);

							FacesContext.getCurrentInstance().addMessage("", new FacesMessage(
									FacesMessage.SEVERITY_WARN, "⚠️ Avertissement: validation XSD Transaction", "<html>"
											+ "<p>Si aucun message de confirmation indiquant que le fichier a été téléversé avec succès n’apparaît et que vous voyez uniquement <strong>Avertissement: validation XSD</strong>, veuillez examiner les erreurs ci-dessous.</p>"
											+ "<p>Ces erreurs peuvent concerner, par exemple, des incohérences dans les noms des balises ou des données mal formatées.</p>"
											+ "<p>Vous pouvez ignorer ce message si vous jugez que ces erreurs ne sont pas valides, sinon veuillez contacter votre interlocuteur .</p>"
											+ "<hr/>" + formatErrorMessagesAsHtml(errorMessages) + "</html>"));
							System.err.println("before growl");
							PrimeFaces.current().ajax().update("grALC");
						} else {
							// LOGGER.info("XSD errors found but not displayed as xsd_error_show is 'n' for
							// user: " + sessionMB.getCurrentUser());
							LOGGER.info("Transaction XSD errors found but not displayed as xsd_error_show is  'n' : "
									+ errorMessages);
						}
					} catch (Exception e) {
						// TODO: handle exception
						LOGGER.info(
								"In Copy Transaction Function Exception try { retDTDCheck = validateAgainstXSDGlobal_ALC(in2); :  "
										+ e);
						// System.err.println("ds error ");
					}

					break; /* end case schema */

				default: // rem n 26/02/24
					// System.err.println("xml file case n aucun controle");
					try (OutputStream out = new FileOutputStream(new File(destination + newFileName))) {
						while ((read = in.read(bytes)) != -1) {

							out.write(bytes, 0, read);

							// outStream.write(bytes, 0, read); rem 21/02/24

							// System.err.println("j: " + j + " --- i: " + i + " ----- progresssss: " +
							// progress);
							j = j + buffOnce;
							i = i + buffOnce;
							if (i < filesize.intValue() && j == valReadFor1) {
								// progress++;
								// increment();
								progress = updateProgress(progress, siz, 1);
								setProgress(progress);
								pro++;
								j = 0;

							} else if (i >= filesize.intValue()) {
								// System.err.println("i sup");
								pro = 100;
							}
						}
					}
					// System.err.println("traitement destination 2");

					if (destination_Secour != null) {
						// System.err.println("destination 2 not null");
						LOGGER.info("copy into second folder");
						OutputStream out_secours = new FileOutputStream(new File(destination_Secour + newFileName));
						ByteArrayOutputStream outStream_secour = new ByteArrayOutputStream();
						int read_secour = 0, buffOnce_secour = 4096;
						byte[] bytes_secours = new byte[buffOnce_secour];// [20480]; //[1024];
						while ((read_secour = inTika.read(bytes_secours)) != -1) {

							out_secours.write(bytes_secours, 0, read_secour);
							outStream_secour.write(bytes_secours, 0, read_secour);
						}

						inTika.close();
						out_secours.flush();
						out_secours.close();
						outStream_secour.flush();
						outStream_secour.close();
					}

					break; /* end case n */

				} /* End xml file controle type */

				break; /* End File Media Type XML */

			}

			/* added 25/12/24 begin test checkDTD to terminate procees if true */
			boolean hasBusinessErrors = businessErrors != null && !businessErrors.isEmpty();
			boolean dtdIsTrue = retDTDCheck == null || retDTDCheck.contains("true");// "true".equalsIgnoreCase(retDTDCheck.trim())
			boolean hasAnyErrors = hasBusinessErrors || dtdIsTrue;

			boolean blockTransactions = "o".equalsIgnoreCase(tr_blockTrans);
			System.err.println("not has any error: " + (!hasAnyErrors));
			System.err.println("!blockTransactions: " + (!blockTransactions));
			System.err.println("has any error: " + (hasAnyErrors));
			System.err.println("!hasAnyErrors || !blockTransactions: " + (!hasAnyErrors || !blockTransactions));
			if (!hasAnyErrors || !blockTransactions) {

				// removed 4/01/26 if (hasBusinessErrors && dtdIsTrue) {
				System.err.println("continue ---> !hasAnyErrors || !blockTransactions");
				in.close();
				// out.flush();
				// rem 05/01/2026 out.close();
				endsAt = LocalDateTime.now();
				timeUp = LocalDateTime.now();
				Long endTime = Instant.now().getEpochSecond();
				Long endTimeMillS = Instant.now().toEpochMilli();

				Long elapsedTime = endTime - startTime;
				Long elapsedTimeMillS = endTimeMillS - startTimeMillS;

				tabUp1 = new TableUpload();

				tabUp1.setBordereau(null);
				tabUp1.setDateUpload(LocalDate.now());
				tabUp1.setDescription("Téléversé avec succès");
				tabUp1.setFilename(filename);
				tabUp1.setNewFilename(newFileName);
				tabUp1.setFiletype(fileType);
				tabUp1.setTimeUpload(timeUp);
				tabUp1.setUsername(username);
				tabUp1.setBeginAt(beginAt);
				tabUp1.setEndsAt(endsAt);
				tabUp1.setEtatUpload("blue");
				tabUp1.setColor("blue");
				if (fuzzyFileSelected.getIdDirection() != null) {
					// System.err.println("file have direction:
					// "+fuzzyFileSelected.getIdDirection().getIddirection());
					tabUp1.setOrgDestinataire(fuzzyFileSelected.getIdDirection().getIddirection());
				} else {

					tabUp1.setOrgDestinataire(null);// organismeDest);
				}
				if (idDirectionOrdonnateur != null) {
					// System.err.println("user have direction");
					tabUp1.setOrgOrdonnateur(idDirectionOrdonnateur);
				} else {
					// System.err.println("user have organisme not direction");
					tabUp1.setOrgOrdonnateur(sessionMB.getCode_organisme());
				}
				tabUp1.setImage("b");
				tabUp1.setElapsedMillS(elapsedTimeMillS);
				tabUp1.setElapsedSecond(elapsedTime);
				tabUp1.setEnvoi(fuzzyFileSelected.getIdfiles()); // change 4/5/22 from set id envoi
				tabUp1.setBank(sessionMB.getCode_organisme()); // added 25/12/21
				pendingTableVerif = fileUpService.saveUp(tabUp1);

				if (pendingTableVerif == null) {
					// System.err.println("tab null");
					LOGGER.info("Save UPLOAD, pendingTableVerif is null");
					FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
							"ERROR",
							" échec de téléversement. Veuillez réessayer. Si le problème persiste contactez votre interlocuteur"));
				} else {
					// List<String> businessErrors =new ArrayList<>(); List<String> lowErrors =new
					// ArrayList<>();
					// TransactionDeclaration
					// trBank=transactionXmlService.parseAndValidateXMLTransaction(inALC,
					// businessErrors, sessionMB.getCode_organisme(), lowErrors,
					// sessionMB.getId_organisme(), fileHash, sessionMB.getCurrentUser(),
					// sessionMB.getOrg_abreviation(), fileName,pendingTableVerif.getNumUpload());
					if (trBank != null) {
						System.err.println("tr bank not null");
						trBank.setEnvoi(fuzzyFileSelected.getIdfiles());
						trBank.setFilename(filename);
						trBank.setNewFilename(newFileName);
						trBank.setNumUpload(pendingTableVerif.getNumUpload());
						TransactionDeclaration trB = transactionDeclarationRepo.save(trBank);

						if (trB != null) {
							try {

								String uploadNotificationBody = XmlReportBuilder
										.buildTransactionUploadNotificationBody(fuzzyFileSelected, trB);
								String emailSubject = sessionMB.getOrg_abreviation() + " --- "
										+ LocalDate.now().toString() + " --- notification de téléversement";
								mailService.sendEmailNotification(mail, email_address, email_address_to_1,
										fuzzyFileSelected, sessionMB, uploadNotificationBody, emailSubject, "n", "uf");
								FacesContext.getCurrentInstance()
										.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
												"Upload Successful",
												"Fichier téléversé avec succès. Traitement des données en cours..."));
								LOGGER.info("File uploaded successfully and trB saved to DB, for user: "
										+ sessionMB.getCurrentUser());
							} catch (Exception e) {
								LOGGER.info("Failed to build/send upload notification email", e);
								FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
										FacesMessage.SEVERITY_WARN, "Téléversement effectué",
										"Le fichier a été enregistré, mais l’email de notification n’a pas pu être envoyé."));
							}

						} else {
							LOGGER.error("TransactionDeclaration trB not saved");
							throw new IllegalStateException("TransactionDeclaration not saved");

						}

					}

				}

			} else { /* end check returnDTD final */
				LOGGER.info("Final check DTD SCHEMA false: " + retDTDCheck); // System.err.println("final check DTD
																				// SCHEMA false: "+retDTDCheck);
			}
		} catch (TransientPropertyValueException e) {
			LOGGER.info("File Upload Controller Transient property value issue : ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
					"Transient Property Error", "A transient property was not saved."));
		} catch (DataIntegrityViolationException e) {
			LOGGER.info("File Upload Controller Data integrity violation : ", e);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Database Error", "Data integrity error occurred."));
		} catch (ConstraintViolationException e) {
			LOGGER.info("File Upload Controller Constraint violation: ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
					"Constraint Error", "A constraint violation occurred."));
		} catch (javax.persistence.PersistenceException e) { // Handles Hibernate/JPA SQL-related issues
			LOGGER.info("File Upload Controller javax.persistence.PersistenceException : ", e);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
					"Persistence Error", "A database persistence error occurred."));

		} catch (Exception e) {
			LOGGER.info("File Upload Controller An Error Occured for user :" + sessionMB.getCurrentUser(), e);
			String userErrorMessage = null;
			if (!(e.getMessage().toLowerCase().contains("mail") || e.getMessage().toLowerCase().contains("smtp"))) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL,
						"ERROR", "Une erreur s'est produite lors de l'enregistrement. Veuillez réessayer."));
				// Extract meaningful error message
				userErrorMessage = "Une erreur s'est produite lors de l'enregistrement. Veuillez réessayer.";
				if (e.getMessage() != null) {
					userErrorMessage += " Détail : " + e.getMessage();
				}
				if (e.getCause() != null) {
					userErrorMessage += " Cause : " + e.getCause().getMessage();
				}

				// Show a short error message to the user
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR", userErrorMessage));
			}

			String errorNotificationBody = "Exception Transaction Globale ligne 9107 for file upload ALC"
					+ "<p> for user " + sessionMB.getCurrentUser() + "</p>" + " Error like for the user : "
					+ userErrorMessage;

			String emailSubject = sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString()
					+ " --- File Upload Controller An Error Occured ";
			mailService.sendEmailNotification(mail, email_address, email_address_to_1, fuzzyFileSelected, sessionMB,
					errorNotificationBody, emailSubject, "o", "uf");

			// Prevent the automatic click behavior if an error occurs
			// PrimeFaces.current().executeScript("alert('An error occurred: " +
			// e.getMessage() + "');"); removed 13/02/25
		}

	}

	public void downloadALUPDF() throws Exception {
		System.err.println("ALU PDF");
		try {
			// removed 17/07/26 MDC.put("BankName", sessionMB.getOrg_abreviation());
			// removed 17/07/26 MDC.put("UserName", sessionMB.getCurrentUser());
			Long idDecUP = (Long) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("idDecUP");
			LOGGER.info("Download ALU PDF ID declaration Update from session is: " + idDecUP);
			DeclarationUpdate decUp = aLCService.findDeclarationUpdateById(idDecUP);
			if (decUp != null) {
				System.err.println("downloadALUPDF dec up is not null and destination is: " + destination);
				String pdfFileName = decUp.getPdfFileName();

				Path pdfPath = Paths.get(destination, pdfFileName);
				try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
					java.nio.file.Files.copy(pdfPath, baos);
					// PdfDeclarationUtil.writePDFToResponseSuccessALC(FacesContext.getCurrentInstance().getExternalContext(),
					// baos, pdfFileName);
					writePDFToResponseSuccessALC(FacesContext.getCurrentInstance().getExternalContext(), baos,
							pdfFileName);
				} catch (IOException e) {
					LOGGER.error("Failed to stream PDF, Download from Shared File System Error", e);
				}
				FacesContext.getCurrentInstance().responseComplete();
			} else {
				System.err.println("downloadALUPDF dec up is null");
				LOGGER.info("Download ALU PDF, Find Declaration UpdateById is null, NOT FOUND ");
			}
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.info("Error in Download PDF ALU: " + e);
			throw new Exception("Error in Download PDF ALU: " + e.getMessage());
		}

	}

	public void downloadGeneratedDeclarationPdf() {
		try {
			
			String filePath1 = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("decPdfPath");
			//System.err.println("download pdf fileuploadcontroller path pdf from session: "+filePath1); \\172.21.38.84\PortailFiles\BA\IN\ALC_001_03062026_001_DEC.pdf
		        if (filePath1 == null) {
		        	LOGGER.error("Session 'decPdfPath' is null. Cannot download declaration PDF.");
		            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Chemin PDF introuvable en session. Veuillez utilisé le Menu Historique pour le télécharger");
		        	//addMessage(FacesMessage.SEVERITY_ERROR, "", "Chemin PDF introuvable en session");
		            return;  //added 02/06/26
		        }
		        
		        File pdfFile = new File(filePath1);
		        if (!pdfFile.exists()) {
		            LOGGER.error("Declaration PDF file does not exist "); // at: " + filePath);
		            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Le fichier PDF est en cours de génération ou est introuvable. Veuillez patienter un instant.");
		            return;
		        }

		        // 2. Stream it back to the user
		        PdfDeclarationUtil.streamFileToResponse(filePath1, pdfFile.getName(), FacesContext.getCurrentInstance().getExternalContext());
		        
		// removed 02/06/26	Long idD = (Long) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("idDec");
		// removed 02/06/26 	Declaration dec = aLCService.getDeclarationById(idD);
		/*
		 * if (dec == null) { FacesContext.getCurrentInstance().addMessage(null, new
		 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
		 * "Déclaration introuvable pour l’ID " + idD)); return; }
		 */

		// removed 02/06/26	String filePath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_DEC.pdf")).toString();
		// removed 02/06/26 	PdfDeclarationUtil.downloadPdfFromFileSystem(filePath, new File(filePath).getName());
			// pdfGenerationService.downloadDeclarationPdf(idD, destination);
			// try {
			// String filePath = pdfGenerationService.downloadDeclarationPdf(idD,
			// destination);
			// PdfDeclarationUtil.downloadPdfFromFileSystem(filePath, new
			// File(filePath).getName());
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_ERROR, "Téléchargement impossible", e.getMessage()));
		}
	}

	public void downloadGeneratedErrorsPdf() {
		try {
	        String filePath1 = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("errPdfPath");
	        LOGGER.info("download ERROR pdf fileuploadcontroller path pdf from session: " + filePath1);
	        
	        if (filePath1 == null) {
	            LOGGER.error("Session 'errPdfPath' is null. Cannot download ERROR PDF.");
	            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Chemin PDF Irrégularité introuvable en session. Veuillez utiliser le Menu Historique pour le télécharger.");
	            return;
	        }
	        
	        File pdfFile = new File(filePath1);
	        if (!pdfFile.exists()) {
	            LOGGER.error("Error PDF file does not exist at: " + filePath1);
	            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Le fichier PDF est en cours de génération ou est introuvable. Veuillez patienter un instant.");
	            return;
	        }

	        // Stream it directly to the response, bypassing memory buffers
	        PdfDeclarationUtil.streamFileToResponse(filePath1, pdfFile.getName(), FacesContext.getCurrentInstance().getExternalContext());
	        
	    } catch (Exception e) {
	        LOGGER.error("Error during downloadGeneratedErrorsPdf: ", e);
	        addMessage(FacesMessage.SEVERITY_ERROR, "Téléchargement impossible", "Une erreur est survenue lors du téléchargement.");
	    }
		
		// removed 02/06/26 Long idDEr = (Long) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("idALCErrID");
		// removed 02/06/26 pdfGenerationService.downloadErrorsPdf(idDEr, destination);
	}

	// Polling listener method
	public void refreshValidationProgress() {
		// ─── Guard erreur : traitement échoué → arrêter le poll ─────────────────
		if (processingFailed) {
			System.err.println("poll: processingFailed=true → arrêt poll");
			PrimeFaces.current().executeScript("PF('myPoll').stop(); hideProgressBar();");
			PrimeFaces.current().ajax().update("msgs");
			// Nettoyer progressMap
			if (failedUploadId != null) {
				aLCService.clearProgress(failedUploadId);
				progressStateMap.remove(failedUploadId);
			}
			// Nettoyer pdfDecStatus / pdfErrStatus
			if (failedDecId != null) {
				pdfGenerationService.clearDecPdfStatus(failedDecId);
				pdfGenerationService.clearErrPdfStatus(failedDecId);
				alcXsdErrorService.clearDbErrorStatus(failedDecId);
			}
			// Nettoyer emailStatus
			if (failedMailKey != null) {
				mailService.clearEmailStatus(failedMailKey);
				try {
					FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("mailTrackingKey");
				} catch (Exception ignored) {
				}
			}
			// removed car le js peut ne pas etre plus rapid que le serveur et ici le poll
			// va la retrouver a false si un deuxieme appel se produis avant le UI
			// PF('myPoll').stop() processingFailed = false; // reset pour le prochain
			// upload
			failedUploadId = null;
			failedDecId = null;
			failedMailKey = null;
			pdfDecAsyncLaunched = false;
			pdfErrAsyncLaunched = false;
			pdfTrackingDecId = null;
			
			// Le FacesMessage d'erreur a déjà été ajouté dans le catch
			// Le msgs update suffit pour l'afficher dans le growl
			return;
		}
		// ─── Guard Phase 1 : traitement en cours ───────────────────────────────
		// removed 22/05/26 	System.err.println("pending tab verif: " + pendingTableVerif);

		// removed 22/05/26	System.err.println("pdfDecAsyncLaunched : " + pdfDecAsyncLaunched);
		// removed 22/05/26 	System.err.println("pdfErrAsyncLaunched: " + pdfErrAsyncLaunched);
		if (isALCFile() && pendingTableVerif != null) {
			// removed 22/05/26 System.err.println("is alc et pending not null");
			Long uploadId = pendingTableVerif.getNumUpload();
			// removed 22/05/26 System.err.println("id upl poll pending: " + uploadId);

			ProgressInfo info = aLCService.getProgress(uploadId); // null si pas démarré
			if (info == null) {
				// startProgress() pas encore appelé (JAXB pas fini) — attendre
				// removed 22/05/26 	System.err.println("poll: progress null, waiting for startProgress...");
				return;
			}

			progress2 = info.getPercentage().get();
			String status = info.getStatus().get();
			String state = progressStateMap.getOrDefault(uploadId, "HIDE");
			// removed 22/05/26 System.err.println("poll: p2=" + progress2 + " step=" + activeStep + " state=" + state + " status=" + status);
LOGGER.info("poll: p2=" + progress2 + " step=" + activeStep + " state=" + state + " status=" + status);
			switch (state) {

			case "SHOW":
				PrimeFaces.current().executeScript("showProgressBar();");
				progressStateMap.put(uploadId, "VISIBLE");
				// removed 22/05/26 System.err.println("poll: SHOW→VISIBLE, showProgressBar");
				break;

			case "HIDE":
				PrimeFaces.current().executeScript("hideProgressBar();");
				progressStateMap.put(uploadId, "HIDDEN");
			// removed 22/05/26 	System.err.println("poll: HIDE→HIDDEN, hideProgressBar");
				break;

			case "VISIBLE":
				if (info.isProcessing()) {
					// ─── En cours : mettre à jour la barre ───────────────
					progress2 = info.getPercentage().get();
					String rawStatus = info.getStatus().get();
					// ─── Si alcservice a terminé (100%) mais isProcessing encore true ─ //
					// activeStep a été mis à 2 → on est dans la phase save DB
					String displayStatus;
					if (progress2 >= 100 || activeStep == 2) {
						displayStatus = "💾 Enregistrement des bénéficiaires en cours...";
					} else if (activeStep == 3) {
						displayStatus = "📄 Génération des PDF en cours...";
					} else {
						// Phase normale de traitement — status d'alcservice
						displayStatus = rawStatus;
					}
				// removed 22/05/26 	System.err.println("poll VISIBLE processing p2=" + progress2 + " step=" + activeStep + " status="+ displayStatus);
					LOGGER.info("poll VISIBLE processing p2=" + progress2 + " step=" + activeStep + " status="+ displayStatus);
					PrimeFaces.current().executeScript("updateValidationProgressBar(" + progress2 + ", '"+ displayStatus.replace("'", "\\'") + "', " + activeStep + ");");
				} else {
					// ─── Traitement métier terminé : 100% affiché ────────
					// removed 22/05/26 System.err.println("poll: VISIBLE finished, activeStep=" + activeStep);
					LOGGER.info("poll: VISIBLE finished, activeStep=" + activeStep);
					PrimeFaces.current().executeScript("updateValidationProgressBar(100, '" + status.replace("'", "\\'")+ "', " + activeStep + ");");

					// NE PAS cacher la barre ici — l'utilisateur voit 100% et step=3
					// NE PAS changer l'état à HIDDEN ici — le poll doit continuer pour le PDF

					Long idDecV = (Long) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("idDec");

					if (idDecV == null) {
						// idDec pas encore en session — attendre (ne rien changer)
						// removed 22/05/26 System.err.println("poll: VISIBLE finished but idDec null, wait");
						LOGGER.info("poll: VISIBLE finished but idDec null, wait" );
						return;
					}

					/*
					 * if ("o".equalsIgnoreCase(alc_dec_async)) { removed 27/04/26
					 * handlePdfTracking(uploadId, idDecV);
					 */
					// ← Basé sur ce qui a été réellement lancé, pas sur la config
					if (pdfDecAsyncLaunched || pdfErrAsyncLaunched) {
						//System.err.println("case visible pdfDecAsyncLaunched || pdfErrAsyncLaunched");
						handlePdfTracking(uploadId, idDecV);
					} else {
						// PDF synchrone — afficher directement
						//System.err.println("poll pdf async not lunched at all");
						progressStateMap.put(uploadId, "HIDDEN");
						aLCService.clearProgress(uploadId);
						pdfTrackingDecId = null;
						PrimeFaces.current().ajax().update("pdfDownloadPanel pdfDownloadPanelFsWrapper gr");
						PrimeFaces.current().executeScript("showPdfReadyPrompt('" + generatePdfMode + "','DONE','SKIP','SKIP');");
					}
				}
				break;

			default:
				// HIDDEN ou autre — poll continue mais ne fait rien
				break;
			}
			return;
		} else {
			if (!isALCFile()) {
				//PrimeFaces.current().executeScript("hideProgressBar();");
				//System.err.println("is not alc et pending is null");
			}else {
				//System.err.println("is alc et pending is null");
			}
			
			
			
		}

		// ─── Guard Phase 2 : pendingTableVerif=null (clearPendingProcessingData
		// appelé)
		// mais PDF @Async peut encore être en cours ────────────────────────────────
		if (isALCFile() && pdfTrackingDecId != null &&  (pdfDecAsyncLaunched || pdfErrAsyncLaunched)) { // removed 04/05/26 "o".equalsIgnoreCase(alc_dec_async)) {
			String textStatus = (activeStep == 2) ? "💾 Enregistrement des bénéficiaires en cours..."
					: (activeStep == 3) ? "📄 Génération des PDF en cours..." : "✅ Validation terminée";
			// removed 22/05/26 System.err.println("textstatus phase 2: " + textStatus);
			LOGGER.info("textstatus phase 2: " + textStatus);
			// ← AJOUTER : mettre la barre à 100% et le statusText "Terminé"
			// car le bloc VISIBLE-else n'a jamais pu s'exécuter
			// Sécurisation contre les injections JS et les erreurs de syntaxe
			String safeStatus = textStatus.replace("'", "\\'");
			String jsCommand = String.format("updateValidationProgressBar(100, '%s', %d);", safeStatus, activeStep);
			PrimeFaces.current().executeScript(jsCommand);
			// removed 28/04/26 PrimeFaces.current().executeScript(
			// "updateValidationProgressBar(100, "+textStatus+" , " + activeStep + ");");
			handlePdfTracking(null, pdfTrackingDecId);
		}
		// Sinon : rien à faire, le poll tourne à vide jusqu'à showPdfReadyPrompt
	}

	private void handlePdfTracking(Long uploadId, Long idDec) {
		// ─── Statut PDF déclaration ──────────────────────────────────────
		String decStatus;
		if (pdfDecAsyncLaunched) {
			decStatus = pdfGenerationService.getDecPdfStatus(idDec);
		} else {
			decStatus = "SKIP"; // pas lancé → pas besoin d'attendre
		}

		// ─── Statut PDF erreurs ──────────────────────────────────────────
		String errStatus;
		if (pdfErrAsyncLaunched) {
			errStatus = pdfGenerationService.getErrPdfStatus(idDec);
		} else {
			errStatus = "SKIP"; // pas lancé → pas besoin d'attendre
		}
		// removed 22/05/26 System.err.println("handlePdfTracking dec=" + decStatus + " err=" + errStatus + " mode=" + generatePdfMode);
		/*
		 * removed 27/04/26 String decStatus =
		 * pdfGenerationService.getDecPdfStatus(idDec); String errStatus =
		 * "TWO".equals(generatePdfMode) ? pdfGenerationService.getErrPdfStatus(idDec) :
		 * "SKIP";
		 */

		boolean decReady = "SKIP".equals(decStatus) || "DONE".equals(decStatus) || "ERROR".equals(decStatus);  // added skip for decstatus
		boolean errReady = "SKIP".equals(errStatus) || "DONE".equals(errStatus) || "ERROR".equals(errStatus);

		if (decReady && errReady) {

			String textStatus = (activeStep == 3) ? "Finalisation en cours..." : "Validation terminée ✓";
			String safeStatus = textStatus.replace("'", "\\'");
			String jsCommand = String.format("updateValidationProgressBar(100, '%s', %d);", safeStatus, activeStep);

			PrimeFaces.current().executeScript(jsCommand);
			pdfTrackingDecId = null;
			pdfDecAsyncLaunched = false;
			pdfErrAsyncLaunched = false;
			if (uploadId != null) {
				progressStateMap.put(uploadId, "HIDDEN");
				aLCService.clearProgress(uploadId);
			}
			pdfGenerationService.clearPdfStatus(idDec);
			// Nettoyage statuts PDF
			if (!"SKIP".equals(decStatus))
				pdfGenerationService.clearDecPdfStatus(idDec);
			if (!"SKIP".equals(errStatus))
				pdfGenerationService.clearErrPdfStatus(idDec);
			// ← SETTER pdfFsVisible avant l'update pour que JSF rende visible
			/*
			 * if ("DONE".equals(decStatus)) { pdfFsVisible = true; }
			 */
			// Rendre visible le panel de téléchargement si au moins un PDF est prêt
			// removed 22/05/26 System.err.println("dec status: "+decStatus+" , dec Err: "+errStatus);
			LOGGER.info("dec status: "+decStatus+" , dec Err: "+errStatus);
			if ("DONE".equals(decStatus) || "DONE".equals(errStatus)) {
				// removed 22/05/26 System.err.println("handlePdfTracking dec and err =" + decStatus + " err=" + errStatus + " mode=" + generatePdfMode);
				LOGGER.info("handlePdfTracking dec and err =" + decStatus + " err=" + errStatus + " mode=" + generatePdfMode);
				pdfFsVisible = true;
			}

			// removed 27/04/26 String mailStatus =
			// mailService.getEmailStatus(sessionMB.getCurrentUser() + "_mail");
			// Récupérer statut email
			String mailKey = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
					.get("mailTrackingKey");
			String mailStatus = (mailKey != null) ? mailService.getEmailStatus(mailKey) : "SKIP";
			if (mailKey != null) {
				mailService.clearEmailStatus(mailKey);
				FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("mailTrackingKey");
			}
			PrimeFaces.current().ajax().update("pdfDownloadPanel pdfDownloadPanelFsWrapper gr");
			PrimeFaces.current().executeScript(String.format("showPdfReadyPrompt('%s','%s','%s','%s');",
					generatePdfMode, decStatus, errStatus, mailStatus // ← passer le statut email
			));
		}
	}

	// Add method to check if current file is ALC
	public boolean isALCFile() {
		return fuzzyFileSelected != null && fuzzyFileSelected.getCodeFile() != null
				&& fuzzyFileSelected.getCodeFile().equalsIgnoreCase("ALC");
	}

	public int getPro() {
		return pro;
	}

	public List<TableUpload> getListFileUP() {
		return listFileUP;
	}

	public TableUpload getTableUP() {
		return tableUP;
	}

	public String getDestination() {
		return destination;
	}

	public void setListFileUP(List<TableUpload> listFileUP) {
		this.listFileUP = listFileUP;
	}

	public void setTableUP(TableUpload tableUP) {
		this.tableUP = tableUP;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public void setProgress(Integer progress) {
		this.progress = progress;
	}

	public void setPro(int pro) {
		this.pro = pro;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getOrganismeDest() {
		return organismeDest;
	}

	public void setOrganismeDest(String organismeDest) {
		this.organismeDest = organismeDest;
	}

	public String getOrganisme() {
		return organisme;
	}

	public void setOrganisme(String organisme) {
		this.organisme = organisme;
	}

	public TableUpload getTabUp1() {
		return tabUp1;
	}

	public void setTabUp1(TableUpload tabUp1) {
		this.tabUp1 = tabUp1;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getHideFielSetError() {
		return hideFielSetError;
	}

	public void setHideFielSetError(String hideFielSetError) {
		this.hideFielSetError = hideFielSetError;
	}

	public String getHideFielSetSuccess() {
		return hideFielSetSuccess;
	}

	public void setHideFielSetSuccess(String hideFielSetSuccess) {
		this.hideFielSetSuccess = hideFielSetSuccess;
	}

	public String getSig() {
		return sig;
	}

	public void setSig(String sig) {
		this.sig = sig;
	}

	public List<BordereauError> getLiBordereauError() {
		return liBordereauError;
	}

	public void setLiBordereauError(List<BordereauError> liBordereauError) {
		this.liBordereauError = liBordereauError;
	}

	public BordereauError getBordereauError() {
		return bordereauError;
	}

	public void setBordereauError(BordereauError bordereauError) {
		this.bordereauError = bordereauError;
	}

	public List<FormuleError> getLiFormuleError() {
		return liFormuleError;
	}

	public void setLiFormuleError(List<FormuleError> liFormuleError) {
		this.liFormuleError = liFormuleError;
	}

	public FormuleError getFormuleError() {
		return formuleError;
	}

	public void setFormuleError(FormuleError formuleError) {
		this.formuleError = formuleError;
	}

	public ErrorList getErrorList() {
		return errorList;
	}

	public void setErrorList(ErrorList errorList) {
		this.errorList = errorList;
	}

	public List<ErrorList> getLiErrorList() {
		return liErrorList;
	}

	public void setLiErrorList(List<ErrorList> liErrorList) {
		this.liErrorList = liErrorList;
	}

	public List<ErrorList> getLiErrorListF() {
		return liErrorListF;
	}

	public void setLiErrorListF(List<ErrorList> liErrorListF) {
		this.liErrorListF = liErrorListF;
	}

	public String getTikaMediaType() {
		return tikaMediaType;
	}

	public void setTikaMediaType(String tikaMediaType) {
		this.tikaMediaType = tikaMediaType;
	}

	public MediaType getMimetypef() {
		return mimetypef;
	}

	public void setMimetypef(MediaType mimetypef) {
		this.mimetypef = mimetypef;
	}

	public String getAllowType() {
		return allowType;
	}

	public void setAllowType(String allowType) {
		this.allowType = allowType;
	}

	public String getPathAll() {
		return pathAll;
	}

	public void setPathAll(String pathAll) {
		this.pathAll = pathAll;
	}

	public String getSizeLimit() {
		return sizeLimit;
	}

	public void setSizeLimit(String sizeLimit) {
		this.sizeLimit = sizeLimit;
	}

	public String getAccept() {
		return accept;
	}

	public void setAccept(String accept) {
		this.accept = accept;
	}

	public String getHandleFile() {
		return handleFile;
	}

	public void setHandleFile(String handleFile) {
		this.handleFile = handleFile;
	}

	public StreamedContent getStr() {
		return str;
	}

	public void setStr(StreamedContent str) {
		this.str = str;
	}

	public Integer getProgress() {
		return progress;
	}

	public String getTarif_douanier() {
		return tarif_douanier;
	}

	public void setTarif_douanier(String tarif_douanier) {
		this.tarif_douanier = tarif_douanier;
	}

	public String getChe() {
		return che;
	}

	public void setChe(String che) {
		this.che = che;
	}

	public String getBeginDate() {
		return beginDate;
	}

	public void setBeginDate(String beginDate) {
		this.beginDate = beginDate;
	}

	public String getControle_file_name() {
		return controle_file_name;
	}

	public void setControle_file_name(String controle_file_name) {
		this.controle_file_name = controle_file_name;
	}

	public String getPath_in_dest() {
		return path_in_dest;
	}

	public void setPath_in_dest(String path_in_dest) {
		this.path_in_dest = path_in_dest;
	}

	public List<String> getListRapport() {
		return listRapport;
	}

	public void setListRapport(List<String> listRapport) {
		this.listRapport = listRapport;
	}

	public String getNomRapport() {
		return nomRapport;
	}

	public void setNomRapport(String nomRapport) {
		this.nomRapport = nomRapport;
	}

	public List<String> getFuzzyList() {
		return fuzzyList;
	}

	public void setFuzzyList(List<String> fuzzyList) {
		this.fuzzyList = fuzzyList;
	}

	public String getFuzzySelected() {
		return fuzzySelected;
	}

	public void setFuzzySelected(String fuzzySelected) {
		this.fuzzySelected = fuzzySelected;
	}

	public boolean isDefProv() {
		return defProv;
	}

	public void setDefProv(boolean defProv) {
		this.defProv = defProv;
	}

	public List<Nature_Document> getListNatureDocument() {
		return listNatureDocument;
	}

	public void setListNatureDocument(List<Nature_Document> listNatureDocument) {
		this.listNatureDocument = listNatureDocument;
	}

	public List<Files> getLiFuzzyFiles() {
		return liFuzzyFiles;
	}

	public void setLiFuzzyFiles(List<Files> liFuzzyFiles) {
		this.liFuzzyFiles = liFuzzyFiles;
	}

	public Files getFuzzyFileSelected() {
		return fuzzyFileSelected;
	}

	public void setFuzzyFileSelected(Files fuzzyFileSelected) {
		this.fuzzyFileSelected = fuzzyFileSelected;
	}

	public String getRenderDefProv() {
		return renderDefProv;
	}

	public void setRenderDefProv(String renderDefProv) {
		this.renderDefProv = renderDefProv;
	}

	public String getNewFileName() {
		return newFileName;
	}

	public void setNewFileName(String newFileName) {
		this.newFileName = newFileName;
	}

	public String getDefinitive() {
		return definitive;
	}

	public void setDefinitive(String definitive) {
		this.definitive = definitive;
	}

	public boolean isDisableTab() {
		return disableTab;
	}

	public void setDisableTab(boolean disableTab) {
		this.disableTab = disableTab;
	}

	public String getDestination_Secour() {
		return destination_Secour;
	}

	public void setDestination_Secour(String destination_Secour) {
		this.destination_Secour = destination_Secour;
	}

	public String getFileCode() {
		return fileCode;
	}

	public void setFileCode(String fileCode) {
		this.fileCode = fileCode;
	}

	public List<BeneficiaireMatchResult> getResultBenef() {
		return resultBenef;
	}

	public void setResultBenef(List<BeneficiaireMatchResult> resultBenef) {
		this.resultBenef = resultBenef;
	}

	public Beneficiaire getSelectedMatchController() {
		return selectedMatchController;
	}

	public void setSelectedMatchController(Beneficiaire selectedMatchController) {
		this.selectedMatchController = selectedMatchController;
	}

	public void setUnconfirmedNewCount(int unconfirmedNewCount) {
		this.unconfirmedNewCount = unconfirmedNewCount;
	}

	public List<String> getMismatchMessages() {
		return mismatchMessages;
	}

	public void setMismatchMessages(List<String> mismatchMessages) {
		this.mismatchMessages = mismatchMessages;
	}

	public UpdateValidationResult getValidationResult() {
		return validationResult;
	}

	public void setValidationResult(UpdateValidationResult validationResult) {
		this.validationResult = validationResult;
	}

	public String getGeneratePdfMode() {
		return generatePdfMode;
	}

	public void setGeneratePdfMode(String generatePdfMode) {
		this.generatePdfMode = generatePdfMode;
	}

	public int getActiveStep() {
		return activeStep;
	}

	public void setActiveStep(int activeStep) {
		this.activeStep = activeStep;
	}

	public Integer getProgress1() {
		return progress1;
	}

	public void setProgress1(Integer progress1) {
		this.progress1 = progress1;
	}

	public Integer getProgress2() {
		return progress2;
	}

	public void setProgress2(Integer progress2) {
		this.progress2 = progress2;
	}

	public boolean isValidating() {
		return validating;
	}

	public void setValidating(boolean validating) {
		this.validating = validating;
	}

	public String getProgressState() {
		return progressState;
	}

	public void setProgressState(String progressState) {
		this.progressState = progressState;
	}

	public String getAlc_sendBase64() {
		return alc_sendBase64;
	}

	public void setAlc_sendBase64(String alc_sendBase64) {
		this.alc_sendBase64 = alc_sendBase64;
	}

	public String getAlc_pdf_after() {
		return alc_pdf_after;
	}

	public void setAlc_pdf_after(String alc_pdf_after) {
		this.alc_pdf_after = alc_pdf_after;
	}

	public Map<String, List<Files>> getFilesByNature() {
		return filesByNature;
	}

	public void setFilesByNature(Map<String, List<Files>> filesByNature) {
		this.filesByNature = filesByNature;
	}

	public int getBase64Size() {
		return base64Size;
	}

	public void setBase64Size(int base64Size) {
		this.base64Size = base64Size;
	}

	public Long getPdfTrackingDecId() {
		return pdfTrackingDecId;
	}

	public void setPdfTrackingDecId(Long pdfTrackingDecId) {
		this.pdfTrackingDecId = pdfTrackingDecId;
	}

	public boolean isPdfFsVisible() {
		return pdfFsVisible;
	}

	public boolean isPdfDecAsyncLaunched() {
		return pdfDecAsyncLaunched;
	}

	public void setPdfDecAsyncLaunched(boolean pdfDecAsyncLaunched) {
		this.pdfDecAsyncLaunched = pdfDecAsyncLaunched;
	}

	public boolean isPdfErrAsyncLaunched() {
		return pdfErrAsyncLaunched;
	}

	public void setPdfErrAsyncLaunched(boolean pdfErrAsyncLaunched) {
		this.pdfErrAsyncLaunched = pdfErrAsyncLaunched;
	}

	public boolean isProcessingFailed() {
		return processingFailed;
	}

	public void setProcessingFailed(boolean processingFailed) {
		this.processingFailed = processingFailed;
	}

	public Long getFailedUploadId() {
		return failedUploadId;
	}

	public void setFailedUploadId(Long failedUploadId) {
		this.failedUploadId = failedUploadId;
	}

	public Long getFailedDecId() {
		return failedDecId;
	}

	public void setFailedDecId(Long failedDecId) {
		this.failedDecId = failedDecId;
	}

	public String getFailedMailKey() {
		return failedMailKey;
	}

	public void setFailedMailKey(String failedMailKey) {
		this.failedMailKey = failedMailKey;
	}

	public boolean isPdfREMgenerated() {
		return pdfREMgenerated;
	}

	public void setPdfREMgenerated(boolean pdfREMgenerated) {
		this.pdfREMgenerated = pdfREMgenerated;
	}

	public String getGeneratedPdfREMname() {
		return generatedPdfREMname;
	}

	public void setGeneratedPdfREMname(String generatedPdfREMname) {
		this.generatedPdfREMname = generatedPdfREMname;
	}

	

}
