package dev.ramonbianco.jobtracker.dto.company;

import dev.ramonbianco.jobtracker.domain.Company;

public record CompanyResponse(
        Long id,
        String name,
        String website
) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(company.getId(), company.getName(), company.getWebsite());
    }
}
