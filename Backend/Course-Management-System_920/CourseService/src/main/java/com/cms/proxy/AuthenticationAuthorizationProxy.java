package com.cms.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "AuthenticationAuthorizationService", url = "http://localhost:9098")
public interface AuthenticationAuthorizationProxy {
	 

	@GetMapping("/app/validateToken")
	public boolean isValidToken(@RequestHeader("Authorization") String authorization);
	

}
