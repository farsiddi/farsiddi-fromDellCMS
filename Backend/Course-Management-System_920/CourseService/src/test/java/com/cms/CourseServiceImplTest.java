package com.cms;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import com.cms.exception.CourseInvalidException;
import com.cms.model.Course;
import com.cms.repository.CourseRepository;
import com.cms.service.CourseServiceImpl;
import java.util.Optional;

//Write Unit Tests for the methods in the CourseServiceImpl

public class CourseServiceImplTest {

	@Mock
	private CourseRepository courseRepository;

	@InjectMocks
	private CourseServiceImpl courseService;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

//check whether the addCourse persists the course object in the database	
	@Test
	public void test127AddCourse() {
		// Create a mock Course object
		Course course = new Course();
		course.setCourseId("1");
		course.setCourseName("English");

		// Mock the courseRepository.save() method to return the course
		Mockito.when(courseRepository.save(Mockito.any(Course.class))).thenReturn(course);

		try {
			// Call the addCourse method
			Course result = courseService.addCourse(course);

			// Verify that the courseRepository.save() method was called
			Mockito.verify(courseRepository).save(course);

			// Assert that the returned course is the same as the mock
			assertEquals(course, result);
		} catch (CourseInvalidException e) {
			fail("Should not throw an exception");
		}
	}

//check whether viewByCourseId returns the course for the given courseId	
	public void test128ViewByCourseId() {

	}

//check whether the findFeedbackRatingForCourseId	returns the feedback rating for the given courseId
	public void test129FindFeedbackRatingForCourseId() {

	}

	// check whether updateCourse updates the fees for the given courseId in the
	// database
	public void test130UpdateCourse() {

	}

//check whether the calculateAverageFeedbackAndUpdate calculates the average feedback rating with the given rating and existing rating in the database for the given courseId and updates in the database	
	public void test131CalculateAverageFeedbackAndUpdate() {

	}

//check whether the deactivateCourse removes the course of the given courseId in the database	
	public void test132DeactivateCourse() {

	}

//check whether viewByCourseId throws CourseInvalidException when an invalid courseid is passed	
	public void test133ViewByCourseIdForInvalidId() {

	}

	// check whether updateCourse throws CourseInvalidException for invalid course
	// id
	public void test135updateCourseInvalidId() {

	}

	// check whether calculateAverageFeedbackAndUpdate throws
	// CourseInvalidExcception for invalid course id
	public void test136calculateAverageFeedbackAndUpdateForInvalidId() {

	}

	// check whether findFeedbackRating throws CourseInvalidExcception for invalid
	// course id
	public void test137findFeedbackRatingForCourseIdForInvalidId() {

	}

	// check whether deactivateCourse throws CourseInvalidExcception for invalid
	// course id
	public void test138deactivateCourseForInvalidId() {

	}

}
