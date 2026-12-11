package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@Profile("lab")
@RequiredArgsConstructor
public class BookDataInitRunner implements CommandLineRunner {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Publisher oreilly = findOrCreatePublisher(
                "O'Reilly Media",
                LocalDate.of(1978, 1, 1),
                "1005 Gravenstein Highway North, Sebastopol, CA"
        );

        Publisher manning = findOrCreatePublisher(
                "Manning Publications",
                LocalDate.of(1993, 1, 1),
                "20 Baldwin Road, Shelter Island, NY"
        );

        createBookIfAbsent(
                "Effective Java",
                "Joshua Bloch",
                "978-0134685991",
                LocalDate.of(2018, 1, 6),
                38000,
                oreilly
        );

        createBookIfAbsent(
                "Spring Boot in Action",
                "Craig Walls",
                "978-1617292545",
                LocalDate.of(2016, 1, 30),
                45000,
                manning
        );
    }

    private Publisher findOrCreatePublisher(
            String name,
            LocalDate establishedDate,
            String address) {

        return publisherRepository.findByName(name)
                .orElseGet(() -> {
                    Publisher publisher = new Publisher();
                    publisher.setName(name);
                    publisher.setEstablishedDate(establishedDate);
                    publisher.setAddress(address);

                    return publisherRepository.save(publisher);
                });
    }

    private void createBookIfAbsent(
            String title,
            String author,
            String isbn,
            LocalDate publishDate,
            Integer price,
            Publisher publisher) {

        if (bookRepository.existsByIsbn(isbn)) {
            return;
        }

        Book book = new Book(
                title, author, isbn, publishDate, price
        );
        book.setPublisher(publisher);

        BookDetail detail = new BookDetail();
        detail.setDescription(title + " sample description");
        detail.setLanguage("English");
        detail.setPageCount(300);
        detail.setPublisher(publisher.getName());
        detail.setEdition("1st");
        detail.setCoverImageUrl("https://example.com/book.jpg");

        book.setBookDetail(detail);

        bookRepository.save(book);
    }
}