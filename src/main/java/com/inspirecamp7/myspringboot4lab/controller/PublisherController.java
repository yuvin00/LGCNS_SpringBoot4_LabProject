package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.controller.dto.PublisherDTO;
import com.inspirecamp7.myspringboot4lab.service.BookService;
import com.inspirecamp7.myspringboot4lab.service.PublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;
    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<PublisherDTO.SimpleResponse>>
    getAllPublishers() {
        return ResponseEntity.ok(
                publisherService.getAllPublishers()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response> getPublisherById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                publisherService.getPublisherById(id)
        );
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<PublisherDTO.Response> getPublisherByName(
            @PathVariable("name") String name) {

        return ResponseEntity.ok(
                publisherService.getPublisherByName(name)
        );
    }

    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookDTO.BookResponse>> getPublisherBooks(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                bookService.getBooksByPublisherId(id)
        );
    }

    @PostMapping
    public ResponseEntity<PublisherDTO.Response> createPublisher(
            @Valid @RequestBody PublisherDTO.Request request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(publisherService.createPublisher(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response> updatePublisher(
            @PathVariable("id") Long id,
            @Valid @RequestBody PublisherDTO.Request request) {

        return ResponseEntity.ok(
                publisherService.updatePublisher(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublisher(
            @PathVariable("id") Long id) {

        publisherService.deletePublisher(id);

        return ResponseEntity.noContent().build();
    }
}