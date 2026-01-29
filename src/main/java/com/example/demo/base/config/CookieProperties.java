package com.example.demo.base.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.cookie")
public class CookieProperties {
    private String refreshName;
    private int refreshTtlDays;
    private boolean secure;
    private boolean httpOnly;
    private String sameSite;
    private String path;
    private String domain;

    public String getRefreshName() { return refreshName; }
    public void setRefreshName(String refreshName) { this.refreshName = refreshName; }
    public int getRefreshTtlDays() { return refreshTtlDays; }
    public void setRefreshTtlDays(int refreshTtlDays) { this.refreshTtlDays = refreshTtlDays; }
    public boolean isSecure() { return secure; }
    public void setSecure(boolean secure) { this.secure = secure; }
    public boolean isHttpOnly() { return httpOnly; }
    public void setHttpOnly(boolean httpOnly) { this.httpOnly = httpOnly; }
    public String getSameSite() { return sameSite; }
    public void setSameSite(String sameSite) { this.sameSite = sameSite; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
}