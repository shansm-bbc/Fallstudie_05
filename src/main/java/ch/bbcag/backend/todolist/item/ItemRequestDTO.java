package ch.bbcag.backend.todolist.item;

import java.util.List;

public record ItemRequestDTO(
        String name,
        String description,
        Long personId,
        List<Long> tagIds,
        Boolean done
) {}
