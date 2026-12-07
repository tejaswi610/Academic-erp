package com.academic.erp.repository;

import com.academic.erp.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseScheduleRepository
        extends JpaRepository<CourseSchedule, Long> {

    List<CourseSchedule> findByCourse_Id(Long courseId);
}