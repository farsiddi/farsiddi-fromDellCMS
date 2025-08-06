package com.cms.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.cms.model.Course;

@FeignClient(name = "courseapp", url = "http://localhost:7777/course/")
public interface CourseProxy {

	@PostMapping("/saveCourse")
	public ResponseEntity<Course> saveCourse(@RequestBody Course course,@RequestHeader("Authorization") String token);

	@PutMapping("/updateDuration/{courseId}/{duration}")
	public ResponseEntity<Course> updateDuration(@PathVariable String courseId, @PathVariable int duration, @RequestHeader("Authorization") String token);

	@GetMapping("/viewCourseByCourseId/{courseId}")
	public ResponseEntity<Course> viewCourseByCourseId(@PathVariable String courseId);

	@GetMapping("/viewFeedback/{courseId}")
	public ResponseEntity<Float> viewFeedback(@PathVariable String courseId);
	
	@PutMapping("/calculateAverageFeedback/{courseId}/{rating}")
    public ResponseEntity<Course> calculateAverageFeedback(@PathVariable String courseId, @PathVariable float rating);
    
    @DeleteMapping("/deactivate/{courseId}")
    public ResponseEntity<Void> deactivateCourse(@PathVariable String courseId);
}
