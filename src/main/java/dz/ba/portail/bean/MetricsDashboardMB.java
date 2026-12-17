package dz.ba.portail.bean;

import java.io.Serializable;
import java.lang.management.ManagementFactory;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.faces.view.ViewScoped;
import javax.management.MBeanServer;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import dz.ba.portail.dto.PoolDashboardDTO;
import dz.ba.portail.service.MetricsDashboardService;

/**
 * JSF Managed Bean — Dashboard de monitoring.
 *
 * Annotations :
 *   @Named         → CDI (compatible Spring + JSF sans @ManagedBean)
 *   @ViewScoped    → Lié à la page, détruit en quittant
 *
 * Le bean ne fait AUCUN appel HTTP.
 * Tout passe par MetricsDashboardService → MeterRegistry in-JVM.
 *
 * Accès XHTML : #{metricsDashboardMB.poolMetrics}
 */
@Named("metricsDashboardMB")
@ViewScoped
public class MetricsDashboardMB implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(MetricsDashboardMB.class);

    // Doit correspondre à spring.datasource.hikari.pool-name
    private static final String HIKARI_POOL_MBEAN =
            "com.zaxxer.hikari:type=Pool (PortailBA-Pool)";

    @Autowired
    private MetricsDashboardService dashboardService;

    private PoolDashboardDTO poolMetrics;

    // ─────────────────────────────────────────────────────────────────────
    //  CYCLE DE VIE
    // ─────────────────────────────────────────────────────────────────────

    @PostConstruct
    public void init() {
        LOGGER.info("Dashboard monitoring initialisé");
        refreshMetrics();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  RAFRAÎCHISSEMENT DES MÉTRIQUES
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Appelé par le polling automatique ET par les boutons manuels.
     * Zéro I/O réseau — lecture directe du MeterRegistry in-JVM.
     */
    public void refreshMetrics() {
        try {
            poolMetrics = dashboardService.getPoolDashboard();
        } catch (Exception e) {
            LOGGER.error("Erreur rafraîchissement métriques", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
                "Impossible de charger les métriques : " + e.getMessage());
            if (poolMetrics == null) {
                poolMetrics = new PoolDashboardDTO();
                poolMetrics.setDiagnostics("<span style='color:red'>Service de métriques inaccessible</span>");
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  ACTIONS JMX — GESTION DU POOL
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Soft Reset : éviction des connexions IDLE.
     * Les connexions actives ne sont PAS coupées.
     * Utile pour : renouveler les connexions après un restart DB,
     * purger des connexions corrompues ou périmées.
     */
    public void softResetPool() {
        invokeMBean("softEvictConnections", null, null,
            "Soft Reset effectué — connexions idle évincées et renouvelées",
            "Soft Reset échoué");
    }

    /**
     * Suspend Pool : bloque toutes les nouvelles allocations de connexions.
     * Les connexions actives continuent jusqu'à leur libération.
     * ATTENTION : utilisateurs verront des erreurs jusqu'au résumé.
     * Utilisation : maintenance DB planifiée.
     * Nécessite : allowPoolSuspension: true dans application.yml.
     */
    public void suspendPool() {
        invokeMBean("suspendPool", null, null,
            "Pool SUSPENDU — nouvelles connexions bloquées",
            "Suspension échouée — vérifier allowPoolSuspension=true");
    }

    /**
     * Resume Pool : réactive le pool après une suspension.
     * À appeler obligatoirement après suspendPool.
     */
    public void resumePool() {
        invokeMBean("resumePool", null, null,
            "Pool REPRIS — connexions de nouveau disponibles",
            "Reprise échouée");
    }

    /**
     * Logique commune d'invocation JMX avec gestion complète des erreurs.
     */
    private void invokeMBean(String operation,
                              Object[] params, String[] signature,
                              String successMsg, String errorMsg) {
        try {
            MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();
            ObjectName poolName = new ObjectName(HIKARI_POOL_MBEAN);

            if (!mbs.isRegistered(poolName)) {
                addMessage(FacesMessage.SEVERITY_WARN, "JMX Non Disponible",
                    "MBean HikariCP non enregistré. "
                    + "Ajouter spring.datasource.hikari.register-mbeans=true dans application.yml");
                return;
            }

            mbs.invoke(poolName, operation, params, signature);

            addMessage(FacesMessage.SEVERITY_INFO, "Succès", successMsg);
            LOGGER.info("JMX [{}] exécuté par admin sur {}", operation, HIKARI_POOL_MBEAN);

            // Re-lecture immédiate après l'action
            refreshMetrics();

        } catch (Exception e) {
            LOGGER.error("Erreur JMX opération [{}] : {}", operation, e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erreur JMX",
                errorMsg + " : " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HELPER
    // ─────────────────────────────────────────────────────────────────────

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance()
            .addMessage(null, new FacesMessage(severity, summary, detail));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  GETTER
    // ─────────────────────────────────────────────────────────────────────

    public PoolDashboardDTO getPoolMetrics() {
        return poolMetrics;
    }
}
