package core.security;

public class TokenManager {

    private static String token;

    public static void saveToken(String newToken) {
        token = newToken;
    }

    public static String getToken() {
        return token;
    }

    public static void clear() {
        token = null;
    }
}