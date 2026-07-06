package com.wilwright.authentication.http;

public final class Routes {
    
    public static final String HOME = "/";

    public static final String REFRESH  = "/refresh";
    public static final String LOGIN    = "/login";
    public static final String LOGOUT   = "/logout";
    public static final String REGISTER = "/register";

    public static final String AUTH = "/auth";
    public static final class Auth {
        
        public static final String ADMIN = "/auth/admin";
        public static final class Admin {
            
        }
        
        public static final String OWNER = "/auth/owner";
        public static final class Owner {
            public static final String SET_USER_ROLE = OWNER + "/set-user-role";
        }
    }
}
