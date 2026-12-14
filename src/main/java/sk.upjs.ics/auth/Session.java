package sk.upjs.ics.auth;

import sk.upjs.ics.users.User;

/** Holds the currently authenticated application user. */
public final class Session {
    private static User currentUser;

    private Session() {}

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.role() == User.Role.ADMIN;
    }

    public static void clear() {
        currentUser = null;
    }
}
