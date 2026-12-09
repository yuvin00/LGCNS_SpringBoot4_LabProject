package com.inspirecamp7.myspringboot4lab.controller.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class BookDTO {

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

    // PUT 전체 수정도 등록과 동일한 필수 입력값을 사용합니다.
    @Getter
    @Setter
    public static class BookUpdateRequest extends BookCreateRequest {
    }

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

    @Getter
    @Setter
    public static class BookResponse {

        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer price;
        private LocalDate publishDate;
        private BookDetailResponse detail;

        public static BookResponse from(Book book) {
            BookResponse response = new BookResponse();

            response.setId(book.getId());
            response.setTitle(book.getTitle());
            response.setAuthor(book.getAuthor());
            response.setIsbn(book.getIsbn());
            response.setPrice(book.getPrice());
            response.setPublishDate(book.getPublishDate());

            if (book.getBookDetail() != null) {
                response.setDetail(
                        BookDetailResponse.from(book.getBookDetail())
                );
            }

            return response;
        }
    }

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
}