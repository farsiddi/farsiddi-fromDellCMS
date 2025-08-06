package com.cms.proxy;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "admissionapp", url = "http://localhost:7777/admissionapp/admission")
public interface AdmissionProxy {

	@GetMapping("/viewFeedbackByCourseId/{courseId}")
	public ResponseEntity <List<Float>> viewFeedbackByCourseId(@PathVariable String courseId);
	
	@PostMapping("/feedback/{regNo}/{feedback}/{rating}")
	public ResponseEntity<?> addFeedback(@PathVariable long regNo, @PathVariable String feedback,
			@PathVariable float rating);

	@DeleteMapping("/deactivate/{courseId}")
	public ResponseEntity<?> deactivateAdmissions(@PathVariable String courseId);

	@PostMapping("/makePayment/{registrationId}/{fees}")
	public ResponseEntity<?> makePayment(@PathVariable String registrationId, @PathVariable int fees);

	@GetMapping("/viewAll")
	public ResponseEntity<?> viewAllAdmissions();

}
