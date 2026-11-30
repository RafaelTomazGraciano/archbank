package com.graciano.archbank.account;

import com.graciano.archbank.account.dto.AccountResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/account")
@Tag(name = "Account", description = "Bank account endpoints")
public class AccountController {

    private final AccountService accountService;

    @GetMapping()
    @Operation(summary = "Get authenticated user's account",
            description = "Returns the bank account data (account number, branch and balance) belonging to the currently authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account data successfully retrieved"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token"),
            @ApiResponse(responseCode = "403", description = "User does not have permission to access this resource")
    })
    public ResponseEntity<AccountResponse> getMyAccount(Authentication authentication){
        return ResponseEntity.ok(accountService.getMyAccount(authentication));
    }

}
