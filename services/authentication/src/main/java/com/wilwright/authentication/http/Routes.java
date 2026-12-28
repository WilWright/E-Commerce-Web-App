package com.wilwright.authentication.http;

public final class Routes {

    public static final String EMPTY = "";

    public static final String V  = "/v";
    public static final String V1 = "/v1";
    
    public static final String HOME = "/";

    public static final String ERROR = "/error";
    public static final String API_DOC = "/v3/api-docs";

    public static final String REFRESH        = "/refresh";
    public static final String LOGIN          = "/login";
    public static final String REGISTER       = "/register";
    public static final String REGISTER_OWNER = "/register-owner";
    public static final String VERIFY_USER    = "/verify-user";

    public static final String USER = "/user";
    public static final class User {
        
        public static final String LOGOUT            = USER + "/logout";
        public static final String SEND_VERIFICATION = USER + "/send-verification";
        public static final String CHANGE_EMAIL      = USER + "/change-email";
        public static final String CHANGE_PASSWORD   = USER + "/change-password";
    }

    public static final String ADMIN = "/admin";
    public static final class Admin {
        
    }

    public static final String OWNER = "/owner";
    public static final class Owner {

        public static final String SET_USER_ROLE = OWNER + "/set-user-role";
    }
}
