package core.dto;

public class LoginResponse {

    private String token;
    private String type;
    private Long id;
    private String username;
    private String email;

    public String getToken() {
        return token;
    }
}
