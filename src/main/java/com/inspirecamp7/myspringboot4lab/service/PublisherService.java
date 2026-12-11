package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.PublisherDTO;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    public List<PublisherDTO.SimpleResponse> getAllPublishers() {
        return publisherRepository.findAll()
                .stream()
                .map(publisher ->
                        PublisherDTO.SimpleResponse.fromEntityWithCount(
                                publisher,
                                bookRepository.countByPublisherId(
                                        publisher.getId()
                                )
                        ))
                .toList();
    }

    public PublisherDTO.Response getPublisherById(Long id) {
        return PublisherDTO.Response.fromEntity(findPublisher(id));
    }

    public PublisherDTO.Response getPublisherByName(String name) {
        Publisher publisher = publisherRepository.findByName(name)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Publisher", "name", name
                ));

        return PublisherDTO.Response.fromEntity(publisher);
    }

    @Transactional
    public PublisherDTO.Response createPublisher(
            PublisherDTO.Request request) {

        if (publisherRepository.existsByName(request.getName())) {
            throw new BusinessException(
                    ErrorCode.PUBLISHER_NAME_DUPLICATE,
                    request.getName()
            );
        }

        Publisher publisher = new Publisher();
        applyRequest(publisher, request);

        publisherRepository.saveAndFlush(publisher);

        return PublisherDTO.Response.fromEntity(publisher);
    }

    @Transactional
    public PublisherDTO.Response updatePublisher(
            Long id,
            PublisherDTO.Request request) {

        Publisher publisher = findPublisher(id);

        if (!publisher.getName().equals(request.getName())
                && publisherRepository.existsByName(request.getName())) {
            throw new BusinessException(
                    ErrorCode.PUBLISHER_NAME_DUPLICATE,
                    request.getName()
            );
        }

        applyRequest(publisher, request);

        return PublisherDTO.Response.fromEntity(publisher);
    }

    @Transactional
    public void deletePublisher(Long id) {
        Publisher publisher = findPublisher(id);

        Long bookCount = bookRepository.countByPublisherId(id);

        if (bookCount > 0) {
            throw new BusinessException(
                    ErrorCode.PUBLISHER_HAS_BOOKS,
                    id,
                    bookCount
            );
        }

        publisherRepository.delete(publisher);
    }

    private Publisher findPublisher(Long id) {
        return publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Publisher", "ID", id
                ));
    }

    private void applyRequest(
            Publisher publisher,
            PublisherDTO.Request request) {

        publisher.setName(request.getName());
        publisher.setEstablishedDate(request.getEstablishedDate());
        publisher.setAddress(request.getAddress());
    }
}