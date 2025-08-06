package com.cms;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.cms.controller.CourseController;
import com.cms.model.Course;
import com.cms.service.CourseServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;


//Write mockito tests for the endpoints in the CourseController
@RunWith(SpringRunner.class)
public class CourseControllerTest {
	
    private MockMvc mockMvc;

    @Mock
    private CourseServiceImpl courseService;

    @InjectMocks
    private CourseController courseController;
    
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(courseController).build();
    }

	
	//Test whether the endpoint /viewByCourseId/{courseId} is successful
	@Test
    public void test122RestApiCallForViewByCourseId() throws Exception {
		when(courseService.viewByCourseId(anyString())).thenReturn(new Course());

        mockMvc.perform(get("/course/viewByCourseId/{courseId}", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

	}
	
	// Test whether the end point /update/{courseId}/{fee} is successfull
	public void test123RestApiCallForUpdateCourse() {
		
	}
	
	//Test whether the endpoint /viewByCourseId/{courseId} is successfull
	public void test124RestApiCallForViewFeedbackRating() {

	}
	
    // Test whether the endpoint /calculateAverageFeedback/{courseId}/{rating} is successfull
	public void test125RestApiCallForCalculateAverageFeedback() {
		
	}
	
	//Test whether the endpoint /addCourse is successfull
	public void test126RestApiCallForAddCourse() {
		
	}
	
	//Test whether the endpoint /viewByCourseId/{courseId} is successful for invalid id
	public void test122RestApiCallForViewByCourseIdForInvalidId() {
		
	} 
	
	//Test whether the endpoint /viewByCourseId/{courseId} is successful for invalid token
	public void test122RestApiCallForViewByCourseIdForInvalidToken() {
		
	}
	
	// Test whether the end point /update/{courseId}/{fee} is successfull for invalid id
	public void test123RestApiCallForUpdateCourseForInvalidId() {
		
	}
	
	// Test whether the end point /update/{courseId}/{fee} is successfull for invalid token
	public void test123RestApiCallForUpdateCourseForInvalidToken() {
		
	}
	
	
	//Test whether the endpoint /viewByCourseId/{courseId} is successfull for invalid id
	public void test124RestApiCallForViewFeedbackRatingForInvalidId() {
		
	}
	
	//Test whether the endpoint /viewByCourseId/{courseId} is successfull for invalid token
	public void test124RestApiCallForViewFeedbackRatingForInvalidToken() {
		
	}
	
	// Test whether the endpoint /calculateAverageFeedback/{courseId}/{rating} is successfull for invalid id
	public void test125RestApiCallForCalculateAverageFeedbackForInvalidId() {
		
	}
	
	// Test whether the endpoint /calculateAverageFeedback/{courseId}/{rating} is successfull for invalid token
	public void test125RestApiCallForCalculateAverageFeedbackForInvalidToken() {
		
	}
	
	//Test whether the endpoint /addCourse is successfull for invalid token
	public void test126RestApiCallForAddCourseForInvalidToken() {
		
	}

}

