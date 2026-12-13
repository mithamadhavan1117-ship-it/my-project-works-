package com.beautyzone.dto;

import jakarta.validation.constraints.*;

public class ProfileDto {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Name can be at most 100 characters")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\- ]{7,15}$", message = "Enter a valid phone number (7-15 digits)")
    private String phone;

    @Size(max = 255, message = "Address can be at most 255 characters")
    private String address;

    /** Optional: leave blank to keep the current password. */
    @Size(max = 60, message = "Password can be at most 60 characters")
    private String newPassword;

    private String confirmPassword;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
