package com.blac.lipas.security;

public enum RoleCode {
    BRANCH_CLERK("Branch Clerk"),
    AGENT_DESK("Agent Desk Clerk"),
    UNDERWRITER("Underwriter"),
    CASHIER("Premium Cashier"),
    SERVICING_OFFICER("Policy Servicing Officer"),
    CLAIMS_OFFICER("Claims Officer"),
    BRANCH_MANAGER("Branch Manager"),
    SYS_ADMIN("System Administrator");

    private final String displayName;

    RoleCode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RoleCode fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (RoleCode rc : values()) {
            if (rc.name().equalsIgnoreCase(code.trim())) {
                return rc;
            }
        }
        return null;
    }
}
