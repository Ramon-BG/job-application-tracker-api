package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.Company;
import dev.ramonbianco.jobtracker.dto.company.CompanyRequest;
import dev.ramonbianco.jobtracker.dto.company.CompanyResponse;
import dev.ramonbianco.jobtracker.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    @Transactional
    public Company findOrCreateByName(String name) {
        return companyRepository.findByNameIgnoreCase(name.trim())
                .orElseGet(() -> companyRepository.save(
                        Company.builder().name(name.trim()).build()));
    }

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Company company = companyRepository.findByNameIgnoreCase(request.name().trim())
                .orElseGet(() -> companyRepository.save(
                        Company.builder().name(request.name().trim()).website(request.website()).build()));
        return CompanyResponse.from(company);
    }

    public List<CompanyResponse> findAll() {
        return companyRepository.findAll().stream()
                .map(CompanyResponse::from)
                .toList();
    }
}
