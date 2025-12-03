package ClinicCareApplication.ClinicCareApplication.global;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}