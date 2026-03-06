package com.oceanview.resort.service.impl;

import com.oceanview.resort.dao.interfaces.UserDAOInterface;
import com.oceanview.resort.factory.DAOFactory;
import com.oceanview.resort.model.User;
import com.oceanview.resort.util.PasswordUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AuthServiceImplTest {

    private DAOFactory daoFactory;
    private UserDAOInterface userDAO;
    private AuthServiceImpl authService;

    @Before
    public void setUp() {
        daoFactory = Mockito.mock(DAOFactory.class);
        userDAO = Mockito.mock(UserDAOInterface.class);
        when(daoFactory.getUserDAO()).thenReturn(userDAO);
        authService = new AuthServiceImpl(daoFactory);
    }

    @Test
    public void login_success_withValidCredentials() {
        User user = new User();
        user.setUserId(10);
        user.setUsername("admin");
        user.setActive(true);
        user.setPasswordHash(PasswordUtil.hashPassword("Pass123"));

        when(userDAO.findByUsername("admin")).thenReturn(user);
        when(userDAO.updateLastLogin(10)).thenReturn(true);

        User result = authService.login("admin", "Pass123");

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        verify(userDAO).updateLastLogin(10);
    }

    @Test
    public void login_fails_forInvalidPassword() {
        User user = new User();
        user.setUserId(11);
        user.setUsername("admin");
        user.setActive(true);
        user.setPasswordHash(PasswordUtil.hashPassword("Pass123"));

        when(userDAO.findByUsername("admin")).thenReturn(user);

        User result = authService.login("admin", "Wrong999");

        assertNull(result);
        verify(userDAO, never()).updateLastLogin(anyInt());
    }

    @Test
    public void createUser_success_whenValidAndUnique() {
        User user = new User();
        user.setUsername("new_user");

        when(userDAO.usernameExists("new_user")).thenReturn(false);
        when(userDAO.save(any(User.class))).thenReturn(true);

        boolean result = authService.createUser(user, "Pass123");

        assertTrue(result);
        assertNotNull(user.getPasswordHash());
        verify(userDAO).save(eq(user));
    }

    @Test
    public void createUser_fails_whenUsernameExists() {
        User user = new User();
        user.setUsername("existing");

        when(userDAO.usernameExists("existing")).thenReturn(true);

        boolean result = authService.createUser(user, "Pass123");

        assertFalse(result);
        verify(userDAO, never()).save(any(User.class));
    }
}
