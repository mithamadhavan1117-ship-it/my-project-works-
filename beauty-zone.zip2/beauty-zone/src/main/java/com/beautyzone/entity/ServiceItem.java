package com.beautyzone.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "services")
public class ServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Service name is required")
    @Size(max = 120, message = "Name can be at most 120 characters")
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank(message = "Category is required")
    @Size(max = 60, message = "Category can be at most 60 characters")
    @Column(nullable = false, length = 60)
    private String category;

    @NotBlank(message = "Description is required")
    @Size(max = 1500, message = "Description can be at most 1500 characters")
    @Column(nullable = false, length = 1500)
    private String description;

    @Column(length = 300)
    private String imageUrl;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Duration is required")
    @Min(value = 10, message = "Duration must be at least 10 minutes")
    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false)
    private boolean available = true;

    public String getDurationLabel() {
        if (durationMinutes == null) return "";
        int h = durationMinutes / 60, m = durationMinutes % 60;
        if (h == 0) return m + " min";
        return m == 0 ? h + " hr" : h + " hr " + m + " min";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
