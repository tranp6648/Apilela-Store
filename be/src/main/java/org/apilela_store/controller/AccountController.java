package org.apilela_store.controller;

import lombok.RequiredArgsConstructor;
import org.apilela_store.dto.request.LoginRequest;
import org.apilela_store.dto.response.ApiResponse;
import org.apilela_store.dto.response.TokenResponse;
import org.apilela_store.entity.Account;
import org.apilela_store.service.AccountService;
import org.apilela_store.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService service;

    private AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>>login(@RequestBody LoginRequest loginDTO){
        try {
            Authentication authentication =
                    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                            loginDTO.getEmail(),
                            loginDTO.getPassword()
                    ));
            if(authentication.isAuthenticated()){
                Account account = (Account) authentication.getPrincipal();
                String accessToken = jwtService.
                        generateAccessToken(
                                        account.getEmail(),
                                        account.getId(),
                                        account.getRole().getName()
                                           );
                String refreshToken = jwtService
                        .generateRefreshToken(
                                account.getEmail(),
                                account.getId(),
                                account.getRole().getName()
                                             );
                long accessTokenExpiryAt = jwtService.getAccessExpiration();
                long refreshTokenExpiryAt = jwtService.getRefreshExpiration();
                return ResponseEntity.ok(ApiResponse.success(new TokenResponse(
                        accessToken,refreshToken,
                        accessTokenExpiryAt,
                        refreshTokenExpiryAt,account.getRole().getName()

                )));
            }else{
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Invalid email or " +
                                                                                             "password"));
            }
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("Invalid email or password"));
        }
    }
}
