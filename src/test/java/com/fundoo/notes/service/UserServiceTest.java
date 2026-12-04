/*
 * Class Name  : UserServiceTest
 * Description : Verifies the UserService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.LoginRequestDto;
import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.LoginResponseDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.service.impl.UserServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserService userService;

    @Test
    void shouldBeInterfaceImplementedByUserServiceImpl() {
        assertTrue(UserService.class.isInterface());
        assertTrue(UserService.class.isAssignableFrom(UserServiceImpl.class));
    }

    @Test
    void shouldSupportRegisterLoginAndVerifyEmailContract() {
        UserRegisterRequestDto registerRequest = new UserRegisterRequestDto();
        registerRequest.setFirstName("Ashish");
        registerRequest.setEmail("ashish@example.com");
        registerRequest.setPassword("secret123");

        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("ashish@example.com");
        loginRequest.setPassword("secret123");

        UserResponseDto registered = new UserResponseDto(1L, "Ashish", "ashish@example.com");
        LoginResponseDto loginResponse = new LoginResponseDto("jwt.token", "Login successful");

        when(userService.register(registerRequest)).thenReturn(registered);
        when(userService.login(loginRequest)).thenReturn(loginResponse);

        assertEquals(registered, userService.register(registerRequest));
        assertEquals(loginResponse, userService.login(loginRequest));
        userService.verifyEmail("verification.jwt.token");

        verify(userService).register(registerRequest);
        verify(userService).login(loginRequest);
        verify(userService).verifyEmail("verification.jwt.token");
    }
}
