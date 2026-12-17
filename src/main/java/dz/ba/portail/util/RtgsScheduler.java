package dz.ba.portail.util;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dz.ba.portail.service.RtgsTotalProcessorService;

@Component
public class RtgsScheduler {

    private final RtgsTotalProcessorService processor;

    public RtgsScheduler(RtgsTotalProcessorService processor) {
        this.processor = processor;
    }

	/*
	 * @Scheduled( fixedDelayString = "${scheduler.rtgs-delay-ms}",
	 * initialDelayString = "${scheduler.rtgs-initial-delay-ms}" )
	 */
    @Scheduled(cron = "${scheduler.rtgs-cron}")
    //@Scheduled(fixedRate = 60000) // toutes les 60 sec
    public void scheduledProcess() {
        // removed 12/06/26 System.err.println("inside RTGS Schedule");
    	processor.processNewRtgsTotals();
    }
    
    @Scheduled(
            cron = "${scheduler.expiring-beneficiaires-cron}"  // <-- Different configurable cron
        )
        public void scheduledProcessExpiringBeneficiaires() {
            // removed 12/06/26 System.err.println("inside Beneficiaires Schedule");
            processor.processExpiringBeneficiaires();
        }
}

