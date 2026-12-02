
package tn.isitcom.devops.dto;

import jakarta.validation.constraints.NotNull;
import tn.isitcom.devops.model.TaskStatus;

public record StatusUpdateRequest(

    @NotNull(message = "Task status is required")
    TaskStatus status

) {
}
