package com.inspirecamp7.myspringboot4lab.controller.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class BookDTO {

    // 도서 등록 요청
    @Getter
    @Setter
    public static class BookCreateRequest {

        @NotBlank(message = "제목은 필수입니다.")
        private String title;

        @NotBlank(message = "저자는 필수입니다.")
        private String author;

        @NotBlank(message = "ISBN은 필수입니다.")
        @Pattern(
                regexp = "^(?=(?:-*[0-9]){10}(?:(?:-*[0-9]){3})?-*$)[0-9]+(?:-[0-9]+)*$",
                message = "ISBN은 하이픈을 제외한 숫자가 10자리 또는 13자리여야 합니다."
        )
        private String isbn;

        @NotNull(message = "가격은 필수입니다.")
        @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
        private Integer price;

        @NotNull(message = "출판일은 필수입니다.")
        @Past(message = "출판일은 과거 날짜여야 합니다.")
        private LocalDate publishDate;

        @NotNull(message = "출판사 ID는 필수입니다.")
        @Positive(message = "출판사 ID는 양수여야 합니다.")
        private Long publisherId;

        @Valid
        private BookDetailDTO detailRequest;

        public Book toEntity() {
            return new Book(
                    getTitle(),
                    getAuthor(),
                    getIsbn(),
                    getPublishDate(),
                    getPrice()
            );
        }
    }

    // PUT 전체 수정 요청
    @Getter
    @Setter
    public static class BookUpdateRequest extends BookCreateRequest {
    }

    // 도서 상세 정보 요청
    @Getter
    @Setter
    public static class BookDetailDTO {

        private String description;
        private String language;

        @PositiveOrZero(message = "페이지 수는 0 이상이어야 합니다.")
        private Integer pageCount;

        private String publisher;
        private String coverImageUrl;
        private String edition;
    }

    // 도서 응답
    @Getter
    @Setter
    public static class BookResponse {

        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer price;
        private LocalDate publishDate;

        private PublisherDTO.SimpleResponse publisher;
        private BookDetailResponse detail;

        public static BookResponse from(Book book) {
            BookResponse response = new BookResponse();

            response.setId(book.getId());
            response.setTitle(book.getTitle());
            response.setAuthor(book.getAuthor());
            response.setIsbn(book.getIsbn());
            response.setPrice(book.getPrice());
            response.setPublishDate(book.getPublishDate());

            if (book.getPublisher() != null) {
                response.setPublisher(
                        PublisherDTO.SimpleResponse.fromEntity(
                                book.getPublisher()
                        )
                );
            }

            if (book.getBookDetail() != null) {
                response.setDetail(
                        BookDetailResponse.from(book.getBookDetail())
                );
            }

            return response;
        }
    }

    // 도서 상세 정보 응답
    @Getter
    @Setter
    public static class BookDetailResponse {

        private Long id;
        private String description;
        private String language;
        private Integer pageCount;
        private String publisher;
        private String coverImageUrl;
        private String edition;

        public static BookDetailResponse from(BookDetail detail) {
            BookDetailResponse response = new BookDetailResponse();

            response.setId(detail.getId());
            response.setDescription(detail.getDescription());
            response.setLanguage(detail.getLanguage());
            response.setPageCount(detail.getPageCount());
            response.setPublisher(detail.getPublisher());
            response.setCoverImageUrl(detail.getCoverImageUrl());
            response.setEdition(detail.getEdition());

            return response;
        }
    }

    // 출판사 응답에 포함할 간단한 도서 정보
    @Getter
    @Setter
    public static class SimpleResponse {

        private Long id;
        private String title;
        private String author;
        private String isbn;

        public static SimpleResponse fromEntity(Book book) {
            SimpleResponse response = new SimpleResponse();

            response.setId(book.getId());
            response.setTitle(book.getTitle());
            response.setAuthor(book.getAuthor());
            response.setIsbn(book.getIsbn());

            return response;
        }
    }
}