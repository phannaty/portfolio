package com.phannaty.portfolio.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Laravel equivalent: return response()->json(['success' => true, 'message' => '...']);
 */
@Data
@Builder
public class ContactResponse {
    private boolean success;
    private String message;
}
