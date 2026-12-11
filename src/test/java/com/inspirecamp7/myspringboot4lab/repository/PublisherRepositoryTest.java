package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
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
        "spring.datasource.url=jdbc:h2:mem:publisher_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@Transactional
class PublisherRepositoryTest {

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveAndFindPublisherByName() {
        Publisher publisher = new Publisher();
        publisher.setName("테스트출판사");
        publisher.setEstablishedDate(LocalDate.of(2000, 1, 1));
        publisher.setAddress("서울");

        publisherRepository.save(publisher);

        entityManager.flush();
        entityManager.clear();

        Publisher found = publisherRepository
                .findByName("테스트출판사")
                .orElseThrow();

        assertThat(found.getAddress()).isEqualTo("서울");
        assertThat(
                publisherRepository.existsByName("테스트출판사")
        ).isTrue();
    }

    @Test
    void findPublisherWithBooks() {
        Publisher publisher = new Publisher();
        publisher.setName("관계테스트출판사");

        Book first = new Book(
                "첫 번째 책", "저자",
                "9780000000001",
                LocalDate.of(2020, 1, 1), 10000
        );

        Book second = new Book(
                "두 번째 책", "저자",
                "9780000000002",
                LocalDate.of(2021, 1, 1), 20000
        );

        publisher.addBook(first);
        publisher.addBook(second);

        publisherRepository.save(publisher);
        Long publisherId = publisher.getId();

        entityManager.flush();
        entityManager.clear();

        Publisher found = publisherRepository
                .findByIdWithBooks(publisherId)
                .orElseThrow();

        assertThat(found.getBooks()).hasSize(2);
        assertThat(found.getBooks())
                .allMatch(book ->
                        book.getPublisher().getId().equals(publisherId)
                );
    }
}