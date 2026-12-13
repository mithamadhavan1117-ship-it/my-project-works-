package com.beautyzone.service;

import com.beautyzone.entity.ServiceItem;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.BookingRepository;
import com.beautyzone.repository.ServiceRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ServiceCatalogService {

    private static final BigDecimal NO_LIMIT = new BigDecimal("100000000");

    private final ServiceRepository services;
    private final BookingRepository bookings;
    private final FileStorageService files;

    public ServiceCatalogService(ServiceRepository services, BookingRepository bookings, FileStorageService files) {
        this.services = services;
        this.bookings = bookings;
        this.files = files;
    }

    @Transactional(readOnly = true)
    public List<ServiceItem> search(String q, String category, BigDecimal maxPrice, boolean onlyAvailable) {
        return services.search(q == null ? "" : q.trim(),
                category == null ? "" : category.trim(),
                maxPrice == null ? NO_LIMIT : maxPrice,
                onlyAvailable);
    }

    @Transactional(readOnly = true)
    public List<ServiceItem> featured() { return services.findTop6ByAvailableTrueOrderByIdAsc(); }

    @Transactional(readOnly = true)
    public List<ServiceItem> findAvailable() { return services.findByAvailableTrueOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public List<ServiceItem> findAll() { return services.findAll(); }

    @Transactional(readOnly = true)
    public List<String> categories() { return services.findCategories(); }

    @Transactional(readOnly = true)
    public long count() { return services.count(); }

    @Transactional(readOnly = true)
    public ServiceItem get(Long id) {
        return services.findById(id).orElseThrow(() -> new BusinessException("That service could not be found."));
    }

    @Transactional
    public ServiceItem save(ServiceItem form, MultipartFile image) {
        String uploaded = files.store(image);
        if (uploaded != null) {
            form.setImageUrl(uploaded);
        }
        if (form.getImageUrl() == null || form.getImageUrl().isBlank()) {
            form.setImageUrl("/images/hero-bride.svg");
        }
        return services.save(form);
    }

    @Transactional
    public ServiceItem toggleAvailability(Long id) {
        ServiceItem s = get(id);
        s.setAvailable(!s.isAvailable());
        return s;
    }

    @Transactional
    public void delete(Long id) {
        ServiceItem s = get(id);
        if (bookings.existsByService(s)) {
            throw new BusinessException("\"" + s.getName() + "\" already has bookings, so it can't be deleted. "
                    + "Mark it unavailable instead to hide it from customers.");
        }
        services.delete(s);
    }
}
