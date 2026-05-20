package com.example.studyblog.common.context;

public final class LoginUserContext {

    private static final ThreadLocal<UserSession> HOLDER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(UserSession userSession) {
        HOLDER.set(userSession);
    }

    public static UserSession get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        UserSession session = HOLDER.get();
        return session == null ? null : session.userId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
