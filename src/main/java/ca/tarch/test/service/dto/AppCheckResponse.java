package ca.tarch.test.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppCheckResponse {

    private Boolean appUpgradeRequired;
    private String appUpgradeMessage;
    private Boolean osUpgradeRequired;
    private String osUpgradeMessage;

    public Boolean getAppUpgradeRequired() { return appUpgradeRequired; }
    public void setAppUpgradeRequired(Boolean appUpgradeRequired) { this.appUpgradeRequired = appUpgradeRequired; }
    public String getAppUpgradeMessage() { return appUpgradeMessage; }
    public void setAppUpgradeMessage(String appUpgradeMessage) { this.appUpgradeMessage = appUpgradeMessage; }
    public Boolean getOsUpgradeRequired() { return osUpgradeRequired; }
    public void setOsUpgradeRequired(Boolean osUpgradeRequired) { this.osUpgradeRequired = osUpgradeRequired; }
    public String getOsUpgradeMessage() { return osUpgradeMessage; }
    public void setOsUpgradeMessage(String osUpgradeMessage) { this.osUpgradeMessage = osUpgradeMessage; }
}
