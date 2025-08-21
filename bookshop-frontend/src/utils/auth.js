// Authentication utility functions
import apiService from "../services/api.js";
import cartManager from "./cartManager.js";

export const AuthService = {
    // Check if user is authenticated
    isAuthenticated() {
        const isAuth = localStorage.getItem("isAuthenticated");
        const userData = localStorage.getItem("user");
        const token = localStorage.getItem("token");
        return isAuth === "true" && userData !== null && token !== null;
    },

    // Get current user data
    getCurrentUser() {
        try {
            const userData = localStorage.getItem("user");
            return userData ? JSON.parse(userData) : null;
        } catch (error) {
            console.error("Error getting user data:", error);
            return null;
        }
    },

    // Login user using API
    async login(email, password) {
        try {
            const response = await apiService.login(email, password);

            // Notify cart manager about login
            cartManager.onLogin();

            return { success: true, user: response };
        } catch (error) {
            return { success: false, error: error.message };
        }
    },

    // Signup user using API
    async signup(name, email, password) {
        try {
            const response = await apiService.signup(name, email, password);
            return { success: true, message: response.message };
        } catch (error) {
            console.error("Signup error:", error);
            return { success: false, error: error.message };
        }
    },

    // Logout user
    async logout(shouldClearCart = true) {
        try {
            cartManager.onLogout(shouldClearCart);
            await apiService.logout(shouldClearCart);
        } catch (error) {
            console.error("Logout error:", error);
        }
    },

    // Get user's full name
    getUserName() {
        const user = this.getCurrentUser();
        if (user) {
            return user.name || user.email;
        }
        return "";
    },

    // Check if user is admin
    isAdmin() {
        const user = this.getCurrentUser();
        return (
            user &&
            (user.isAdmin === true || user.roles?.includes("ROLE_ADMIN"))
        );
    },

    // Admin authentication guard
    requireAdmin(navigate) {
        if (!this.isAuthenticated() || !this.isSessionValid()) {
            navigate("/login");
            return false;
        }
        if (!this.isAdmin()) {
            navigate("/");
            return false;
        }
        return true;
    },

    // Check if the current session is valid
    isSessionValid() {
        const token = localStorage.getItem("token");
        const user = localStorage.getItem("user");
        const isAuthenticated = localStorage.getItem("isAuthenticated");

        if (!token || !user || !isAuthenticated) {
            return false;
        }

        try {
            const userData = JSON.parse(user);
            const loginTime = new Date(userData.loginTime);
            const currentTime = new Date();
            const timeDiff = currentTime - loginTime;
            const maxSessionTime = 24 * 60 * 60 * 1000; // 24 hours

            return timeDiff < maxSessionTime;
        } catch (error) {
            console.error("Error parsing user data:", error);
            return false;
        }
    },

    // Debug function to check authentication state
    debugAuthState() {
        const token = localStorage.getItem("token");
        const user = localStorage.getItem("user");
        const isAuthenticated = localStorage.getItem("isAuthenticated");
        
        console.log("=== Authentication Debug Info ===");
        console.log("Token exists:", !!token);
        console.log("Token length:", token ? token.length : 0);
        console.log("User exists:", !!user);
        console.log("IsAuthenticated flag:", isAuthenticated);
        
        if (user) {
            try {
                const userData = JSON.parse(user);
                console.log("User data:", userData);
                console.log("User roles:", userData.roles);
                console.log("Is admin:", userData.isAdmin);
                console.log("Login time:", userData.loginTime);
            } catch (error) {
                console.error("Error parsing user data:", error);
            }
        }
        
        if (token) {
            // Decode JWT token (without verification)
            try {
                const payload = JSON.parse(atob(token.split('.')[1]));
                console.log("Token payload:", payload);
                console.log("Token expiration:", new Date(payload.exp * 1000));
                console.log("Token issued at:", new Date(payload.iat * 1000));
                console.log("Current time:", new Date());
                console.log("Token expired:", Date.now() > payload.exp * 1000);
            } catch (error) {
                console.error("Error decoding token:", error);
            }
        }
        
        console.log("Session valid:", this.isSessionValid());
        console.log("================================");
    },

    // Get auth token
    getToken() {
        return localStorage.getItem("token");
    },

    // Set user data (for manual updates)
    setUser(userData) {
        localStorage.setItem("user", JSON.stringify(userData));
        localStorage.setItem("isAuthenticated", "true");
    },
};
