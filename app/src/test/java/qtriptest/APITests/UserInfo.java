package qtriptest.APITests;

import java.util.UUID;

public class UserInfo {
    private String email;
    private String password;
    private String confirmpassword;
    private String token;
    private String id;

    public UserInfo(String email, String password){
        setEmail(UUID.randomUUID().toString()+email);
        setPassword(UUID.randomUUID().toString()+password);
        setConfirmpassword(this.password);
    }

   
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

   
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    
    public String getConfirmpassword() {
        return confirmpassword;
    }

    public void setConfirmpassword(String confirmpassword) {
        this.confirmpassword = confirmpassword;
    }

    
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}


