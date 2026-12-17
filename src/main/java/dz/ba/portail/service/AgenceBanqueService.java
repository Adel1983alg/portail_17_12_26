package dz.ba.portail.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import dz.ba.portail.model.AgenceBanque;
import dz.ba.portail.repo.AgenceBanqueRepository;

@Service
public class AgenceBanqueService {

    //@Autowired
    private AgenceBanqueRepository agenceBanqueRepository;    

    public AgenceBanqueService(AgenceBanqueRepository agenceBanqueRepository) {
		//super();
		this.agenceBanqueRepository = agenceBanqueRepository;
	}



	public boolean isValidCodeAgence(String codeAgence) {
        return agenceBanqueRepository.existsById(codeAgence);//existsByCodeAgence(codeAgence);
    }
	
	public AgenceBanque findAgenceBankByCode(String codeAgence) {
		return agenceBanqueRepository.getOne(codeAgence);
	}
	
	public AgenceBanque saveAgenceBanque(AgenceBanque ab) {
		return agenceBanqueRepository.save(ab);
	}
	
	public Optional<AgenceBanque> findAgenceBankByCodeAgence(String codeAgence) {
		return agenceBanqueRepository.findById(codeAgence);
	}
}

