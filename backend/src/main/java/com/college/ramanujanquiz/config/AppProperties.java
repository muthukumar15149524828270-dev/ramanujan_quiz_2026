package com.college.ramanujanquiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Jwt jwt = new Jwt();
    private Admin admin = new Admin();
    private Cors cors = new Cors();
    private Certificates certificates = new Certificates();
    private RateLimit rateLimit = new RateLimit();

    public static class Jwt {
        private String secret;
        private long adminExpirationMinutes = 480;
        private long studentExpirationMinutes = 180;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getAdminExpirationMinutes() { return adminExpirationMinutes; }
        public void setAdminExpirationMinutes(long adminExpirationMinutes) { this.adminExpirationMinutes = adminExpirationMinutes; }
        public long getStudentExpirationMinutes() { return studentExpirationMinutes; }
        public void setStudentExpirationMinutes(long studentExpirationMinutes) { this.studentExpirationMinutes = studentExpirationMinutes; }
    }

    public static class Admin {
        private String bootstrapUsername = "admin";
        private String bootstrapPassword;
        private String bootstrapFullName = "Quiz Administrator";

        public String getBootstrapUsername() { return bootstrapUsername; }
        public void setBootstrapUsername(String bootstrapUsername) { this.bootstrapUsername = bootstrapUsername; }
        public String getBootstrapPassword() { return bootstrapPassword; }
        public void setBootstrapPassword(String bootstrapPassword) { this.bootstrapPassword = bootstrapPassword; }
        public String getBootstrapFullName() { return bootstrapFullName; }
        public void setBootstrapFullName(String bootstrapFullName) { this.bootstrapFullName = bootstrapFullName; }
    }

    public static class Cors {
        private String allowedOrigins = "http://localhost:5173";

        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Certificates {
        private String storageDir = "./uploads/certificates";

        public String getStorageDir() { return storageDir; }
        public void setStorageDir(String storageDir) { this.storageDir = storageDir; }
    }

    public static class RateLimit {
        private boolean enabled = true;
        private int requestsPerMinutePerIp = 6000;
        private int adminLoginPerMinutePerIp = 20;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getRequestsPerMinutePerIp() { return requestsPerMinutePerIp; }
        public void setRequestsPerMinutePerIp(int requestsPerMinutePerIp) { this.requestsPerMinutePerIp = requestsPerMinutePerIp; }
        public int getAdminLoginPerMinutePerIp() { return adminLoginPerMinutePerIp; }
        public void setAdminLoginPerMinutePerIp(int adminLoginPerMinutePerIp) { this.adminLoginPerMinutePerIp = adminLoginPerMinutePerIp; }
    }

    public Jwt getJwt() { return jwt; }
    public Admin getAdmin() { return admin; }
    public Cors getCors() { return cors; }
    public Certificates getCertificates() { return certificates; }
    public RateLimit getRateLimit() { return rateLimit; }
}
