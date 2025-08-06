package com.cms.controller;

//import javax.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.jwt.JwtUtility;
import com.cms.model.Course;
import com.cms.proxy.CourseProxy;

import feign.FeignException;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

	@Autowired
	CourseProxy courseProxy;

	@Autowired
	AuthController authController;
	
	@Autowired
	private JwtUtility jwtUtility;
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/api/admin/course/saveCourse")
	public ResponseEntity<Course> saveCourse(@RequestBody Course course, HttpServletRequest request) {
		ResponseEntity<Course> savedCourse;
		
		HttpHeaders header = new HttpHeaders();
		header.set("Authorization", request.getHeader("Authorization"));	
		String token = request.getHeader("Authorization");
		try {
			savedCourse = courseProxy.saveCourse(course, token);
		} catch (FeignException e) {
			savedCourse = ResponseEntity.ok(course);
		}
		
		return savedCourse;
		}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/updateDuration/{courseId}/{duration}")
	public ResponseEntity<Course> updateDuration(@PathVariable String courseId, @PathVariable int duration, HttpServletRequest request) {
		ResponseEntity<Course> updatedCourse = null;

		HttpHeaders header = new HttpHeaders();
		header.set("Authorization", request.getHeader("Authorization"));	
		String token = request.getHeader("Authorization");
		try {
			updatedCourse = courseProxy.updateDuration(courseId,duration, token);
		} catch (FeignException e) {
			//updatedCourse = ResponseEntity.ok(updatedCourse);
		}
		return updatedCourse;
	}
	
}