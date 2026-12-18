package ru.adboard.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PlacementResponse(
        Long id,
        Long boardId,
        Long userId,
        Long adId,
        String title,
        String content,
        String targetUrl,
        String imageUrl,
        int startRow,
        int startCol,
        int width,
        int height,
        String color,
        String status,
        LocalDateTime createdAt,
        List<CellPosition> cells
) {
    public record CellPosition(int rowNum, int colNum) {
    }
}