package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.controller.dto.PublisherDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final PublisherRepository publisherRepository;

    // 전체 도서 조회: 출판사별 도서 수 포함
    public List<BookDTO.BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(book -> {
                    BookDTO.BookResponse response =
                            BookDTO.BookResponse.from(book);

                    if (book.getPublisher() != null) {
                        Long bookCount =
                                bookRepository.countByPublisherId(
                                        book.getPublisher().getId()
                                );

                        response.setPublisher(
                                PublisherDTO.SimpleResponse
                                        .fromEntityWithCount(
                                                book.getPublisher(),
                                                bookCount
                                        )
                        );
                    }

                    return response;
                })
                .toList();
    }

    // ID로 도서 조회: 출판사와 상세 정보 포함
    public BookDTO.BookResponse getBookById(Long id) {
        return BookDTO.BookResponse.from(findBookById(id));
    }

    // ISBN으로 도서 조회
    public BookDTO.BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn
                ));

        return BookDTO.BookResponse.from(book);
    }

    // 저자 부분 검색
    public List<BookDTO.BookResponse> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    // 제목 부분 검색
    public List<BookDTO.BookResponse> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    // 출판사별 도서 조회
    public List<BookDTO.BookResponse> getBooksByPublisherId(
            Long publisherId) {

        findPublisherById(publisherId);

        return bookRepository.findByPublisherId(publisherId)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    // 도서 등록
    @Transactional
    public BookDTO.BookResponse createBook(
            BookDTO.BookCreateRequest request) {

        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    request.getIsbn()
            );
        }

        Publisher publisher =
                findPublisherById(request.getPublisherId());

        Book book = request.toEntity();
        book.setPublisher(publisher);

        if (request.getDetailRequest() != null) {
            BookDetail detail = new BookDetail();

            applyDetail(detail, request.getDetailRequest());
            book.setBookDetail(detail);
        }

        Book savedBook = bookRepository.saveAndFlush(book);

        return BookDTO.BookResponse.from(savedBook);
    }

    // 도서 전체 수정
    @Transactional
    public BookDTO.BookResponse updateBook(
            Long id,
            BookDTO.BookUpdateRequest request) {

        Book book = findBookById(id);

        Publisher publisher =
                findPublisherById(request.getPublisherId());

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
        book.setPublisher(publisher);

        // 전체 수정이므로 상세 정보가 없으면 기존 상세 정보를 제거합니다.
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

        bookRepository.flush();

        return BookDTO.BookResponse.from(book);
    }

    // 도서 삭제: 상세 정보도 cascade로 삭제
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookById(id);

        // 출판사의 메모리상 도서 목록에서도 연결을 해제합니다.
        book.setPublisher(null);
        bookRepository.delete(book);
    }

    // 도서 공통 조회
    private Book findBookById(Long id) {
        return bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ID", id
                ));
    }

    // 출판사 존재 여부 검증
    private Publisher findPublisherById(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Publisher", "ID", id
                ));
    }

    // 상세 정보 입력값 적용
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