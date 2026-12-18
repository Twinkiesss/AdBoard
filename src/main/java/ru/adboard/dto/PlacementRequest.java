package ru.adboard.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlacementRequest(
        @NotNull Long boardId,
        @Min(1) int startRow,
        @Min(1) int startCol,
        @Min(1) @Max(10) int width,
        @Min(1) @Max(10) int height,
        @Min(1) @Max(365) int days,
        @NotBlank @Size(max = 128) String title,
        @Size(max = 2000) String content,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$")
        String color,
        @Size(max = 512) String targetUrl,
        @Pattern(regexp = "^/api/uploads/images/[a-f0-9-]+\\.jpg$")
        @Size(max = 512) String imageUrl
) {
}