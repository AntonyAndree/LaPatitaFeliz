package org.antonytun.bean;


public class Login {
   private String usuarioLogin;
   private String PasswordLogin;

    public Login() {
    }

    public Login(String usuarioLogin, String PasswordLogin) {
        this.usuarioLogin = usuarioLogin;
        this.PasswordLogin = PasswordLogin;
    }

    public String getUsuarioLogin() {
        return usuarioLogin;
    }

    public void setUsuarioLogin(String usuarioLogin) {
        this.usuarioLogin = usuarioLogin;
    }

    public String getPasswordLogin() {
        return PasswordLogin;
    }

    public void setPasswordLogin(String PasswordLogin) {
        this.PasswordLogin = PasswordLogin;
    }
   
   
}
