package dz.ba.portail.service;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import dz.ba.portail.model.ApiResponse;
import dz.ba.portail.model.BeneficiaireDiffPayload;
import dz.ba.portail.util.EmailParameterCache;

@Service
public class AlcCentralUpdateNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(AlcCentralUpdateNotifier.class);

    private final RestTemplate restTemplate;
    private final EmailParameterCache emailParameterCache; // or wherever you get the API param from

   // @Autowired
    public AlcCentralUpdateNotifier(RestTemplateBuilder builder, EmailParameterCache emailParameterCache) {
        this.restTemplate = builder
              //  .setConnectTimeout(Duration.ofSeconds(5))
               // .setReadTimeout(Duration.ofSeconds(15))
        		.setConnectTimeout(5000)  // 5 seconds
                .setReadTimeout(15000)  
                .build();
        this.emailParameterCache = emailParameterCache;
    }

    public void notifyCentralSystem(List<BeneficiaireDiffPayload> diffs) {
        String apiUrl = emailParameterCache.get("alc_update_api"); // from your DB param cache
        if (apiUrl == null || apiUrl.isEmpty()) {
            LOGGER.warn("No apiChargement URL found — skipping central update notification");
            return;
        }

        try {
            LOGGER.info("Sending {} beneficiary diffs to central API: {}", diffs.size(), apiUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<List<BeneficiaireDiffPayload>> entity = new HttpEntity<>(diffs, headers);

            ResponseEntity<ApiResponse> response =
                    restTemplate.exchange(apiUrl, HttpMethod.POST, entity, ApiResponse.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                LOGGER.info("Central system update succeeded: {}", response.getBody());
            } else {
                LOGGER.error("Central system update failed: HTTP {}", response.getStatusCode());
            }

        } catch (Exception e) {
            LOGGER.error("Error while notifying central system", e);
        }
    }
}

