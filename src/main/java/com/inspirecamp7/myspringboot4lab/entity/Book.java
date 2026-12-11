package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "books")
@Getter
@Setter
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String author;

    @Column(unique = true)
    private String isbn;

    private LocalDate publishDate;
    private Integer price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;

    @OneToOne(
            mappedBy = "book",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private BookDetail bookDetail;

    public Book() {
    }

    public Book(
            String title,
            String author,
            String isbn,
            LocalDate publishDate,
            Integer price) {

        setTitle(title);
        setAuthor(author);
        setIsbn(isbn);
        setPublishDate(publishDate);
        setPrice(price);
    }

    // 책과 출판사의 양방향 관계 설정
    public void setPublisher(Publisher publisher) {
        if (this.publisher == publisher) {
            return;
        }

        if (this.publisher != null) {
            this.publisher.getBooks().remove(this);
        }

        this.publisher = publisher;

        if (publisher != null
                && !publisher.getBooks().contains(this)) {
            publisher.getBooks().add(this);
        }
    }

    // 책과 상세 정보의 양방향 관계 설정
    public void setBookDetail(BookDetail bookDetail) {
        if (this.bookDetail == bookDetail) {
            return;
        }

        if (this.bookDetail != null) {
            this.bookDetail.setBook(null);
        }

        this.bookDetail = bookDetail;

        if (bookDetail != null) {
            bookDetail.setBook(this);
        }
    }
}