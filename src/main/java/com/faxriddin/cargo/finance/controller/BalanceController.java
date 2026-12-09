package com.faxriddin.cargo.finance.controller;

import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.finance.dto.request.TopUpRequest;
import com.faxriddin.cargo.finance.dto.response.AccountResponse;
import com.faxriddin.cargo.finance.dto.response.TopUpResult;
import com.faxriddin.cargo.finance.dto.response.TransactionResponse;
import com.faxriddin.cargo.finance.service.BalanceService;
import com.faxriddin.cargo.security.user.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Balance")
public class BalanceController {

    private final BalanceService balanceService;

    @Operation(summary = "Add money to a client's balance", description = "CASHIER or SUPER_ADMIN. Pressing the button twice is safe: the same request id returns " + "the first transaction (200) and adds nothing.")
    @PostMapping("/top-ups")
    @PreAuthorize("hasAnyRole('CASHIER', 'SUPER_ADMIN')")
    public ResponseEntity<TransactionResponse> topUp(@Valid @RequestBody TopUpRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        TopUpResult result = balanceService.topUp(request, appUserDetails);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.transaction());
    }

    @Operation(summary = "Balance of a client", description = "CASHIER and SUPER_ADMIN see any client; a client sees only their own")
    @GetMapping("/clients/{id}/account")
    @PreAuthorize("hasAnyRole('CASHIER','SUPER_ADMIN','CLIENT')")
    public AccountResponse account(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return balanceService.getAccount(id, appUserDetails);
    }

    @Operation(summary = "Payment history of a client", description = "Newest first")
    @GetMapping("/clients/{id}/transactions")
    @PreAuthorize("hasAnyRole('CASHIER','SUPER_ADMIN','CLIENT')")
    public PageResponse<TransactionResponse> transactions(@PathVariable Long id, @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return balanceService.transactions(id, pageable, appUserDetails);
    }
}
