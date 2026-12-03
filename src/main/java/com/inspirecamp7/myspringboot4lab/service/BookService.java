package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    // 전체 도서 조회
    public List<BookDTO.BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    // ID로 도서 조회
    public BookDTO.BookResponse getBookById(Long id) {
        Book book = findBookById(id);

        return BookDTO.BookResponse.from(book);
    }

    // ISBN으로 도서 조회
    public BookDTO.BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn
                ));

        return BookDTO.BookResponse.from(book);
    }

    // 저자로 도서 검색
    public List<BookDTO.BookResponse> getBooksByAuthor(String author) {
        return bookRepository.findByAuthor(author)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    // 도서 등록
    @Transactional
    public BookDTO.BookResponse createBook(
            BookDTO.BookCreateRequest request) {

        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn()
            );
        }

        // 요청 DTO → 엔티티
        Book book = request.toEntity();

        Book savedBook = bookRepository.save(book);

        // 엔티티 → 응답 DTO
        return BookDTO.BookResponse.from(savedBook);
    }

    // 도서 수정
    @Transactional
    public BookDTO.BookResponse updateBook(
            Long id,
            BookDTO.BookUpdateRequest request) {

        Book book = findBookById(id);

        // 입력값이 있는 항목만 수정
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }

        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }

        if (request.getPublishDate() != null) {
            book.setPublishDate(request.getPublishDate());
        }

        // 트랜잭션 종료 시 JPA 변경 감지로 수정 내용 반영
        return BookDTO.BookResponse.from(book);
    }

    // 도서 삭제
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookById(id);

        bookRepository.delete(book);
    }

    // ID 조회 공통 처리
    private Book findBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ID", id
                ));
    }
}