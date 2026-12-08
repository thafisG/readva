package com.readva.api.community.web;

import com.readva.api.auth.application.ReaderAccessService;
import com.readva.api.community.application.ReadingClubService;
import com.readva.api.community.application.ReadingClubView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readers/{readerId}/clubs")
public class ReadingClubController {
    private final ReaderAccessService readerAccessService;
    private final ReadingClubService service;

    public ReadingClubController(ReaderAccessService readerAccessService, ReadingClubService service) {
        this.readerAccessService = readerAccessService;
        this.service = service;
    }

    @GetMapping
    public List<ReadingClubView> list(
            @PathVariable UUID readerId, Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return service.list(readerId);
    }

    @PostMapping
    public ResponseEntity<ReadingClubView> create(
            @PathVariable UUID readerId,
            @Valid @RequestBody CreateReadingClubRequest request,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        ReadingClubView club = service.create(
                readerId,
                request.name(),
                request.bookTitle(),
                request.bookAuthor(),
                request.totalPages(),
                request.finishBy());
        return ResponseEntity.created(URI.create("/api/readers/" + readerId + "/clubs/" + club.id()))
                .body(club);
    }

    @PostMapping("/join")
    public ReadingClubView join(
            @PathVariable UUID readerId,
            @Valid @RequestBody JoinReadingClubRequest request,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return service.join(readerId, request.inviteCode());
    }

    @GetMapping("/{clubId}")
    public ReadingClubView get(
            @PathVariable UUID readerId,
            @PathVariable UUID clubId,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return service.get(readerId, clubId);
    }

    @PutMapping("/{clubId}/progress")
    public ReadingClubView updateProgress(
            @PathVariable UUID readerId,
            @PathVariable UUID clubId,
            @Valid @RequestBody UpdateClubProgressRequest request,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return service.updateProgress(readerId, clubId, request.currentPage(), request.shareProgress());
    }

    @PostMapping("/{clubId}/messages")
    public ReadingClubView postMessage(
            @PathVariable UUID readerId,
            @PathVariable UUID clubId,
            @Valid @RequestBody PostClubMessageRequest request,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return service.postMessage(readerId, clubId, request.pageNumber(), request.content());
    }

    @DeleteMapping("/{clubId}/membership")
    public ResponseEntity<Void> leave(
            @PathVariable UUID readerId,
            @PathVariable UUID clubId,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        service.leave(readerId, clubId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{clubId}")
    public ResponseEntity<Void> close(
            @PathVariable UUID readerId,
            @PathVariable UUID clubId,
            Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        service.close(readerId, clubId);
        return ResponseEntity.noContent().build();
    }
}
