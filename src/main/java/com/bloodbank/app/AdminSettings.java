package com.bloodbank.app;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AdminSettings {
    @Value("${app.admin.username}") private String username;
    @Value("${app.admin.password}") private String password;
    public boolean valid(String user,String pass) {
        return username.equals(user) && password.equals(pass);
    }
}
