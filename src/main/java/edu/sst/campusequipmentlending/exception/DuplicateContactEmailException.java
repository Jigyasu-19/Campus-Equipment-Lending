package edu.sst.campusequipmentlending.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateContactEmailException extends RuntimeException {

	public DuplicateContactEmailException(String email) {
		super("A lending desk profile already uses contact email: " + email);
	}
}
