package com.smartcity;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class IssueApiTest{
	@Autowired MockMvc mvc;
	
	private ResultActions report(String title) throws Exception{
		return mvc.perform(post("/api/issues")
				.with(httpBasic("citizen", "citizen123"))
				.contentType(MediaType.APPLICATION_JSON)
				
				.content("{\"title\" : \"" + title
						+"\",\"location\": \"Sector 4\", \"category\" : \"ELECTRICITY\"}"));
		
	}
	
	private ResultActions resolve(int id, String user, String pw) throws Exception{
		return mvc.perform(patch("/api/issues/" + id)
				.with(httpBasic(user,pw))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"status\": \"RESOLVED\"}"));
	}
	
	@Test
	void anonymousUserIsRejected() throws Exception{
		mvc.perform(get("/api/issues")).andExpect(status().isUnauthorized());
		
	}
	
	@Test
	void blankTitleIsRejected() throws Exception{
		report("").andExpect(status().isBadRequest());
	}
	
	@Test
	void onlyTheMatchingOfficerCanResolve() throws Exception{
		String body= report("Streetlight broken")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("OPEN"))
				.andReturn().getResponse().getContentAsString();
		int id= JsonPath.read(body,"$.id");
		
		resolve(id,"citizen","citizen123").andExpect(status().isForbidden());
		resolve(id,"garbage","officer123").andExpect(status().isForbidden());
		resolve(id,"electric","officer123").andExpect(jsonPath("$.status").value("RESOLVED"));
						
		
				
	}
	
	
}
