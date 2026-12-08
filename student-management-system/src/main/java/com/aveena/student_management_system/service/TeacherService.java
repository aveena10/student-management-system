package com.aveena.student_management_system.service;

import com.aveena.student_management_system.entity.Teacher;
import com.aveena.student_management_system.exception.TeacherNotFoundException;
import com.aveena.student_management_system.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    @Transactional
    public Teacher createTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @Transactional(readOnly = true)
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Teacher getTeacherById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));
    }

    @Transactional
    public Teacher updateTeacher(Long id, Teacher updatedTeacher) {
        Teacher existingTeacher = getTeacherById(id);

        existingTeacher.setFirstName(updatedTeacher.getFirstName());
        existingTeacher.setLastName(updatedTeacher.getLastName());
        existingTeacher.setEmail(updatedTeacher.getEmail());
        existingTeacher.setPhone(updatedTeacher.getPhone());
        existingTeacher.setDepartment(updatedTeacher.getDepartment());
        existingTeacher.setQualification(updatedTeacher.getQualification());
        existingTeacher.setJoiningDate(updatedTeacher.getJoiningDate());

        return teacherRepository.save(existingTeacher);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher existingTeacher = getTeacherById(id);
        teacherRepository.delete(existingTeacher);
    }

    @Transactional(readOnly = true)
    public List<Teacher> searchTeachers(String keyword) {
        return teacherRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(keyword, keyword);
    }
}