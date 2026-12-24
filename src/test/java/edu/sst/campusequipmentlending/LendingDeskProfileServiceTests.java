package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LendingDeskProfileServiceTests {

	@Test
	void translatesEmailConflictDetectedWhenSaving() {
		var repository = mock(LendingDeskProfileRepository.class);
		when(repository.findByEmailIgnoreCase("desk@example.test")).thenReturn(Optional.empty());
		var violation = new ConstraintViolationException("duplicate email", new SQLException("duplicate", "23505"),
				"ux_lending_desk_profiles_email_lower");
		when(repository.saveAndFlush(any(LendingDeskProfile.class)))
				.thenThrow(new DataIntegrityViolationException("duplicate", violation));
		var service = new LendingDeskProfileService(repository);

		assertThrows(DuplicateLendingDeskProfileEmailException.class, () -> service.create(
				new LendingDeskProfileCreateRequest("Desk", "desk@example.test", "Equipment desk", List.of())));
	}

	@Test
	void preservesUnrelatedDatabaseFailures() {
		var repository = mock(LendingDeskProfileRepository.class);
		when(repository.findByEmailIgnoreCase("desk@example.test")).thenReturn(Optional.empty());
		var failure = new DataIntegrityViolationException("other failure", new SQLException("failure", "23502"));
		when(repository.saveAndFlush(any(LendingDeskProfile.class))).thenThrow(failure);
		var service = new LendingDeskProfileService(repository);

		assertSame(failure, assertThrows(DataIntegrityViolationException.class, () -> service.create(
				new LendingDeskProfileCreateRequest("Desk", "desk@example.test", "Equipment desk", List.of()))));
	}
}
