package co.udes.microinternships.shared.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateRoleRequest {

    @NotBlank
    @Size(max = 60)
    private String name;

    @Size(max = 255)
    private String description;
}
