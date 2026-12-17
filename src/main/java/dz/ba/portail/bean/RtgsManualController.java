package dz.ba.portail.bean;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dz.ba.portail.model.CacheKey;
import dz.ba.portail.service.ReferentialCacheLoader;
import dz.ba.portail.service.RtgsTotalProcessorService;
import dz.ba.portail.service.ValidationRuleService;
import dz.ba.portail.util.EmailParameterCache;

@RestController
@RequestMapping("/api/rtgs")
@Secured("ROLE_BIGBOSS")
public class RtgsManualController {

    private final RtgsTotalProcessorService processor;
    private final EmailParameterCache emailParameterCache;
    private final ReferentialCacheLoader referentialCacheLoader;
    private final ValidationRuleService validationRuleService;

    public RtgsManualController(RtgsTotalProcessorService processor,EmailParameterCache emailParameterCache, ReferentialCacheLoader referentialCacheLoader,  ValidationRuleService validationRuleService) {
        this.processor = processor;
        this.emailParameterCache=emailParameterCache;
        this.referentialCacheLoader=referentialCacheLoader;
        this.validationRuleService = validationRuleService;
    }

    @PostMapping("/process")
    public ResponseEntity<String> triggerManualProcess() {
        System.err.println("inside controller");
    	processor.processNewRtgsTotals();
        return ResponseEntity.ok("RTGS processing triggered manually.");
    }
    
    @PostMapping("/benefAllez")
    public ResponseEntity<String> triggerManualBenefDateAllez() {
        System.err.println("inside benf allez check controller");
    	processor.processExpiringBeneficiaires();
        return ResponseEntity.ok("Expiring Beneficiaires processing triggered manually.");
    }
    
    @PostMapping("/reload-params")
    public ResponseEntity<String> reloadParams() {
        emailParameterCache.forceReload();
        
     // Return the current values after reload
        Map<String, String> params = emailParameterCache.getAll();
        StringBuilder sb = new StringBuilder("Parameters reloaded successfully.\n\n");
        sb.append("=== CURRENT CACHE VALUES ===\n");
        params.entrySet().stream()
              .sorted(Map.Entry.comparingByKey())
              .forEach(e -> sb.append(e.getKey()).append(" = ").append(e.getValue()).append("\n"));
        return ResponseEntity.ok(sb.toString());
        // removed return ResponseEntity.ok("Parameters forcefully reloaded.");
    }
    
    @GetMapping("/params-status")
    public ResponseEntity<String> getParamsStatus() {
        // Retrieve the unmodifiable map from your cache service
        Map<String, String> cachedParams = emailParameterCache.getAll();
        
        if (cachedParams.isEmpty()) {
            return ResponseEntity.ok("Cache is currently empty or uninitialized.");
        }

        // Format the map into a clean, readable text string for the textarea
        StringBuilder sb = new StringBuilder();
        sb.append("--- CACHE STATUS ---\n");
        sb.append("Total cached keys: ").append(cachedParams.size()).append("\n");
        sb.append("--------------------\n\n");

        String formattedParams = cachedParams.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + " = " + entry.getValue())
                .collect(Collectors.joining("\n"));

        sb.append(formattedParams);

        // Explicitly return text/plain so it fits nicely into your resultWidget
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(sb.toString());
    }
    
    @GetMapping("/reprocess")
    public ResponseEntity<String> reprocess(
            @RequestParam(required = false) String processed,
            @RequestParam(required = false) String bank,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        processor.processRtgsTotals(processed, bank, start, end);
        return ResponseEntity.ok("RTGS reprocessing started.");
    }
    
   
    @PostMapping("/reload-ref")
    public ResponseEntity<String> reloadReferentials() {
        referentialCacheLoader.loadAll();
        return ResponseEntity.ok("All referentials reloaded.");
    }
    
    // POST /api/rtgs/reload-ref/BANK
    @PostMapping("/reload-ref/{key}")
    public ResponseEntity<String> reloadOne(@PathVariable String key) {
        referentialCacheLoader.reload(CacheKey.valueOf(key));
        return ResponseEntity.ok("Referential " + key + " reloaded.");
    }
    
    @PostMapping("/reload-validation-rules")
    public ResponseEntity<String> reloadValidationRules() {
        try {
            validationRuleService.forceReload();
            int size = validationRuleService.getValidationRulesCache().size();
            return ResponseEntity.ok("Validation rules reloaded successfully. Fields loaded: " + size);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to reload validation rules: " + e.getMessage());
        }
    }
}

