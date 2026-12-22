package com.capgemini.appointment.common.dto;

public record ApiResponse<T>(boolean success, String message, T data) {
}
