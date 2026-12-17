package dz.ba.portail.service;

import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import dz.ba.portail.model.CacheKey;
import dz.ba.portail.model.PosteFrontiere;
import dz.ba.portail.model.Status;
import dz.ba.portail.repo.MoyenTransportRepository;
import dz.ba.portail.repo.PosteFrontiereRepository;

@Service
public class ReferentialCacheLoader {

    private final ReferentialCache cache;

    private final BankService bankService;
    private final MonService monnaieService;
    private final PayService payService;
    private final TypeOperateurService typeOperateurService;
    private final NatureContratService natureContratService;
    private final MediaTypeService mediaTypeService;
    private final ReferentielformuleService refForm;
    private final TypeDeclarationService typeDeclaration;
    private MoyenTransportRepository moyenTransportRepository;
	private PosteFrontiereRepository posteFrontiereRepository;

    public ReferentialCacheLoader(
            ReferentialCache cache,
            BankService bankService,
            MonService monnaieService,
            PayService payService,
            TypeOperateurService typeOperateurService,
            NatureContratService natureContratService,
            MediaTypeService mediaTypeService,
            ReferentielformuleService refForm,
            TypeDeclarationService typeDeclaration,
            PosteFrontiereRepository posteFrontiereRepository,
            MoyenTransportRepository moyenTransportRepository) {

        this.cache = cache;
        this.bankService = bankService;
        this.monnaieService = monnaieService;
        this.payService = payService;
        this.typeOperateurService = typeOperateurService;
        this.natureContratService = natureContratService;
        this.mediaTypeService = mediaTypeService;
        this.refForm=refForm;
        		this.typeDeclaration=typeDeclaration;
        		this.posteFrontiereRepository=posteFrontiereRepository;
        		this.moyenTransportRepository=moyenTransportRepository;
    }

    @PostConstruct
    public void init() {
        //System.err.println("referential cach load init");
    	loadAll();
    }

    public void loadAll() {
    	//System.err.println("referential cach load all");
    	cache.load(CacheKey.BANK, bankService.getAllBank());
        cache.load(CacheKey.MONNAIE, monnaieService.getAllMonnaie());
        cache.load(CacheKey.PAYS, payService.getAllPays());
        cache.load(CacheKey.TYPE_OPERATEUR, typeOperateurService.getTypeOperateur());
        cache.load(CacheKey.NATURE_CONTRAT, natureContratService.getAllContrat());
        cache.load(CacheKey.MEDIA_TYPE, mediaTypeService.getAllMediaTypeByStatus(Status.ACTIVER));
        //  Ajouter
        cache.load(CacheKey.REF_FORMULE,      refForm.getRefFormule());
        cache.load(CacheKey.TYPE_DECLARATION, typeDeclaration.getTypeDeclaration());
        // postefrontalier et moyen
         cache.load(CacheKey.POSTE_FRONTIERE, posteFrontiereRepository.findAll());
       // pour optimisation si 1000 et il faut modifier cache.load(CacheKey.POSTE_FRONTIERE,posteFrontiereRepository.findAll().stream().collect(Collectors.toMap(PosteFrontiere::getCode, Function.identity()))	);
        cache.load(CacheKey.MOYEN_TRANSPORT, moyenTransportRepository.findAll());
    }

    public void reload(CacheKey key) {
        switch (key) {
            case BANK:
                cache.load(key, bankService.getAllBank());
                break;
            case MONNAIE:
                cache.load(key, monnaieService.getAllMonnaie());
                break;
            case PAYS:
                cache.load(key, payService.getAllPays());
                break;
            case TYPE_OPERATEUR:
                cache.load(key, typeOperateurService.getTypeOperateur());
                break;
            case NATURE_CONTRAT:
                cache.load(key, natureContratService.getAllContrat());
                break;
            case MEDIA_TYPE:
                cache.load(key, mediaTypeService.getAllMediaTypeByStatus(Status.ACTIVER));
                break;
            case REF_FORMULE:
                cache.load(key, refForm.getRefFormule());
                break;
            case TYPE_DECLARATION:
                cache.load(key, typeDeclaration.getTypeDeclaration());
                break;
            case POSTE_FRONTIERE:
                cache.load(key, posteFrontiereRepository.findAll());
                break;
            case MOYEN_TRANSPORT:
                cache.load(key, moyenTransportRepository.findAll());
                break;
        }
    }
}