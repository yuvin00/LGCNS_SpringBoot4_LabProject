package com.inspirecamp7.myspringboot4lab.repository;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.repository.BookDetailRepository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book_repository_test;DB_CLOSE_DELAY=-1",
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
    private EntityManager entityManager;

    private Book createBook() {
        return new Book(
                "스프링 부트 입문",
                "홍길동",
                "9788956746425",
                LocalDate.of(2025, 5, 7),
                30000
        );
    }

    // 저장 내용을 DB에 반영하고, 다음 조회는 DB에서 읽도록 합니다.
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testCreateBook() {
        Book savedBook = bookRepository.save(createBook());
        Long id = savedBook.getId();

        flushAndClear();

        Book foundBook = bookRepository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(foundBook.getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(foundBook.getAuthor()).isEqualTo("홍길동");
        assertThat(foundBook.getIsbn()).isEqualTo("9788956746425");
        assertThat(foundBook.getPublishDate())
                .isEqualTo(LocalDate.of(2025, 5, 7));
        assertThat(foundBook.getPrice()).isEqualTo(30000);
    }

    @Test
    void testFindByIsbn() {
        bookRepository.save(createBook());
        flushAndClear();

        Book foundBook = bookRepository
                .findByIsbn("9788956746425")
                .orElseThrow();

        assertThat(foundBook.getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(foundBook.getAuthor()).isEqualTo("홍길동");
    }

    @Test
    void testFindByAuthor() {
        Book firstBook = createBook();

        Book secondBook = new Book(
                "JPA 프로그래밍",
                "박둘리",
                "9788956746432",
                LocalDate.of(2025, 4, 30),
                35000
        );

        bookRepository.saveAll(List.of(firstBook, secondBook));
        flushAndClear();

        List<Book> books = bookRepository.findByAuthor("홍길동");

        assertThat(books)
                .extracting(Book::getIsbn)
                .contains("9788956746425")
                .doesNotContain("9788956746432");

        assertThat(books)
                .allMatch(book -> "홍길동".equals(book.getAuthor()));
    }

    @Test
    void testUpdateBook() {
        Book savedBook = bookRepository.save(createBook());
        Long id = savedBook.getId();
        flushAndClear();

        Book book = bookRepository.findById(id).orElseThrow();
        book.setTitle("스프링 부트 입문 개정판");
        book.setPrice(32000);

        bookRepository.save(book);
        flushAndClear();

        Book updatedBook = bookRepository.findById(id).orElseThrow();

        assertThat(updatedBook.getTitle())
                .isEqualTo("스프링 부트 입문 개정판");
        assertThat(updatedBook.getPrice()).isEqualTo(32000);
    }

    @Test
    void testDeleteBook() {
        Book savedBook = bookRepository.save(createBook());
        Long id = savedBook.getId();
        flushAndClear();

        bookRepository.deleteById(id);
        flushAndClear();

        assertThat(bookRepository.findById(id)).isEmpty();
    }

    @Autowired
    private BookDetailRepository bookDetailRepository;

    private Book createBookWithDetail() {
        Book book = createBook();

        BookDetail detail = new BookDetail();
        detail.setDescription("스프링 부트와 JPA를 배우는 책");
        detail.setLanguage("Korean");
        detail.setPageCount(400);
        detail.setPublisher("테스트출판사");
        detail.setCoverImageUrl("https://example.com/book.jpg");
        detail.setEdition("1st");

        book.setBookDetail(detail);

        return book;
    }

    @Test
    void testSaveBookWithDetail() {
        Book savedBook = bookRepository.save(createBookWithDetail());
        Long bookId = savedBook.getId();

        flushAndClear();

        Book foundBook = bookRepository
                .findByIdWithBookDetail(bookId)
                .orElseThrow();

        assertThat(foundBook.getBookDetail()).isNotNull();
        assertThat(foundBook.getBookDetail().getId()).isNotNull();

        assertThat(foundBook.getBookDetail().getDescription())
                .isEqualTo("스프링 부트와 JPA를 배우는 책");

        assertThat(foundBook.getBookDetail().getBook().getId())
                .isEqualTo(bookId);
    }

    @Test
    void testFindByIsbnWithBookDetail() {
        bookRepository.save(createBookWithDetail());
        flushAndClear();

        Book foundBook = bookRepository
                .findByIsbnWithBookDetail("9788956746425")
                .orElseThrow();

        assertThat(foundBook.getBookDetail().getPublisher())
                .isEqualTo("테스트출판사");
    }

    @Test
    void testFindDetailByBookIdAndPublisher() {
        Book savedBook = bookRepository.save(createBookWithDetail());
        Long bookId = savedBook.getId();

        flushAndClear();

        BookDetail detail = bookDetailRepository
                .findByBookId(bookId)
                .orElseThrow();

        assertThat(detail.getLanguage()).isEqualTo("Korean");

        BookDetail detailWithBook = bookDetailRepository
                .findByIdWithBook(detail.getId())
                .orElseThrow();

        assertThat(detailWithBook.getBook().getId()).isEqualTo(bookId);

        assertThat(bookDetailRepository.findByPublisher("테스트출판사"))
                .extracting(BookDetail::getId)
                .contains(detail.getId());
    }

    @Test
    void testDeleteBookAlsoDeletesDetail() {
        Book savedBook = bookRepository.save(createBookWithDetail());

        entityManager.flush();

        Long bookId = savedBook.getId();
        Long detailId = savedBook.getBookDetail().getId();

        entityManager.clear();

        Book book = bookRepository
                .findByIdWithBookDetail(bookId)
                .orElseThrow();

        bookRepository.delete(book);
        flushAndClear();

        assertThat(bookRepository.findById(bookId)).isEmpty();
        assertThat(bookDetailRepository.findById(detailId)).isEmpty();
    }
}