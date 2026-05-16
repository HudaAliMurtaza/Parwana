package com.parwana.util;

import com.parwana.model.User;

/**
 * [GoF — Singleton]
 * Holds the currently authenticated user for the session.
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() { }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getCurrentUserID() {
        return currentUser != null ? currentUser.getUserId() : null;
    }

    public void logout() {
        this.currentUser = null;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
