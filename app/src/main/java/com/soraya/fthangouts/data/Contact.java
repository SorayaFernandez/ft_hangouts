package com.soraya.fthangouts.data;

/**
 * Un contacto guardado en la app.
 */
public class Contact {

    public static final long NO_ID = -1;

    private long id = NO_ID;
    private String firstName = "";
    private String lastName = "";
    private String phone = "";
    private String email = "";
    private String address = "";
    private String notes = "";
    private String photoPath;
    private String lastMessage;

    /** Nombre completo; si no hay nombre se muestra el teléfono. */
    public String getDisplayName() {
        String fullName = (firstName + " " + lastName).trim();
        return fullName.isEmpty() ? phone : fullName;
    }

    public boolean isNew() {
        return id == NO_ID;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = clean(firstName);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = clean(lastName);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = clean(phone);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = clean(email);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = clean(address);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = clean(notes);
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
