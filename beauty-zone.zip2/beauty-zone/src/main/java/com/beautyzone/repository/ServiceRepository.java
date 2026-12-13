package com.beautyzone.repository;

import com.beautyzone.entity.ServiceItem;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByAvailableTrueOrderByNameAsc();

    List<ServiceItem> findTop6ByAvailableTrueOrderByIdAsc();

    @Query("select s from ServiceItem s where "
            + "(lower(s.name) like lower(concat('%', :q, '%')) "
            + "or lower(s.description) like lower(concat('%', :q, '%')) "
            + "or lower(s.category) like lower(concat('%', :q, '%'))) "
            + "and (:category = '' or s.category = :category) "
            + "and s.price <= :maxPrice "
            + "and (:onlyAvailable = false or s.available = true) order by s.id")
    List<ServiceItem> search(@Param("q") String q,
                             @Param("category") String category,
                             @Param("maxPrice") BigDecimal maxPrice,
                             @Param("onlyAvailable") boolean onlyAvailable);

    @Query("select distinct s.category from ServiceItem s order by s.category")
    List<String> findCategories();
}
