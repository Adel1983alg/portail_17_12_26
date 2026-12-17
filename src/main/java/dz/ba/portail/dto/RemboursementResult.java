package dz.ba.portail.dto;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import dz.ba.portail.model.BeneficiaireRembourse;
import dz.ba.portail.model.RemboursementBenefPartial;

public class RemboursementResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<BeneficiaireRembourse> confirmes;
    
    private final List<RemboursementBenefPartial> partialsDb; // PARTIEL + NON_TROUVE + DOUBLON
    
	/*
	 * private final List<BeneficiaireRembourse> nonTrouves; private final
	 * List<BeneficiaireRembourse> doublons; private final List<PartialMatchResult>
	 * partials;
	 */
    private final Long   numUpload;
    private final String codeOrg;
    private final int    totalXml;
    
    public RemboursementResult(
            List<BeneficiaireRembourse>    confirmes,
            List<RemboursementBenefPartial> partialsDb,
            Long   numUpload,
            String codeOrg,
            int    totalXml) {
        this.confirmes  = confirmes  != null ? confirmes  : Collections.<BeneficiaireRembourse>emptyList();
        this.partialsDb = partialsDb != null ? partialsDb : Collections.<RemboursementBenefPartial>emptyList();
        this.numUpload  = numUpload;
        this.codeOrg    = codeOrg;
        this.totalXml   = totalXml;
    }

	/*
	 * public RemboursementResult( List<BeneficiaireRembourse> confirmes,
	 * List<BeneficiaireRembourse> nonTrouves, List<BeneficiaireRembourse> doublons,
	 * List<PartialMatchResult> partials, Long numUpload, String codeOrg, int
	 * totalXml) { this.confirmes = confirmes; this.nonTrouves = nonTrouves;
	 * this.doublons = doublons; this.partials = partials; this.numUpload =
	 * numUpload; this.codeOrg = codeOrg; this.totalXml = totalXml; }
	 */
    // getters...

    public List<BeneficiaireRembourse>    getConformes()  { return confirmes; }
    public List<RemboursementBenefPartial> getPartialsDb() { return partialsDb; }
    /** Alias pour compatibilité contrôleur */
    public List<RemboursementBenefPartial> getPartials()   { return partialsDb; }
    public Long   getNumUpload() { return numUpload; }
    public String getCodeOrg()   { return codeOrg; }
    public int    getTotalXml()  { return totalXml; }
}
