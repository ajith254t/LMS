package com.dao;
import com.enums.Role;
import com.exception.InvalidCredentialsException;

public interface AuthDao {
    Role login(String username,String password) throws InvalidCredentialsException;
}
