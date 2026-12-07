
package com.academic.erp.repository;

import com.academic.erp.entity.CoursePrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoursePrerequisiteRepository
        extends JpaRepository<CoursePrerequisite, Long> {

    List<CoursePrerequisite> findByCourse_Id(Long courseId);

    List<CoursePrerequisite> findByPrerequisite_Id(Long prerequisiteId);

    void deleteByCourse_Id(Long courseId);

    void deleteByPrerequisite_Id(Long prerequisiteId);
}
