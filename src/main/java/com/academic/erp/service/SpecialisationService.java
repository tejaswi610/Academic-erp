package com.academic.erp.service;

import com.academic.erp.dto.SpecialisationRequest;
import com.academic.erp.entity.Course;
import com.academic.erp.entity.Specialisation;
import com.academic.erp.entity.SpecialisationCourse;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.SpecialisationCourseRepository;
import com.academic.erp.repository.SpecialisationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialisationService {

    private final SpecialisationRepository specialisationRepository;
    private final SpecialisationCourseRepository relationRepository;
    private final CourseRepository courseRepository;

    public Specialisation create(SpecialisationRequest request) {
        Specialisation specialisation = new Specialisation();
        specialisation.setName(request.name());
        specialisation.setDescription(request.description());

        return specialisationRepository.save(specialisation);
    }

    @Transactional
    public List<Long> assignCourses(Long specialisationId, List<Long> courseIds) {

        Specialisation specialisation =
                specialisationRepository.findById(specialisationId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Specialisation not found"));

        List<Long> uniqueIds = courseIds.stream().distinct().toList();

        for (Long courseId : uniqueIds) {
            Course course = courseRepository.findById(courseId)
                    .filter(Course::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Active course not found: " + courseId));
        }

        relationRepository.deleteBySpecialisation_Id(specialisationId);

        for (Long courseId : uniqueIds) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Course not found: " + courseId));

            SpecialisationCourse relation = new SpecialisationCourse();
            relation.setSpecialisation(specialisation);
            relation.setCourse(course);

            relationRepository.save(relation);
        }

        return uniqueIds;
    }

    public List<Long> getCourses(Long specialisationId) {
        if (!specialisationRepository.existsById(specialisationId)) {
            throw new ResourceNotFoundException("Specialisation not found");
        }

        return relationRepository.findBySpecialisation_Id(specialisationId)
                .stream()
                .map(relation -> relation.getCourse().getId())
                .toList();
    }

    @Transactional
    public void deleteSpecialisation(Long id) {
        Specialisation specialisation = specialisationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Specialisation not found"));

        relationRepository.deleteBySpecialisation_Id(id);
        specialisationRepository.delete(specialisation);
    }
}