package com.beautyzone.config;

import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.entity.Role;
import com.beautyzone.entity.ServiceItem;
import com.beautyzone.entity.User;
import com.beautyzone.repository.AppointmentSlotRepository;
import com.beautyzone.repository.RoleRepository;
import com.beautyzone.repository.ServiceRepository;
import com.beautyzone.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Seeds roles, demo accounts, the ten services and two weeks of slots on first start-up. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roles;
    private final UserRepository users;
    private final ServiceRepository services;
    private final AppointmentSlotRepository slots;
    private final PasswordEncoder encoder;

    public DataInitializer(RoleRepository roles, UserRepository users, ServiceRepository services,
                           AppointmentSlotRepository slots, PasswordEncoder encoder) {
        this.roles = roles;
        this.users = users;
        this.services = services;
        this.slots = slots;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roles.findByName("ROLE_ADMIN").orElseGet(() -> roles.save(new Role("ROLE_ADMIN")));
        Role customerRole = roles.findByName("ROLE_CUSTOMER").orElseGet(() -> roles.save(new Role("ROLE_CUSTOMER")));

        if (!users.existsByEmailIgnoreCase("admin@beautyzone.com")) {
            User admin = new User();
            admin.setFullName("Beauty Zone Admin");
            admin.setEmail("admin@beautyzone.com");
            admin.setPhone("9000000001");
            admin.setPassword(encoder.encode("Admin@123"));
            admin.getRoles().add(adminRole);
            users.save(admin);
        }
        if (!users.existsByEmailIgnoreCase("customer@beautyzone.com")) {
            User c = new User();
            c.setFullName("Priya Sharma");
            c.setEmail("customer@beautyzone.com");
            c.setPhone("9000000002");
            c.setAddress("14 Rose Garden Road");
            c.setPassword(encoder.encode("Customer@123"));
            c.getRoles().add(customerRole);
            users.save(c);
        }

        if (services.count() == 0) {
            seedServices();
        }
        if (slots.count() == 0) {
            seedSlots();
        }
    }

    private void seedServices() {
        add("Bridal Makeup", "Bridal",
            "Your wedding-day look, designed around your outfit, skin tone and the way you want to be remembered. "
            + "Includes skin prep, long-wear airbrush finish, lashes, and a touch-up kit for the day.",
            "25000", 180, "bridal-makeup");
        add("Engagement Makeup", "Bridal",
            "A soft, camera-ready look for your engagement ceremony, with a luminous base and defined eyes "
            + "that photograph beautifully in daylight and under stage lights.",
            "12000", 120, "engagement-makeup");
        add("Reception Makeup", "Bridal",
            "An evening-glam finish for your reception: sculpted contour, rich colour and a flawless "
            + "base that lasts through the dance floor.",
            "15000", 150, "reception-makeup");
        add("HD Makeup", "Makeup",
            "High-definition makeup that stays smooth and natural in close-up photography and video. "
            + "Ideal for photoshoots, receptions and filmed events.",
            "9000", 90, "hd-makeup");
        add("Party Makeup", "Makeup",
            "Fresh, polished makeup for birthdays, cocktail evenings and family functions. "
            + "Choose a natural glow or full glam.",
            "4500", 60, "party-makeup");
        add("Hair Styling", "Hair",
            "Braids, buns, curls and half-up styles set to last. Includes a wash-free prep, "
            + "heat styling and finishing with accessories you bring.",
            "3000", 60, "hair-styling");
        add("Saree Draping", "Styling",
            "Pleats set neatly and pinned securely, in the drape that suits your saree and your occasion "
            + "- Nivi, Bengali, Gujarati, Maharashtrian and more.",
            "1500", 30, "saree-draping");
        add("Pre-Bridal Packages", "Packages",
            "A full pre-wedding care plan: deep-cleansing facial, body polish, manicure, pedicure, "
            + "hair spa and threading, done in one relaxed session.",
            "18000", 240, "pre-bridal-packages");
        add("Facial and Skin Care", "Skin Care",
            "A deep-cleansing facial matched to your skin type, with massage, a treatment mask and "
            + "SPF finish. Leaves skin clear, hydrated and glowing.",
            "2500", 75, "facial-skin-care");
        add("Mehendi Services", "Mehendi",
            "Fine-line bridal and festive mehendi, from delicate Arabic florals to full traditional "
            + "bridal hands and feet, using natural henna.",
            "5000", 120, "mehendi-services");
    }

    private void add(String name, String category, String description, String price, int minutes, String image) {
        ServiceItem s = new ServiceItem();
        s.setName(name);
        s.setCategory(category);
        s.setDescription(description);
        s.setPrice(new BigDecimal(price));
        s.setDurationMinutes(minutes);
        s.setImageUrl("/images/services/" + image + ".svg");
        s.setAvailable(true);
        services.save(s);
    }

    private void seedSlots() {
        LocalTime[] starts = {LocalTime.of(9, 0), LocalTime.of(11, 0), LocalTime.of(13, 0),
                LocalTime.of(15, 0), LocalTime.of(17, 0)};
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 21; i++) {
            for (LocalTime start : starts) {
                AppointmentSlot s = new AppointmentSlot();
                s.setSlotDate(today.plusDays(i));
                s.setStartTime(start);
                s.setEndTime(start.plusHours(2));
                slots.save(s);
            }
        }
    }
}
