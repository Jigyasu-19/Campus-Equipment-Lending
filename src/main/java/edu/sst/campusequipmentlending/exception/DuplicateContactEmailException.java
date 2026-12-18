package edu.sst.campusequipmentlending.exception;

public class DuplicateContactEmailException extends RuntimeException {

	public DuplicateContactEmailException(String email) {
		super("A lending desk profile already uses contact email: " + email);
	}
}
