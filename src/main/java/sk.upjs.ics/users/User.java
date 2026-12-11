package sk.upjs.ics.users;

public record User(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String email,
        Role role
){
    public enum Role {
        CUSTOMER,
        EMPLOYEE,
        ADMIN
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + phone + ")";
    }

}
