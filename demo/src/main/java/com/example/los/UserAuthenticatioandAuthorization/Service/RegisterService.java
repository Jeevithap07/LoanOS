package com.example.los.UserAuthenticatioandAuthorization.Service;

import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RegisterService {
    public boolean insertDB (User user);
    public boolean insertMultipleDB(List<User> user);
    boolean validateUserUniqueness(String userName, String email);
    void saveUser(User user);
    boolean isUsernameTaken(String userName);
}

