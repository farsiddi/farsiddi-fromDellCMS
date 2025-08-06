package com.cms.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.cms.model.Course;


@Component
@Repository
public interface CourseRepository extends MongoRepository<Course, String> {
	
	
}
