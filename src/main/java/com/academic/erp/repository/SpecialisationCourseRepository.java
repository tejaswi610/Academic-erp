package com.academic.erp.repository;

import com.academic.erp.entity.SpecialisationCourse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialisationCourseRepository
        extends JpaRepository<SpecialisationCourse, Long> {

    List<SpecialisationCourse> findBySpecialisation_Id(Long specialisationId);

    List<SpecialisationCourse> findByCourse_Id(Long courseId);

    void deleteByCourse_Id(Long courseId);

    void deleteBySpecialisation_Id(Long specialisationId);

    boolean existsBySpecialisation_IdAndCourse_Id(
            Long specialisationId, Long courseId);
}