package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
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

    public List<BookDTO.BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    public BookDTO.BookResponse getBookById(Long id) {
        return BookDTO.BookResponse.from(findBookById(id));
    }

    public BookDTO.BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn
                ));

        return BookDTO.BookResponse.from(book);
    }

    public List<BookDTO.BookResponse> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    public List<BookDTO.BookResponse> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    @Transactional
    public BookDTO.BookResponse createBook(
            BookDTO.BookCreateRequest request) {

        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn()
            );
        }

        Book book = request.toEntity();

        if (request.getDetailRequest() != null) {
            BookDetail detail = new BookDetail();

            applyDetail(detail, request.getDetailRequest());
            book.setBookDetail(detail);
        }

        // cascade로 BookDetail도 함께 저장합니다.
        Book savedBook = bookRepository.saveAndFlush(book);

        return BookDTO.BookResponse.from(savedBook);
    }

    @Transactional
    public BookDTO.BookResponse updateBook(
            Long id,
            BookDTO.BookUpdateRequest request) {

        Book book = findBookById(id);

        // 자신의 기존 ISBN은 중복으로 처리하지 않습니다.
        if (!book.getIsbn().equals(request.getIsbn())
                && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn()
            );
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        if (request.getDetailRequest() == null) {
            book.setBookDetail(null);
        } else {
            BookDetail detail = book.getBookDetail();

            if (detail == null) {
                detail = new BookDetail();
                book.setBookDetail(detail);
            }

            applyDetail(detail, request.getDetailRequest());
        }

        // 새 상세 정보가 생긴 경우 응답에 생성된 ID도 포함합니다.
        bookRepository.flush();

        return BookDTO.BookResponse.from(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookById(id);
        bookRepository.delete(book);
    }

    private Book findBookById(Long id) {
        return bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ID", id
                ));
    }

    private void applyDetail(
            BookDetail detail,
            BookDTO.BookDetailDTO request) {

        detail.setDescription(request.getDescription());
        detail.setLanguage(request.getLanguage());
        detail.setPageCount(request.getPageCount());
        detail.setPublisher(request.getPublisher());
        detail.setCoverImageUrl(request.getCoverImageUrl());
        detail.setEdition(request.getEdition());
    }
}