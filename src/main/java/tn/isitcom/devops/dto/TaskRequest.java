
package tn.isitcom.devops.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.isitcom.devops.model.TaskPriority;

public record TaskRequest(

    @NotBlank(message = "Task title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    String title,

    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description,

    TaskPriority priority

) {
}
