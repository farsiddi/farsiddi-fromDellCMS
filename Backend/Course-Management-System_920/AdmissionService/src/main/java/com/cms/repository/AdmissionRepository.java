package com.cms.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.cms.model.Admission;

@Component
@Repository
public interface AdmissionRepository extends MongoRepository<Admission, Long> {

    List<Admission> findByAssociateId(String associateId);

	List<Admission> findByCourseId(String courseId);

	List<Admission> findByAssociateIdAndCourseId(String associateId, String courseId);

	Admission findByRegistrationId(Long registrationId);

	Admission findByRegistrationId(int registartionId);




    




}
