package com.ims.service;

import com.ims.dto.UserDTO;
import com.ims.enums.Role;
import com.ims.exception.DuplicateResourceException;
import com.ims.model.User;
import com.ims.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDTO testUserDTO;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .userId(1L)
                .username("testuser")
                .email("test@test.com")
                .role(Role.STAFF)
                .passwordHash("hashedpassword")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        testUserDTO = UserDTO.builder()
                .username("newuser")
                .email("new@test.com")
                .role(Role.STAFF)
                .password("password123")
                .isActive(true)
                .build();
    }

    @Test
    void testCreateUser_EncodesPassword() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedpassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.createUser(testUserDTO);

        assertNotNull(result);
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testCreateUser_DuplicateUsername_ThrowsException() {
        when(userRepository.existsByUsername("newuser")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> {
            userService.createUser(testUserDTO);
        });

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoadUserByUsername_ReturnsUserDetails() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        var result = userService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void testLoadUserByUsername_UserNotFound_ThrowsException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("nonexistent");
        });
    }

    @Test
    void testDeactivateUser_SetsIsActiveFalse() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.deactivateUser(1L);

        assertFalse(testUser.getIsActive());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void testActivateUser_SetsIsActiveTrue() {
        testUser.setIsActive(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.activateUser(1L);

        assertTrue(testUser.getIsActive());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void testGetAllUsers_ReturnsList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        var result = userService.getAllUsers();

        assertEquals(1, result.size());
    }
}
