package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthor(String author);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByTitleContainingIgnoreCase(String title);

    boolean existsByIsbn(String isbn);

    @Query("""
            select b
            from Book b
            left join fetch b.bookDetail
            where b.id = :id
            """)
    Optional<Book> findByIdWithBookDetail(@Param("id") Long id);

    @Query("""
            select b
            from Book b
            left join fetch b.bookDetail
            where b.isbn = :isbn
            """)
    Optional<Book> findByIsbnWithBookDetail(@Param("isbn") String isbn);
}