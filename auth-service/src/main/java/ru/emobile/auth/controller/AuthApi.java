package ru.emobile.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import ru.emobile.auth.dto.api.AuthTokenResponse;
import ru.emobile.auth.dto.api.EmailRequest;
import ru.emobile.auth.dto.api.VerificationCodeRequest;

interface AuthApi {

    @Operation(summary = "Request verification code for email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Code successfully requested"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    ResponseEntity<String> requestCode(EmailRequest request);

    @Operation(summary = "Verify code and get access token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token generated successfully",
                    content = @Content(schema = @Schema(implementation = AuthTokenResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Code not found"),
            @ApiResponse(responseCode = "409", description = "Invalid code")
    })
    AuthTokenResponse verifyCode(VerificationCodeRequest request);
}
