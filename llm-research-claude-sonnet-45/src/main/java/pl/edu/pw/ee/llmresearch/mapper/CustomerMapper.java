package pl.edu.pw.ee.llmresearch.mapper;

import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.domain.Customer;
import pl.edu.pw.ee.llmresearch.dto.CustomerDto;

@Component
public class CustomerMapper {

    public Customer toEntity(final CustomerDto dto) {
        return Customer.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .build();
    }

    public CustomerDto toDto(final Customer customer) {
        return CustomerDto.builder()
                .name(customer.getName())
                .address(customer.getAddress())
                .phone(customer.getPhone())
                .build();
    }
}
