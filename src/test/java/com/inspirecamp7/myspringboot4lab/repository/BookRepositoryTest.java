package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book_publisher_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findBookWithPublisherAndDetail() {
        Publisher publisher = new Publisher();
        publisher.setName("도서테스트출판사");
        publisherRepository.save(publisher);

        Book book = new Book(
                "Spring Guide",
                "Test Author",
                "9780000000003",
                LocalDate.of(2020, 1, 1),
                30000
        );

        book.setPublisher(publisher);

        BookDetail detail = new BookDetail();
        detail.setDescription("스프링 학습서");
        detail.setLanguage("Korean");
        book.setBookDetail(detail);

        bookRepository.save(book);

        Long bookId = book.getId();
        Long publisherId = publisher.getId();

        entityManager.flush();
        entityManager.clear();

        Book found = bookRepository
                .findByIdWithAllDetails(bookId)
                .orElseThrow();

        assertThat(found.getPublisher().getName())
                .isEqualTo("도서테스트출판사");

        assertThat(found.getBookDetail().getDescription())
                .isEqualTo("스프링 학습서");

        assertThat(bookRepository.countByPublisherId(publisherId))
                .isEqualTo(1L);

        assertThat(bookRepository.findByPublisherId(publisherId))
                .extracting(Book::getId)
                .containsExactly(bookId);

        assertThat(
                bookRepository.findByAuthorContainingIgnoreCase("test")
        ).extracting(Book::getId).contains(bookId);

        assertThat(
                bookRepository.findByTitleContainingIgnoreCase("spring")
        ).extracting(Book::getId).contains(bookId);
    }
}