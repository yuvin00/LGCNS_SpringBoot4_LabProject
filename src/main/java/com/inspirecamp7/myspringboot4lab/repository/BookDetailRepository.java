package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookDetailRepository
        extends JpaRepository<BookDetail, Long> {

    Optional<BookDetail> findByBookId(Long bookId);

    List<BookDetail> findByPublisher(String publisher);

    @Query("""
            select d
            from BookDetail d
            join fetch d.book
            where d.id = :id
            """)
    Optional<BookDetail> findByIdWithBook(@Param("id") Long id);
}