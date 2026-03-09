package pl.edu.pw.ee.llmresearch.domain;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    private String name;
    private String address;
    private String phone;
}
