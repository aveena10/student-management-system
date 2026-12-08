package com.aveena.student_management_system.service;

import com.aveena.student_management_system.entity.Subject;
import com.aveena.student_management_system.entity.Teacher;
import com.aveena.student_management_system.exception.SubjectNotFoundException;
import com.aveena.student_management_system.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final TeacherService teacherService;

    public SubjectService(SubjectRepository subjectRepository, TeacherService teacherService) {
        this.subjectRepository = subjectRepository;
        this.teacherService = teacherService;
    }

    @Transactional
    public Subject createSubject(Subject subject) {
        subject.setTeacher(findTeacher(subject));
        return subjectRepository.save(subject);
    }

    @Transactional(readOnly = true)
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException(id));
    }

    @Transactional
    public Subject updateSubject(Long id, Subject updatedSubject) {
        Subject existingSubject = getSubjectById(id);

        existingSubject.setName(updatedSubject.getName());
        existingSubject.setCode(updatedSubject.getCode());
        existingSubject.setCredits(updatedSubject.getCredits());
        existingSubject.setDepartment(updatedSubject.getDepartment());
        existingSubject.setTeacher(findTeacher(updatedSubject));

        return subjectRepository.save(existingSubject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject existingSubject = getSubjectById(id);
        subjectRepository.delete(existingSubject);
    }

    @Transactional(readOnly = true)
    public List<Subject> searchSubjects(String keyword) {
        return subjectRepository
                .findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword);
    }

    @Transactional(readOnly = true)
    public List<Subject> getSubjectsByTeacher(Long teacherId) {
        teacherService.getTeacherById(teacherId); // gives a clean 404 if the teacher doesn't exist
        return subjectRepository.findByTeacherId(teacherId);
    }

    // The request only carries "teacher": {"id": 1}. We load the real teacher from the
    // database, which also gives a clean 404 if that teacher doesn't exist.
    private Teacher findTeacher(Subject subject) {
        if (subject.getTeacher() == null || subject.getTeacher().getId() == null) {
            throw new IllegalArgumentException("Teacher id is required");
        }
        return teacherService.getTeacherById(subject.getTeacher().getId());
    }
}