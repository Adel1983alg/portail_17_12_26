package dz.ba.portail.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO complet — Dashboard de monitoring PortailBA.
 *
 * Couvre : HikariCP (Micrometer + JMX direct), JDBC,
 *          Tomcat, HTTP, JVM Memory/GC/Threads, Système, Logback.
 *
 * Architecture sans HTTP interne :
 *   Browser → JSF Bean (@Named @ViewScoped)
 *           → MetricsDashboardService
 *           → MeterRegistry (in-JVM, zéro latence réseau)
 *           → JMX MBeanServer (vérification basse couche)
 */
public class PoolDashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // ─────────────────────────────────────────────────────────────────────
    //  HIKARICP CORE  (Micrometer Gauges — hikaricp.connections.*)
    // ─────────────────────────────────────────────────────────────────────

    /** Connexions actuellement remises à des threads applicatifs */
    private double active;

    /** Connexions disponibles dans le pool (inactives, prêtes) */
    private double idle;

    /**
     * Threads bloqués attendant une connexion libre.
     * INDICATEUR #1 "Connection not available, request timed out".
     * Toute valeur > 0 est une urgence.
     */
    private double pending;

    /** Total = active + idle */
    private double total;

    /** maximumPoolSize configuré dans application.yml */
    private double max;

    /** minimumIdle configuré dans application.yml */
    private double min;

    /** active / max × 100  — taux d'utilisation */
    private double poolUtilPct;

    /** poolUtilPct cappé 0-100 (int) pour width CSS des barres de progression */
    private int poolUtilBar;

    // ─────────────────────────────────────────────────────────────────────
    //  HIKARICP TIMERS  (mean en ms — hikaricp.connections.acquire/usage/creation)
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Temps moyen pour OBTENIR une connexion depuis le pool.
     * - Normal    : < 20 ms
     * - Alerte    : > 100 ms
     * - Critique  : > 500 ms
     * Si élevé → pool épuisé ET/OU base de données lente.
     */
    private double acquireMs;

    /** Pire temps d'acquisition observé — révèle les pics de charge */
    private double acquireMaxMs;

    /**
     * Durée moyenne pendant laquelle une connexion est TENUE par l'application.
     * - Normal    : < 2 000 ms
     * - Suspect   : > 10 000 ms
     * - Fuite probable : > 30 000 ms (@Transactional oublié ? boucle non fermée ?)
     */
    private double usageMs;

    /**
     * Temps moyen pour CRÉER PHYSIQUEMENT une connexion TCP vers la DB.
     * - Normal    : < 500 ms
     * - Critique  : > 2 000 ms → réseau DB lent ou serveur DB saturé
     */
    private double creationMs;

    // ─────────────────────────────────────────────────────────────────────
    //  HIKARICP COUNTERS  (FunctionCounter dans Micrometer 1.x)
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Timeouts cumulés depuis le démarrage de l'application.
     * Indique le nombre exact de fois que "Connection is not available" a été levé.
     * Normal : 0 absolu. Toute valeur > 0 doit déclencher une alerte.
     */
    private double timeoutCount;

    // ─────────────────────────────────────────────────────────────────────
    //  JDBC  (Spring DataSource abstraction — jdbc.connections.*)
    // ─────────────────────────────────────────────────────────────────────

    private double jdbcActive;
    private double jdbcMax;
    private double jdbcMin;

    // ─────────────────────────────────────────────────────────────────────
    //  TOMCAT THREADS  (tomcat.threads.*)
    // ─────────────────────────────────────────────────────────────────────

    /** Threads Tomcat servant activement une requête HTTP en ce moment */
    private double busyThreads;

    /** Total threads Tomcat vivants (busy + waiting) */
    private double currentThreads;

    /** Capacité max du pool de threads Tomcat (server.tomcat.max-threads) */
    private double maxThreads;

    /** busyThreads / maxThreads × 100 */
    private double threadUtilPct;

    /** Pour barre de progression */
    private int threadUtilBar;
    
    private double idleThreads;
    
    public double getIdleThreads()  { return idleThreads; }
    public void   setIdleThreads(double v) { this.idleThreads = v; }

    // ─────────────────────────────────────────────────────────────────────
    //  HTTP  (Timer http.server.requests avec tags method/uri/status)
    //  CORRECTION : Timer, PAS Counter — getCounterValue retourne toujours 0!
    // ─────────────────────────────────────────────────────────────────────

    /** Total requêtes HTTP traitées depuis le démarrage */
    private double httpRequestsTotal;

    /** Réponses 5xx cumulées */
    private double httpErrorsTotal;

    /**
     * Moyenne pondérée du temps de réponse : totalTime / count.
     * (NON une moyenne de moyennes — calcul correct)
     */
    private double httpAvgMs;

    /** Pire temps de réponse HTTP jamais observé */
    private double httpMaxMs;

    /** httpErrors / httpTotal × 100 */
    private double httpErrorRate;

    // ─────────────────────────────────────────────────────────────────────
    //  JVM MÉMOIRE  (Gauges avec tag area=heap/nonheap)
    // ─────────────────────────────────────────────────────────────────────

    private double heapUsedMB;
    private double heapMaxMB;
    private double heapCommittedMB;

    /** heapUsed / heapMax × 100 */
    private double heapUsedPct;

    /** Pour barre de progression */
    private int heapUsedBar;

    private double nonHeapUsedMB;

    // ─────────────────────────────────────────────────────────────────────
    //  JVM GC  (jvm.gc.pause timer + jvm.gc.live/max.data.size gauges)
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Durée moyenne des pauses GC "Stop-The-World".
     * - Normal    : < 50 ms
     * - Alerte    : > 200 ms (perceptible par les utilisateurs)
     * - Critique  : > 500 ms (l'app gèle — possible OutOfMemory proche)
     */
    private double gcPauseMs;

    /** Taille des données vivantes après GC complet (MB) — baseline mémoire réelle */
    private double gcLiveDataMB;

    /** Taille max du Vieux Tas ciblée par le GC (MB) */
    private double gcMaxDataMB;

    // ─────────────────────────────────────────────────────────────────────
    //  JVM THREADS  (jvm.threads.*)
    // ─────────────────────────────────────────────────────────────────────

    private double threadsLive;
    private double threadsDaemon;
    private double threadsPeak;

    // ─────────────────────────────────────────────────────────────────────
    //  JVM CLASSES
    // ─────────────────────────────────────────────────────────────────────

    private double classesLoaded;
    private double classesUnloaded;

    // ─────────────────────────────────────────────────────────────────────
    //  SYSTÈME
    // ─────────────────────────────────────────────────────────────────────

    /** CPU utilisé par le processus JVM en % */
    private double processCpuPct;

    /** CPU système global en % (tous processus) */
    private double systemCpuPct;

    /** Nombre de cores disponibles pour la JVM */
    private double cpuCount;

    /** Uptime en heures depuis le démarrage de l'application */
    private double uptimeHours;

    /** Pour barre CPU */
    private int cpuBar;

    // ─────────────────────────────────────────────────────────────────────
    //  LOGBACK  (logback.events FunctionCounter avec tag level)
    // ─────────────────────────────────────────────────────────────────────

    private double logErrors;
    private double logWarns;
    private double logInfos;

    // ─────────────────────────────────────────────────────────────────────
    //  JMX MBEAN DIRECT
    //  Source plus fiable que Micrometer pour l'état interne du pool.
    //  Nécessite : spring.datasource.hikari.register-mbeans=true
    // ─────────────────────────────────────────────────────────────────────

    private boolean jmxAvailable;
    private double  jmxActive;
    private double  jmxIdle;
    private double  jmxPending;
    private double  jmxTotal;
    private String  jmxStatus = "Non configuré";

    // ─────────────────────────────────────────────────────────────────────
    //  COULEURS (rgba — opacité douce, pas de couleurs pures criardes)
    //  Convention :
    //    Vert   rgba(40,167,69,  0.65)  → normal / OK
    //    Bleu   rgba(13,110,253, 0.65)  → info / neutre
    //    Jaune  rgba(255,193,7,  0.75)  → avertissement
    //    Rouge  rgba(220,53,69,  0.80)  → critique
    //    Gris   rgba(108,117,125,0.55)  → inconnu
    // ─────────────────────────────────────────────────────────────────────

    private static final String C_UNKNOWN = "rgba(108,117,125,0.55)";

    private String activeColor      = C_UNKNOWN;
    private String idleColor        = C_UNKNOWN;
    private String pendingColor     = C_UNKNOWN;
    private String acquireColor     = C_UNKNOWN;
    private String usageColor       = C_UNKNOWN;
    private String creationColor    = C_UNKNOWN;
    private String timeoutColor     = C_UNKNOWN;
    private String busyThreadsColor = C_UNKNOWN;
    private String cpuColor         = C_UNKNOWN;
    private String memoryColor      = C_UNKNOWN;
    private String gcColor          = C_UNKNOWN;
    private String threadsColor     = C_UNKNOWN;
    private String jdbcColor        = C_UNKNOWN;
    private String httpErrorColor   = C_UNKNOWN;
    private String logErrorColor    = C_UNKNOWN;
    private String overallColor     = C_UNKNOWN;

    // ─────────────────────────────────────────────────────────────────────
    //  DIAGNOSTICS
    // ─────────────────────────────────────────────────────────────────────

    /** HTML formaté — liste des problèmes détectés avec icônes couleur */
    private String diagnostics = "Initialisation en cours...";

    /** SAIN / AVERTISSEMENT / CRITIQUE */
    private String overallStatus = "INITIALISATION";

    private String lastUpdated;

    /** Nombre de problèmes détectés dans ce snapshot */
    private int issueCount;

    // ─────────────────────────────────────────────────────────────────────
    //  CONSTRUCTEUR
    // ─────────────────────────────────────────────────────────────────────

    public PoolDashboardDTO() {
        this.lastUpdated = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
    
    
    
    // added 02/06/26 pour email et pdf executor:
    
    /*
     * ═══════════════════════════════════════════════════════════════════════════
     *  PATCH 1 — PoolDashboardDTO.java
     *  Ajouter les champs plats pour mailExecutor, uploadExecutor et heapMaxUnbounded.
     *  PAS de nouvelle classe DTO : tout dans PoolDashboardDTO existant.
     *
     *  COMMENT APPLIQUER :
     *  Ouvrir PoolDashboardDTO.java et ajouter les blocs ci-dessous
     *  à la FIN de la section des champs (avant les getters/setters existants).
     * ═══════════════════════════════════════════════════════════════════════════
     */
     
    // ── À AJOUTER dans la section des champs de PoolDashboardDTO ────────────────
     
        // ── Mail Executor ──────────────────────────────────────────────────────
        private int    mailActiveThreads   = 0;
        private int    mailPoolSize        = 0;
        private int    mailCorePoolSize    = 0;
        private int    mailMaxPoolSize     = 0;
        private int    mailQueuedTasks     = 0;
        private int    mailQueueCapacity   = 0;   // 0 = non borné
        private long   mailCompletedTasks  = 0L;
        private long   mailTotalTasks      = 0L;
        private double mailThreadUtilPct   = 0.0;
        private double mailQueueUtilPct    = 0.0;
        private String mailStatusColor     = "rgba(107,114,128,0.80)";  //0.45)";
        private String mailStatusLabel     = "N/A";
        private boolean mailPoolExhausted  = false;
        private boolean mailQueueFull      = false;
     
        // ── Upload Executor ────────────────────────────────────────────────────
        private int    uploadActiveThreads   = 0;
        private int    uploadPoolSize        = 0;
        private int    uploadCorePoolSize    = 0;
        private int    uploadMaxPoolSize     = 0;
        private int    uploadQueuedTasks     = 0;
        private int    uploadQueueCapacity   = 0;  // 0 = non borné
        private long   uploadCompletedTasks  = 0L;
        private long   uploadTotalTasks      = 0L;
        private double uploadThreadUtilPct   = 0.0;
        private double uploadQueueUtilPct    = 0.0;
        private String uploadStatusColor     = "rgba(107,114,128,0.80)";   // 0.45)";
        private String uploadStatusLabel     = "N/A";
        private boolean uploadPoolExhausted  = false;
        private boolean uploadQueueFull      = false;
     
        // (pas de flag heapMaxUnbounded : collectJvmMemory utilise déjà
        //  Runtime.getRuntime().maxMemory() via sumGaugesWithTag — fix BUG-HEAP déjà en prod)
     
        // ── Pools heap individuels ParallelGC (PS Eden, PS Survivor, PS Old Gen) ──
        // Affichage décoratif dans le dashboard — ne remplacent PAS le heapUsedMB total.
        // Si un pool est absent (autre GC), la valeur reste 0 et la carte est masquée.
        private double psEdenUsedMB     = 0.0;
        private double psEdenMaxMB      = 0.0;
        private double psEdenCommMB     = 0.0;
     
        private double psSurvivorUsedMB = 0.0;
        private double psSurvivorMaxMB  = 0.0;  // souvent -1 en GC dynamique → afficher "dyn."
     
        private double psOldGenUsedMB   = 0.0;
        private double psOldGenMaxMB    = 0.0;
        private double psOldGenCommMB   = 0.0;
     
        // Métaspace (nonheap pool précis)
        private double metaspaceUsedMB  = 0.0;
        private double metaspaceCommMB  = 0.0;
     
        // true si les pools PS sont disponibles (ParallelGC détecté)
        private boolean psPoolsAvailable = false;
     
     
    // ── À AJOUTER dans les getters/setters de PoolDashboardDTO ──────────────────
     
        // --- Mail Executor ---
     
        public int getMailActiveThreads()                  { return mailActiveThreads; }
        public void setMailActiveThreads(int v)            { this.mailActiveThreads = v; }
     
        public int getMailPoolSize()                       { return mailPoolSize; }
        public void setMailPoolSize(int v)                 { this.mailPoolSize = v; }
     
        public int getMailCorePoolSize()                   { return mailCorePoolSize; }
        public void setMailCorePoolSize(int v)             { this.mailCorePoolSize = v; }
     
        public int getMailMaxPoolSize()                    { return mailMaxPoolSize; }
        public void setMailMaxPoolSize(int v)              { this.mailMaxPoolSize = v; }
     
        public int getMailQueuedTasks()                    { return mailQueuedTasks; }
        public void setMailQueuedTasks(int v)              { this.mailQueuedTasks = v; }
     
        public int getMailQueueCapacity()                  { return mailQueueCapacity; }
        public void setMailQueueCapacity(int v)            { this.mailQueueCapacity = v; }
     
        public long getMailCompletedTasks()                { return mailCompletedTasks; }
        public void setMailCompletedTasks(long v)          { this.mailCompletedTasks = v; }
     
        public long getMailTotalTasks()                    { return mailTotalTasks; }
        public void setMailTotalTasks(long v)              { this.mailTotalTasks = v; }
     
        public double getMailThreadUtilPct()               { return mailThreadUtilPct; }
        public void setMailThreadUtilPct(double v)         { this.mailThreadUtilPct = v; }
     
        public double getMailQueueUtilPct()                { return mailQueueUtilPct; }
        public void setMailQueueUtilPct(double v)          { this.mailQueueUtilPct = v; }
     
        public String getMailStatusColor()                 { return mailStatusColor; }
        public void setMailStatusColor(String v)           { this.mailStatusColor = v; }
     
        public String getMailStatusLabel()                 { return mailStatusLabel; }
        public void setMailStatusLabel(String v)           { this.mailStatusLabel = v; }
     
        public boolean isMailPoolExhausted()               { return mailPoolExhausted; }
        public void setMailPoolExhausted(boolean v)        { this.mailPoolExhausted = v; }
     
        public boolean isMailQueueFull()                   { return mailQueueFull; }
        public void setMailQueueFull(boolean v)            { this.mailQueueFull = v; }
     
        /** Barre de threads clamped 0-100 pour la progress bar XHTML */
        public double getMailThreadUtilBar() {
            return Math.min(100.0, Math.max(0.0, mailThreadUtilPct));
        }
        /** Barre de queue clamped 0-100 pour la progress bar XHTML */
        public double getMailQueueUtilBar() {
            return Math.min(100.0, Math.max(0.0, mailQueueUtilPct));
        }
     
        // --- Upload Executor ---
     
        public int getUploadActiveThreads()                { return uploadActiveThreads; }
        public void setUploadActiveThreads(int v)          { this.uploadActiveThreads = v; }
     
        public int getUploadPoolSize()                     { return uploadPoolSize; }
        public void setUploadPoolSize(int v)               { this.uploadPoolSize = v; }
     
        public int getUploadCorePoolSize()                 { return uploadCorePoolSize; }
        public void setUploadCorePoolSize(int v)           { this.uploadCorePoolSize = v; }
     
        public int getUploadMaxPoolSize()                  { return uploadMaxPoolSize; }
        public void setUploadMaxPoolSize(int v)            { this.uploadMaxPoolSize = v; }
     
        public int getUploadQueuedTasks()                  { return uploadQueuedTasks; }
        public void setUploadQueuedTasks(int v)            { this.uploadQueuedTasks = v; }
     
        public int getUploadQueueCapacity()                { return uploadQueueCapacity; }
        public void setUploadQueueCapacity(int v)          { this.uploadQueueCapacity = v; }
     
        public long getUploadCompletedTasks()              { return uploadCompletedTasks; }
        public void setUploadCompletedTasks(long v)        { this.uploadCompletedTasks = v; }
     
        public long getUploadTotalTasks()                  { return uploadTotalTasks; }
        public void setUploadTotalTasks(long v)            { this.uploadTotalTasks = v; }
     
        public double getUploadThreadUtilPct()             { return uploadThreadUtilPct; }
        public void setUploadThreadUtilPct(double v)       { this.uploadThreadUtilPct = v; }
     
        public double getUploadQueueUtilPct()              { return uploadQueueUtilPct; }
        public void setUploadQueueUtilPct(double v)        { this.uploadQueueUtilPct = v; }
     
        public String getUploadStatusColor()               { return uploadStatusColor; }
        public void setUploadStatusColor(String v)         { this.uploadStatusColor = v; }
     
        public String getUploadStatusLabel()               { return uploadStatusLabel; }
        public void setUploadStatusLabel(String v)         { this.uploadStatusLabel = v; }
     
        public boolean isUploadPoolExhausted()             { return uploadPoolExhausted; }
        public void setUploadPoolExhausted(boolean v)      { this.uploadPoolExhausted = v; }
     
        public boolean isUploadQueueFull()                 { return uploadQueueFull; }
        public void setUploadQueueFull(boolean v)          { this.uploadQueueFull = v; }
     
        /** Barre de threads clamped 0-100 pour la progress bar XHTML */
        public double getUploadThreadUtilBar() {
            return Math.min(100.0, Math.max(0.0, uploadThreadUtilPct));
        }
        /** Barre de queue clamped 0-100 pour la progress bar XHTML */
        public double getUploadQueueUtilBar() {
            return Math.min(100.0, Math.max(0.0, uploadQueueUtilPct));
        }
     
        // (getter/setter heapMaxUnbounded supprimé — flag non nécessaire)
     
        // --- Pools heap PS individuels ---
     
        public double getPsEdenUsedMB()                    { return psEdenUsedMB; }
        public void   setPsEdenUsedMB(double v)            { this.psEdenUsedMB = v; }
     
        public double getPsEdenMaxMB()                     { return psEdenMaxMB; }
        public void   setPsEdenMaxMB(double v)             { this.psEdenMaxMB = v; }
     
        public double getPsEdenCommMB()                    { return psEdenCommMB; }
        public void   setPsEdenCommMB(double v)            { this.psEdenCommMB = v; }
     
        public double getPsSurvivorUsedMB()                { return psSurvivorUsedMB; }
        public void   setPsSurvivorUsedMB(double v)        { this.psSurvivorUsedMB = v; }
     
        public double getPsSurvivorMaxMB()                 { return psSurvivorMaxMB; }
        public void   setPsSurvivorMaxMB(double v)         { this.psSurvivorMaxMB = v; }
     
        public double getPsOldGenUsedMB()                  { return psOldGenUsedMB; }
        public void   setPsOldGenUsedMB(double v)          { this.psOldGenUsedMB = v; }
     
        public double getPsOldGenMaxMB()                   { return psOldGenMaxMB; }
        public void   setPsOldGenMaxMB(double v)           { this.psOldGenMaxMB = v; }
     
        public double getPsOldGenCommMB()                  { return psOldGenCommMB; }
        public void   setPsOldGenCommMB(double v)          { this.psOldGenCommMB = v; }
     
        public double getMetaspaceUsedMB()                 { return metaspaceUsedMB; }
        public void   setMetaspaceUsedMB(double v)         { this.metaspaceUsedMB = v; }
     
        public double getMetaspaceCommMB()                 { return metaspaceCommMB; }
        public void   setMetaspaceCommMB(double v)         { this.metaspaceCommMB = v; }
     
        public boolean isPsPoolsAvailable()                { return psPoolsAvailable; }
        public void    setPsPoolsAvailable(boolean v)      { this.psPoolsAvailable = v; }
     
        /** Pct utilisation PS Old Gen — le plus important à surveiller */
        public double getPsOldGenUsedPct() {
            return (psOldGenMaxMB > 0) ? (psOldGenUsedMB / psOldGenMaxMB * 100.0) : 0.0;
        }
        /** Barre 0-100 PS Old Gen */
        public double getPsOldGenUsedBar() {
            return Math.min(100.0, getPsOldGenUsedPct());
        }
        /** Pct utilisation PS Eden */
        public double getPsEdenUsedPct() {
            return (psEdenMaxMB > 0) ? (psEdenUsedMB / psEdenMaxMB * 100.0) : 0.0;
        }
        /** Barre 0-100 PS Eden */
        public double getPsEdenUsedBar() {
            return Math.min(100.0, getPsEdenUsedPct());
        }
     

    
    
    
    
    
    

    // ─────────────────────────────────────────────────────────────────────
    //  GETTERS / SETTERS
    // ─────────────────────────────────────────────────────────────────────

    public double getActive()            { return active; }
    public void setActive(double v)      { this.active = v; }

    public double getIdle()              { return idle; }
    public void setIdle(double v)        { this.idle = v; }

    public double getPending()           { return pending; }
    public void setPending(double v)     { this.pending = v; }

    public double getTotal()             { return total; }
    public void setTotal(double v)       { this.total = v; }

    public double getMax()               { return max; }
    public void setMax(double v)         { this.max = v; }

    public double getMin()               { return min; }
    public void setMin(double v)         { this.min = v; }

    public double getPoolUtilPct()       { return poolUtilPct; }
    public void setPoolUtilPct(double v) {
        this.poolUtilPct = v;
        this.poolUtilBar = cap(v);
    }
    public int getPoolUtilBar()          { return poolUtilBar; }

    public double getAcquireMs()         { return acquireMs; }
    public void setAcquireMs(double v)   { this.acquireMs = v; }

    public double getAcquireMaxMs()      { return acquireMaxMs; }
    public void setAcquireMaxMs(double v){ this.acquireMaxMs = v; }

    public double getUsageMs()           { return usageMs; }
    public void setUsageMs(double v)     { this.usageMs = v; }

    public double getCreationMs()        { return creationMs; }
    public void setCreationMs(double v)  { this.creationMs = v; }

    public double getTimeoutCount()      { return timeoutCount; }
    public void setTimeoutCount(double v){ this.timeoutCount = v; }

    public double getJdbcActive()        { return jdbcActive; }
    public void setJdbcActive(double v)  { this.jdbcActive = v; }

    public double getJdbcMax()           { return jdbcMax; }
    public void setJdbcMax(double v)     { this.jdbcMax = v; }

    public double getJdbcMin()           { return jdbcMin; }
    public void setJdbcMin(double v)     { this.jdbcMin = v; }

    public double getBusyThreads()           { return busyThreads; }
    public void setBusyThreads(double v)     { this.busyThreads = v; }

    public double getCurrentThreads()        { return currentThreads; }
    public void setCurrentThreads(double v)  { this.currentThreads = v; }

    public double getMaxThreads()            { return maxThreads; }
    public void setMaxThreads(double v)      { this.maxThreads = v; }

    public double getThreadUtilPct()         { return threadUtilPct; }
    public void setThreadUtilPct(double v)   {
        this.threadUtilPct = v;
        this.threadUtilBar = cap(v);
    }
    public int getThreadUtilBar()            { return threadUtilBar; }

    public double getHttpRequestsTotal()     { return httpRequestsTotal; }
    public void setHttpRequestsTotal(double v){ this.httpRequestsTotal = v; }

    public double getHttpErrorsTotal()       { return httpErrorsTotal; }
    public void setHttpErrorsTotal(double v) { this.httpErrorsTotal = v; }

    public double getHttpAvgMs()             { return httpAvgMs; }
    public void setHttpAvgMs(double v)       { this.httpAvgMs = v; }

    public double getHttpMaxMs()             { return httpMaxMs; }
    public void setHttpMaxMs(double v)       { this.httpMaxMs = v; }

    public double getHttpErrorRate()         { return httpErrorRate; }
    public void setHttpErrorRate(double v)   { this.httpErrorRate = v; }

    public double getHeapUsedMB()            { return heapUsedMB; }
    public void setHeapUsedMB(double v)      { this.heapUsedMB = v; }

    public double getHeapMaxMB()             { return heapMaxMB; }
    public void setHeapMaxMB(double v)       { this.heapMaxMB = v; }

    public double getHeapCommittedMB()       { return heapCommittedMB; }
    public void setHeapCommittedMB(double v) { this.heapCommittedMB = v; }

    public double getHeapUsedPct()           { return heapUsedPct; }
    public void setHeapUsedPct(double v)     {
        this.heapUsedPct = v;
        this.heapUsedBar = cap(v);
    }
    public int getHeapUsedBar()              { return heapUsedBar; }

    public double getNonHeapUsedMB()         { return nonHeapUsedMB; }
    public void setNonHeapUsedMB(double v)   { this.nonHeapUsedMB = v; }

    public double getGcPauseMs()             { return gcPauseMs; }
    public void setGcPauseMs(double v)       { this.gcPauseMs = v; }

    public double getGcLiveDataMB()          { return gcLiveDataMB; }
    public void setGcLiveDataMB(double v)    { this.gcLiveDataMB = v; }

    public double getGcMaxDataMB()           { return gcMaxDataMB; }
    public void setGcMaxDataMB(double v)     { this.gcMaxDataMB = v; }

    public double getThreadsLive()           { return threadsLive; }
    public void setThreadsLive(double v)     { this.threadsLive = v; }

    public double getThreadsDaemon()         { return threadsDaemon; }
    public void setThreadsDaemon(double v)   { this.threadsDaemon = v; }

    public double getThreadsPeak()           { return threadsPeak; }
    public void setThreadsPeak(double v)     { this.threadsPeak = v; }

    public double getClassesLoaded()         { return classesLoaded; }
    public void setClassesLoaded(double v)   { this.classesLoaded = v; }

    public double getClassesUnloaded()       { return classesUnloaded; }
    public void setClassesUnloaded(double v) { this.classesUnloaded = v; }

    public double getProcessCpuPct()         { return processCpuPct; }
    public void setProcessCpuPct(double v)   {
        this.processCpuPct = v;
        this.cpuBar = cap(v);
    }
    public int getCpuBar()                   { return cpuBar; }

    public double getSystemCpuPct()          { return systemCpuPct; }
    public void setSystemCpuPct(double v)    { this.systemCpuPct = v; }

    public double getCpuCount()              { return cpuCount; }
    public void setCpuCount(double v)        { this.cpuCount = v; }

    public double getUptimeHours()           { return uptimeHours; }
    public void setUptimeHours(double v)     { this.uptimeHours = v; }

    public double getLogErrors()             { return logErrors; }
    public void setLogErrors(double v)       { this.logErrors = v; }

    public double getLogWarns()              { return logWarns; }
    public void setLogWarns(double v)        { this.logWarns = v; }

    public double getLogInfos()              { return logInfos; }
    public void setLogInfos(double v)        { this.logInfos = v; }

    public boolean isJmxAvailable()          { return jmxAvailable; }
    public void setJmxAvailable(boolean v)   { this.jmxAvailable = v; }

    public double getJmxActive()             { return jmxActive; }
    public void setJmxActive(double v)       { this.jmxActive = v; }

    public double getJmxIdle()               { return jmxIdle; }
    public void setJmxIdle(double v)         { this.jmxIdle = v; }

    public double getJmxPending()            { return jmxPending; }
    public void setJmxPending(double v)      { this.jmxPending = v; }

    public double getJmxTotal()              { return jmxTotal; }
    public void setJmxTotal(double v)        { this.jmxTotal = v; }

    public String getJmxStatus()             { return jmxStatus; }
    public void setJmxStatus(String v)       { this.jmxStatus = v; }

    // Colors
    public String getActiveColor()           { return activeColor; }
    public void setActiveColor(String v)     { this.activeColor = v; }

    public String getIdleColor()             { return idleColor; }
    public void setIdleColor(String v)       { this.idleColor = v; }

    public String getPendingColor()          { return pendingColor; }
    public void setPendingColor(String v)    { this.pendingColor = v; }

    public String getAcquireColor()          { return acquireColor; }
    public void setAcquireColor(String v)    { this.acquireColor = v; }

    public String getUsageColor()            { return usageColor; }
    public void setUsageColor(String v)      { this.usageColor = v; }

    public String getCreationColor()         { return creationColor; }
    public void setCreationColor(String v)   { this.creationColor = v; }

    public String getTimeoutColor()          { return timeoutColor; }
    public void setTimeoutColor(String v)    { this.timeoutColor = v; }

    public String getBusyThreadsColor()      { return busyThreadsColor; }
    public void setBusyThreadsColor(String v){ this.busyThreadsColor = v; }

    public String getCpuColor()              { return cpuColor; }
    public void setCpuColor(String v)        { this.cpuColor = v; }

    public String getMemoryColor()           { return memoryColor; }
    public void setMemoryColor(String v)     { this.memoryColor = v; }

    public String getGcColor()               { return gcColor; }
    public void setGcColor(String v)         { this.gcColor = v; }

    public String getThreadsColor()          { return threadsColor; }
    public void setThreadsColor(String v)    { this.threadsColor = v; }

    public String getJdbcColor()             { return jdbcColor; }
    public void setJdbcColor(String v)       { this.jdbcColor = v; }

    public String getHttpErrorColor()        { return httpErrorColor; }
    public void setHttpErrorColor(String v)  { this.httpErrorColor = v; }

    public String getLogErrorColor()         { return logErrorColor; }
    public void setLogErrorColor(String v)   { this.logErrorColor = v; }

    public String getOverallColor()          { return overallColor; }
    public void setOverallColor(String v)    { this.overallColor = v; }

    public String getDiagnostics()           { return diagnostics; }
    public void setDiagnostics(String v)     { this.diagnostics = v; }

    public String getOverallStatus()         { return overallStatus; }
    public void setOverallStatus(String v)   { this.overallStatus = v; }

    public String getLastUpdated()           { return lastUpdated; }
    public void setLastUpdated(String v)     { this.lastUpdated = v; }

    public int getIssueCount()               { return issueCount; }
    public void setIssueCount(int v)         { this.issueCount = v; }

    /** Cap a percentage value to [0, 100] for use as CSS width */
    private static int cap(double pct) {
        return (int) Math.min(100, Math.max(0, pct));
    }
}
