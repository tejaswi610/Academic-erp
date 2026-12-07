
package com.academic.erp.service;

import com.academic.erp.dto.CourseRequest;
import com.academic.erp.dto.CourseResponse;
import com.academic.erp.entity.Course;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.CoursePrerequisiteRepository;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.exception.DuplicateResourceException;
import com.academic.erp.repository.SpecialisationCourseRepository;
import com.academic.erp.repository.CourseDomainRepository;

import java.util.*;
import java.util.stream.Collectors;

import com.academic.erp.dto.PrerequisiteRequest;
import com.academic.erp.entity.CoursePrerequisite;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CoursePrerequisiteRepository prerequisiteRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final CourseDomainRepository courseDomainRepository;

    public CourseService(
            CourseRepository courseRepository,
            CoursePrerequisiteRepository prerequisiteRepository,
            SpecialisationCourseRepository specialisationCourseRepository,
            CourseDomainRepository courseDomainRepository) {

        this.courseRepository = courseRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.specialisationCourseRepository = specialisationCourseRepository;
        this.courseDomainRepository = courseDomainRepository;
    }

    // Convert entity into response DTO
    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getYear(),
                course.getTerm(),
                course.getFaculty(),
                course.getCredits(),
                course.getCapacity(),
                course.isActive()
        );
    }

    // CREATE COURSE
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {

        Optional<Course> existingCourse =
                courseRepository.findByCourseCode(request.courseCode());

        if (existingCourse.isPresent()) {

            Course course = existingCourse.get();

            if (course.isActive()) {
                throw new DuplicateResourceException(
                        "Course code already exists: " + request.courseCode()
                );
            }

            // Restore the previously deleted course.
            course.setActive(true);
            course.setName(request.name());
            course.setDescription(request.description());
            course.setYear(request.year());
            course.setTerm(request.term());
            course.setFaculty(request.faculty());
            course.setCredits(request.credits());
            course.setCapacity(request.capacity());

            return toResponse(course);
        }

        Course course = new Course();

        course.setCourseCode(request.courseCode());
        course.setName(request.name());
        course.setDescription(request.description());
        course.setYear(request.year());
        course.setTerm(request.term());
        course.setFaculty(request.faculty());
        course.setCredits(request.credits());
        course.setCapacity(request.capacity());
        course.setActive(true);

        Course savedCourse = courseRepository.save(course);

        return toResponse(savedCourse);
    }
    // GET ALL ACTIVE COURSES
    public List<CourseResponse> getAllCourses() {

        return courseRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET COURSE BY ID
    public CourseResponse getCourseById(Long id) {

        Course course = courseRepository.findById(id)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: " + id
                        )
                );

        return toResponse(course);
    }

    // UPDATE COURSE
    @Transactional
    public CourseResponse updateCourse(
            Long id,
            CourseRequest request) {

        Course course = courseRepository.findById(id)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: " + id
                        )
                );

        if (courseRepository.existsByCourseCodeAndIdNot(
                request.courseCode(), id)) {

            throw new DuplicateResourceException(
                    "Another course already uses this course code"
            );
        }

        course.setCourseCode(request.courseCode());
        course.setName(request.name());
        course.setDescription(request.description());
        course.setYear(request.year());
        course.setTerm(request.term());
        course.setFaculty(request.faculty());
        course.setCredits(request.credits());
        course.setCapacity(request.capacity());

        return toResponse(courseRepository.save(course));
    }

    // DELETE COURSE (SOFT DELETE)
    @Transactional
    public void deleteCourse(Long id) {

        Course course = courseRepository.findById(id)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: " + id
                        )
                );

        // Remove links where this course is either side
        prerequisiteRepository.deleteByCourse_Id(id);
        prerequisiteRepository.deleteByPrerequisite_Id(id);
        specialisationCourseRepository.deleteByCourse_Id(id);
        courseDomainRepository.deleteByCourse_Id(id);

        // Keep course record for historical references
        course.setActive(false);

        courseRepository.save(course);
    }
    @Transactional
    public List<Long> updatePrerequisites(Long courseId, PrerequisiteRequest request) {

        Course course = courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found: " + courseId));
        if (request.prerequisiteIds().contains(null)) {
            throw new IllegalArgumentException("Prerequisite ids must not contain null values");
        }
        List<Long> prerequisiteIds = request.prerequisiteIds()
                .stream()

                .distinct()
                .toList();

        for (Long prerequisiteId : prerequisiteIds) {

            if (courseId.equals(prerequisiteId)) {
                throw new IllegalArgumentException(
                        "A course cannot be its own prerequisite");
            }

            Course prerequisite = courseRepository.findById(prerequisiteId)
                    .filter(Course::isActive)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Prerequisite course not found: " + prerequisiteId));

            if (dependsOn(prerequisiteId, courseId, new HashSet<>())) {
                throw new IllegalArgumentException(
                        "This prerequisite would create a circular dependency");
            }
        }

        // Remove the course's old prerequisite relationships.
        prerequisiteRepository.deleteByCourse_Id(courseId);

        // Add the new prerequisite relationships.
        for (Long prerequisiteId : prerequisiteIds) {
            Course prerequisite = courseRepository.findById(prerequisiteId)
                    .filter(Course::isActive)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Prerequisite course not found: " + prerequisiteId));

            CoursePrerequisite relation = new CoursePrerequisite();
            relation.setCourse(course);
            relation.setPrerequisite(prerequisite);

            prerequisiteRepository.save(relation);
        }

        return prerequisiteIds;
    }

    public List<Long> getPrerequisites(Long courseId) {

        courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found: " + courseId));

        return prerequisiteRepository.findByCourse_Id(courseId)
                .stream()
                .map(relation -> relation.getPrerequisite().getId())
                .toList();
    }

    private boolean dependsOn(Long courseId, Long targetId, Set<Long> visited) {

        if (courseId.equals(targetId)) {
            return true;
        }

        if (!visited.add(courseId)) {
            return false;
        }


        List<CoursePrerequisite> prerequisites =
                prerequisiteRepository.findByCourse_Id(courseId);

        for (CoursePrerequisite relation : prerequisites) {
            if (dependsOn(
                    relation.getPrerequisite().getId(),
                    targetId,
                    visited
            )) {
                return true;
            }
        }

        return false;
    }
    @Transactional(readOnly = true)
    public List<String> getDependentCourseCodes(Long courseId) {
        courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        return prerequisiteRepository.findByPrerequisite_Id(courseId).stream()
                .map(CoursePrerequisite::getCourse)
                .filter(Course::isActive)
                .map(Course::getCourseCode)
                .sorted()
                .toList();
    }

    private String normaliseCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
