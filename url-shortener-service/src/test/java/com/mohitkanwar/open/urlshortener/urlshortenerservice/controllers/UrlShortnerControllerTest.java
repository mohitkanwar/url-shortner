package com.mohitkanwar.open.urlshortener.urlshortenerservice.controllers;

import com.mohitkanwar.open.urlshortener.urlshortenerservice.dto.ShortenRequest;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.dto.ShortenResponse;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions.ExceptionCodes;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions.InvalidRequestException;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.preferences.Preferences;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.services.UrlManagementService;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.services.UrlValidationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlShortnerControllerTest {

    @Mock
    private UrlValidationService urlValidationService;
    @Mock
    private UrlManagementService urlManagementService;

    @Mock
    private Preferences preferences;

    @InjectMocks
    private UrlShortnerController urlShortnerController;


    @Test
    @DisplayName("shorten() should return 200 OK and short URL when long URL is valid")
    void shortenShouldReturnShortUrlWhenLongUrlIsValid() {
        // Arrange
        final String longUrl = "https://example.com";
        final String shortUrl = "abc123";

        when(urlValidationService.isValidUrl(longUrl)).thenReturn(true);
        when(urlManagementService.createShortUrl(longUrl)).thenReturn(shortUrl);

        ShortenRequest request = new ShortenRequest(longUrl);

        // Act
        ResponseEntity<ShortenResponse> response = urlShortnerController.shorten(request);

        // Assert
        assertNotNull(response, "ResponseEntity should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Status should be 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(shortUrl, response.getBody().shortUrl(), "Short URL should match the generated value");

        verify(urlValidationService).isValidUrl(longUrl);
        verify(urlManagementService).createShortUrl(longUrl);
    }

    @Test
    @DisplayName("shorten() should return 200 OK and existing short URL when long URL already shortened")
    void shortenShouldReturnExistingShortUrlWhenPresent() {
        // Arrange
        final String longUrl = "https://example.com";
        final String existingShortUrl = "ex123";
        when(preferences.isDuplicateUrlsAllowed()).thenReturn(false);
        when(urlValidationService.isValidUrl(longUrl)).thenReturn(true);
        when(urlManagementService.getShortUrl(longUrl)).thenReturn(Optional.of(existingShortUrl));

        ShortenRequest request = new ShortenRequest(longUrl);

        // Act
        ResponseEntity<ShortenResponse> response = urlShortnerController.shorten(request);

        // Assert
        assertNotNull(response, "ResponseEntity should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Status should be 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(longUrl, response.getBody().longUrl(), "Original URL should match the request");
        assertEquals(existingShortUrl, response.getBody().shortUrl(), "Short URL should match existing mapping");

        verify(urlValidationService).isValidUrl(longUrl);
        verify(urlManagementService).getShortUrl(longUrl);
        verify(urlManagementService, never()).createShortUrl(anyString());

    }

    @Test
    @DisplayName("shorten() should return 200 OK and new short URL when long URL already shortened, if preference allows duplicates")
    void shortenShouldReturnNewShortUrlEvenWhenPresentIfPreferenceSet() {
        // Arrange
        final String longUrl = "https://example.com";
        final String existingShortUrl = "ex123";
        String newShortUrl = "newShortUrl";
        when(preferences.isDuplicateUrlsAllowed()).thenReturn(true);
        when(urlValidationService.isValidUrl(longUrl)).thenReturn(true);
        when(urlManagementService.createShortUrl(longUrl)).thenReturn(newShortUrl);
        ShortenRequest request = new ShortenRequest(longUrl);

        // Act
        ResponseEntity<ShortenResponse> response = urlShortnerController.shorten(request);

        // Assert
        assertNotNull(response, "ResponseEntity should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Status should be 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(longUrl, response.getBody().longUrl(), "Original URL should match the request");
        assertEquals(newShortUrl, response.getBody().shortUrl(), "Short URL should match new mapping");

        verify(urlValidationService).isValidUrl(longUrl);
        verify(urlManagementService, never()).getShortUrl(longUrl);


    }

    @Test
    @DisplayName("shorten() should create and return new short URL when no existing mapping is found")
    void shortenShouldCreateNewShortUrlWhenNotPresent() {
        // Arrange
        final String longUrl = "https://another-example.com";
        final String newShortUrl = "new123";

        when(urlValidationService.isValidUrl(longUrl)).thenReturn(true);
        when(urlManagementService.getShortUrl(longUrl)).thenReturn(Optional.empty());
        when(urlManagementService.createShortUrl(longUrl)).thenReturn(newShortUrl);

        ShortenRequest request = new ShortenRequest(longUrl);

        // Act
        ResponseEntity<ShortenResponse> response = urlShortnerController.shorten(request);

        // Assert
        assertNotNull(response, "ResponseEntity should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Status should be 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(longUrl, response.getBody().longUrl(), "Original URL should match the request");
        assertEquals(newShortUrl, response.getBody().shortUrl(), "Short URL should match the newly created value");

        verify(urlValidationService).isValidUrl(longUrl);
        verify(urlManagementService).getShortUrl(longUrl);
        verify(urlManagementService).createShortUrl(longUrl);
    }

    @Test
    @DisplayName("shorten() should throw InvalidRequestException with BAD_INPUT when request body is null")
    void shortenShouldThrowInvalidRequestExceptionWhenRequestIsNull() {
        // Act
        InvalidRequestException exception = assertThrows(
                InvalidRequestException.class,
                () -> urlShortnerController.shorten(null),
                "Expected shorten() to throw InvalidRequestException when request is null"
        );

        // Assert
        // Adjust getter if your InvalidRequestException exposes the code differently
        assertEquals(ExceptionCodes.BAD_INPUT, exception.getExceptionCode(), "Exception code should be BAD_INPUT");

        verifyNoInteractions(urlValidationService, urlManagementService);
    }

    @Test
    @DisplayName("shorten() should throw InvalidRequestException with BAD_INPUT when URL is null")
    void shortenShouldThrowInvalidRequestExceptionWhenUrlIsNull() {
        // Arrange
        ShortenRequest request = new ShortenRequest(null);

        // Act
        InvalidRequestException exception = assertThrows(
                InvalidRequestException.class,
                () -> urlShortnerController.shorten(request),
                "Expected shorten() to throw InvalidRequestException when URL is null"
        );

        // Assert
        assertEquals(ExceptionCodes.BAD_INPUT, exception.getExceptionCode(), "Exception code should be BAD_INPUT");

        verifyNoInteractions(urlValidationService, urlManagementService);
    }

    @Test
    @DisplayName("shorten() should throw InvalidRequestException with BAD_INPUT when URL is blank")
    void shortenShouldThrowInvalidRequestExceptionWhenUrlIsBlank() {
        // Arrange
        ShortenRequest request = new ShortenRequest("   ");

        // Act
        InvalidRequestException exception = assertThrows(
                InvalidRequestException.class,
                () -> urlShortnerController.shorten(request),
                "Expected shorten() to throw InvalidRequestException when URL is blank"
        );

        // Assert
        assertEquals(ExceptionCodes.BAD_INPUT, exception.getExceptionCode(), "Exception code should be BAD_INPUT");

        verifyNoInteractions(urlValidationService, urlManagementService);
    }

    @Test
    @DisplayName("shorten() should throw InvalidRequestException with INVALID_URL_INPUT when URL fails validation")
    void shortenShouldThrowInvalidRequestExceptionWhenUrlIsInvalid() {
        // Arrange
        final String invalidUrl = "not-a-valid-url";
        ShortenRequest request = new ShortenRequest(invalidUrl);

        when(urlValidationService.isValidUrl(invalidUrl)).thenReturn(false);

        // Act
        InvalidRequestException exception = assertThrows(
                InvalidRequestException.class,
                () -> urlShortnerController.shorten(request),
                "Expected shorten() to throw InvalidRequestException when URL is invalid"
        );

        // Assert
        assertEquals(ExceptionCodes.INVALID_URL_INPUT, exception.getExceptionCode(),
                "Exception code should be INVALID_URL_INPUT");

        verify(urlValidationService).isValidUrl(invalidUrl);
        verifyNoInteractions(urlManagementService);
        verifyNoMoreInteractions(urlValidationService);
    }

}