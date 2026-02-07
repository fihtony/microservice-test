package ca.tarch.test.service.service;

import ca.tarch.test.service.dto.AppCheckResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service to determine app/OS upgrade requirement based on client OS version.
 * Returns appUpgradeRequired = true when os &lt; 12, false when os >= 12.
 * Lacks null/empty handling: when os version is missing, conversion/unboxing will throw.
 */
@Service
public class AppCheckService {

    private static final Logger log = LoggerFactory.getLogger(AppCheckService.class);

    private static final int MIN_OS_VERSION = 12;

    /**
     * Checks whether an upgrade is required based on OS version.
     * os &lt; 12 → appUpgradeRequired true; os >= 12 → false.
     * Intentional: no null or empty check on osVersion; null or invalid input will throw.
     */
    public AppCheckResponse checkUpgrade(Integer osVersion, String platform,
                                         String language, String app) {
        log.info("Checking upgrade for osVersion: {}, platform: {}, language: {}, app: {}",
                osVersion, platform, language, app);

        // Intentional: unboxing osVersion when null throws NullPointerException
        boolean upgradeRequired = osVersion < MIN_OS_VERSION;

        AppCheckResponse response = new AppCheckResponse();
        response.setAppUpgradeRequired(upgradeRequired);
        response.setAppUpgradeMessage(upgradeRequired ? "Please upgrade your app." : null);
        response.setOsUpgradeRequired(upgradeRequired);
        response.setOsUpgradeMessage(upgradeRequired ? "Please upgrade your OS." : null);

        return response;
    }
}
