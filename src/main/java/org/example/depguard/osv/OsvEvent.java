package org.example.depguard.osv;

public class OsvEvent {

    private String introduced;
    private String fixed;
    private String lastAffected;
    private String limit;

    public String getIntroduced() {
        return introduced;
    }

    public void setIntroduced(String introduced) {
        this.introduced = introduced;
    }

    public String getFixed() {
        return fixed;
    }

    public void setFixed(String fixed) {
        this.fixed = fixed;
    }

    public String getLastAffected() {
        return lastAffected;
    }

    public void setLastAffected(String lastAffected) {
        this.lastAffected = lastAffected;
    }

    public String getLimit() {
        return limit;
    }

    public void setLimit(String limit) {
        this.limit = limit;
    }
}