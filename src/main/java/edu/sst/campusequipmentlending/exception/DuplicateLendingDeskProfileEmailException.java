package edu.sst.campusequipmentlending.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateLendingDeskProfileEmailException extends RuntimeException {

	public DuplicateLendingDeskProfileEmailException(String email) {
		super("A lending desk profile already uses contact email: " + email);
	}

	public DuplicateLendingDeskProfileEmailException(String email, Throwable cause) {
		super("A lending desk profile already uses contact email: " + email, cause);
	}
}
