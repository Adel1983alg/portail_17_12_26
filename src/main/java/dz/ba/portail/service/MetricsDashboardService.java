package dz.ba.portail.service;

import java.lang.management.ManagementFactory;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

import javax.management.MBeanServer;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import dz.ba.portail.dto.PoolDashboardDTO;
import io.micrometer.core.instrument.FunctionCounter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Service de collecte des métriques — zéro appel HTTP.
 *
 * Architecture :
 *   JSF Bean → MetricsDashboardService → MeterRegistry (in-JVM)
 *                                      → MBeanServer   (JMX local)
 *
 * Corrections vs version précédente :
 *  [BUG1] http.server.requests est un Timer, PAS un Counter.
 *         getCounterValue() retournait toujours 0.
 *  [BUG2] hikaricp.connections.timeout est un FunctionCounter dans
 *         Micrometer 1.x → lookup spécial par type.
 *  [BUG3] busyThreadsColor, cpuColor, memoryColor, gcColor n'étaient
 *         jamais assignés dans buildDiagnostics → cartes grises.
 *  [BUG4] Moyenne HTTP incorrecte (moyenne de moyennes).
 *         Fix : totalTime / count sur l'ensemble des Timers HTTP.
 *  [BUG5] Logback : FunctionCounter avec tag level=error/warn/info.
 *
 * Nécessite dans application.yml :
 *   spring.datasource.hikari.register-mbeans: true
 *   management.endpoints.web.base-path: /mgmt
 *   management.endpoint.metrics.enabled: true
 */
@Service
public class MetricsDashboardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MetricsDashboardService.class);
    
    // ─────────────────────────────────────────────────────────────────────
    //  EXECUTORS @ASYNC
    // ─────────────────────────────────────────────────────────────────────
 
    // Injections à ajouter en haut de la classe MetricsDashboardService,  // avec les autres @Autowired/@Inject :
    //
       @Autowired
       @Qualifier("uploadExecutor")    // nom exact de votre @Bean
       private ThreadPoolTaskExecutor uploadExecutor;
    //
       @Autowired
       @Qualifier("mailExecutor")      // nom exact de votre @Bean
       private ThreadPoolTaskExecutor mailExecutor;
    //
    // Import nécessaire :
    //   import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;


    // Nom du pool — doit correspondre à spring.datasource.hikari.pool-name
    private static final String POOL_NAME = "PortailBA-Pool";

    // MBean HikariCP (Pool) — données basse couche plus fiables que Micrometer
    private static final String HIKARI_POOL_MBEAN =
            "com.zaxxer.hikari:type=Pool (" + POOL_NAME + ")";

    // Seuils couleurs — centralisés ici, plus facile à tuner
    private static final double POOL_WARN_PCT    = 60.0;  // % utilisation pool
    private static final double POOL_CRIT_PCT    = 85.0;
    private static final double ACQUIRE_WARN_MS  = 100.0;
    private static final double ACQUIRE_CRIT_MS  = 500.0;
    private static final double USAGE_WARN_MS    = 10_000.0;
    private static final double USAGE_CRIT_MS    = 30_000.0;
    private static final double CREATION_WARN_MS = 500.0;
    private static final double CREATION_CRIT_MS = 2_000.0;
    private static final double THREAD_WARN_PCT  = 70.0;
    private static final double THREAD_CRIT_PCT  = 90.0;
    private static final double CPU_WARN_PCT     = 70.0;
    private static final double CPU_CRIT_PCT     = 90.0;
    private static final double HEAP_WARN_PCT    = 75.0;
    private static final double HEAP_CRIT_PCT    = 90.0;
    private static final double GC_WARN_MS       = 200.0;
    private static final double GC_CRIT_MS       = 500.0;
    private static final double HTTP_ERR_WARN    = 1.0;   // % erreur HTTP
    private static final double HTTP_ERR_CRIT    = 5.0;

    // Couleurs RGBA — opacité douce intentionnelle
    private static final String C_GREEN  = "rgba(40,167,69,0.65)";
    private static final String C_BLUE   = "rgba(13,110,253,0.65)";
    private static final String C_YELLOW = "rgba(255,193,7,0.75)";
    private static final String C_RED    = "rgba(220,53,69,0.80)";
    private static final String C_GREY   = "rgba(108,117,125,0.55)";

    @Autowired
    private MeterRegistry meterRegistry;

    // ─────────────────────────────────────────────────────────────────────
    //  POINT D'ENTRÉE PRINCIPAL
    // ─────────────────────────────────────────────────────────────────────

    public PoolDashboardDTO getPoolDashboard() {
        PoolDashboardDTO dto = new PoolDashboardDTO();
        try {
            collectHikariMicrometer(dto);
            collectJmxDirect(dto);
            collectJdbc(dto);
            collectTomcat(dto);
            collectHttp(dto);
            collectJvmMemory(dto);
            collectJvmMemoryPools(dto);    // ← NOUVEAU  (PS Eden/Survivor/OldGen individuels)
            collectJvmGc(dto);
            collectJvmThreads(dto);
            collectJvmClasses(dto);
            collectSystem(dto);  // ← MODIFIÉ (fix CPU < 0)
             
            collectLogback(dto);
            collectExecutors(dto); // added 02/06/26
            buildDiagnostics(dto);  // ← MODIFIÉ (alertes executor + heap)
        } catch (Exception e) {
            LOGGER.error("Erreur collecte métriques dashboard", e);
            dto.setDiagnostics("<span style='color:red'>ERREUR collecte : " + e.getMessage() + "</span>");
            dto.setOverallStatus("ERREUR");
            dto.setOverallColor(C_RED);
        }
        return dto;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HIKARICP — MICROMETER
    // ─────────────────────────────────────────────────────────────────────

    private void collectHikariMicrometer(PoolDashboardDTO dto) {
        double active  = getGauge("hikaricp.connections.active");
        double idle    = getGauge("hikaricp.connections.idle");
        double pending = getGauge("hikaricp.connections.pending");
        double total   = getGauge("hikaricp.connections");
        double max     = getGauge("hikaricp.connections.max");
        double min     = getGauge("hikaricp.connections.min");

        dto.setActive(active);
        dto.setIdle(idle);
        dto.setPending(pending);
        dto.setTotal(total > 0 ? total : active + idle);
        dto.setMax(max);
        dto.setMin(min);

        double utilPct = max > 0 ? (active / max) * 100.0 : 0;
        dto.setPoolUtilPct(utilPct);

        // Timers HikariCP — mean en ms
        dto.setAcquireMs(getTimerMean("hikaricp.connections.acquire"));
        dto.setAcquireMaxMs(getTimerMax("hikaricp.connections.acquire"));
        dto.setUsageMs(getTimerMean("hikaricp.connections.usage"));
        dto.setCreationMs(getTimerMean("hikaricp.connections.creation"));

        // [BUG2 FIX] hikaricp.connections.timeout = FunctionCounter dans Micrometer 1.x
        dto.setTimeoutCount(getFunctionCounter("hikaricp.connections.timeout"));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HIKARICP — JMX DIRECT (spring.datasource.hikari.register-mbeans=true)
    //  Vision basse couche — parfois différente de Micrometer si lag
    // ─────────────────────────────────────────────────────────────────────

    private void collectJmxDirect(PoolDashboardDTO dto) {
        try {
            MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();
            ObjectName poolObj = new ObjectName(HIKARI_POOL_MBEAN);

            if (!mbs.isRegistered(poolObj)) {
                dto.setJmxAvailable(false);
                dto.setJmxStatus("MBean non enregistré — ajouter register-mbeans=true");
                return;
            }

            dto.setJmxAvailable(true);
            dto.setJmxActive( toLong(mbs.getAttribute(poolObj, "ActiveConnections")));
            dto.setJmxIdle(   toLong(mbs.getAttribute(poolObj, "IdleConnections")));
            dto.setJmxPending(toLong(mbs.getAttribute(poolObj, "ThreadsAwaitingConnection")));
            dto.setJmxTotal(  toLong(mbs.getAttribute(poolObj, "TotalConnections")));
            dto.setJmxStatus("OK — données JMX directes disponibles");

        } catch (Exception e) {
            dto.setJmxAvailable(false);
            dto.setJmxStatus("Erreur JMX : " + e.getMessage());
            LOGGER.warn("JMX HikariCP non disponible : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  JDBC  (Spring abstraction layer — jdbc.connections.*)
    // ─────────────────────────────────────────────────────────────────────

    private void collectJdbc(PoolDashboardDTO dto) {
        dto.setJdbcActive(getGauge("jdbc.connections.active"));
        dto.setJdbcMax(   getGauge("jdbc.connections.max"));
        dto.setJdbcMin(   getGauge("jdbc.connections.min"));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  TOMCAT THREADS
    // ─────────────────────────────────────────────────────────────────────

    private void collectTomcat_old(PoolDashboardDTO dto) {
        double busy    = getGauge("tomcat.threads.busy");
        double current = getGauge("tomcat.threads.current");
        double max     = getGauge("tomcat.threads.config.max");

        dto.setBusyThreads(busy);
        dto.setCurrentThreads(current);
        dto.setMaxThreads(max);

        double utilPct = max > 0 ? (busy / max) * 100.0 : 0;
        dto.setThreadUtilPct(utilPct);
    }
    // fix added 05/06/26 
    private void collectTomcat(PoolDashboardDTO dto) {

        double busy    = getGauge("tomcat.threads.busy");
        double current = getGauge("tomcat.threads.current");
        double max     = getGauge("tomcat.threads.config.max");

        // Guard against -1 / NaN from Micrometer when connector not yet started
        if (busy    < 0) busy    = 0;
        if (current < 0) current = 0;
        if (max     < 0) max     = 0;

        // idle = allocated pool - actively serving requests (never negative)
        double idle = Math.max(0, current - busy);

        dto.setBusyThreads(busy);
        dto.setCurrentThreads(current);  // total pool allocation (busy + idle)
        dto.setIdleThreads(idle);        // NEW — computed, not from Micrometer
        dto.setMaxThreads(max);

        // setThreadUtilPct() already calls cap() internally → sets threadUtilBar too
        // utilisation = busy / max  (NOT current / max — that was the original bug)
        double utilPct = max > 0 ? (busy / max) * 100.0 : 0;
        dto.setThreadUtilPct(utilPct);   // ← this also sets threadUtilBar via cap()

        // ❌ REMOVE: dto.setThreadUtilBar(Math.min(utilPct, 100.0));  ← caused your error
    }
	/*
	 * private void collectTomcat(PoolDashboardDTO dto) { double busy =
	 * getGauge("tomcat.threads.busy"); double current =
	 * getGauge("tomcat.threads.current"); double max =
	 * getGauge("tomcat.threads.config.max");
	 * 
	 * // Guard against -1 / NaN from Micrometer when connector not yet started if
	 * (busy < 0) busy = 0; if (current < 0) current = 0; if (max < 0) max = 0;
	 * 
	 * // FIX: compute idle = allocated - busy (never negative) double idle =
	 * Math.max(0, current - busy);
	 * 
	 * dto.setBusyThreads(busy); dto.setCurrentThreads(current); // pool allocation
	 * (not "alive" requests) dto.setIdleThreads(idle); // NEW field
	 * dto.setMaxThreads(max);
	 * 
	 * // Utilisation = busy / max (not current / max) double utilPct = max > 0 ?
	 * (busy / max) * 100.0 : 0; dto.setThreadUtilPct(utilPct);
	 * dto.setThreadUtilBar(Math.min(utilPct, 100.0)); // clamp for progress bar }
	 */

    // ─────────────────────────────────────────────────────────────────────
    //  HTTP  [BUG1 FIX] — Timer, pas Counter
    //
    //  http.server.requests est un Timer avec tags :
    //    method (GET/POST), uri, status (2xx/3xx/4xx/5xx), exception
    //
    //  Pour avoir le total TOUTES URIs :
    //    on parcourt tous les Timers enregistrés sous ce nom
    //    et on agrège count + totalTime.
    // ─────────────────────────────────────────────────────────────────────

    private void collectHttp(PoolDashboardDTO dto) {
        try {
            Collection<Meter> meters = meterRegistry.getMeters();

            double totalCount     = 0;
            double totalTimeMs    = 0;
            double maxResponseMs  = 0;
            double errorCount     = 0;

            for (Meter meter : meters) {
                String name = meter.getId().getName();
                if (!"http.server.requests".equals(name)) continue;

                if (meter instanceof Timer) {
                    Timer t = (Timer) meter;
                    totalCount  += t.count();
                    totalTimeMs += t.totalTime(TimeUnit.MILLISECONDS);
                    double mx    = t.max(TimeUnit.MILLISECONDS);
                    if (mx > maxResponseMs) maxResponseMs = mx;

                    // Tag status 5xx = erreurs serveur
                    String status = meter.getId().getTag("status");
                    if (status != null && status.startsWith("5")) {
                        errorCount += t.count();
                    }
                }
            }

            dto.setHttpRequestsTotal(totalCount);
            dto.setHttpErrorsTotal(errorCount);
            dto.setHttpMaxMs(maxResponseMs);

            // Moyenne pondérée correcte : totalTime / totalCount
            dto.setHttpAvgMs(totalCount > 0 ? totalTimeMs / totalCount : 0);

            double errRate = totalCount > 0 ? (errorCount / totalCount) * 100.0 : 0;
            dto.setHttpErrorRate(errRate);

        } catch (Exception e) {
            LOGGER.warn("Collecte HTTP metrics échouée : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  JVM MÉMOIRE  (area=heap / nonheap)
    // ─────────────────────────────────────────────────────────────────────

    private void collectJvmMemory(PoolDashboardDTO dto) {

        // FIX [BUG-HEAP] : sommer TOUS les pools heap (Eden + Survivor + OldGen)
        // au lieu de lire un seul gauge avec .gauge() (= PS Survivor seul = 78 MB)
        double heapUsed = sumGaugesWithTag("jvm.memory.used",      "area", "heap");
        double heapComm = sumGaugesWithTag("jvm.memory.committed", "area", "heap");

        // Pour le MAX HEAP : Runtime.maxMemory() = valeur exacte de -Xmx
        // jvm.memory.max pour PS Survivor retourne sa taille courante (≈ 78 MB),
        // pas -Xmx. Runtime.maxMemory() renvoie 8 589 934 592 octets = 8 GB.
        double heapMax = (double) Runtime.getRuntime().maxMemory();

        double heapUsedMB = toMB(heapUsed);
        double heapMaxMB  = toMB(heapMax);
        double heapCommMB = toMB(heapComm);

        dto.setHeapUsedMB(heapUsedMB);
        dto.setHeapMaxMB(heapMaxMB);
        dto.setHeapCommittedMB(heapCommMB);

        double pct = heapMaxMB > 0 ? (heapUsedMB / heapMaxMB) * 100.0 : 0;
        dto.setHeapUsedPct(pct);

        // Non-Heap : sommer aussi tous les pools nonheap (Metaspace, Code Cache…)
        double nonHeapUsed = sumGaugesWithTag("jvm.memory.used", "area", "nonheap");
        dto.setNonHeapUsedMB(toMB(nonHeapUsed));
    }
    
    
    
    private void collectJvmMemory_old(PoolDashboardDTO dto) {
        // Heap
        double heapUsed  = getGaugeWithTag("jvm.memory.used",      "area", "heap");
        double heapMax   = getGaugeWithTag("jvm.memory.max",       "area", "heap");
        double heapComm  = getGaugeWithTag("jvm.memory.committed", "area", "heap");

        double heapUsedMB  = toMB(heapUsed);
        double heapMaxMB   = toMB(heapMax);
        double heapCommMB  = toMB(heapComm);

        dto.setHeapUsedMB(heapUsedMB);
        dto.setHeapMaxMB(heapMaxMB);
        dto.setHeapCommittedMB(heapCommMB);

        double pct = heapMaxMB > 0 ? (heapUsedMB / heapMaxMB) * 100.0 : 0;
        dto.setHeapUsedPct(pct);

        // Non-Heap (Metaspace, Code Cache…)
        double nonHeapUsed = getGaugeWithTag("jvm.memory.used", "area", "nonheap");
        dto.setNonHeapUsedMB(toMB(nonHeapUsed));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  JVM GC
    // ─────────────────────────────────────────────────────────────────────

    private void collectJvmGc(PoolDashboardDTO dto) {
        dto.setGcPauseMs(getTimerMean("jvm.gc.pause"));
        dto.setGcLiveDataMB(toMB(getGauge("jvm.gc.live.data.size")));
        dto.setGcMaxDataMB(toMB(getGauge("jvm.gc.max.data.size")));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  JVM THREADS
    // ─────────────────────────────────────────────────────────────────────

    private void collectJvmThreads(PoolDashboardDTO dto) {
        dto.setThreadsLive(   getGauge("jvm.threads.live"));
        dto.setThreadsDaemon( getGauge("jvm.threads.daemon"));
        dto.setThreadsPeak(   getGauge("jvm.threads.peak"));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  JVM CLASSES
    // ─────────────────────────────────────────────────────────────────────

    private void collectJvmClasses(PoolDashboardDTO dto) {
        dto.setClassesLoaded(  getGauge("jvm.classes.loaded"));
        dto.setClassesUnloaded(getFunctionCounter("jvm.classes.unloaded"));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  SYSTÈME
    // ─────────────────────────────────────────────────────────────────────

    
    /* ═══════════════════════════════════════════════════════════════════════════
    MODIFICATION 1 — collectSystem()
    CHERCHER : "private void collectSystem(PoolDashboardDTO dto) {"
    REMPLACER le corps entier par :
    ═══════════════════════════════════════════════════════════════════════════ */
  
    
    
    
    private void collectSystem(PoolDashboardDTO dto) {
         // getGauge retourne -1 * 100 = -100 quand la JVM n'a pas encore
         // de mesure CPU disponible (trop tôt après démarrage).
         // On clampe à 0 pour éviter "-100%" dans le dashboard.
         double rawProcCpu = getGauge("process.cpu.usage") * 100.0;
         double rawSysCpu  = getGauge("system.cpu.usage")  * 100.0;
  
         dto.setProcessCpuPct(rawProcCpu < 0 ? 0.0 : rawProcCpu);
         dto.setSystemCpuPct (rawSysCpu  < 0 ? 0.0 : rawSysCpu);
         dto.setCpuCount(getGauge("system.cpu.count"));
  
         double uptimeSec = getGauge("process.uptime");
         dto.setUptimeHours(uptimeSec > 0 ? uptimeSec / 3600.0 : 0);
     }

    
    
    private void collectSystem_old(PoolDashboardDTO dto) {
        double procCpu = getGauge("process.cpu.usage") * 100.0;
        double sysCpu  = getGauge("system.cpu.usage")  * 100.0;

        dto.setProcessCpuPct(procCpu);
        dto.setSystemCpuPct(sysCpu);
        dto.setCpuCount(getGauge("system.cpu.count"));

        // process.uptime en secondes → heures
        double uptimeSec = getGauge("process.uptime");
        dto.setUptimeHours(uptimeSec > 0 ? uptimeSec / 3600.0 : 0);
    }
    
    // added 02/06/26
    
    private void collectExecutors(PoolDashboardDTO dto) {
        collectOneExecutor(dto, "mail",   mailExecutor);
        collectOneExecutor(dto, "upload", uploadExecutor);
    }
    
    /**
     * Lit les métriques d'un ThreadPoolTaskExecutor et remplit les champs
     * correspondants dans PoolDashboardDTO (champs plats : mailXxx / uploadXxx).
     *
     * @param prefix  "mail" ou "upload" — détermine quel groupe de champs remplir
     */
    private void collectOneExecutor(PoolDashboardDTO dto,
                                    String prefix,
                                    ThreadPoolTaskExecutor executor) {
        if (executor == null) {
            LOGGER.warn("Executor [{}] non injecté — vérifier le @Qualifier", prefix);
            return;
        }
        try {
            java.util.concurrent.ThreadPoolExecutor tpe = executor.getThreadPoolExecutor();
 
            int  active    = tpe.getActiveCount();
            int  poolSize  = tpe.getPoolSize();
            int  coreSize  = tpe.getCorePoolSize();
            int  maxSize   = tpe.getMaximumPoolSize();
            long completed = tpe.getCompletedTaskCount();
            long total     = tpe.getTaskCount();
 
            // La queue réelle est plus précise que (total - completed - active)
            java.util.concurrent.BlockingQueue<?> q = tpe.getQueue();
            int queued   = (q != null) ? q.size() : (int) Math.max(0, total - completed - active);
 
            // Capacité : remainingCapacity() == MAX_VALUE → non borné → on stocke 0
            int queueCap = 0;
            if (q != null) {
                int remaining = q.remainingCapacity();
                if (remaining < Integer.MAX_VALUE) {
                    queueCap = queued + remaining;
                }
            }
 
            double threadUtil = (maxSize > 0) ? (active * 100.0 / maxSize) : 0.0;
            double queueUtil  = (queueCap > 0) ? (queued * 100.0 / queueCap) : 0.0;
            boolean exhausted = (active >= maxSize && maxSize > 0);
            boolean qFull     = (queueCap > 0 && queued >= queueCap);
 
            String color;
            String label;
            if (qFull || (exhausted && queued > 0)) {
                color = "rgba(220,53,69,0.75)";  label = "SATURÉ";
            } else if (threadUtil >= 90 || queueUtil >= 80) {
                color = "rgba(220,53,69,0.60)";  label = "CRITIQUE";
            } else if (threadUtil >= 70 || queueUtil >= 50 || queued > 0) {
                color = "rgba(255,193,7,0.65)";  label = "ALERTE";
            } else {
                color = "rgba(40,167,69,0.55)";  label = "OK";
            }
 
            // Remplir les champs plats selon le prefix
            if ("mail".equals(prefix)) {
                dto.setMailActiveThreads(active);
                dto.setMailPoolSize(poolSize);
                dto.setMailCorePoolSize(coreSize);
                dto.setMailMaxPoolSize(maxSize);
                dto.setMailQueuedTasks(queued);
                dto.setMailQueueCapacity(queueCap);
                dto.setMailCompletedTasks(completed);
                dto.setMailTotalTasks(total);
                dto.setMailThreadUtilPct(threadUtil);
                dto.setMailQueueUtilPct(queueUtil);
                dto.setMailStatusColor(color);
                dto.setMailStatusLabel(label);
                dto.setMailPoolExhausted(exhausted);
                dto.setMailQueueFull(qFull);
            } else {
                dto.setUploadActiveThreads(active);
                dto.setUploadPoolSize(poolSize);
                dto.setUploadCorePoolSize(coreSize);
                dto.setUploadMaxPoolSize(maxSize);
                dto.setUploadQueuedTasks(queued);
                dto.setUploadQueueCapacity(queueCap);
                dto.setUploadCompletedTasks(completed);
                dto.setUploadTotalTasks(total);
                dto.setUploadThreadUtilPct(threadUtil);
                dto.setUploadQueueUtilPct(queueUtil);
                dto.setUploadStatusColor(color);
                dto.setUploadStatusLabel(label);
                dto.setUploadPoolExhausted(exhausted);
                dto.setUploadQueueFull(qFull);
            }
 
        } catch (Exception ex) {
            LOGGER.warn("Impossible de lire executor [{}] : {}", prefix, ex.getMessage());
        }
    }



    // ─────────────────────────────────────────────────────────────────────
    //  LOGBACK  [BUG5] FunctionCounter avec tag level=error/warn/info
    // ─────────────────────────────────────────────────────────────────────

    private void collectLogback(PoolDashboardDTO dto) {
        dto.setLogErrors(getFunctionCounterWithTag("logback.events", "level", "error"));
        dto.setLogWarns( getFunctionCounterWithTag("logback.events", "level", "warn"));
        dto.setLogInfos( getFunctionCounterWithTag("logback.events", "level", "info"));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  DIAGNOSTICS — moteur de règles complet
    // ─────────────────────────────────────────────────────────────────────

    private void buildDiagnostics(PoolDashboardDTO dto) {
        StringBuilder html = new StringBuilder();
        int issues = 0;
        boolean critical = false;

        // ── HikariCP Pool Utilisation ──────────────────────────────────
        double utilPct = dto.getPoolUtilPct();
        if (utilPct >= POOL_CRIT_PCT) {
            dto.setActiveColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Pool saturé à " + fmt1(utilPct) + "% — risque immédiat de 'Connection not available'"));
            critical = true; issues++;
        } else if (utilPct >= POOL_WARN_PCT) {
            dto.setActiveColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Pool chargé à " + fmt1(utilPct) + "% — surveiller la tendance"));
            issues++;
        } else {
            dto.setActiveColor(C_GREEN);
            html.append(ok("Pool normal : " + fmt1(utilPct) + "% utilisé ("
                + (int)dto.getActive() + " actives / " + (int)dto.getMax() + " max)"));
        }

        // ── Pending threads ───────────────────────────────────────────
        if (dto.getPending() > 0) {
            dto.setPendingColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                (int)dto.getPending() + " thread(s) EN ATTENTE d'une connexion — "
                + "'Connection not available' peut survenir dans "
                + (int)(30 - dto.getPending() * 2) + "s si aucune libération"));
            critical = true; issues++;
        } else {
            dto.setPendingColor(C_GREEN);
            html.append(ok("Aucun thread en attente — pool suffisant"));
        }

        // ── Idle color ────────────────────────────────────────────────
        double idle   = dto.getIdle();
        double active = dto.getActive();
        if (idle > dto.getMax() * 0.8 && active < 2) {
            dto.setIdleColor(C_YELLOW);
            html.append(issue(false, "INFO",
                "Pool potentiellement surdimensionné — " + (int)idle + " connexions idle, "
                + (int)active + " actives. Réduire maximumPoolSize ?"));
            issues++;
        } else {
            dto.setIdleColor(C_BLUE);
        }

        // ── Acquire time ──────────────────────────────────────────────
        double acqMs = dto.getAcquireMs();
        if (acqMs >= ACQUIRE_CRIT_MS) {
            dto.setAcquireColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Temps d'obtention connexion : " + fmt1(acqMs) + " ms (seuil critique : "
                + (int)ACQUIRE_CRIT_MS + " ms) — DB lente ou pool épuisé"));
            critical = true; issues++;
        } else if (acqMs >= ACQUIRE_WARN_MS) {
            dto.setAcquireColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Temps d'obtention connexion : " + fmt1(acqMs) + " ms (normal < "
                + (int)ACQUIRE_WARN_MS + " ms)"));
            issues++;
        } else {
            dto.setAcquireColor(C_GREEN);
            html.append(ok("Acquire time OK : " + fmt1(acqMs) + " ms"));
        }

        // ── Usage time (fuite de connexion) ───────────────────────────
        double useMs = dto.getUsageMs();
        if (useMs >= USAGE_CRIT_MS) {
            dto.setUsageColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Connexions tenues " + fmt1(useMs / 1000) + "s en moyenne — FUITE probable. "
                + "Vérifier @Transactional non fermé ou ResultSet non libéré"));
            critical = true; issues++;
        } else if (useMs >= USAGE_WARN_MS) {
            dto.setUsageColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Connexions tenues " + fmt1(useMs / 1000) + "s — surveiller les longues transactions"));
            issues++;
        } else {
            dto.setUsageColor(C_GREEN);
            html.append(ok("Usage time OK : " + fmt1(useMs) + " ms"));
        }

        // ── Creation time ─────────────────────────────────────────────
        double crtMs = dto.getCreationMs();
        if (crtMs >= CREATION_CRIT_MS) {
            dto.setCreationColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Création connexion : " + fmt1(crtMs) + " ms — réseau DB ou serveur DB saturé"));
            critical = true; issues++;
        } else if (crtMs >= CREATION_WARN_MS) {
            dto.setCreationColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Création connexion : " + fmt1(crtMs) + " ms (normal < " + (int)CREATION_WARN_MS + " ms)"));
            issues++;
        } else {
            dto.setCreationColor(C_GREEN);
            html.append(ok("Création connexion OK : " + fmt1(crtMs) + " ms"));
        }

        // ── Timeouts ──────────────────────────────────────────────────
        if (dto.getTimeoutCount() > 0) {
            dto.setTimeoutColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                (int)dto.getTimeoutCount() + " timeout(s) détecté(s) depuis démarrage — "
                + "des utilisateurs ont reçu 'Connection is not available, request timed out'"));
            critical = true; issues++;
        } else {
            dto.setTimeoutColor(C_GREEN);
            html.append(ok("Aucun timeout connexion depuis le démarrage"));
        }

        // ── JMX vs Micrometer cohérence ───────────────────────────────
        if (dto.isJmxAvailable()) {
            double jmxPend = dto.getJmxPending();
            if (jmxPend > 0 && dto.getPending() == 0) {
                html.append(issue(false, "ATTENTION",
                    "JMX détecte " + (int)jmxPend + " thread(s) en attente mais Micrometer = 0 "
                    + "(décalage temporel — lag Micrometer)"));
                issues++;
            }
        }

        // ── Tomcat threads ────────────────────────────────────────────
        double thrPct = dto.getThreadUtilPct();
        if (thrPct >= THREAD_CRIT_PCT) {
            dto.setBusyThreadsColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Threads Tomcat : " + fmt1(thrPct) + "% saturés ("
                + (int)dto.getBusyThreads() + "/" + (int)dto.getMaxThreads() + ")"));
            critical = true; issues++;
        } else if (thrPct >= THREAD_WARN_PCT) {
            dto.setBusyThreadsColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Threads Tomcat : " + fmt1(thrPct) + "% utilisés ("
                + (int)dto.getBusyThreads() + "/" + (int)dto.getMaxThreads() + ")"));
            issues++;
        } else {
            dto.setBusyThreadsColor(C_GREEN);
            html.append(ok("Threads Tomcat OK : " + fmt1(thrPct) + "% ("
                + (int)dto.getBusyThreads() + "/" + (int)dto.getMaxThreads() + ")"));
        }

        // ── CPU ───────────────────────────────────────────────────────
        double cpuPct = dto.getProcessCpuPct();
        if (cpuPct >= CPU_CRIT_PCT) {
            dto.setCpuColor(C_RED);
            html.append(issue(true, "CRITIQUE", "CPU JVM : " + fmt1(cpuPct) + "%"));
            critical = true; issues++;
        } else if (cpuPct >= CPU_WARN_PCT) {
            dto.setCpuColor(C_YELLOW);
            html.append(issue(false, "ALERTE", "CPU JVM : " + fmt1(cpuPct) + "%"));
            issues++;
        } else {
            dto.setCpuColor(C_GREEN);
            html.append(ok("CPU JVM : " + fmt1(cpuPct) + "%"));
        }

        // ── Heap Memory ───────────────────────────────────────────────
        double heapPct = dto.getHeapUsedPct();
        if (heapPct >= HEAP_CRIT_PCT) {
            dto.setMemoryColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Heap JVM : " + fmt1(heapPct) + "% ("
                + fmt1(dto.getHeapUsedMB()) + " MB / " + fmt1(dto.getHeapMaxMB()) + " MB) "
                + "— OutOfMemoryError possible"));
            critical = true; issues++;
        } else if (heapPct >= HEAP_WARN_PCT) {
            dto.setMemoryColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Heap JVM : " + fmt1(heapPct) + "% ("
                + fmt1(dto.getHeapUsedMB()) + " MB / " + fmt1(dto.getHeapMaxMB()) + " MB)"));
            issues++;
        } else {
            dto.setMemoryColor(C_GREEN);
            html.append(ok("Heap JVM OK : " + fmt1(dto.getHeapUsedMB()) + " MB / "
                + fmt1(dto.getHeapMaxMB()) + " MB (" + fmt1(heapPct) + "%)"));
        }
        
     // ── FIX : alerte heap sous-dimensionné ──────────────────────────────
        // À insérer juste après le bloc de vérification heapUsedPct existant
		/* 
		 * removed 03/06/26 
		 * 
		 * if (dto.isHeapMaxUnbounded()) {
		 * html.append("⚠️ [CONFIG] Heap JVM non borné (-Xmx absent ou GC sans max) — ")
		 * .append("JVM peut consommer toute la RAM. Ajouter <b>-Xmx512m</b> ")
		 * .append("minimum dans CATALINA_OPTS / setenv.sh<br/>"); issues++; } else if
		 * (dto.getHeapMaxMB() > 0 && dto.getHeapMaxMB() < 256) {
		 * html.append("⚠️ [CONFIG] Heap max = ") .append(String.format("%.0f",
		 * dto.getHeapMaxMB()))
		 * .append(" MB — fortement sous-dimensionné pour une app Spring + génération PDF. "
		 * ) .append("Configurer <b>-Xmx512m</b> minimum dans setenv.sh Tomcat<br/>");
		 * issues++; }
		 */


        // ── GC Pause ──────────────────────────────────────────────────
        double gcMs = dto.getGcPauseMs();
        if (gcMs >= GC_CRIT_MS) {
            dto.setGcColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Pauses GC : " + fmt1(gcMs) + " ms — application gelée brièvement. "
                + "Augmenter -Xmx ou vérifier fuites mémoire"));
            critical = true; issues++;
        } else if (gcMs >= GC_WARN_MS) {
            dto.setGcColor(C_YELLOW);
            html.append(issue(false, "ALERTE", "Pauses GC : " + fmt1(gcMs) + " ms"));
            issues++;
        } else {
            dto.setGcColor(C_GREEN);
            html.append(ok("GC Pause OK : " + fmt1(gcMs) + " ms"));
        }

        // ── JVM Threads globaux ───────────────────────────────────────
        double live = dto.getThreadsLive();
        if (live > 500) {
            dto.setThreadsColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                live + " threads JVM actifs — nombre anormalement élevé"));
            issues++;
        } else {
            dto.setThreadsColor(C_BLUE);
        }

        // ── HTTP Error Rate ───────────────────────────────────────────
        double errRate = dto.getHttpErrorRate();
        if (errRate >= HTTP_ERR_CRIT) {
            dto.setHttpErrorColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                "Taux d'erreurs HTTP 5xx : " + fmt1(errRate) + "% des requêtes"));
            critical = true; issues++;
        } else if (errRate >= HTTP_ERR_WARN) {
            dto.setHttpErrorColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                "Taux d'erreurs HTTP 5xx : " + fmt1(errRate) + "% des requêtes"));
            issues++;
        } else {
            dto.setHttpErrorColor(C_GREEN);
            html.append(ok("Pas d'erreurs HTTP 5xx significatives (" + fmt1(errRate) + "%)"));
        }

        // ── Logback Errors ────────────────────────────────────────────
        if (dto.getLogErrors() > 10) {
            dto.setLogErrorColor(C_RED);
            html.append(issue(true, "CRITIQUE",
                (int)dto.getLogErrors() + " erreurs loggées — consulter les logs serveur"));
            critical = true; issues++;
        } else if (dto.getLogErrors() > 0) {
            dto.setLogErrorColor(C_YELLOW);
            html.append(issue(false, "ALERTE",
                (int)dto.getLogErrors() + " erreur(s) loggée(s) depuis démarrage"));
            issues++;
        } else {
            dto.setLogErrorColor(C_GREEN);
            html.append(ok("Aucune erreur Logback détectée"));
        }

        // ── JDBC vs HikariCP cohérence ────────────────────────────────
        if (dto.getJdbcActive() > 0) {
            double diff = Math.abs(dto.getJdbcActive() - dto.getActive());
            if (diff > 2) {
                dto.setJdbcColor(C_YELLOW);
                html.append(issue(false, "INFO",
                    "Écart JDBC vs HikariCP : JDBC=" + (int)dto.getJdbcActive()
                    + " / Hikari=" + (int)dto.getActive()
                    + " — possible connexion hors pool"));
                issues++;
            } else {
                dto.setJdbcColor(C_GREEN);
            }
        } else {
            dto.setJdbcColor(C_BLUE);
        }
        
        
        // added 02/06/26
        
        // ── Alertes executor mail ────────────────────────────────────────────
        // À insérer à la fin de buildDiagnostics(), avant dto.setIssueCount(issueCount)
        if (dto.isMailQueueFull()) {
        	html.append("🔴 [CRITIQUE] Queue mail PLEINE (")
              .append(dto.getMailQueuedTasks()).append("/").append(dto.getMailQueueCapacity())
              .append(") — nouveaux emails REJETÉS (RejectedExecutionException)<br/>");
            issues++;
        } else if (dto.isMailPoolExhausted()) {
        	html.append("⚠️ [ALERTE] Pool mail saturé — tous les threads mail occupés ")
              .append("(").append(dto.getMailActiveThreads()).append("/")
              .append(dto.getMailMaxPoolSize()).append(")<br/>");
            issues++;
        } else if (dto.getMailQueuedTasks() > 0) {
        	html.append("⚠️ [ALERTE] ")
              .append(dto.getMailQueuedTasks())
              .append(" email(s) en attente dans la queue mail<br/>");
            issues++;
        }
 
        // ── Alertes executor upload ──────────────────────────────────────────
        if (dto.isUploadQueueFull()) {
        	html.append("🔴 [CRITIQUE] Queue upload PLEINE (")
              .append(dto.getUploadQueuedTasks()).append("/").append(dto.getUploadQueueCapacity())
              .append(") — nouveaux uploads REJETÉS<br/>");
            issues++;
        } else if (dto.isUploadPoolExhausted()) {
        	html.append("⚠️ [ALERTE] Pool upload saturé — tous les threads upload occupés ")
              .append("(").append(dto.getUploadActiveThreads()).append("/")
              .append(dto.getUploadMaxPoolSize()).append(") — risque OOM si plusieurs PDF simultanés<br/>");
            issues++;
        } else if (dto.getUploadQueuedTasks() > 0) {
        	html.append("⚠️ [ALERTE] ")
              .append(dto.getUploadQueuedTasks())
              .append(" upload(s) en attente dans la queue<br/>");
            issues++;
        }


        // ── Résultat global ───────────────────────────────────────────
        dto.setIssueCount(issues);

        if (critical) {
            dto.setOverallStatus("⛔ CRITIQUE");
            dto.setOverallColor(C_RED);
        } else if (issues > 0) {
            dto.setOverallStatus("⚠ AVERTISSEMENT");
            dto.setOverallColor(C_YELLOW);
        } else {
            dto.setOverallStatus("✅ SAIN");
            dto.setOverallColor(C_GREEN);
        }

        if (issues == 0) {
            html.insert(0, "<div style='color:#28a745;font-weight:bold;margin-bottom:8px'>"
                + "✅ Tous les systèmes sont opérationnels</div>");
        } else {
            html.insert(0, "<div style='margin-bottom:8px'><b>" + issues
                + " problème(s) détecté(s)</b></div>");
        }

        dto.setDiagnostics(html.toString());
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HELPERS — MICROMETER
    // ─────────────────────────────────────────────────────────────────────

    private double getGauge(String name) {
        Gauge g = meterRegistry.find(name).gauge();
        if (g == null) return 0;
        double v = g.value();
        return Double.isNaN(v) || Double.isInfinite(v) ? 0 : v;
    }

    private double getGaugeWithTag(String name, String tagKey, String tagValue) {
        Gauge g = meterRegistry.find(name).tag(tagKey, tagValue).gauge();
        if (g == null) return 0;
        double v = g.value();
        return Double.isNaN(v) || Double.isInfinite(v) ? 0 : v;
    }
    
    /**  added 02/06/26
     * 
     * FIX [BUG-HEAP]: Somme TOUS les gauges correspondant au tag donné.
     * Nécessaire car avec ParallelGC, Micrometer 1.x enregistre plusieurs
     * gauges area=heap : PS Eden, PS Survivor, PS Old Gen.
     * getGaugeWithTag() retournait un seul pool (PS Survivor = 78 MB).
     * Les valeurs < 0 (Survivor max = -1 en GC dynamique) sont ignorées.
     */
    private double sumGaugesWithTag(String name, String tagKey, String tagValue) {
        Collection<Gauge> gauges = meterRegistry.find(name)
                                                .tag(tagKey, tagValue)
                                                .gauges();
        if (gauges == null || gauges.isEmpty()) return 0;
        return gauges.stream()
            .mapToDouble(g -> {
                double v = g.value();
                return (Double.isNaN(v) || Double.isInfinite(v) || v < 0) ? 0 : v;
            })
            .sum();
    }

    /** [BUG2 FIX] FunctionCounter lookup — parcours de tous les meters */
    private double getFunctionCounter(String name) {
        for (Meter m : meterRegistry.getMeters()) {
            if (m.getId().getName().equals(name) && m instanceof FunctionCounter) {
                return ((FunctionCounter) m).count();
            }
        }
        return 0;
    }

    private double getFunctionCounterWithTag(String name, String tagKey, String tagValue) {
        for (Meter m : meterRegistry.getMeters()) {
            if (!m.getId().getName().equals(name)) continue;
            if (!tagValue.equals(m.getId().getTag(tagKey))) continue;
            if (m instanceof FunctionCounter) return ((FunctionCounter) m).count();
        }
        return 0;
    }

    private double getTimerMean(String name) {
        Timer t = meterRegistry.find(name).timer();
        if (t == null || t.count() == 0) return 0;
        return t.mean(TimeUnit.MILLISECONDS);
    }

    private double getTimerMax(String name) {
        Timer t = meterRegistry.find(name).timer();
        if (t == null) return 0;
        return t.max(TimeUnit.MILLISECONDS);
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HELPERS — FORMATAGE HTML DIAGNOSTICS
    // ─────────────────────────────────────────────────────────────────────

    private String ok(String msg) {
        return "<div style='color:#28a745;margin:2px 0'>✅ " + msg + "</div>";
    }

    private String issue(boolean critical, String level, String msg) {
        String color = critical ? "#dc3545" : "#856404";
        String icon  = critical ? "⛔" : "⚠️";
        return "<div style='color:" + color + ";margin:2px 0;font-weight:"
            + (critical ? "bold" : "normal") + "'>"
            + icon + " [" + level + "] " + msg + "</div>";
    }

    private String fmt1(double v) {
        return String.format("%.1f", v);
    }

    private double toMB(double bytes) {
        return bytes / (1024.0 * 1024.0);
    }

    private double toLong(Object attr) {
        if (attr instanceof Number) return ((Number) attr).doubleValue();
        return 0;
    }
    
    
    
    /* ═══════════════════════════════════════════════════════════════════════════
    AJOUT — Nouvelle méthode collectJvmMemoryPools()
    CHERCHER : "private void collectLogback(PoolDashboardDTO dto) {"
    INSÉRER AVANT cette méthode les deux nouvelles méthodes suivantes.
    Dans getPoolDashboard(), ajouter APRÈS collectJvmMemory(dto) :
        collectJvmMemoryPools(dto);
    ═══════════════════════════════════════════════════════════════════════════ */
  
     // ─────────────────────────────────────────────────────────────────────
     //  POOLS MÉMOIRE JVM INDIVIDUELS (PS Eden / PS Survivor / PS Old Gen)
     // ─────────────────────────────────────────────────────────────────────
  
     /**
      * Lit chaque pool mémoire heap individuellement via le tag "id" de Micrometer.
      *
      * Avec ParallelGC, Micrometer enregistre :
      *   jvm.memory.used { area=heap, id="PS Eden Space" }
      *   jvm.memory.used { area=heap, id="PS Survivor Space" }
      *   jvm.memory.used { area=heap, id="PS Old Gen" }
      *   jvm.memory.used { area=nonheap, id="Metaspace" }
      *
      * Avec G1GC les noms seraient "G1 Eden Space", "G1 Survivor Space", "G1 Old Gen".
      * On détecte automatiquement lequel est présent.
      *
      * IMPORTANT : cette méthode est ADDITIVE — elle n'affecte PAS heapUsedMB
      * qui reste calculé par collectJvmMemory() via sumGaugesWithTag().
      */
     private void collectJvmMemoryPools(PoolDashboardDTO dto) {
  
         // Détecter ParallelGC (PS) ou G1GC
         String edenId    = detectPoolId("PS Eden Space",    "G1 Eden Space",    "Eden Space");
         String survivId  = detectPoolId("PS Survivor Space","G1 Survivor Space","Survivor Space");
         String oldGenId  = detectPoolId("PS Old Gen",       "G1 Old Gen",       "Tenured Gen");
         String metaId    = "Metaspace"; // commun à tous les GC modernes
  
         boolean hasPs = (edenId != null);
         dto.setPsPoolsAvailable(hasPs);
  
         if (!hasPs) {
             // GC non reconnu — on laisse les champs à 0, la section XHTML sera masquée
             LOGGER.debug("collectJvmMemoryPools : aucun pool Eden détecté — GC non ParallelGC/G1");
             return;
         }
  
         // ── PS Eden ──────────────────────────────────────────────────────────
         dto.setPsEdenUsedMB(getPoolMB("jvm.memory.used",      edenId));
         dto.setPsEdenMaxMB (getPoolMB("jvm.memory.max",       edenId));   // peut être -1 → 0
         dto.setPsEdenCommMB(getPoolMB("jvm.memory.committed", edenId));
  
         // ── PS Survivor ───────────────────────────────────────────────────────
         dto.setPsSurvivorUsedMB(getPoolMB("jvm.memory.used", survivId));
         // Max Survivor est souvent -1 (taille dynamique gérée par le GC)
         // On stocke la valeur brute : si <= 0, le XHTML affiche "dyn."
         double survivMax = getPoolMBRaw("jvm.memory.max", survivId);
         dto.setPsSurvivorMaxMB(survivMax <= 0 ? -1.0 : survivMax);
  
         // ── PS Old Gen ────────────────────────────────────────────────────────
         dto.setPsOldGenUsedMB(getPoolMB("jvm.memory.used",      oldGenId));
         dto.setPsOldGenMaxMB (getPoolMB("jvm.memory.max",       oldGenId));
         dto.setPsOldGenCommMB(getPoolMB("jvm.memory.committed", oldGenId));
  
         // ── Metaspace ─────────────────────────────────────────────────────────
         dto.setMetaspaceUsedMB(getPoolMB("jvm.memory.used",      metaId));
         dto.setMetaspaceCommMB(getPoolMB("jvm.memory.committed", metaId));
     }
  
     /**
      * Retourne le premier nom de pool détecté dans le MeterRegistry,
      * dans l'ordre de priorité fourni.
      */
     private String detectPoolId(String... candidates) {
         for (String candidate : candidates) {
             Gauge g = meterRegistry.find("jvm.memory.used")
                                    .tag("id", candidate)
                                    .gauge();
             if (g != null) return candidate;
         }
         return null;
     }
  
     /**
      * Lit un gauge jvm.memory par id, retourne la valeur en MB.
      * Filtre NaN, Inf et valeurs négatives (retourne 0).
      */
     private double getPoolMB(String metricName, String poolId) {
         if (poolId == null) return 0.0;
         Gauge g = meterRegistry.find(metricName).tag("id", poolId).gauge();
         if (g == null) return 0.0;
         double v = g.value();
         return (Double.isNaN(v) || Double.isInfinite(v) || v < 0) ? 0.0 : v / 1_048_576.0;
     }
  
     /**
      * Comme getPoolMB() mais conserve les valeurs négatives (-1 pour Survivor max).
      * Retourne 0 si NaN/Inf uniquement.
      */
     private double getPoolMBRaw(String metricName, String poolId) {
         if (poolId == null) return 0.0;
         Gauge g = meterRegistry.find(metricName).tag("id", poolId).gauge();
         if (g == null) return 0.0;
         double v = g.value();
         return (Double.isNaN(v) || Double.isInfinite(v)) ? 0.0 : v / 1_048_576.0;
     }

}
