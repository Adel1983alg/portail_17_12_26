package dz.ba.portail.service;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import dz.ba.portail.model.DeclarationRequest;
import dz.ba.portail.model.DeclarationResponse;

@Service
public class DeclarationService {

	private final RestTemplate restTemplate;
	
	public DeclarationService(RestTemplateBuilder builder ) {
		this.restTemplate=builder.build();
	}
	
	
	public DeclarationResponse makeDeclarationRequest(DeclarationRequest request,String apiEndPoint) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<DeclarationRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<DeclarationResponse> responseEntity = restTemplate.exchange(
                    apiEndPoint,
                    HttpMethod.POST,
                    entity,
                    DeclarationResponse.class);

            // Check if the HTTP status code is in the 2xx range
            HttpStatus statusCode = responseEntity.getStatusCode();
            if (statusCode.is2xxSuccessful()) {
                System.err.println("status 2xx");
            	// Parse the response body
                DeclarationResponse response = responseEntity.getBody();

                // Check the 'success' field in the DeclarationResponse
                if (response.isSuccess()) {
                    // API call was successful
                	System.err.println("response succec field");
                	
                    return response;
                } else {
                    // Handle unexpected success response
                    // e.g., log the unexpected response, throw an exception, etc.
                    return null;
                }
            } else {
                // Handle unexpected HTTP status code
                // e.g., log the unexpected status code, throw an exception, etc.
                return null;
            }
        } catch ( HttpClientErrorException | HttpServerErrorException e) {
            // Handle specific client and server errors
            // e.g., log error, display error message to user, etc.
            return null;
        } catch (Exception e) {
            // Handle other exceptions
            // e.g., network errors, unexpected errors, etc.
            return null;
        }
    }

}
