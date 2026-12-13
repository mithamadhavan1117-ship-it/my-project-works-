package com.beautyzone.service;

import com.beautyzone.dto.CustomerAdminDto;
import com.beautyzone.dto.ProfileDto;
import com.beautyzone.dto.RegisterDto;
import com.beautyzone.entity.Role;
import com.beautyzone.entity.User;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.BookingRepository;
import com.beautyzone.repository.RoleRepository;
import com.beautyzone.repository.UserRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    private final UserRepository users;
    private final RoleRepository roles;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, RoleRepository roles, BookingRepository bookings, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.bookings = bookings;
        this.encoder = encoder;
    }

    // ---------- Spring Security ----------

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = users.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No account found for " + email));
        List<SimpleGrantedAuthority> authorities = u.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority(r.getName())).toList();
        return new org.springframework.security.core.userdetails.User(
                u.getEmail(), u.getPassword(), u.isEnabled(), true, true, true, authorities);
    }

    // ---------- registration & profile ----------

    @Transactional
    public User registerCustomer(RegisterDto d) {
        String email = d.getEmail().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("An account with this email already exists. Try logging in instead.");
        }
        User u = new User();
        u.setFullName(d.getFullName().trim());
        u.setEmail(email);
        u.setPhone(d.getPhone().trim());
        u.setAddress(blankToNull(d.getAddress()));
        u.setPassword(encoder.encode(d.getPassword()));
        u.getRoles().add(role(ROLE_CUSTOMER));
        return users.save(u);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("Your account could not be found."));
    }

    @Transactional(readOnly = true)
    public ProfileDto toProfile(User u) {
        ProfileDto p = new ProfileDto();
        p.setFullName(u.getFullName());
        p.setPhone(u.getPhone());
        p.setAddress(u.getAddress());
        return p;
    }

    @Transactional
    public User updateProfile(String email, ProfileDto d) {
        User u = getByEmail(email);
        u.setFullName(d.getFullName().trim());
        u.setPhone(d.getPhone().trim());
        u.setAddress(blankToNull(d.getAddress()));
        if (d.getNewPassword() != null && !d.getNewPassword().isBlank()) {
            if (d.getNewPassword().length() < 6) {
                throw new BusinessException("The new password must be at least 6 characters.");
            }
            if (!d.getNewPassword().equals(d.getConfirmPassword())) {
                throw new BusinessException("The new passwords do not match.");
            }
            u.setPassword(encoder.encode(d.getNewPassword()));
        }
        return users.save(u);
    }

    // ---------- admin: customers ----------

    @Transactional(readOnly = true)
    public List<User> searchCustomers(String q) {
        return users.searchCustomers(q == null ? "" : q.trim());
    }

    @Transactional(readOnly = true)
    public List<User> allCustomers() {
        return users.findByRoles_NameOrderByFullNameAsc(ROLE_CUSTOMER);
    }

    @Transactional(readOnly = true)
    public long countCustomers() {
        return users.countByRoles_Name(ROLE_CUSTOMER);
    }

    @Transactional(readOnly = true)
    public User getCustomer(Long id) {
        User u = users.findById(id).orElseThrow(() -> new BusinessException("That customer could not be found."));
        if (u.isAdmin()) {
            throw new BusinessException("That customer could not be found.");
        }
        return u;
    }

    @Transactional(readOnly = true)
    public CustomerAdminDto toDto(User u) {
        CustomerAdminDto d = new CustomerAdminDto();
        d.setId(u.getId());
        d.setFullName(u.getFullName());
        d.setEmail(u.getEmail());
        d.setPhone(u.getPhone());
        d.setAddress(u.getAddress());
        d.setEnabled(u.isEnabled());
        return d;
    }

    @Transactional
    public User saveCustomer(CustomerAdminDto d) {
        String email = d.getEmail().trim().toLowerCase();
        User u;
        if (d.getId() == null) {
            if (d.getPassword() == null || d.getPassword().length() < 6) {
                throw new BusinessException("Set a password of at least 6 characters for the new customer.");
            }
            u = new User();
            u.getRoles().add(role(ROLE_CUSTOMER));
        } else {
            u = getCustomer(d.getId());
        }
        users.findByEmailIgnoreCase(email).ifPresent(other -> {
            if (d.getId() == null || !other.getId().equals(d.getId())) {
                throw new BusinessException("Another account already uses that email address.");
            }
        });
        u.setFullName(d.getFullName().trim());
        u.setEmail(email);
        u.setPhone(d.getPhone().trim());
        u.setAddress(blankToNull(d.getAddress()));
        u.setEnabled(d.isEnabled());
        if (d.getPassword() != null && !d.getPassword().isBlank()) {
            if (d.getPassword().length() < 6) {
                throw new BusinessException("The password must be at least 6 characters.");
            }
            u.setPassword(encoder.encode(d.getPassword()));
        }
        return users.save(u);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        User u = getCustomer(id);
        if (bookings.existsByCustomer(u)) {
            throw new BusinessException(u.getFullName() + " has booking history, so the account can't be deleted. "
                    + "Untick \"Account enabled\" to block the login instead.");
        }
        users.delete(u);
    }

    // ---------- helpers ----------

    private Role role(String name) {
        return roles.findByName(name).orElseGet(() -> roles.save(new Role(name)));
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
