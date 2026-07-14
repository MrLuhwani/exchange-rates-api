package dev.luhwani.exchangerateapi.exception;
/**
 * 
 * Custom exception class for handling errors related to exchange rate providers.
 */
public class RateProviderException extends RuntimeException {

    public RateProviderException(String message) {
        super(message);
    }

}
