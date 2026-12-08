package com.faxriddin.cargo.client.service;

import com.faxriddin.cargo.client.dto.response.ClientRegistrationResponse;
import com.faxriddin.cargo.client.dto.response.ClientResponse;
import com.faxriddin.cargo.client.dto.request.RegisterClientRequest;
import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.client.mapper.ClientMapper;
import com.faxriddin.cargo.client.repository.ClientRepository;
import com.faxriddin.cargo.common.helpers.PhoneNumbers;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.common.helpers.SortWhitelist;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.route.repository.RouteRepository;
import com.faxriddin.cargo.security.TemporaryPasswordGenerator;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.entity.User;
import com.faxriddin.cargo.user.repository.UserRepository;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientService {

    private final ClientRepository clientRepository;
    private final RouteRepository routeRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final PasswordEncoder passwordEncoder;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;
    private final UserRepository userRepository;
    private final ClientMapper clientMapper;

    @Transactional
    public ClientRegistrationResponse register(RegisterClientRequest request, AppUserDetails appUserDetails) {
        Route route = routeRepository.findById(request.routeId()).orElseThrow(() -> new NotFoundException("Route", request.routeId()));
        if (!route.isActive()) {
            throw new BusinessException("Route is inactive!");
        }
        warehouseAccessService.requireAccess(appUserDetails, route.getFromWarehouse().getId());

        String phone = PhoneNumbers.normalize(request.phoneNumber());
        String clientCode = "C-" + clientRepository.nextClientNumber();
        String username = clientCode.toLowerCase(Locale.ROOT);
        String temporaryPassword = temporaryPasswordGenerator.generate();

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.CLIENT);
        userRepository.save(user);

        Client client = new Client();
        client.setUser(user);
        client.setClientCode(clientCode);
        client.setPhone(phone);
        client.setRoute(route);
        client.setCreatedBy(userRepository.getReferenceById(appUserDetails.getId()));
        clientRepository.save(client);

        log.info("Client {} registered by user {}", clientCode, appUserDetails.getId());
        return new ClientRegistrationResponse(clientMapper.toResponse(client), username, temporaryPassword);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClientResponse> list(Pageable pageable) {
        SortWhitelist.check(pageable, Set.of("id", "clientCode", "phone", "createdAt"));
        return PageResponse.from(clientRepository.findAll(pageable).map(clientMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ClientResponse getByCode(String code) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        return clientRepository.findByClientCode(normalized).map(clientMapper::toResponse).orElseThrow(() -> new NotFoundException("Client", normalized));
    }


    @Transactional(readOnly = true)
    public ClientResponse getById(Long id, AppUserDetails appUserDetails) {
        Client client = clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Client", id));
        if (appUserDetails.getRole() == Role.CLIENT && !client.getUser().getId().equals(appUserDetails.getId())) {
            throw new NotFoundException("Client", id);
        }
        return clientMapper.toResponse(client);
    }

    @Transactional(readOnly = true)
    public ClientResponse getOwn(AppUserDetails appUserDetails) {
        return clientRepository.findByUserId(appUserDetails.getId()).map(clientMapper::toResponse).orElseThrow(() -> new NotFoundException("Client profile", appUserDetails.getId()));
    }
}