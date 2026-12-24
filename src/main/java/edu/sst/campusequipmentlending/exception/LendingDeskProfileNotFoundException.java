package edu.sst.campusequipmentlending.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class LendingDeskProfileNotFoundException extends RuntimeException {

	public LendingDeskProfileNotFoundException(Long id) {
		super("Lending desk profile not found: " + id);
	}
}
