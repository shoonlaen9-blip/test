package security;

public final class AuthSession {
    public enum Role {
        ADMIN("admin"),
        STAFF("staff");

        private final String databaseValue;

        Role(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String databaseValue() {
            return databaseValue;
        }
    }

    private static int userId;
    private static String username;
    private static Role role;

    private AuthSession() {
    }

    public static synchronized void start(int authenticatedUserId, String authenticatedUsername,
            Role authenticatedRole) {
        if (authenticatedUserId <= 0 || authenticatedUsername == null || authenticatedUsername.isBlank()
                || authenticatedRole == null) {
            throw new IllegalArgumentException("Invalid authenticated user");
        }
        userId = authenticatedUserId;
        username = authenticatedUsername;
        role = authenticatedRole;
    }

    public static synchronized void clear() {
        userId = 0;
        username = null;
        role = null;
    }

    public static synchronized void requireRole(Role requiredRole) {
        if (userId <= 0 || username == null || role != requiredRole) {
            throw new SecurityException("Authentication with the required role is needed");
        }
    }

    public static synchronized int getUserId() {
        requireAuthenticated();
        return userId;
    }

    public static synchronized String getUsername() {
        requireAuthenticated();
        return username;
    }

    private static void requireAuthenticated() {
        if (userId <= 0 || username == null || role == null) {
            throw new SecurityException("Authentication is needed");
        }
    }
}
