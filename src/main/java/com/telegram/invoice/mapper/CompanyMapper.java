package com.telegram.invoice.mapper;

import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.model.Company;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CompanyMapper {

    CompanyDTO toDTO(Company company);

    Company toEntity(CompanyDTO companyDTO);

    void updateEntityFromDTO(CompanyDTO companyDTO, @MappingTarget Company company);
}
