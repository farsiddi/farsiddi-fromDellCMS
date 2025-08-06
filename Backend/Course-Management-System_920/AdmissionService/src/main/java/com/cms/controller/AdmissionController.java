package com.cms.controller;

import java.net.URI;
import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.cms.exception.AdmissionInvalidException;
import com.cms.model.Admission;
import com.cms.model.Associate;
import com.cms.model.Course;
import com.cms.proxy.CourseProxy;
import com.cms.service.AdmissionServiceImpl;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/admission")
public class AdmissionController {

	private static final String HTTP_LOCALHOST_7777_ASSOCIATEAPP_ASSOCIATE_VIEW_BY_ASSOCIATE_ID_ASSOCIATE_ID = "http://localhost:7777/associateapp/associate/viewByAssociateId/{associateId}";

	@Autowired
	CourseProxy courseProxy;

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	RabbitTemplate rabbitTemplate;

	@Autowired
	AdmissionServiceImpl admissionService;

	@PostMapping("/register/{associateId}/{courseId}")
	public ResponseEntity<?> registerAssociateForCourse(@PathVariable String associateId, @PathVariable String courseId,
			@RequestBody Admission admission) throws AdmissionInvalidException {

		ResponseEntity<Associate> response = restTemplate.getForEntity(
				"http://localhost:7777/associateapp/associate/viewByAssociateId/{associateId}", Associate.class,
				associateId);

		ResponseEntity<Course> courseResponse = courseProxy.viewCourseByCourseId(courseId);
		admission.setCourseId(courseId);
		admission.setAssociateId(associateId);
		try {
			if (response.getStatusCode() == HttpStatus.OK && courseResponse.getStatusCode() == HttpStatus.OK) {
				Admission result = admissionService.registerAssociateForCourse(admission);
				
				// Publish the admission object to the RabbitMQ queue
			//	rabbitTemplate.convertAndSend(admission);

				return new ResponseEntity<>(result, HttpStatus.OK);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("AdmissionId already exists");
			}
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Admission Already Exists");
		}

	}

	@PutMapping("/calculateFees/{associateId}")
	public ResponseEntity<Integer> calculateFees(@PathVariable String associateId) {
		try {
			int fees = admissionService.calculateFees(associateId);
			return ResponseEntity.ok(fees);
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@PostMapping("/feedback/{regNo}/{feedback}/{feedbackRating}")
	public ResponseEntity<?> addFeedback(@PathVariable long regNo,
			@PathVariable String feedback, @PathVariable float feedbackRating) {

		try {
			Admission admissionRes = admissionService.addFeedback(regNo, feedback, feedbackRating);
			return ResponseEntity.ok(admissionRes);
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

	}

	@GetMapping("/highestFee/{associateId}")
	public ResponseEntity<?> getHighestFeeCourse(@PathVariable String associateId) {
		try {
			List<String> highestFeeCourse = admissionService.highestFeeForTheRegisteredCourse(associateId);
			if (highestFeeCourse != null) {
				return ResponseEntity.ok(highestFeeCourse);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@GetMapping("/viewFeedbackByCourseId/{courseId}")
	public ResponseEntity<List<String>> viewFeedbackByCourseId(@PathVariable String courseId) {
		try {
			List<String> feedbackList = admissionService.viewFeedbackByCourseId(courseId);
			return ResponseEntity.ok(feedbackList);
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

	@DeleteMapping("/deactivate/{courseId}")
	public ResponseEntity<?> deactivateAdmissions(@PathVariable String courseId) {
		try {
			boolean isDeactivateAdmission = admissionService.deactivateAdmission(courseId);
			if (isDeactivateAdmission) {
				return ResponseEntity.noContent().build();
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
	}

	@PostMapping("/makePayment/{registrationId}")
	public ResponseEntity<Void> makePayment(@PathVariable int registrationId) {
		try {
			Payment payment = admissionService.makePayment(registrationId);
			String redirectUrl = null;
			//if (true) {
				//return ResponseEntity.ok().build();
				
				for(Links link:payment.getLinks()) {
					if(link.getRel().equals("approval_url")) {
						
						 redirectUrl = UriComponentsBuilder.fromUriString(link.getHref())
		                        .build()
		                        .toUriString();
					}
				}
			return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(redirectUrl)).build();

				/*
				 * } else { return
				 * ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
				 */
		} catch (AdmissionInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
		}

	}

	@GetMapping("/viewAll")
	public ResponseEntity<?> viewAllAdmissions() {

		try {
			List<Admission> admissions = admissionService.viewAll();
			return ResponseEntity.ok(admissions);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
	}

}
