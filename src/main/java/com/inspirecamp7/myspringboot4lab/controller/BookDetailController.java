package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookDetailController {

    private final BookService bookService;

    // 전체 도서 조회
    @GetMapping
    public ResponseEntity<List<BookDTO.BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    // ID로 도서 조회
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO.BookResponse> getBookById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(bookService.getBookById(id));
    }

    // ISBN으로 도서 조회
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDTO.BookResponse> getBookByIsbn(
            @PathVariable("isbn") String isbn) {

        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    // 저자로 도서 검색
    @GetMapping("/search/author")
    public ResponseEntity<List<BookDTO.BookResponse>> getBooksByAuthor(
            @RequestParam("author") String author) {

        return ResponseEntity.ok(
                bookService.getBooksByAuthor(author)
        );
    }

    // 제목으로 도서 검색
    @GetMapping("/search/title")
    public ResponseEntity<List<BookDTO.BookResponse>> getBooksByTitle(
            @RequestParam("title") String title) {

        return ResponseEntity.ok(
                bookService.getBooksByTitle(title)
        );
    }

    // 도서 등록
    @PostMapping
    public ResponseEntity<BookDTO.BookResponse> createBook(
            @Valid @RequestBody BookDTO.BookCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.createBook(request));
    }

    // 도서 전체 수정
    @PutMapping("/{id}")
    public ResponseEntity<BookDTO.BookResponse> updateBook(
            @PathVariable("id") Long id,
            @Valid @RequestBody BookDTO.BookUpdateRequest request) {

        return ResponseEntity.ok(
                bookService.updateBook(id, request)
        );
    }

    // 도서 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable("id") Long id) {

        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }
}