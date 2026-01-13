package com.example.los.UserAuthenticatioandAuthorization.Dao;

import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegisterDAO extends JpaRepository<User,Integer> {
    boolean existsByUserNameAndEmail(String userName, String email);
    boolean existsByUserName(String userName);
}
