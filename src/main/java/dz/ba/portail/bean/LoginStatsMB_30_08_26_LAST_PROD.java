package dz.ba.portail.bean;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import org.springframework.beans.factory.annotation.Autowired;

import dz.ba.portail.service.PublicStatsCacheService;

/**
 * Managed Bean — statistiques publiques page de connexion.
 *
 * @ApplicationScoped : une seule instance pour toute l'application.
 * Toutes les méthodes lisent depuis le cache volatile de
 * PublicStatsCacheService → aucune requête DB à l'affichage.
 */
//@Named("loginStatsMB")
//@ApplicationScoped
public class LoginStatsMB_30_08_26_LAST_PROD {

    //@Autowired
    private PublicStatsCacheService statsService;

    // ── Mois en cours ────────────────────────────────────────────────────
    public long getBanksConnected()  { return statsService.getBanksConnected(); }
    public long getFilesThisMonth()  { return statsService.getFilesThisMonth(); }
    public long getFilesValidated()  { return statsService.getFilesValidated(); }
    public long getFilesRejected()   { return statsService.getFilesRejected();  }
    public long getFilesPending()    { return statsService.getFilesPending();   }
    public long getFilesUploaded()   { return statsService.getFilesUploaded();  }

    // ── Totaux depuis 2022 ───────────────────────────────────────────────
    public long getTotalAllTime()    { return statsService.getTotalAllTime();   }
    public long getTotalValidated()  { return statsService.getTotalValidated(); }
    public long getTotalRejected()   { return statsService.getTotalRejected();  }

    // ── Aujourd'hui ──────────────────────────────────────────────────────
    public long getFilesToday()      { return statsService.getFilesToday();     }
    public long getValidatedToday()  { return statsService.getValidatedToday(); }
    public long getRejectedToday()   { return statsService.getRejectedToday();  }

    // ── Taux de validation ───────────────────────────────────────────────
    public double getValidationRatePct() { return statsService.getValidationRatePct(); }

    // ── Sparkline JSON (7 derniers jours) ────────────────────────────────
    public String getLast7DaysJson() { return statsService.getLast7DaysJson(); }
    
    // ── Top 3 types de fichiers ──────────────────────────────────────────
    /**
     * Retourne la liste des top types de fichiers.
     * Chaque Map contient :
     *   "ext"   → String  ex: "XLSX"
     *   "label" → String  ex: "Fichier Excel"
     *   "color" → String  CSS gradient ex: "linear-gradient(90deg,#22c55e,#4ade80)"
     *   "count" → Long    nombre d'uploads
     *   "pct"   → Integer pourcentage relatif au type le plus fréquent (0-100)
     *
     * Usage XHTML :
     *   <ui:repeat value="#{loginStatsMB.topFileTypes}" var="ft">
     *     <span>#{ft['ext']}</span>
     *     <div style="width:#{ft['pct']}%"/>
     *     <span>#{ft['count']}</span>
     *   </ui:repeat>
     */
    public List<Map<String, Object>> getTopFileTypes() {
        List<Map<String, Object>> types = statsService.getTopFileTypes();
        return types != null ? types : Collections.emptyList();
    }
 
    /**
     * Retourne true si des données de types de fichiers sont disponibles.
     * Permet de rendre/masquer la section dans le XHTML.
     */
    public boolean isTopFileTypesAvailable() {
        List<Map<String, Object>> t = statsService.getTopFileTypes();
        return t != null && !t.isEmpty();
    }
    
 // Ajoutez ces méthodes dans LoginStatsMB
    public List<String> getBankAbbreviations() {
        return statsService.getBankAbbreviations();
    }

    public boolean isTickerAvailable() {
        return statsService.getBankAbbreviations() != null && !statsService.getBankAbbreviations().isEmpty();
    }
    
    public boolean bankLogoExists(String abbr) {

        if (abbr == null || abbr.trim().isEmpty()) {
            return false;
        }

        try {

            FacesContext fc = FacesContext.getCurrentInstance();

            if (fc == null) {
                return false;
            }

            String path = "/resources/images/banq/" + abbr.trim() + "_S.png";

            URL resource = fc.getExternalContext().getResource(path);

            return resource != null;

        } catch (Exception e) {

            return false;
        }
    }
    
    public boolean isSystemHealthy() {
        return statsService.isSystemHealthy();
    }
		

}
