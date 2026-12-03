package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final BookRepository bookRepository;

    public BookRestController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // 1. 새 도서 등록
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {

        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    book.getIsbn()
            );
        }

        book.setId(null);

        Book savedBook = bookRepository.save(book);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedBook);
    }

    // 2. 모든 도서 조회
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // 3. ID로 도서 조회
    // 존재하지 않으면 Optional의 map / orElse로 404 반환
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(
            @PathVariable("id") Long id) {

        return bookRepository.findById(id)
                .map(book -> ResponseEntity.ok(book))
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. ISBN으로 도서 조회
    // 존재하지 않으면 BusinessException으로 404 처리
    @GetMapping("/isbn/{isbn}")
    public Book getBookByIsbn(
            @PathVariable("isbn") String isbn) {

        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn
                ));
    }

    // 5. 도서 정보 수정
    @PutMapping("/{id}")
    public Book updateBook(
            @PathVariable("id") Long id,
            @RequestBody Book requestBook) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ID", id
                ));

        // 다른 도서가 같은 ISBN을 사용 중인지 확인
        bookRepository.findByIsbn(requestBook.getIsbn())
                .ifPresent(existingBook -> {
                    if (!existingBook.getId().equals(id)) {
                        throw new BusinessException(
                                ErrorCode.ISBN_DUPLICATE,
                                requestBook.getIsbn()
                        );
                    }
                });

        book.setTitle(requestBook.getTitle());
        book.setAuthor(requestBook.getAuthor());
        book.setIsbn(requestBook.getIsbn());
        book.setPublishDate(requestBook.getPublishDate());
        book.setPrice(requestBook.getPrice());

        return bookRepository.save(book);
    }

    // 6. 도서 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable("id") Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ID", id
                ));

        bookRepository.delete(book);

        return ResponseEntity.noContent().build();
    }
}