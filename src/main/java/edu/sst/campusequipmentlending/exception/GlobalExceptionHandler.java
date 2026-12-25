package edu.sst.campusequipmentlending.exception;

import edu.sst.campusequipmentlending.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(LendingDeskProfileNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleLendingDeskProfileNotFound(
			LendingDeskProfileNotFoundException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(EquipmentItemNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleEquipmentItemNotFound(
			EquipmentItemNotFoundException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(DuplicateLendingDeskProfileEmailException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateLendingDeskProfileEmail(
			DuplicateLendingDeskProfileEmailException exception, HttpServletRequest request) {
		return error(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(
			InvalidRequestException exception, HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleBodyValidation(
			MethodArgumentNotValidException exception, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		addFieldErrors(errors, exception.getBindingResult().getFieldErrors());
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
	public ResponseEntity<ErrorResponse> handleParameterValidation(Exception exception, HttpServletRequest request) {
		if (exception instanceof HandlerMethodValidationException validation && validation.isForReturnValue()) {
			return catchAll(exception, request);
		}
		Map<String, String> errors = new LinkedHashMap<>();
		if (exception instanceof ConstraintViolationException validation) {
			for (ConstraintViolation<?> violation : validation.getConstraintViolations()) {
				String name = null;
				for (Path.Node node : violation.getPropertyPath()) {
					name = node.getName();
				}
				if (name != null) {
					errors.putIfAbsent(name, violation.getMessage());
				}
			}
		} else if (exception instanceof HandlerMethodValidationException validation) {
			for (ParameterValidationResult result : validation.getParameterValidationResults()) {
				if (result instanceof ParameterErrors fields) {
					addFieldErrors(errors, fields.getFieldErrors());
				} else {
					String name = parameterName(result.getMethodParameter());
					for (MessageSourceResolvable issue : result.getResolvableErrors()) {
						errors.putIfAbsent(name, message(issue));
					}
				}
			}
		}
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class})
	public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception exception, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		String message = "Malformed request body";
		if (exception instanceof MethodArgumentTypeMismatchException mismatch) {
			message = "Invalid parameter type";
			errors.put(mismatch.getName(), message);
		} else if (exception instanceof MissingServletRequestParameterException missing) {
			message = "Missing required parameter";
			errors.put(missing.getParameterName(), message);
		}
		return error(HttpStatus.BAD_REQUEST, message, request, errors);
	}

	@ExceptionHandler({ErrorResponseException.class, HttpRequestMethodNotSupportedException.class,
			HttpMediaTypeNotSupportedException.class, HttpMediaTypeNotAcceptableException.class,
			ServletRequestBindingException.class, NoHandlerFoundException.class, NoResourceFoundException.class})
	public ResponseEntity<ErrorResponse> handleFrameworkHttpError(Exception exception, HttpServletRequest request) {
		org.springframework.web.ErrorResponse frameworkError = (org.springframework.web.ErrorResponse) exception;
		HttpStatusCode status = frameworkError.getStatusCode();
		String message = status instanceof HttpStatus known ? known.getReasonPhrase() : "HTTP error";
		return ResponseEntity.status(status).headers(frameworkError.getHeaders())
				.body(new ErrorResponse(status.value(), message, request.getRequestURI(), Map.of()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> catchAll(Exception exception, HttpServletRequest request) {
		log.error("Unexpected error handling {} {}", request.getMethod(), request.getRequestURI(), exception);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
	}

	private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request,
			Map<String, String> errors) {
		return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
	}

	private void addFieldErrors(Map<String, String> errors, Iterable<FieldError> fields) {
		for (FieldError field : fields) {
			errors.putIfAbsent(field.getField(), message(field));
		}
	}

	private String message(MessageSourceResolvable error) {
		return error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage();
	}

	private String parameterName(MethodParameter parameter) {
		RequestParam query = parameter.getParameterAnnotation(RequestParam.class);
		if (query != null && !query.name().isEmpty()) {
			return query.name();
		}
		PathVariable path = parameter.getParameterAnnotation(PathVariable.class);
		if (path != null && !path.name().isEmpty()) {
			return path.name();
		}
		return parameter.getParameterName() == null ? "parameter" : parameter.getParameterName();
	}
}
