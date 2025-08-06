package com.cms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.exception.CourseInvalidException;
import com.cms.model.Course;
import com.cms.proxy.AdmissionProxy;
import com.cms.proxy.AuthenticationAuthorizationProxy;
import com.cms.service.CourseServiceImpl;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/course")
public class CourseController {

	@Autowired
	private CourseServiceImpl courseService;

	@Autowired
	AdmissionProxy admissionProxy;

	@Autowired
	private AuthenticationAuthorizationProxy authProxy;
	
	
	@CrossOrigin(origins = "http://localhost:3000")
	@PostMapping("/saveCourse")
	public ResponseEntity<Course> saveCourse(@RequestBody Course course, @RequestHeader("Authorization") String token ) {

		
		try {
			if(authProxy.isValidToken(token)) {
				Course savedCourse = courseService.addCourse(course);
				return ResponseEntity.ok(savedCourse);
			}else {
				throw new Exception("Unautherized exception");
			}
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@PutMapping("/updateDuration/{courseId}/{duration}")
	public ResponseEntity<Course> updateDuration(@PathVariable String courseId, @PathVariable int duration, @RequestHeader("Authorization") String token) {
		try {
			if(authProxy.isValidToken(token)) {
			Course updatedCourse = courseService.updateCourse(courseId, duration);
			return ResponseEntity.ok(updatedCourse);
			}else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@GetMapping("/viewCourseByCourseId/{courseId}")
	public ResponseEntity<Course> viewCourseByCourseId(@PathVariable String courseId) {
		try {
			Course course = courseService.viewByCourseId(courseId);
			return ResponseEntity.ok(course);
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@GetMapping("/viewFeedback/{courseId}")
	public ResponseEntity<Float> viewFeedback(@PathVariable String courseId) {
		try {
			float feedbaccourse = courseService.findFeedbackRatingForCourseId(courseId);
			return ResponseEntity.ok(feedbaccourse);
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@PutMapping("/calculateAverageFeedback/{courseId}/{rating}")
	public ResponseEntity<Course> calculateAverageFeedback(@PathVariable String courseId, @PathVariable float rating) {
		try {
			Course course = courseService.calculateAverageFeedbackAndUpdate(courseId, rating);
			return ResponseEntity.ok(course);
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@DeleteMapping("/deactivate/{courseId}")
	public ResponseEntity<Void> deactivateCourse(@PathVariable String courseId) {
		try {
			boolean isCourseDeleted = courseService.deactivateCourse(courseId);
			if (isCourseDeleted) {
				// Perform intermicroservice communication with admission service to deactivate
				// the admission
				ResponseEntity<?> response = admissionProxy.deactivateAdmissions(courseId);
				if (response.getStatusCode() == HttpStatus.NO_CONTENT) {
					return ResponseEntity.noContent().build();
				}
			}
			return ResponseEntity.noContent().build();
		} catch (CourseInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@GetMapping("/viewAll")
	public ResponseEntity<List<Course>> viewAllCourses() {
		try {
			List<Course> courses = courseService.viewAll();
			return ResponseEntity.ok(courses);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

}
