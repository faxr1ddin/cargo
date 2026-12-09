package com.faxriddin.cargo.finance.service;

import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.client.repository.ClientRepository;
import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.common.helpers.SortWhitelist;
import com.faxriddin.cargo.finance.dto.request.TopUpRequest;
import com.faxriddin.cargo.finance.dto.response.AccountResponse;
import com.faxriddin.cargo.finance.dto.response.TopUpResult;
import com.faxriddin.cargo.finance.dto.response.TransactionResponse;
import com.faxriddin.cargo.finance.entity.ClientTransaction;
import com.faxriddin.cargo.finance.entity.TransactionType;
import com.faxriddin.cargo.finance.repository.ClientTransactionRepository;
import com.faxriddin.cargo.security.ClientDataScope;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "createdAt", "amount");

    private final ClientTransactionRepository clientTransactionRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;

    @Transactional
    public TopUpResult topUp(TopUpRequest request, AppUserDetails appUserDetails) {
        String clientCode = request.clientCode().trim().toUpperCase(Locale.ROOT);
        Client found = clientRepository.findByClientCode(clientCode).orElseThrow(() -> new NotFoundException("Client", clientCode));

        Client client = clientRepository.findByIdForUpdate(found.getId()).orElseThrow(() -> new NotFoundException("Client", clientCode));
        CurrencyCode currency = client.getRoute().getCurrency();
        BigDecimal amount = request.amount().setScale(2, RoundingMode.UNNECESSARY);

        Optional<ClientTransaction> earlier = clientTransactionRepository.findByRequestId(request.requestId());
        if (earlier.isPresent()) {
            ClientTransaction tx = earlier.get();
            boolean sameRequest = tx.getClient().getId().equals(client.getId()) && tx.getType() == TransactionType.TOP_UP && tx.getAmount().compareTo(amount) == 0;
            if (!sameRequest) {
                throw new BusinessException(ErrorCode.CONFLICT, "This request id was already used for a different top-up");
            }
            return new TopUpResult(toResponse(tx, currency), false);
        }

        ClientTransaction saved = clientTransactionRepository.save(ClientTransaction.topUp(client, amount, request.requestId(), request.comment().trim(), userRepository.getReferenceById(appUserDetails.getId())));
        log.info("Top-up {} {} for client {} (request {}) by user {}", amount, currency, clientCode, request.requestId(), appUserDetails.getId());
        return new TopUpResult(toResponse(saved, currency), true);
    }

    public void charge(Client client, Shipment shipment, BigDecimal amount, String comment, AppUserDetails appUserDetails) {
        BigDecimal balance = balanceOf(client.getId());
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException("Not enough balance: the cargo costs " + amount.toPlainString() + " " + client.getRoute().getCurrency() + ", the balance is " + balance.toPlainString());
        }
        clientTransactionRepository.save(ClientTransaction.charge(client, shipment, amount, comment, userRepository.getReferenceById(appUserDetails.getId())));
    }


    public BigDecimal balanceOf(Long clientId) {
        BigDecimal sum = clientTransactionRepository.sumOf(clientId);
        return sum == null ? BigDecimal.ZERO.setScale(2) : sum;
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long clientId, AppUserDetails actor) {
        Client client = findVisibleClient(clientId, actor);
        return new AccountResponse(client.getId(), client.getClientCode(), client.getRoute().getCurrency(), balanceOf(clientId));
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> transactions(Long clientId, Pageable pageable, AppUserDetails actor) {
        SortWhitelist.check(pageable, SORTABLE_FIELDS);
        Client client = findVisibleClient(clientId, actor);
        CurrencyCode currency = client.getRoute().getCurrency();
        return PageResponse.from(clientTransactionRepository.findByClientId(clientId, pageable).map(tx -> toResponse(tx, currency)));
    }

    private Client findVisibleClient(Long clientId, AppUserDetails actor) {
        Client client = clientRepository.findById(clientId).orElseThrow(() -> new NotFoundException("Client", clientId));
        ClientDataScope.requireOwnData(actor, client.getUser().getId(), "Client", clientId);
        return client;
    }

    private TransactionResponse toResponse(ClientTransaction tx, CurrencyCode currency) {
        return new TransactionResponse(tx.getId(), tx.getType(), tx.getAmount(), currency, tx.getComment(), tx.getShipment() == null ? null : tx.getShipment().getId(), tx.getRequestId(), tx.getCreatedBy().getFullName(), tx.getCreatedAt());
    }
}
