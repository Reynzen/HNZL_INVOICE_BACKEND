package com.telegram.invoice.mapper;

import com.telegram.invoice.dto.InvoiceDTO;
import com.telegram.invoice.model.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        uses = {InvoiceItemMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InvoiceMapper {

    @Mapping(target = "company", ignore = true)
    Invoice toEntity(InvoiceDTO invoiceDTO);

    InvoiceDTO toDTO(Invoice invoice);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "invoiceNumber", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDTO(InvoiceDTO invoiceDTO, @MappingTarget Invoice invoice);
}
