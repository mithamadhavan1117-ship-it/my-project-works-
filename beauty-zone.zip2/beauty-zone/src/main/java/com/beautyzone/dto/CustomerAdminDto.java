package com.beautyzone.dto;

import jakarta.validation.constraints.*;

/** Used by the admin to add or edit a customer. Password is required only when creating. */
public class CustomerAdminDto {

    private Long id;

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Name can be at most 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\- ]{7,15}$", message = "Enter a valid phone number (7-15 digits)")
    private String phone;

    @Size(max = 255, message = "Address can be at most 255 characters")
    private String address;

    @Size(max = 60, message = "Password can be at most 60 characters")
    private String password;

    private boolean enabled = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
