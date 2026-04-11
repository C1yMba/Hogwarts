package ru.hogwarts.school.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.interfaces.StudentService;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.model.dto.StudentDto;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentsRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentsRepository studentsRepository;
    private final FacultyRepository facultyRepository;

    public StudentServiceImpl(StudentsRepository studentsRepository,
                              FacultyRepository facultyRepository) {
        this.studentsRepository = studentsRepository;
        this.facultyRepository = facultyRepository;
    }

    @Override
    public Student createNewStudent(StudentDto studentDto) {
        logger.info("Creating new student with name: {}", studentDto.getName());
        logger.debug("Student DTO: {}", studentDto);

        Faculty faculty = facultyRepository.findById(studentDto.getFacultyId())
                .orElseThrow(() -> {
                    logger.error("Faculty not found for id: {}", studentDto.getFacultyId());
                    return new IllegalArgumentException("Faculty not found");
                });

        Student newStudent = Student.builder()
                .name(studentDto.getName())
                .age(studentDto.getAge())
                .faculty(faculty)
                .build();

        Student saved = studentsRepository.save(newStudent);
        logger.info("Student created with id: {}", saved.getId());

        return saved;
    }

    @Override
    public Optional<Student> getExistentStudent(Long id) {
        logger.debug("Fetching student with id: {}", id);

        Optional<Student> student = studentsRepository.findById(id);

        if (student.isPresent()) {
            logger.info("Student found with id: {}", id);
        } else {
            logger.warn("Student not found with id: {}", id);
        }

        return student;
    }

    @Override
    public Optional<Faculty> getStudentFaculty(Long studentId) {
        logger.debug("Fetching faculty for student id: {}", studentId);

        Optional<Faculty> faculty = studentsRepository.findById(studentId)
                .map(Student::getFaculty);

        if (faculty.isPresent()) {
            logger.info("Faculty found for student id: {}", studentId);
        } else {
            logger.warn("Student not found when fetching faculty. studentId: {}", studentId);
        }

        return faculty;
    }

    @Override
    public Student updateExistentStudent(Long studentId, StudentDto studentDto) {
        logger.info("Updating student with id: {}", studentId);
        logger.debug("Update data: {}", studentDto);

        Student student = studentsRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student not found for update. id: {}", studentId);
                    return new EntityNotFoundException("Student not found");
                });

        if (studentDto.getName() != null) {
            logger.debug("Updating name to: {}", studentDto.getName());
            student.setName(studentDto.getName());
        }

        if (studentDto.getAge() != 0) {
            logger.debug("Updating age to: {}", studentDto.getAge());
            student.setAge(studentDto.getAge());
        }

        if (studentDto.getFacultyId() != null) {
            logger.debug("Updating faculty to id: {}", studentDto.getFacultyId());

            Faculty faculty = facultyRepository.findById(studentDto.getFacultyId())
                    .orElseThrow(() -> {
                        logger.error("Faculty not found for id: {}", studentDto.getFacultyId());
                        return new EntityNotFoundException("Faculty not found");
                    });

            student.setFaculty(faculty);
        }

        Student updated = studentsRepository.save(student);
        logger.info("Student updated with id: {}", studentId);

        return updated;
    }

    @Override
    public void deleteExistentStudent(Long id) {
        logger.info("Deleting student with id: {}", id);

        if (!studentsRepository.existsById(id)) {
            logger.warn("Student not found for deletion with id: {}", id);
        }

        studentsRepository.deleteById(id);
        logger.info("Student deleted with id: {}", id);
    }

    @Override
    public Collection<Student> findByAge(int age) {
        logger.debug("Finding students by age: {}", age);

        Collection<Student> result = studentsRepository.findByAge(age);
        logger.info("Found {} students with age: {}", result.size(), age);

        return result;
    }

    @Override
    public Long findStudentsQuantity() {
        logger.debug("Fetching total number of students");

        Long count = studentsRepository.findStudentsQuantity();
        logger.info("Total students count: {}", count);

        return count;
    }

    @Override
    public Double findStudentsAverageAge() {
        logger.debug("Calculating average age of students");

        Double avg = studentsRepository.findStudentsAverageAge();
        logger.info("Average age of students: {}", avg);

        return avg;
    }

    @Override
    public Double findStudentsAverageAgeUsingStream() {
        List<Student> allStudents = studentsRepository.findAll();
        return allStudents.stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0);
    }

    @Override
    public Collection<Student> findLastFiveStudents() {
        logger.debug("Fetching last 5 students");

        Collection<Student> result = studentsRepository.findLastFiveStudents();
        logger.info("Retrieved {} students (last 5)", result.size());

        return result;
    }

    @Override
    public Collection<String> findStudentNamesStartsWithA() {
        List<Student> allStudents = studentsRepository.findAll();

        return allStudents.stream()
                .map(Student::getName)
                .map(String::toUpperCase)
                .filter(name -> name.startsWith("A"))
                .sorted()
                .toList();
    }

    @Override
    public void findStudentNames() {
        List<String> studentNames = studentsRepository.findStudentNames();
        if(studentNames != null && studentNames.size() >= 6) {
            printStudentName(studentNames.get(0));
            printStudentName(studentNames.get(1));
            new Thread(() ->
            {
                logger.info("First thread start");
                printStudentName(studentNames.get(2));
                printStudentName(studentNames.get(3));
                logger.info("First thread end");
            }).start();
            new Thread(() ->
            {
                logger.info("Second thread start");
                printStudentName(studentNames.get(4));
                printStudentName(studentNames.get(5));
                logger.info("Second thread end");
            }).start();
        }
    }

    @Override
    public void findStudentNamesSync() {
        List<String> studentNames = studentsRepository.findStudentNames();
        if(studentNames != null && studentNames.size() >= 6) {
            printStudentNamesSync(studentNames.get(0));
            printStudentNamesSync(studentNames.get(1));
            new Thread(() ->
            {
                logger.info("First thread start");
                printStudentNamesSync(studentNames.get(2));
                printStudentNamesSync(studentNames.get(3));
                logger.info("First thread end");
            }).start();
            new Thread(() ->
            {
                logger.info("Second thread start");
                printStudentNamesSync(studentNames.get(4));
                printStudentNamesSync(studentNames.get(5));
                logger.info("Second thread end");
            }).start();
        }
    }


    @Override
    public Collection<Student> findByAgeBetweenValues(int minAge, int maxAge) {
        logger.debug("Finding students with age between {} and {}", minAge, maxAge);

        Collection<Student> result = studentsRepository.findByAgeBetween(minAge, maxAge);
        logger.info("Found {} students between ages {} and {}", result.size(), minAge, maxAge);

        return result;
    }

    private void printStudentName(String name){
        System.out.println("student name " + name);
    }

    private synchronized void printStudentNamesSync(String name){
        System.out.println("student name " + name);
    }
}
