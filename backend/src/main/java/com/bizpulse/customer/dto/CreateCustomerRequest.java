
package com.bizpulse.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(

        @NotBlank @Size(max = 150) String name,

        @Size(max = 120) String surname,

        @Email @Size(max = 255) String email,

        @Size(max = 30) String phone,

        @Size(max = 255) String address,

        @Size(max = 30) String taxId,

        String notes

) {
}
