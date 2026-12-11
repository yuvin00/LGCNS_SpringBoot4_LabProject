package com.inspirecamp7.myspringboot4lab.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통 오류
    RESOURCE_NOT_FOUND(
            "%s not found with %s: %s",
            HttpStatus.NOT_FOUND
    ),

    RESOURCE_DUPLICATE(
            "%s already exists with %s: %s",
            HttpStatus.CONFLICT
    ),

    RESOURCE_ALREADY_EXISTS(
            "%s already exists: %s",
            HttpStatus.CONFLICT
    ),

    // 학생 관련 오류
    STUDENT_NUMBER_DUPLICATE(
            "Student already exists with student number: %s",
            HttpStatus.CONFLICT
    ),

    // 도서 관련 오류
    ISBN_DUPLICATE(
            "Book already exists with ISBN: %s",
            HttpStatus.CONFLICT
    ),

    // 출판사 관련 오류
    PUBLISHER_NAME_DUPLICATE(
            "Publisher already exists with name: %s",
            HttpStatus.CONFLICT
    ),

    PUBLISHER_HAS_BOOKS(
            "Cannot delete publisher with id: %s. It has %s books",
            HttpStatus.CONFLICT
    );

    private final String messageTemplate;
    private final HttpStatus httpStatus;

    public String formatMessage(Object... args) {
        return String.format(messageTemplate, args);
    }
}