package com.cms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cms.exception.CourseInvalidException;
import com.cms.model.Course;
import com.cms.proxy.AdmissionProxy;
import com.cms.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class CourseServiceImpl implements ICourseService {

	@Autowired
	AdmissionProxy admissionProxy;

	@Autowired
	SequenceGeneratorService sequenceGeneratorService;

	@Autowired
	private CourseRepository courseRepository;

	@Override
	public Course addCourse(Course cObj) throws CourseInvalidException {
		String courseId = sequenceGeneratorService.generateSequence();
		cObj.setCourseId(courseId);
		cObj.setRating(0);

		
		Course course = new Course();
		try {
			course = courseRepository.save(cObj);
		} catch (Exception e) {
			throw new CourseInvalidException("CourseId already exists");
		}

		return course;
	}

	@Override
	public Course updateCourse(String courseId, Integer duration) throws CourseInvalidException {

		Course course = courseRepository.findById(courseId).orElse(null);
		if (courseId == null) {
			throw new CourseInvalidException("CourseId does not exists");
		} else {
			course.setDuration(duration);
			courseRepository.save(course);
			return course;
		}

	}

	@Override
	public Course viewByCourseId(String courseId) throws CourseInvalidException {
		Course course = courseRepository.findById(courseId).orElse(null);
		if (course == null) {
			throw new CourseInvalidException("CourseId does not exists");
		} else {
			return course;
		}
	}

	@Override
	public Course calculateAverageFeedbackAndUpdate(String courseId, float rating) throws CourseInvalidException {

		Optional<Course> optionalCourse = courseRepository.findById(courseId);
		if (optionalCourse.isPresent()) {
			Course course = optionalCourse.get();
			float existingRating = course.getRating();
			float averageFeedback = (existingRating + rating) / 2;
			course.setRating(averageFeedback);
			courseRepository.save(course);
			return course;

		} else {
			throw new CourseInvalidException("CourseId does not exists");
		}

	}

	public float findFeedbackRatingForCourseId(String courseId) throws CourseInvalidException {

		Course course = courseRepository.findById(courseId).orElse(null);
		if (course == null) {
			throw new CourseInvalidException("CourseId does not exists");
		} else {
			float rating = course.getRating();
			return rating;
		}

	}

	@Override
	public boolean deactivateCourse(String courseId) throws CourseInvalidException {
		boolean isCourseDeleted = true;

		if (courseRepository.existsById(courseId)) {
			courseRepository.deleteById(courseId);
		} else {
			isCourseDeleted = false;
			throw new CourseInvalidException("CourseId does not exists");
		}
		return isCourseDeleted;

	}

	@Override
	public List<Course> viewAll() {

		List<Course> coursesList = new ArrayList<>();
		coursesList = courseRepository.findAll();
		return coursesList;
	}

}
