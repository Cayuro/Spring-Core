package dto.request;

import jakarta.validation.constraints.NotNull;

public record ToggleActiveRequest(
        @NotNull(message = "isActive is required") 
        Boolean isActive
) {
}
