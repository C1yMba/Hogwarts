package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.interfaces.FacultyService;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.model.dto.FacultyDto;
import ru.hogwarts.school.repository.FacultyRepository;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class FacultyServiceImpl implements FacultyService {

    Logger logger = LoggerFactory.getLogger(FacultyServiceImpl.class);

    @Autowired
    private FacultyRepository facultyRepository;

    @Override
    public Faculty createFaculty(FacultyDto facultyDto) {
        logger.info("Creating new faculty with name: {}", facultyDto.getName());
        logger.debug("Faculty DTO: {}", facultyDto);

        Faculty newFaculty = Faculty.builder()
                .name(facultyDto.getName())
                .color(facultyDto.getColor())
                .build();

        Faculty saved = facultyRepository.save(newFaculty);
        logger.info("Faculty created with id: {}", saved.getId());

        return saved;
    }

    @Override
    public Optional<Faculty> getFaculty(Long id) {
        logger.debug("Fetching faculty with id: {}", id);

        Optional<Faculty> faculty = facultyRepository.findById(id);

        if (faculty.isPresent()) {
            logger.info("Faculty found with id: {}", id);
        } else {
            logger.warn("Faculty not found with id: {}", id);
        }

        return faculty;
    }

    @Override
    public Faculty updateFaculty(Long facultyId, FacultyDto facultyDto) {
        logger.info("Updating faculty with id: {}", facultyId);
        logger.debug("Update data: {}", facultyDto);

        Optional<Faculty> faculty = facultyRepository.findById(facultyId);

        if (faculty.isPresent()) {
            Faculty existingFaculty = faculty.get();

            if (facultyDto.getName() != null) {
                logger.debug("Updating name to: {}", facultyDto.getName());
                existingFaculty.setName(facultyDto.getName());
            }

            if (facultyDto.getColor() != null) {
                logger.debug("Updating color to: {}", facultyDto.getColor());
                existingFaculty.setColor(facultyDto.getColor());
            }

            Faculty updated = facultyRepository.save(existingFaculty);
            logger.info("Faculty updated with id: {}", facultyId);

            return updated;
        } else {
            logger.warn("Cannot update. Faculty not found with id: {}", facultyId);
            return null;
        }
    }

    @Override
    public void deleteFaculty(Long id) {
        logger.info("Deleting faculty with id: {}", id);

        if (!facultyRepository.existsById(id)) {
            logger.warn("Faculty not found for deletion with id: {}", id);
        }

        facultyRepository.deleteById(id);
        logger.info("Faculty deleted with id: {}", id);
    }

    @Override
    public Collection<Faculty> findByColor(String color) {
        logger.debug("Finding faculties by color: {}", color);

        Collection<Faculty> result = facultyRepository.findByColor(color);
        logger.info("Found {} faculties with color: {}", result.size(), color);

        return result;
    }

    @Override
    public Collection<Faculty> findByNameOrColorIgnoreCase(String value) {
        logger.debug("Searching faculties by name or color (ignore case): {}", value);

        Collection<Faculty> result = facultyRepository.findByNameOrColorIgnoreCase(value);
        logger.info("Found {} faculties for value: {}", result.size(), value);

        return result;
    }

    @Override
    public Optional<Collection<Student>> findStudentsByFacultyId(Long facultyId) {
        logger.debug("Fetching students for faculty id: {}", facultyId);

        Optional<Collection<Student>> students = facultyRepository.findById(facultyId)
                .map(Faculty::getStudents);

        if (students.isPresent()) {
            logger.info("Found {} students for faculty id: {}", students.get().size(), facultyId);
        } else {
            logger.warn("Faculty not found when fetching students. id: {}", facultyId);
        }

        return students;
    }

    @Override
    public Optional<String> getTheLongestFacultyName() {
        List<Faculty> allFaculties = facultyRepository.findAll();
        // can be used parallel but I think it is not necessary
        return allFaculties.stream()
                .map(Faculty::getName)
                .max(Comparator.comparingInt(String::length));
    }
}
