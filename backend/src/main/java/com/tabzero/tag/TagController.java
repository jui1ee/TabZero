package com.tabzero.tag;

import com.tabzero.common.security.SecurityUtils;
import com.tabzero.tag.dto.TagRequest;
import com.tabzero.tag.dto.TagResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public List<TagResponse> list() {
        return tagService.list(SecurityUtils.currentUserId());
    }

    @GetMapping("/suggest")
    public List<TagResponse> suggest(@RequestParam("q") String prefix) {
        return tagService.suggest(SecurityUtils.currentUserId(), prefix);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse create(@Valid @RequestBody TagRequest request) {
        return tagService.create(SecurityUtils.currentUserId(), request.name());
    }

    @PatchMapping("/{id}")
    public TagResponse rename(@PathVariable UUID id, @Valid @RequestBody TagRequest request) {
        return tagService.rename(SecurityUtils.currentUserId(), id, request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        tagService.delete(SecurityUtils.currentUserId(), id);
    }
}
