package dz.ba.portail.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

//import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.dto.BeneficiaireProjection;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.BeneficiaireUpdateStatus;
import dz.ba.portail.repo.BeneficiaireRepository;
import dz.ba.portail.repo.BeneficiaireUpdateStatusRepository;

@Service
@Transactional  // added 26/03/26 and all other transactional
public class BeneficiaireService {

	private BeneficiaireRepository beneficiaireRepository;
	private static final int IN_LIST_LIMIT = 900; // Safe for Oracle (limit 1000)
	private BeneficiaireUpdateStatusRepository beneficiaireUpdateStatusRepository;
	
	public BeneficiaireService(BeneficiaireRepository beneficiaireRepository,BeneficiaireUpdateStatusRepository beneficiaireUpdateStatusRepository) {
		super();
		this.beneficiaireRepository = beneficiaireRepository;
		this.beneficiaireUpdateStatusRepository= beneficiaireUpdateStatusRepository;
	}

	public void updateBeneficiaires(List<Beneficiaire> beneficiaires) {
	    beneficiaireRepository.saveAll(beneficiaires);
	}
	
	@Transactional(readOnly = true)
	public List<Beneficiaire> findExpiringInvalidStatusBeneficiaires(LocalDate start, LocalDate end) {
        return beneficiaireRepository.findExpiringBeneficiaires(start, end);
    }
	
	public Beneficiaire saveBenf(Beneficiaire benef) {
		return beneficiaireRepository.save(benef);
	}
	
	@Transactional(readOnly = true)
	public List<Beneficiaire> fetchAndFilterBeneficiaires( Collection<String> ninList, int year, Set<String> validStatuses,String alc_start_date) {
		    LocalDate start = null; // removed 29/09/25 LocalDate.of(year, 1, 1);
		    LocalDate end = null;  // removed 29/09/25  start.plusYears(1);
		    LocalDate baseStartDate =null;
		    if (alc_start_date == null) {
		        //LOGGER.error("Missing parameter: allocation_start_date. Defaulting to calendar year {}.", year);
		         start = LocalDate.of(year, 1, 1);
		         end = start.plusYears(1).minusDays(1);
		         baseStartDate=start;
		    }
		    
		     baseStartDate = LocalDate.parse(alc_start_date);
		    LocalDate today = LocalDate.now();
		    LocalDate[] period = computeActiveAllocationPeriod(baseStartDate, today);

		     start = period[0];
		     end = period[1];
		    
		 // Adjust start and end to LocalDateTime
		    LocalDateTime startDateTime = start.atStartOfDay();
		    LocalDateTime endDateTime = end.atStartOfDay();

		    // 1️ Get Beneficiaires for year + NINs
		    List<Beneficiaire> dbBeneficiaires = fetchExistingBeneficiairesForYear(ninList, year,alc_start_date,start, end);
		    //System.err.println("service benef db from nin: "+dbBeneficiaires.size());

		    if (dbBeneficiaires.isEmpty()) return Collections.emptyList();

		    // 2️ Extract IDs
		    List<Long> ids = dbBeneficiaires.stream()
		        .map(Beneficiaire::getIdBenef)
		        .collect(Collectors.toList());
//System.err.println("service ids: "+ids.size());
		    // 3️ Fetch BeneficiaireUpdateStatus for these IDs
		
		    // removed 29/7/25      List<BeneficiaireUpdateStatus> updateStatuses = beneficiaireUpdateStatusRepository.findByIdInAndDateSynchroYear(ids,startDateTime, endDateTime); //start, end);
		    
		    List<BeneficiaireUpdateStatus> updateStatuses = new ArrayList<>();
		    List<List<Long>> chunks = partitionLong(ids, IN_LIST_LIMIT); // IN_LIST_LIMIT = 900

		    for (List<Long> chunk : chunks) {
		        updateStatuses.addAll( beneficiaireUpdateStatusRepository.findByIdInAndDateSynchroYear(chunk, startDateTime, endDateTime) );
		    }

//System.err.println("service benef update status size: "+updateStatuses.size());
		    // 4️ Build a map: ID -> BeneficiaireUpdateStatus
		    Map<Long, BeneficiaireUpdateStatus> statusMap = updateStatuses.stream()
		        .collect(Collectors.toMap(BeneficiaireUpdateStatus::getId, us -> us));

		    // 5️⃣ Keep only Beneficiaires that are valid
		    return dbBeneficiaires.stream()
		        .filter(b -> {
		            BeneficiaireUpdateStatus us = statusMap.get(b.getIdBenef());
		            if (us == null) {
		            	//System.err.println("us is null");
		            	return   true;  // removed 16/7/25 true; // No override status? Keep it.
		            }
		            String status = us.getBenefStatus();
		            //System.err.println("status: "+status);
		            //System.err.println("validat status contain stat: "+(validStatuses.contains(status)));
		            return !validStatuses.contains(status);
		        })
		        .collect(Collectors.toList());
		}

	@Transactional(readOnly = true)
	public List<Beneficiaire> fetchExistingBeneficiairesForYear(Collection<String> ninList, int year,String alc_start_date,LocalDate start, LocalDate end) {
        if (ninList == null || ninList.isEmpty()) {
            return Collections.emptyList();
        }

   // removed 29/09/25     LocalDate start = LocalDate.of(year, 1, 1);
   // removed 29/09/25     LocalDate end = start.plusYears(1);

        List<Beneficiaire> results = new ArrayList<>();

        List<List<String>> chunks = partition(new ArrayList<>(ninList), IN_LIST_LIMIT);
//System.err.println("fetchExistingBeneficiairesForYear chunks: "+chunks.size());
        for (List<String> chunk : chunks) {
            results.addAll(
                beneficiaireRepository.findByNinBeneficiaireInAndYearRange(chunk, start, end)
            );
        }

        return results;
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
    
    private List<List<Long>> partitionLong(List<Long> list, int size) {
        List<List<Long>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return partitions;
    }
    
    private  LocalDate[] computeActiveAllocationPeriod(LocalDate baseStartDate, LocalDate today) {
        LocalDate start = baseStartDate.withYear(today.getYear());
        if (today.isBefore(start)) {
            // We're before this year's start → use previous cycle
            start = start.minusYears(1);
        }
     // CURRENT — BUG: query uses < (exclusive) but end is already -1 day
                                                                           // removed 23/06/26  LocalDate end = start.plusYears(1).minusDays(1); // e.g. 2026-07-19
     // → query: dateOctroiChange < 2026-07-19  → MISSES 2026-07-19 itself
        
     // FIX — end is exclusive, matches the < in your JPQL exactly
        LocalDate end = start.plusYears(1);               // e.g. 2026-07-20  // ← was .minusDays(1) — removed
        // → query: dateOctroiChange < 2026-07-20  → covers 2025-07-20 to 2026-07-19 inclusive ✓
        return new LocalDate[] { start, end };
    }

    @Transactional(readOnly = true)
	 public List<Beneficiaire> findByNinBeneficiaireIn(Collection<String> ninList) {
	        if (ninList == null || ninList.isEmpty()) {
	            return Collections.emptyList();
	        }
	        return beneficiaireRepository.findByNinBeneficiaireIn(ninList);
	    }
    @Transactional(readOnly = true)
	public List<Beneficiaire> fetchAllBeneficiaire(int year){
		
		return beneficiaireRepository.findAllBeneficiairesForYear(year);
	}
	
    @Transactional(readOnly = true)
	public List<Long> processExistingBeneficiaireIds(int currentYear) {
        //int currentYear = Year.now().getValue();

        // Retrieve only IDs
         List<Long> existingIds = beneficiaireRepository.findBeneficiaireIdsForYear(currentYear);
         return existingIds;
		/*
		 * if (!existingIds.isEmpty()) {
		 * System.out.println("Existing Beneficiaire IDs: " + existingIds); // Perform
		 * further processing... }
		 */
    }
	
    @Transactional(readOnly = true)
	public void processExistingBeneficiaires(String ninBeneficiaire) {
        int currentYear = Year.now().getValue(); // Get the current year

        // Retrieve the beneficiaires
        List<Beneficiaire> existingBeneficiaires = beneficiaireRepository.findBeneficiairesForYear(ninBeneficiaire, currentYear);

        if (!existingBeneficiaires.isEmpty()) {
            for (Beneficiaire b : existingBeneficiaires) {
                // Perform your logic on each existing Beneficiaire
                System.out.println("Existing Beneficiaire ID: " + b.getIdBenef());
                // Additional processing...
            }
        }
    }

    @Transactional(readOnly = true)
    public void processExistingBeneficiaireIdsByNin(String ninBeneficiaire) {
        int currentYear = Year.now().getValue();

        // Retrieve only IDs
        List<Long> existingIds = beneficiaireRepository.findBeneficiaireIdsForYearByNin(ninBeneficiaire, currentYear);

        if (!existingIds.isEmpty()) {
            System.out.println("Existing Beneficiaire IDs: " + existingIds);
            // Perform further processing...
        }
    }
    
    @Transactional(readOnly = true)
    public List<Beneficiaire> getBeneficiairesByDeclarationId(Long declarationId) {
        if (declarationId == null) {
            throw new IllegalArgumentException("Declaration ID cannot be null.");
        }
        return beneficiaireRepository.findByDeclarationId(declarationId);
    }
    
    @Transactional(readOnly = true)
    public List<Beneficiaire> searchByCodeOrgAndAttributes(String codeOrg,  String nin,String passport, String nom, String prenom,   LocalDate dateNaissance) {
           return beneficiaireRepository.searchByCodeOrgAndAttributes(codeOrg, nin, passport, nom, prenom, dateNaissance);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal getTotalContreValeurForDeclarations(List<Long> declarationIds) {
        return beneficiaireRepository.sumContreValeurForDeclarations(declarationIds);
    }
    
    
    public List<Beneficiaire> fetchAndFilterBeneficiairesByPassport(Collection<String> passportList,int year,Set<String> validStatuses, String alc_start_date) {
			LocalDate baseStartDate = LocalDate.parse(alc_start_date);
			LocalDate today = LocalDate.now();
			LocalDate[] period = computeActiveAllocationPeriod(baseStartDate, today);
			
			LocalDate start = period[0];
			LocalDate end = period[1];
			
			List<Beneficiaire> dbBeneficiaires = fetchExistingBeneficiairesForYearByPassport(passportList, year, alc_start_date, start, end);
			
			// Optionally filter by validStatuses, if needed (same as in the NIN logic)
			return dbBeneficiaires ;  //.stream()	.filter(b -> validStatuses.contains(b.getBeneficiaireStat()))	.collect(Collectors.toList());
	}

    @Transactional(readOnly = true)
    public List<Beneficiaire> fetchExistingBeneficiairesForYearByPassport(Collection<String> passportList, int year,String alc_start_date,LocalDate start,LocalDate end) {
		if (passportList == null || passportList.isEmpty()) {
		      return Collections.emptyList();
		}
		
		List<Beneficiaire> results = new ArrayList<>();
		
		List<List<String>> chunks = partition(new ArrayList<>(passportList), IN_LIST_LIMIT);
			for (List<String> chunk : chunks) {
				results.addAll(beneficiaireRepository.findByNumeroPassportInAndYearRange(chunk, start, end)	);
		}
		
		return results;
	}
    
    
    @Transactional(readOnly = true)
    public List<BeneficiaireProjection> fetchAndFilterBeneficiairesProjection(
            Collection<String> ninList,
            int year,
            Set<String> validStatuses,
            String alc_start_date) {

        LocalDate start;
        LocalDate end;
        LocalDate baseStartDate;

        if (alc_start_date == null) {

            start = LocalDate.of(year, 1, 1);
            end = start.plusYears(1).minusDays(1);

        } else {

            baseStartDate = LocalDate.parse(alc_start_date);

            LocalDate today = LocalDate.now();

            LocalDate[] period = computeActiveAllocationPeriod(baseStartDate, today);

            start = period[0];
            end = period[1];
        }

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atStartOfDay();

        List<BeneficiaireProjection> dbBeneficiaires =
                fetchExistingBeneficiairesForYear(
                        ninList,
                        start,
                        end);

        if (dbBeneficiaires.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> ids =
                dbBeneficiaires.stream()
                        .map(BeneficiaireProjection::getIdBenef)
                        .collect(Collectors.toList());

        List<BeneficiaireUpdateStatus> updateStatuses =   new ArrayList<>();

        List<List<Long>> chunks =     partitionLong(ids, IN_LIST_LIMIT);

        for (List<Long> chunk : chunks) {

            updateStatuses.addAll(
                    beneficiaireUpdateStatusRepository
                            .findByIdInAndDateSynchroYear(
                                    chunk,
                                    startDateTime,
                                    endDateTime));
        }

        Map<Long, BeneficiaireUpdateStatus> statusMap =
                updateStatuses.stream()
                        .collect(Collectors.toMap(
                                BeneficiaireUpdateStatus::getId,
                                us -> us));

        return dbBeneficiaires.stream()
                .filter(b -> {

                    BeneficiaireUpdateStatus us =
                            statusMap.get(b.getIdBenef());

                    if (us == null) {
                        return true;
                    }

                    return !validStatuses.contains(
                            us.getBenefStatus());
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BeneficiaireProjection>
    fetchExistingBeneficiairesForYear(
            Collection<String> ninList,
            LocalDate start,
            LocalDate end) {

        if (ninList == null || ninList.isEmpty()) {
            return Collections.emptyList();
        }

        List<BeneficiaireProjection> results =
                new ArrayList<>();

        List<List<String>> chunks =
                partition(
                        new ArrayList<>(ninList),
                        IN_LIST_LIMIT);

        for (List<String> chunk : chunks) {

            results.addAll(
                    beneficiaireRepository
                            .findProjectionByNinBeneficiaireInAndYearRange(
                                    chunk,
                                    start,
                                    end));
        }

        return results;
    }
    
    @Transactional(readOnly = true)
    public List<BeneficiaireProjection>
    fetchAndFilterBeneficiairesByPassportProjection(
            Collection<String> passportList,
            int year,
            Set<String> validStatuses,
            String alc_start_date) {

		/*
		 * LocalDate baseStartDate = LocalDate.parse(alc_start_date);
		 * 
		 * LocalDate today = LocalDate.now();
		 * 
		 * LocalDate[] period = computeActiveAllocationPeriod( baseStartDate, today);
		 * 
		 * LocalDate start = period[0]; LocalDate end = period[1];
		 */
    	 LocalDate start;
         LocalDate end;
         LocalDate baseStartDate;
        
        if (alc_start_date == null) {

            start = LocalDate.of(year, 1, 1);
            end = start.plusYears(1).minusDays(1);

        } else {

            baseStartDate = LocalDate.parse(alc_start_date);

            LocalDate today = LocalDate.now();

            LocalDate[] period =
                    computeActiveAllocationPeriod(baseStartDate, today);

            start = period[0];
            end = period[1];
        }

        
        

        return fetchExistingBeneficiairesForYearByPassport(
                passportList,
                start,
                end);
    }

    
    @Transactional(readOnly = true)
    public List<BeneficiaireProjection>
    fetchExistingBeneficiairesForYearByPassport(
            Collection<String> passportList,
            LocalDate start,
            LocalDate end) {

        if (passportList == null || passportList.isEmpty()) {
            return Collections.emptyList();
        }

        List<BeneficiaireProjection> results =
                new ArrayList<>();

        List<List<String>> chunks =
                partition(
                        new ArrayList<>(passportList),
                        IN_LIST_LIMIT);

        for (List<String> chunk : chunks) {

            results.addAll(
                    beneficiaireRepository
                            .findProjectionByNumeroPassportInAndYearRange(
                                    chunk,
                                    start,
                                    end));
        }

        return results;
    }
    
    @Transactional(readOnly = true)
    public List<BeneficiaireProjection> fetchAndFilterBeneficiairesProjection(
            Collection<String> ninList,
            Set<String> validStatuses,
            LocalDate start,           // ← replaces: int year + String alc_start_date
            LocalDate end) {           //   period pre-computed by caller

    	// GUARD 7: ninList null or empty
        if (ninList == null || ninList.isEmpty()) return Collections.emptyList();
        
        // GUARD 8: filter null/blank NINs — prevents bad IN clause values
        List<String> cleanNinList = ninList.stream()
                .filter(n -> n != null && !n.trim().isEmpty())
                .collect(Collectors.toList());

        if (cleanNinList.isEmpty()) return Collections.emptyList();

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime   = end.atStartOfDay();

       // removed 23/06/26  List<BeneficiaireProjection> dbBeneficiaires = fetchExistingBeneficiairesForYear(ninList, start, end);
        
        List<BeneficiaireProjection> dbBeneficiaires =
                fetchExistingBeneficiairesForYear(cleanNinList, start, end);

        if (dbBeneficiaires.isEmpty()) return Collections.emptyList();

        List<Long> ids = dbBeneficiaires.stream()
        		  .filter(b -> b.getIdBenef() != null)   // GUARD 9: null idBenef added 23/06/26 
                .map(BeneficiaireProjection::getIdBenef)
                .collect(Collectors.toList());

        List<BeneficiaireUpdateStatus> updateStatuses = new ArrayList<>();

        for (List<Long> chunk : partitionLong(ids, IN_LIST_LIMIT)) {
            updateStatuses.addAll(
                beneficiaireUpdateStatusRepository
                    .findByIdInAndDateSynchroYear(chunk, startDateTime, endDateTime));
        }

        Map<Long, BeneficiaireUpdateStatus> statusMap = updateStatuses.stream()
                .collect(Collectors.toMap(
                        BeneficiaireUpdateStatus::getId, us -> us));

        return dbBeneficiaires.stream()
                .filter(b -> {
                	if (b.getIdBenef() == null) return true; // GUARD 10: no id → treat as no status  added 23/06/26
                	BeneficiaireUpdateStatus us = statusMap.get(b.getIdBenef());
                    return us == null || !validStatuses.contains(us.getBenefStatus());
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BeneficiaireProjection> fetchAndFilterBeneficiairesByPassportProjection(
            Collection<String> passportList,
            LocalDate start,           // ← replaces: int year + String alc_start_date
            LocalDate end) {
   	
      // removed 23/06/26   return fetchExistingBeneficiairesForYearByPassport(passportList, start, end);
    	// 
    	// GUARD 11: passportList null or empty  all added 23/06/26
        if (passportList == null || passportList.isEmpty()) return Collections.emptyList();

        // GUARD 12: filter null/blank passports
        List<String> cleanPassportList = passportList.stream()
                .filter(p -> p != null && !p.trim().isEmpty())
                .collect(Collectors.toList());

        if (cleanPassportList.isEmpty()) return Collections.emptyList();

        return fetchExistingBeneficiairesForYearByPassport(cleanPassportList, start, end);
    }
}
