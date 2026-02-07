package ca.tarch.test.service.service;

import ca.tarch.test.service.dto.AppCheckResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppCheckServiceTest {

    private final AppCheckService service = new AppCheckService();

    @Test
    void checkUpgrade_osLessThan12_returnsTrue() {
        AppCheckResponse r = service.checkUpgrade(11, "Android", "en", "1.0");
        assertTrue(r.getAppUpgradeRequired());
        assertTrue(r.getOsUpgradeRequired());
        assertNotNull(r.getAppUpgradeMessage());
        assertNotNull(r.getOsUpgradeMessage());
    }

    @Test
    void checkUpgrade_os12_returnsFalse() {
        AppCheckResponse r = service.checkUpgrade(12, "Android", "en", "1.0");
        assertFalse(r.getAppUpgradeRequired());
        assertFalse(r.getOsUpgradeRequired());
        assertNull(r.getAppUpgradeMessage());
        assertNull(r.getOsUpgradeMessage());
    }

    @Test
    void checkUpgrade_osGreaterThan12_returnsFalse() {
        AppCheckResponse r = service.checkUpgrade(14, "iOS", null, null);
        assertFalse(r.getAppUpgradeRequired());
        assertFalse(r.getOsUpgradeRequired());
    }

    @Test
    void checkUpgrade_nullOsVersion_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> service.checkUpgrade(null, "Android", "en", "1.0"));
    }
}
