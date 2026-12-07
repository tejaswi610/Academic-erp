package com.academic.erp.repository;

import com.academic.erp.entity.CourseDomain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseDomainRepository
        extends JpaRepository<CourseDomain, Long> {

    List<CourseDomain> findByCourse_Id(Long courseId);

    List<CourseDomain> findByDomain_Id(Long domainId);

    void deleteByCourse_Id(Long courseId);

    void deleteByDomain_Id(Long domainId);

    boolean existsByCourse_IdAndDomain_Id(Long courseId, Long domainId);
}