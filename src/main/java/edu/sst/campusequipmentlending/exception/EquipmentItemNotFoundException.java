package edu.sst.campusequipmentlending.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class EquipmentItemNotFoundException extends RuntimeException {

	public EquipmentItemNotFoundException(Long id) {
		super("Equipment item not found: " + id);
	}
}
