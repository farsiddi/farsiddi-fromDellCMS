package com.cms.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cms.config.RabbitMQConfig;
import com.cms.exception.AdmissionInvalidException;
import com.cms.model.Admission;
import com.cms.model.Course;
import com.cms.payment.PaypalService;
import com.cms.proxy.CourseProxy;
import com.cms.repository.AdmissionRepository;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import lombok.extern.slf4j.Slf4j;
import  org.springframework.amqp.core.Message;

@Slf4j
@Service
@Transactional
public class AdmissionServiceImpl implements IAdmissionService {
	
	public static final String SUCCESS_URL = "http://localhost:3000/admission/register";
	public static final String CANCEL_URL = "http://localhost:3000/admission/viewAll";
	private static final String INTENT = "sale";
	private static final String METHOD = "paypal";


	@Autowired
	CourseProxy courseProxy;

	@Autowired
	SequenceGeneratorService sequenceGeneratorService;

	@Autowired
	AdmissionRepository admissionRepository;
	
	@Autowired
	PaypalService paypalService;
	
	//@Autowired
	//RabbitMQConfig rabbitMQConfig;

	//@Autowired
   // private RabbitTemplate template;
	@Override
	public Admission registerAssociateForCourse(Admission admission) throws AdmissionInvalidException {

		List<Admission> existingAdmissions = admissionRepository
				.findByAssociateIdAndCourseId(admission.getAssociateId(), admission.getCourseId());
		if (!existingAdmissions.isEmpty()) {
			throw new AdmissionInvalidException("AdmissionId already exists");
		}

		else {
			Admission admissionObj = new Admission();
			sequenceGeneratorService.setRegistrationId(admissionObj);
			admissionObj.setAssociateId(admission.getAssociateId());
			admissionObj.setCourseId(admission.getCourseId());
			String feedbackrate = "";
			admissionObj.setFeedback(feedbackrate);

			ResponseEntity<Course> responseEntity = courseProxy.viewCourseByCourseId(admission.getCourseId());
			Course course = responseEntity.getBody();
			// Continue with the registration process

			if (course != null) {
				int fees = course.getFees(); // Assuming 'fees' is a property in the Course model
				admissionObj.setFees(fees);
			}

			Admission savedAdmission = new Admission();
			try {
				savedAdmission = admissionRepository.save(admissionObj);
			} catch (Exception e) {

				throw new AdmissionInvalidException("AdmissionId already exists");
			}			
			return savedAdmission;
		}
	}

	@Override
	public int calculateFees(String associateId) throws AdmissionInvalidException {

		List<Admission> admissions = admissionRepository.findByAssociateId(associateId);
		if (admissions.isEmpty()) {
			throw new AdmissionInvalidException("AssociateId does not exist");
		}

		int totalFees = 0;
		for (Admission admission : admissions) {
			totalFees += admission.getFees();
		}

		return totalFees;

	}

	@Override
	public Admission addFeedback(Long registrationId, String feedback, float feedbackRating)
			throws AdmissionInvalidException {

		Admission admissions = admissionRepository.findByRegistrationId(registrationId);
		try {
			String courseId = admissions.getCourseId();
			admissions.setFeedback(feedback);
			admissionRepository.save(admissions);

			ResponseEntity<Course> responseEntity = courseProxy.calculateAverageFeedback(courseId, feedbackRating);
			Course course = responseEntity.getBody();
			course.getRating();
		} catch (Exception e) {
			throw new AdmissionInvalidException("Invalid Registration Id");
		}

		return admissions;
	}

	@Override
	public List<String> highestFeeForTheRegisteredCourse(String associateId) throws AdmissionInvalidException {

		List<Admission> admissions = admissionRepository.findByAssociateId(associateId);
		try {
			if (admissions.isEmpty()) {
				throw new AdmissionInvalidException("AssociateId does not exist");
			} else {
				int maxFee = admissions.stream().mapToInt(Admission::getFees).max().orElse(0);

				List<String> coursesWithMaxFee = admissions.stream().filter(admission -> admission.getFees() == maxFee)
						.map(Admission::getCourseId).collect(Collectors.toList());

				return coursesWithMaxFee;
			}
		} catch (AdmissionInvalidException e) {
			throw new AdmissionInvalidException("AssociateId does not exist");
		}

	}

	@Override
	public List<String> viewFeedbackByCourseId(String courseId) throws AdmissionInvalidException {
		List<Admission> admissions = admissionRepository.findByCourseId(courseId);
		if (admissions.isEmpty()) {
			throw new AdmissionInvalidException("Invalid Course Id");
		}

		List<String> feedbackList = admissions.stream().map(Admission::getFeedback)
				.filter(feedback -> feedback != null && !feedback.isEmpty()).collect(Collectors.toList());

		return feedbackList;

	}

	@Override
	public boolean deactivateAdmission(String courseId) throws AdmissionInvalidException {
		boolean isDeactivateAdmission = false;

		List<Admission> admission = admissionRepository.findByCourseId(courseId);
		try {
			if (!admission.isEmpty()) {
				admissionRepository.deleteAll(admission);
				isDeactivateAdmission = true;
			} else {
				isDeactivateAdmission = false;
				throw new AdmissionInvalidException("CourseId does not exists");
			}
			return isDeactivateAdmission;
		} catch (AdmissionInvalidException e) {
			throw new AdmissionInvalidException("CourseId does not exists");
		}

	}

	@Override
	public Payment makePayment(int registartionId) throws AdmissionInvalidException {
		// get Registration detail
		// get payment url
		Payment payment = null;
		try {
			Admission admissions = admissionRepository.findByRegistrationId(Long.valueOf(registartionId));
			
			 payment = paypalService.createPayment(Double.valueOf(admissions.getFees()), "USD", METHOD, INTENT,"Desc", CANCEL_URL, SUCCESS_URL);
			//Payment paymentExc = paypalService.executePayment(payment.getId(), "");
		} catch (PayPalRESTException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return payment;
	}

	@Override
	public List<Admission> viewAll() {
		List<Admission> admissionList = new ArrayList<>();
		admissionList = admissionRepository.findAll();
		return admissionList;
	}

}
