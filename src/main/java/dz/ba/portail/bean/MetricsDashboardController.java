package dz.ba.portail.bean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dz.ba.portail.dto.PoolDashboardDTO;
import dz.ba.portail.service.MetricsDashboardService;

@RestController
@RequestMapping("/api/admin/metrics")
public class MetricsDashboardController {

    @Autowired
    private MetricsDashboardService service;

    @GetMapping("/pool")
    public PoolDashboardDTO getPool() {

        return service.getPoolDashboard();
    }

    @GetMapping("/diagnostics")
    public String diagnostics() {

        return service
                .getPoolDashboard()
                .getDiagnostics();
    }

    @GetMapping("/http")
    public String http() {

        return "HTTP metrics loaded";
    }

    @GetMapping("/jvm")
    public String jvm() {

        return "JVM metrics loaded";
    }
}
