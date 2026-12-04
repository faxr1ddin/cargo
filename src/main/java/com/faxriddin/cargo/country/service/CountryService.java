package com.faxriddin.cargo.country.service;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.country.dto.CountryRequest;
import com.faxriddin.cargo.country.dto.CountryResponse;
import com.faxriddin.cargo.country.entity.Country;
import com.faxriddin.cargo.country.mapper.CountryMapper;
import com.faxriddin.cargo.country.repository.CountryRepository;
import com.faxriddin.cargo.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CountryService {

    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    @Transactional(readOnly = true)
    public List<CountryResponse> list() {
        return countryRepository.findAll(Sort.by("name")).stream().map(countryMapper::toResponse).toList();
    }

    @Transactional
    public CountryResponse create(CountryRequest request) {
        String name = request.name().trim();
        String isoCode = request.isoCode().trim();
        if (countryRepository.existsByNameIgnoreCase(name) || countryRepository.existsByIsoCode(isoCode)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Country already exists");
        }
        Country country = new Country();
        country.setName(name);
        country.setIsoCode(isoCode);

        Country saved = countryRepository.save(country);
        log.info("Country added: id={}, name={}, IsoCode={}", saved.getId(), saved.getName(), saved.getIsoCode());
        return countryMapper.toResponse(saved);
    }
}
