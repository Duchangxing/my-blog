package com.myblog.service;

import com.myblog.dto.UserLoginDto;
import com.myblog.dto.UserRegistrationDto;
import com.myblog.dto.UserResponseDto;

public interface UserService {
    UserResponseDto register(UserRegistrationDto registrationDto);
    String login(UserLoginDto loginDto);
    UserResponseDto getUserByUsername(String username);
    UserResponseDto updateUser(Long id, UserRegistrationDto userDto);
    void deleteUser(Long id);
}