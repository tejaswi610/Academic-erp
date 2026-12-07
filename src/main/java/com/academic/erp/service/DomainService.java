package com.academic.erp.service;

import com.academic.erp.dto.DomainRequest;
import com.academic.erp.entity.Course;
import com.academic.erp.entity.CourseDomain;
import com.academic.erp.entity.Domain;
import com.academic.erp.exception.DuplicateResourceException;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.CourseDomainRepository;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.DomainRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DomainService {

    private final DomainRepository domainRepository;
    private final CourseDomainRepository relationRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Domain create(DomainRequest request) {
        String name = request.name().trim();
        if (domainRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Domain already exists: " + name);
        }
        Domain domain = new Domain();
        domain.setName(name);
        domain.setDescription(request.description());

        return domainRepository.save(domain);
    }

    @Transactional
    public List<Long> assignDomains(Long courseId, List<Long> domainIds) {

        Course course = courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active course not found"));

        List<Long> uniqueIds = domainIds.stream().distinct().toList();

        for (Long domainId : uniqueIds) {
            if (!domainRepository.existsById(domainId)) {
                throw new ResourceNotFoundException(
                        "Domain not found: " + domainId);
            }
        }

        relationRepository.deleteByCourse_Id(courseId);

        for (Long domainId : uniqueIds) {
            Domain domain = domainRepository.findById(domainId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Domain not found"));

            CourseDomain relation = new CourseDomain();
            relation.setCourse(course);
            relation.setDomain(domain);

            relationRepository.save(relation);
        }

        return uniqueIds;
    }

    @Transactional(readOnly = true)
    public List<Long> getDomains(Long courseId) {

        courseRepository.findById(courseId)
                .filter(Course::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active course not found"));

        return relationRepository.findByCourse_Id(courseId)
                .stream()
                .map(relation -> relation.getDomain().getId())
                .toList();
    }

    @Transactional
    public void deleteDomain(Long id) {

        Domain domain = domainRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Domain not found"));

        relationRepository.deleteByDomain_Id(id);
        domainRepository.delete(domain);
    }
}