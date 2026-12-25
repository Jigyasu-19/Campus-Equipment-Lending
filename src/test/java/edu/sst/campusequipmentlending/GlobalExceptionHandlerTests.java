package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTests {

	@Test
	void unexpectedFailureReturnsSafeResponse() throws Exception {
		MockMvc mvc = MockMvcBuilders.standaloneSetup(new FailingController())
				.setControllerAdvice(new GlobalExceptionHandler()).build();

		mvc.perform(get("/failure"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.status", is(500)))
				.andExpect(jsonPath("$.message", is("Internal server error")))
				.andExpect(jsonPath("$.path", is("/failure")))
				.andExpect(jsonPath("$.errors").isEmpty());
	}

	@Test
	void frameworkHttpErrorsKeepTheirStatus() throws Exception {
		MockMvc mvc = MockMvcBuilders.standaloneSetup(new FailingController())
				.setControllerAdvice(new GlobalExceptionHandler()).build();
		mvc.perform(get("/framework-error"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.status", is(429)));
	}

	@RestController
	static class FailingController {

		@GetMapping("/failure")
			void fail() {
			throw new IllegalStateException("simulated unexpected failure");
		}

		@GetMapping("/framework-error")
		void frameworkError() {
			throw new ErrorResponseException(HttpStatus.TOO_MANY_REQUESTS);
		}
	}
}
