package com.academic.erp.service;

import com.academic.erp.dto.CourseScheduleRequest;
import com.academic.erp.dto.CourseScheduleResponse;
import com.academic.erp.entity.Course;
import com.academic.erp.entity.CourseSchedule;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.CourseScheduleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseScheduleService {

    private final CourseRepository courseRepository;
    private final CourseScheduleRepository scheduleRepository;

    @Transactional
    public CourseScheduleResponse createSchedule(
            Long courseId,
            CourseScheduleRequest request) {

        Course course = getActiveCourse(courseId);

        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourse(course);
        schedule.setTime(request.time());
        schedule.setDay(request.day());
        schedule.setRoom(request.room());
        schedule.setBuilding(request.building());

        CourseSchedule saved = scheduleRepository.save(schedule);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CourseScheduleResponse> getSchedules(Long courseId) {

        getActiveCourse(courseId);

        return scheduleRepository.findByCourse_Id(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CourseScheduleResponse updateSchedule(
            Long courseId,
            Long scheduleId,
            CourseScheduleRequest request) {

        Course course = getActiveCourse(courseId);

        CourseSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Schedule not found: " + scheduleId));

        if (!schedule.getCourse().getId().equals(course.getId())) {
            throw new ResourceNotFoundException(
                    "Schedule does not belong to this course");
        }

        schedule.setTime(request.time());
        schedule.setDay(request.day());
        schedule.setRoom(request.room());
        schedule.setBuilding(request.building());

        return toResponse(scheduleRepository.save(schedule));
    }

    @Transactional
    public void deleteSchedule(Long courseId, Long scheduleId) {

        Course course = getActiveCourse(courseId);

        CourseSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Schedule not found: " + scheduleId));

        if (!schedule.getCourse().getId().equals(course.getId())) {
            throw new ResourceNotFoundException(
                    "Schedule does not belong to this course");
        }

        scheduleRepository.delete(schedule);
    }

    private Course getActiveCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found: " + courseId));
    }

    private CourseScheduleResponse toResponse(CourseSchedule schedule) {
        return new CourseScheduleResponse(
                schedule.getId(),
                schedule.getCourse().getId(),
                schedule.getTime(),
                schedule.getDay(),
                schedule.getRoom(),
                schedule.getBuilding()
        );
    }
}