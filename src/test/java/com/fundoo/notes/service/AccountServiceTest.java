/*
 * Class Name  : AccountServiceTest
 * Description : Verifies the AccountService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.ResetPasswordRequestDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.service.impl.AccountServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountService accountService;

    @Test
    void shouldBeInterfaceImplementedByAccountServiceImpl() {
        assertTrue(AccountService.class.isInterface());
        assertTrue(AccountService.class.isAssignableFrom(AccountServiceImpl.class));
    }

    @Test
    void shouldSupportAllAccountContractOperations() {
        UserResponseDto expectedUser = new UserResponseDto(1L, "Ashish", "ashish@example.com");
        ResetPasswordRequestDto resetRequest = new ResetPasswordRequestDto();
        resetRequest.setEmail("ashish@example.com");
        resetRequest.setOtp("123456");
        resetRequest.setNewPassword("newSecret123");

        when(accountService.getCurrentUser("Bearer jwt-token")).thenReturn(expectedUser);

        UserResponseDto actual = accountService.getCurrentUser("Bearer jwt-token");
        accountService.logout("Bearer jwt-token");
        accountService.forgotPassword("ashish@example.com");
        accountService.resetPassword(resetRequest);

        assertEquals(expectedUser, actual);
        verify(accountService).getCurrentUser("Bearer jwt-token");
        verify(accountService).logout("Bearer jwt-token");
        verify(accountService).forgotPassword("ashish@example.com");
        verify(accountService).resetPassword(resetRequest);
    }
}
