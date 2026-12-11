package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "publishers")
@Getter
@Setter
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    private LocalDate establishedDate;

    @Column(length = 200)
    private String address;

    @OneToMany(
            mappedBy = "publisher",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @Setter(AccessLevel.NONE)
    private List<Book> books = new ArrayList<>();

    public Publisher() {
    }

    public void addBook(Book book) {
        book.setPublisher(this);
    }

    public void removeBook(Book book) {
        if (book.getPublisher() == this) {
            book.setPublisher(null);
        }
    }
}