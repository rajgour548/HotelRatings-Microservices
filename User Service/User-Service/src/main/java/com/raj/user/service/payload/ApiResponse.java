
package com.raj.user.service.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private Instant timestamp;

    private int status;

    private boolean success;

    private String message;

    private T data;

    private String path;

    private Map<String, String> errors;
}
