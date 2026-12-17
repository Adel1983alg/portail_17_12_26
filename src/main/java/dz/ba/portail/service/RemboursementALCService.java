package dz.ba.portail.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.faces.context.FacesContext;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.dto.BeneficiaireProjection;
import dz.ba.portail.dto.RemboursementResult;
import dz.ba.portail.model.Agence;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.BeneficiaireRembourse;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.Detail;
import dz.ba.portail.model.RemboursementBenefPartial;
import dz.ba.portail.model.ValidationRuleEntity;
import dz.ba.portail.repo.BeneficiaireRembourseRepository;
import dz.ba.portail.repo.BeneficiaireRepository;
import dz.ba.portail.repo.RemboursementBenefPartialRepository;
import dz.ba.portail.util.AlcDateUtils;
import dz.ba.portail.util.EmailParameterCache;

@Service
public class RemboursementALCService{
	private static final Logger LOGGER = LoggerFactory.getLogger(RemboursementALCService.class);
	private static final int IN_LIST_LIMIT = 900; // Safe for Oracle (limit 1000)
	// Seuil minimum pour considérer un partial "reportable" dans le PDF
    private static final int PARTIAL_THRESHOLD = 33;
			
	private ValidationRuleService validationRuleService;
	private BeneficiaireRembourseRepository beneficiaireRembourseRepository;
	
	 private BeneficiaireRepository          beneficiaireRepository;     
     private EmailParameterCache             emailParameterCache;
	private RemboursementBenefPartialRepository remboursementBenefPartialRepository;
	
	public RemboursementALCService(ValidationRuleService validationRuleService,BeneficiaireRembourseRepository beneficiaireRembourseRepository,BeneficiaireRepository beneficiaireRepository
			,EmailParameterCache emailParameterCache,RemboursementBenefPartialRepository remboursementBenefPartialRepository) {
		super();
		this.validationRuleService = validationRuleService;
		this.beneficiaireRembourseRepository=beneficiaireRembourseRepository;
		this.beneficiaireRepository=beneficiaireRepository;
		this.emailParameterCache=emailParameterCache;
		this.remboursementBenefPartialRepository=remboursementBenefPartialRepository;
	}
	
	 // ─── DTOs internes ──────────────────────────────────────────────────────
    private static final class XmlPair {
        final String       codeAgence;
        final Beneficiaire benef;
        XmlPair(String c, Beneficiaire b) { this.codeAgence = c; this.benef = b; }
    }
    
  
    
    private static final class MatchCandidate {
        final BeneficiaireProjection projection;
        final String       lookupKey; // "NIN" | "PASSPORT"
        final int          score;   // 0-100
        final List<String> matched;
        final List<String> unmatched;
        final String       suspicionFlag; // null|PASSPORT_MISMATCH|NIN_COLLISION_DB|NIN_SEUL

        MatchCandidate(BeneficiaireProjection p, String k, int s, List<String> m, List<String> u, String flag) {
            projection = p; lookupKey = k; score = s;
            matched = m; unmatched = u; suspicionFlag = flag;
        }
        boolean isExact() { return score == 100; }
    }
    
    private boolean fieldMatches(BeneficiaireProjection db, Beneficiaire xml, String field) {
        switch (field) {
            case "NINBeneficiaire":
                return Objects.equals(
                        trim(db.getNinBeneficiaire()), trim(xml.getNinBeneficiaire()));
            case "NumeroPassport":
                return Objects.equals(
                        trim(db.getNumeroPassport()), trim(xml.getNumeroPassport()));
            case "NomBeneficiaire":
                return Objects.equals(
                        trim(db.getNomBeneficiaire()), trim(xml.getNomBeneficiaire()));
            case "PrenomBeneficiaire":
                return Objects.equals(
                        trim(db.getPrenomBeneficiaire()), trim(xml.getPrenomBeneficiaire()));
            case "DateNaissanceBeneficiaire":
                return Objects.equals(
                        db.getDateNaissanceBeneficiaire(), xml.getDateNaissanceBeneficiaire());
            case "DateOctroiChange":
                return Objects.equals(
                        db.getDateOctroiChange(), xml.getDateOctroiChange());
            default:
                LOGGER.debug("RALC fieldMatches: champ '{}' non géré → ignoré", field);
                return false; // champ inconnu = ne participe pas au score
        }
    }
    
    // détection PASSPORT_MISMATCH intégrée
    private MatchCandidate scoreCandidate(BeneficiaireProjection db, Beneficiaire xml,     String lookupKey, List<String> searchFields) {

        List<String> matched   = new ArrayList<>();
        List<String> unmatched = new ArrayList<>();

        for (String field : searchFields) {
            if (fieldMatches(db, xml, field)) matched.add(field);
            else                              unmatched.add(field);
        }

        int score = searchFields.isEmpty() ? 0
                : (matched.size() * 100 / searchFields.size());

        // ── Détection PASSPORT_MISMATCH ──────────────────────────────────────────
        // Condition : passeport diffère MAIS NIN + Nom + Prénom + DateNaissance concordent
        // → suspicion changement de passeport pour une 2ème tentative de bénéfice (fraude)
        String suspicionFlag = null;
        boolean passportInFields = searchFields.contains("NumeroPassport");
        boolean passportDiffers  = unmatched.contains("NumeroPassport");

        if (passportInFields && passportDiffers) {
            boolean ninOk        = !searchFields.contains("NINBeneficiaire")
                                    || matched.contains("NINBeneficiaire");
            boolean nomOk        = !searchFields.contains("NomBeneficiaire")
                                    || matched.contains("NomBeneficiaire");
            boolean prenomOk     = !searchFields.contains("PrenomBeneficiaire")
                                    || matched.contains("PrenomBeneficiaire");
            boolean dateNaissOk  = !searchFields.contains("DateNaissanceBeneficiaire")
                                    || matched.contains("DateNaissanceBeneficiaire");

            if (ninOk && nomOk && prenomOk && dateNaissOk) {
                suspicionFlag = "PASSPORT_MISMATCH";
                LOGGER.warn("RALC PASSPORT_MISMATCH: NIN={} nom={} prénom={} → "
                        + "passeport DB [{}] ≠ XML [{}] — possible fraude/changement passeport",
                        trim(db.getNinBeneficiaire()),
                        trim(db.getNomBeneficiaire()),
                        trim(db.getPrenomBeneficiaire()),
                        trim(db.getNumeroPassport()),
                        trim(xml.getNumeroPassport()));
            }
        }

        // ── Détection NIN_SEUL : seul le NIN concorde, rien d'autre ────────────
        if (suspicionFlag == null && matched.size() == 1
                && matched.contains("NINBeneficiaire")) {
            suspicionFlag = "NIN_SEUL";
        }

        return new MatchCandidate(db, lookupKey, score, matched, unmatched, suspicionFlag);
    }
    
    // NIN prioritaire + détection NIN_COLLISION_DB
    
    private MatchCandidate findBestCandidate(
            Beneficiaire xmlBenef,
            Map<String, List<BeneficiaireProjection>> mapByNin,
            Map<String, List<BeneficiaireProjection>> mapByPassport,
            List<String> searchFields) {

        MatchCandidate best = null;

        // ── 1. Par NIN (identifiant national → priorité absolue) ─────────────────
        String nin = xmlBenef.getNinBeneficiaire();
        if (nin != null && !nin.trim().isEmpty()) {
            List<BeneficiaireProjection> ninCandidates =
                    mapByNin.getOrDefault(nin.trim(), Collections.emptyList());

            // NIN_COLLISION_DB : plusieurs enregistrements en DB pour ce NIN + cette banque
            boolean ninCollisionDb = ninCandidates.size() > 1;
            if (ninCollisionDb) {
                LOGGER.warn("RALC NIN_COLLISION_DB: {} enregistrements pour NIN={} org={}",
                        ninCandidates.size(), nin,
                        xmlBenef.getCode_org_real());
            }

            MatchCandidate ninBest = null;
            for (BeneficiaireProjection c : ninCandidates) {
                MatchCandidate mc = scoreCandidate(c, xmlBenef, "NIN", searchFields);
                if (mc.isExact()) return mc; // 100% → stop immédiat, pas de collision possible
                if (mc.score >= PARTIAL_THRESHOLD
                        && (ninBest == null || mc.score > ninBest.score)) {
                    ninBest = mc;
                }
            }

            if (ninBest != null) {
                // Élève le flag NIN_COLLISION_DB si aucun flag plus précis
                if (ninCollisionDb && ninBest.suspicionFlag == null) {
                    ninBest = new MatchCandidate(
                            ninBest.projection, ninBest.lookupKey, ninBest.score,
                            ninBest.matched, ninBest.unmatched, "NIN_COLLISION_DB");
                }
                best = ninBest;
            }
        }

        // ── 2. Par passeport (fallback si NIN n'a pas donné d'exact) ─────────────
        String pass = xmlBenef.getNumeroPassport();
        if (pass != null && !pass.trim().isEmpty()) {
            List<BeneficiaireProjection> passCandidates =
                    mapByPassport.getOrDefault(pass.trim(), Collections.emptyList());
            for (BeneficiaireProjection c : passCandidates) {
                MatchCandidate mc = scoreCandidate(c, xmlBenef, "PASSPORT", searchFields);
                if (mc.isExact()) return mc;
                if (mc.score >= PARTIAL_THRESHOLD
                        && (best == null || mc.score > best.score)) {
                    best = mc;
                }
            }
        }

        // best == null → NON_TROUVE ; best partiel → PARTIEL avec suspicionFlag éventuel
        return best;
    }

    private Declaration unmarshalDeclaration(byte[] rawBytes) throws JAXBException {
        JAXBContext ctx = JAXBContext.newInstance(Declaration.class);
        return (Declaration) ctx.createUnmarshaller().unmarshal(new ByteArrayInputStream(rawBytes));
    }
	
	@Transactional
	public RemboursementResult processRemboursementALC(     byte[] rawBytes, Long numUpload, String username, String codeOrg)     throws Exception {

	    // 1. Params
	    List<String> searchFields = loadSearchFields();
	    String alcStartParam = emailParameterCache.get("alc_start_date");
	    if (alcStartParam == null || alcStartParam.trim().isEmpty()) {
	        throw new IllegalStateException("Paramètre alc_start_date absent");
	    }
	    // remInsert : "exact" → seulement CONFIRME dans BENEFICIAIRE_REMBOURSE
	    //             "partial" → CONFIRME + PARTIEL dans BENEFICIAIRE_REMBOURSE
	    String remInsert = emailParameterCache.get("remInsert");
	    boolean insertPartialInMain = "partial".equalsIgnoreCase( remInsert != null ? remInsert.trim() : "");

	    // 2. Unmarshal
	    Declaration declaration = unmarshalDeclaration(rawBytes);

	    // 3. Construction des paires XML
	    //    Set pour la DB (dédup), List pour le traitement individuel
	    Set<String>   ninSet       = new LinkedHashSet<>(); // dédup + ordre d'insertion
	    Set<String>   passeportSet = new LinkedHashSet<>();
	    List<XmlPair> xmlPairs     = new ArrayList<>();
	    // Pour détecter les NIns qui apparaissent plusieurs fois dans CE fichier XML
	    Map<String, Long> ninFrequency = new LinkedHashMap<>();

	    for (Detail detail : declaration.getDetail()) {
	        if (detail == null || detail.getAgences() == null) continue;
	        for (Agence agence : detail.getAgences()) {
	            if (agence == null || agence.getBeneficiaires() == null) continue;
	            for (Beneficiaire b : agence.getBeneficiaires()) {
	                if (b == null) continue;
	                xmlPairs.add(new XmlPair(agence.getCodeAgence(), b));
	                String nin  = b.getNinBeneficiaire();
	                String pass = b.getNumeroPassport();
	                if (nin  != null && !nin.trim().isEmpty()) {
	                    ninSet.add(nin.trim());
	                    ninFrequency.merge(nin.trim(), 1L, Long::sum);
	                }
	                if (pass != null && !pass.trim().isEmpty()) {
	                    passeportSet.add(pass.trim());
	                }
	            }
	        }
	    }

	    // NIns dupliqués dans le XML lui-même → NIN_COLLISION_XML
	    Set<String> collisionNinsXml = ninFrequency.entrySet().stream()
	            .filter(e -> e.getValue() > 1)
	            .map(Map.Entry::getKey)
	            .collect(Collectors.toSet());
	    if (!collisionNinsXml.isEmpty()) {
	        LOGGER.warn("RALC NIN_COLLISION_XML: {} NIns présents plusieurs fois dans le XML: {}",
	                collisionNinsXml.size(), collisionNinsXml);
	    }

	    if (xmlPairs.isEmpty()) {
	        LOGGER.warn("RALC: aucun bénéficiaire dans le XML");
	        // return new RemboursementResult(Collections.emptyList(), Collections.emptyList(),   Collections.emptyList(), Collections.emptyList(), numUpload, codeOrg, 0);
	        return new RemboursementResult(  Collections.emptyList(), Collections.emptyList(), numUpload, codeOrg, 0);
	    }

	    // 4. Fetch DB (chunked, par banque — Set → List pour partition)
	    Map<String, List<BeneficiaireProjection>> mapByNin = fetchByNin(new ArrayList<>(ninSet), codeOrg);
	    Map<String, List<BeneficiaireProjection>> mapByPassport = fetchByPassport(new ArrayList<>(passeportSet), codeOrg);
	    LOGGER.info("RALC DB: {} NIns | {} passeports ramenés",
	            mapByNin.size(), mapByPassport.size());

	    // 5. Classification
	    List<BeneficiaireRembourse>    confirmes       = new ArrayList<>();
	    List<BeneficiaireRembourse>    doublonsMain    = new ArrayList<>(); // dans main si insertPartialInMain
	    List<RemboursementBenefPartial> partialsDb     = new ArrayList<>(); // tout ce qui n'est pas CONFIRME

	    for (XmlPair pair : xmlPairs) {
	        Beneficiaire xmlBenef = pair.benef;
	        String annee = computeAnnee(xmlBenef.getDateOctroiChange(), alcStartParam,
	                xmlBenef.getNinBeneficiaire());

	        MatchCandidate best = findBestCandidate(
	                xmlBenef, mapByNin, mapByPassport, searchFields);

	        // ── Détermination NIN_COLLISION_XML (priorité sur flag DB) ────────────
	        boolean isNinCollisionXml = xmlBenef.getNinBeneficiaire() != null
	                && collisionNinsXml.contains(xmlBenef.getNinBeneficiaire().trim());

	        if (best != null && best.isExact()) {
	            // ── EXACT → CONFIRME ou DOUBLON ───────────────────────────────────
	            boolean doublon = checkDoublon(
	                    best.projection.getIdBenef(), annee, codeOrg);
	            BeneficiaireRembourse rbm = buildMainEntity(pair, numUpload, username, codeOrg, annee);
	            rbm.setIdBenef(best.projection.getIdBenef());
	            rbm.setLookupKey(best.lookupKey);

	            if (doublon) {
	                rbm.setStatusRemboursement("DOUBLON");
	                // Doublon → partial table pour audit, pas dans la table principale
	                partialsDb.add(buildPartialEntity(pair, numUpload, username, codeOrg, annee,
	                        best, "DOUBLON", isNinCollisionXml));
	                LOGGER.warn("RALC DOUBLON idBenef={} annee={}", best.projection.getIdBenef(), annee);
	            } else {
	                rbm.setStatusRemboursement("CONFIRME");
	                confirmes.add(rbm);
	                LOGGER.info("RALC CONFIRME [{}] NIN={} idBenef={}",
	                        best.lookupKey, xmlBenef.getNinBeneficiaire(),
	                        best.projection.getIdBenef());
	            }

	        } else if (best != null) {
	            // ── PARTIEL ───────────────────────────────────────────────────────
	            String effectiveFlag = isNinCollisionXml ? "NIN_COLLISION_XML"
	                    : best.suspicionFlag;
	            RemboursementBenefPartial partial = buildPartialEntity(
	                    pair, numUpload, username, codeOrg, annee,
	                    best, "PARTIEL", isNinCollisionXml);
	            partialsDb.add(partial);

	            // Si param=partial → aussi dans la table principale avec flag
	            if (insertPartialInMain) {
	                BeneficiaireRembourse rbm = buildMainEntity(
	                        pair, numUpload, username, codeOrg, annee);
	                rbm.setIdBenef(best.projection.getIdBenef());
	                rbm.setLookupKey(best.lookupKey);
	                rbm.setStatusRemboursement("PARTIEL");
	                confirmes.add(rbm); // on réutilise la liste principale
	            }

	            LOGGER.warn("RALC PARTIEL score={}% [{}] flag={} NIN={}",
	                    best.score, best.lookupKey, effectiveFlag,
	                    xmlBenef.getNinBeneficiaire());

	        } else {
	            // ── NON_TROUVE ────────────────────────────────────────────────────
	            partialsDb.add(buildPartialEntity(
	                    pair, numUpload, username, codeOrg, annee,
	                    null, "NON_TROUVE", isNinCollisionXml));
	            LOGGER.warn("RALC NON_TROUVE NIN={} Pass={}",
	                    xmlBenef.getNinBeneficiaire(), xmlBenef.getNumeroPassport());
	        }
	    }

	    // 6. Insertions séparées
	    if (!confirmes.isEmpty()) {
	        beneficiaireRembourseRepository.saveAll(confirmes);
	    }
	    if (!partialsDb.isEmpty()) {
	        remboursementBenefPartialRepository.saveAll(partialsDb);
	    }

	    long nbConf = confirmes.stream()
	            .filter(r -> "CONFIRME".equals(r.getStatusRemboursement())).count();
	    long nbPart = partialsDb.stream()
	            .filter(r -> "PARTIEL".equals(r.getStatusRemboursement())).count();
	    long nbNT   = partialsDb.stream()
	            .filter(r -> "NON_TROUVE".equals(r.getStatusRemboursement())).count();
	    long nbDbl  = partialsDb.stream()
	            .filter(r -> "DOUBLON".equals(r.getStatusRemboursement())).count();
	    long nbFlag = partialsDb.stream()
	            .filter(r -> r.getSuspicionFlag() != null).count();

	    LOGGER.info("RALC terminé — CONFIRME={} PARTIEL={} NON_TROUVE={} DOUBLON={} SUSPECTS={}",
	            nbConf, nbPart, nbNT, nbDbl, nbFlag);

	    return new RemboursementResult(  confirmes, partialsDb, numUpload, codeOrg, xmlPairs.size());
	    
	} // End process Remboursement 

	// ── buildPartialEntity ────────────────────────────────────────────────────────
	private RemboursementBenefPartial buildPartialEntity(
	        XmlPair pair, Long numUpload, String username, String codeOrg, String annee,
	        MatchCandidate mc, String status, boolean ninCollisionXml) {

	    Beneficiaire x = pair.benef;
	    RemboursementBenefPartial p = new RemboursementBenefPartial();

	    // Tracking
	    p.setNumUpload(numUpload);
	    p.setCodeOrgReal(codeOrg);
	    p.setCodeAgenceUse(pair.codeAgence);
	    p.setUsername(username);
	    p.setAnneeAllocation(annee);
	    p.setDateInsert(LocalDateTime.now());
	    p.setStatusRemboursement(status);

	    // Champs XML
	    p.setNinBeneficiaire(x.getNinBeneficiaire());
	    p.setDateOctroiChange(x.getDateOctroiChange());
	    p.setNomBeneficiaire(x.getNomBeneficiaire());
	    p.setPrenomBeneficiaire(x.getPrenomBeneficiaire());
	    p.setNumeroPassport(x.getNumeroPassport());
	    p.setDateNaissanceBeneficiaire(x.getDateNaissanceBeneficiaire());
	    p.setCodeMoyenTransport(x.getCodeMoyenTransport());
	    p.setMoyenTransport(x.getMoyenTransport());
	    p.setCodePostFrontalier(x.getCodePostFrontalier());
	    p.setDesignationPosteFrontalier(x.getDesignationPosteFrontalier());
	    p.setDateAllez(x.getDateAllez());
	    p.setDateRetour(x.getDateRetour());
	    p.setCodePaysVisiter(x.getCodePaysVisiter());
	    p.setDesignationPays(x.getDesignationPays());
	    p.setMonnaie(x.getMonnaie());
	    p.setMontant(x.getMontant());
	    p.setContreValeur(x.getContreValeur());
	    p.setCours(x.getCours());

	    if (mc != null) {
	        // Score et flag (NIN_COLLISION_XML a priorité sur le flag DB)
	        String effectiveFlag = ninCollisionXml ? "NIN_COLLISION_XML" : mc.suspicionFlag;
	        p.setMatchScore(mc.score);
	        p.setMatchLevel(resolveLevel(mc.score));
	        p.setLookupKey(mc.lookupKey);
	        p.setSuspicionFlag(effectiveFlag);
	        p.setMatchedFields(mc.matched != null
	                ? String.join(",", mc.matched) : null);
	        p.setUnmatchedFields(mc.unmatched != null
	                ? String.join(",", mc.unmatched) : null);
	        // Candidat DB
	        BeneficiaireProjection db = mc.projection;
	        p.setIdBenefCandidatDb(db.getIdBenef());
	        p.setDbNin(db.getNinBeneficiaire());
	        p.setDbPassport(db.getNumeroPassport());
	        p.setDbNom(db.getNomBeneficiaire());
	        p.setDbPrenom(db.getPrenomBeneficiaire());
	        p.setDbDateNaissance(db.getDateNaissanceBeneficiaire());
	        p.setDbDateOctroi(db.getDateOctroiChange());
	    } else {
	        // NON_TROUVE pur — NIN_COLLISION_XML peut quand même s'appliquer
	        p.setSuspicionFlag(ninCollisionXml ? "NIN_COLLISION_XML" : null);
	        p.setMatchScore(0);
	        p.setMatchLevel("FAIBLE");
	    }

	    return p;
	}

	
	private Map<String, List<BeneficiaireProjection>> fetchByNin(
            List<String> ninList, String codeOrg) {
        if (ninList == null || ninList.isEmpty()) return Collections.emptyMap();
        List<BeneficiaireProjection> results = new ArrayList<>();
        for (List<String> chunk : partition(ninList)) {
            results.addAll(
                    beneficiaireRepository.findForRemboursementByNin(chunk, codeOrg));
        }
        return results.stream()
                .filter(b -> b.getNinBeneficiaire() != null
                        && !b.getNinBeneficiaire().trim().isEmpty())
                .collect(Collectors.groupingBy(b -> b.getNinBeneficiaire().trim()));
    }

    private Map<String, List<BeneficiaireProjection>> fetchByPassport(
            List<String> passeportList, String codeOrg) {
        if (passeportList == null || passeportList.isEmpty()) return Collections.emptyMap();
        List<BeneficiaireProjection> results = new ArrayList<>();
        for (List<String> chunk : partition(passeportList)) {
            results.addAll(
                    beneficiaireRepository.findForRemboursementByPassport(chunk, codeOrg));
        }
        return results.stream()
                .filter(b -> b.getNumeroPassport() != null
                        && !b.getNumeroPassport().trim().isEmpty())
                .collect(Collectors.groupingBy(b -> b.getNumeroPassport().trim()));
    }
    
   
    private String trim(String s) { return s != null ? s.trim() : null; }

    private <T> List<List<T>> partition(List<T> list) {
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += IN_LIST_LIMIT) {
            chunks.add(list.subList(i, Math.min(i + IN_LIST_LIMIT, list.size())));
        }
        return chunks;
    }
    
    private boolean checkDoublon(Long idBenef, String annee, String codeOrg) {
        if (idBenef == null || annee == null) return false;
        return beneficiaireRembourseRepository
                .existsByIdBenefAndAnneeAllocationAndCodeOrgReal(idBenef, annee, codeOrg);
    }
    
    private String computeAnnee(LocalDate dateOctroi, String alcStartParam, String ninForLog) {
        if (dateOctroi == null) {
            LOGGER.warn("RALC: dateOctroiChange null pour NIN={} — anneeAllocation non calculée", ninForLog);
            return null;
        }
        try {
            return String.valueOf(AlcDateUtils.computeAnneeAllocation(dateOctroi, alcStartParam));
        } catch (Exception e) {
            LOGGER.warn("RALC: calcul anneeAllocation impossible pour NIN={} dateOctroi={}: {}",
                    ninForLog, dateOctroi, e.getMessage());
            return null;
        }
    }
	
	private MatchResult findExactMatchRemboursement(
	        Beneficiaire xmlBenef,
	        Map<String, List<BeneficiaireProjection>> mapByNin,
	        Map<String, List<BeneficiaireProjection>> mapByPassport,
	        List<String> searchFields) {

	    String nin  = xmlBenef.getNinBeneficiaire();
	    String pass = xmlBenef.getNumeroPassport();

	    // ── 1. Recherche par NIN ─────────────────────────────────────────────────
	    if (nin != null && !nin.trim().isEmpty()) {
	        List<BeneficiaireProjection> candidates =
	                mapByNin.getOrDefault(nin.trim(), Collections.emptyList());
	        for (BeneficiaireProjection c : candidates) {
	            if (isExactMatchForRemboursement(c, xmlBenef, searchFields)) {
	                return new MatchResult(c, "NIN");
	            }
	        }
	        // NIN trouvé en DB mais au moins un champ diverge → strict : NON_TROUVE
	        if (!candidates.isEmpty()) {
	            LOGGER.info("RALC: NIN {} présent en DB pour org={} mais divergences sur searchFields → NON_TROUVE",
	                    nin, xmlBenef.getCode_org_real());
	        }
	    }

	    // ── 2. Fallback passport ─────────────────────────────────────────────────
	    if (pass != null && !pass.trim().isEmpty()) {
	        List<BeneficiaireProjection> candidates =
	                mapByPassport.getOrDefault(pass.trim(), Collections.emptyList());
	        for (BeneficiaireProjection c : candidates) {
	            if (isExactMatchForRemboursement(c, xmlBenef, searchFields)) {
	                return new MatchResult(c, "PASSPORT");
	            }
	        }
	        if (!candidates.isEmpty()) {
	            LOGGER.info("RALC: Passport {} présent en DB mais divergences → NON_TROUVE", pass);
	        }
	    }

	    return null; // NON_TROUVE
	}
	
	/**
	 * Retourne true si TOUS les champs de searchFields correspondent exactement
	 * entre la projection DB et le bénéficiaire XML.
	 * Pas de PARTIEL : tout ou rien.
	 */
	private boolean isExactMatchForRemboursement(
	        BeneficiaireProjection db, Beneficiaire xml, List<String> searchFields) {
	    for (String field : searchFields) {
	        switch (field) {
	            case "NINBeneficiaire":
	                if (!Objects.equals(db.getNinBeneficiaire(), xml.getNinBeneficiaire()))
	                    return false;
	                break;
	            case "NumeroPassport":
	                if (!Objects.equals(db.getNumeroPassport(), xml.getNumeroPassport()))
	                    return false;
	                break;
	            case "NomBeneficiaire":
	                if (!Objects.equals(db.getNomBeneficiaire(), xml.getNomBeneficiaire()))
	                    return false;
	                break;
	            case "PrenomBeneficiaire":
	                if (!Objects.equals(db.getPrenomBeneficiaire(), xml.getPrenomBeneficiaire()))
	                    return false;
	                break;
	            case "DateNaissanceBeneficiaire":
	                if (!Objects.equals(db.getDateNaissanceBeneficiaire(),
	                        xml.getDateNaissanceBeneficiaire()))
	                    return false;
	                break;
	            case "DateOctroiChange":
	                if (!Objects.equals(db.getDateOctroiChange(), xml.getDateOctroiChange()))
	                    return false;
	                break;
	            default:
	                LOGGER.debug("RALC isExactMatch: champ '{}' non géré → ignoré", field);
	        }
	    }
	    return true;
	}
	
	private LocalDate[] computeActiveAllocationPeriod(LocalDate baseStartDate, LocalDate today) {

	    LocalDate start = baseStartDate.withYear(today.getYear());

	    if (today.isBefore(start)) {
	        start = start.minusYears(1);
	    }

	    LocalDate end = start.plusYears(1); // ← was .minusDays(1) — removed

	    return new LocalDate[]{ start, end };
	}
	
	private static class MatchResult {
	    final BeneficiaireProjection projection;
	    final String lookupKey; // "NIN" ou "PASSPORT"

	    MatchResult(BeneficiaireProjection p, String key) {
	        this.projection = p;
	        this.lookupKey  = key;
	    }
	}
	
	/**
	 * Détermine l'année ALC d'un DateOctroiChange selon le paramètre alc_start_date.
	 * Ex: alcStart=2025-07-20, dateOctroi=2026-06-22 → "2025"
	 *     alcStart=2025-07-20, dateOctroi=2026-08-01 → "2026"
	 */
	private String deriveAnneeAllocation(LocalDate dateOctroi, LocalDate alcStart) {
	    if (dateOctroi == null || alcStart == null) {
	        LOGGER.warn("RALC deriveAnneeAllocation: dateOctroi ou alcStart null");
	        return null;
	    }
	    // Vérifie l'année courante et la suivante pour couvrir les bords de plage
	    for (int delta = 0; delta <= 1; delta++) {
	        LocalDate s = alcStart.plusYears(delta);
	        LocalDate e = s.plusYears(1);
	        if (!dateOctroi.isBefore(s) && dateOctroi.isBefore(e)) {
	            return String.valueOf(s.getYear());
	        }
	    }
	    // Hors plage connue — fallback sur l'année civile de la date
	    LOGGER.warn("RALC: DateOctroi {} hors plages ALC connues (alcStart={}), fallback année civile",
	            dateOctroi, alcStart);
	    return String.valueOf(dateOctroi.getYear());
	}
	
	  private JsonNode parseJson(String jsonString) {
          try {
              ObjectMapper objectMapper = new ObjectMapper();
              return objectMapper.readTree(jsonString);
          } catch (Exception e) {
              //System.err.println("Error parsing JSON rule: " + jsonString);
              LOGGER.info("ALC Service Error parsing JSON rule: " + jsonString);
              //e.printStackTrace();
              return null;
          }
      }
	  
	  private List<List<String>> partition(List<String> list, int size) {
	        List<List<String>> partitions = new ArrayList<>();
	        for (int i = 0; i < list.size(); i += size) {
	            partitions.add(
	                list.subList(i, Math.min(i + size, list.size()))
	            );
	        }
	        return partitions;
	    }
	  
	  // ─── Helpers privés ──────────────────────────────────────────────────────
	    private List<String> loadSearchFields() {
	        String param = emailParameterCache.get("remALC");
	        if (param == null || param.trim().isEmpty()) {
	            LOGGER.warn("RALC: paramètre remALC absent → searchFields par défaut");
	            return Arrays.asList("NINBeneficiaire", "NumeroPassport", "NomBeneficiaire",
	                    "PrenomBeneficiaire", "DateNaissanceBeneficiaire", "DateOctroiChange");
	        }
	        List<String> fields = Arrays.stream(param.split(","))
	                .map(String::trim)
	                .filter(s -> !s.isEmpty())
	                .collect(Collectors.toList());
	        if (fields.isEmpty()) {
	            LOGGER.warn("RALC: paramètre remALC vide après parsing → searchFields par défaut");
	            return Arrays.asList("NINBeneficiaire", "NumeroPassport", "NomBeneficiaire",
	                    "PrenomBeneficiaire", "DateNaissanceBeneficiaire", "DateOctroiChange");
	        }
	        return fields;
	    }
	    
	    
	    private BeneficiaireRembourse buildMainEntity(
	            XmlPair pair, Long numUpload, String username, String codeOrg, String annee) {

	        Beneficiaire x = pair.benef;
	        BeneficiaireRembourse rbm = new BeneficiaireRembourse();

	        // ── Tracking ─────────────────────────────────────────────────────────────
	        rbm.setNumUpload(numUpload);
	        rbm.setCodeOrgReal(codeOrg);
	        rbm.setCodeAgenceUse(pair.codeAgence);
	        rbm.setUsername(username);
	        rbm.setAnneeAllocation(annee);
	        rbm.setDateInsert(LocalDateTime.now());

	        // ── Copie fidèle des champs XML ───────────────────────────────────────────
	        rbm.setNinBeneficiaire(x.getNinBeneficiaire());
	        rbm.setDateOctroiChange(x.getDateOctroiChange());
	        rbm.setNomBeneficiaire(x.getNomBeneficiaire());
	        rbm.setPrenomBeneficiaire(x.getPrenomBeneficiaire());
	        rbm.setNumeroPassport(x.getNumeroPassport());
	        rbm.setDateNaissanceBeneficiaire(x.getDateNaissanceBeneficiaire());
	        rbm.setCodeMoyenTransport(x.getCodeMoyenTransport());
	        rbm.setMoyenTransport(x.getMoyenTransport());
	        rbm.setCodePostFrontalier(x.getCodePostFrontalier());
	        rbm.setDesignationPosteFrontalier(x.getDesignationPosteFrontalier());
	        rbm.setDateAllez(x.getDateAllez());
	        rbm.setDateRetour(x.getDateRetour());
	        rbm.setCodePaysVisiter(x.getCodePaysVisiter());
	        rbm.setDesignationPays(x.getDesignationPays());
	        rbm.setMonnaie(x.getMonnaie());
	        rbm.setMontant(x.getMontant());
	        rbm.setContreValeur(x.getContreValeur());
	        rbm.setCours(x.getCours());

	        return rbm;
	    }
	    
	    private String resolveLevel(int score) {
	        if (score >= 67) return "FORT";
	        if (score >= 33) return "MOYEN";
	        return "FAIBLE";
	    }
}