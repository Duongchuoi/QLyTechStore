package com.example.identity_service.service;

import com.example.identity_service.dto.request.BookRequest;
import com.example.identity_service.dto.response.BookResponse;
import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.Category;
import com.example.identity_service.exception.AppException;
import com.example.identity_service.exception.ErrorCode;
import com.example.identity_service.mapper.BookMapper;
import com.example.identity_service.respository.BookRepository;
import com.example.identity_service.respository.CategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookService {
    BookRepository bookRepository;
    CategoryRepository categoryRepository;
    BookMapper bookMapper;

    public BookResponse getBook(String bookId) {
        return bookMapper.toBookResponse(
                bookRepository.findByIdWithJoin(bookId)
                        .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND))
        );
    }


    public BookResponse updateBook(String bookId, BookRequest request) {
        log.info("Updating book with ID: {}", bookId);

        Book book = bookRepository.findByIdWithJoin(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));

        try {
            // Nếu có ảnh, xử lý và cập nhật
            String imageUrl = Optional.ofNullable(request.getImage())
                    .filter(image -> !image.isEmpty())
                    .map(image -> {
                        try {
                            return Base64.getEncoder().encodeToString(image.getBytes());
                        } catch (IOException e) {
                            throw new AppException(ErrorCode.ERROR_PROCESSING_IMAGE);
                        }
                    }).orElse(book.getImage());
            // Xử lý danh mục sách
            log.info("category request update: {}", request.getCategories());
            Set<Category> categories = request.getCategories().stream()
                    .map(name -> categoryRepository.findById(name)
                            .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND)))
                    .collect(Collectors.toSet());

            bookMapper.updateBook(book, request);
            book.setImage(imageUrl);
            book.setCategories(categories);
            book = bookRepository.save(book);
            return bookMapper.toBookResponse(book);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.BOOK_UPDATE_FAILED);
        }
    }


    public void deleteBook(String bookId) {
        Book book = bookRepository.findByIdWithJoin(bookId)
                        .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));
        book.setDeleted(true);
        bookRepository.save(book);
    }


    public BookResponse saveBook(BookRequest request) {
        try {
            // Xử lý ảnh nếu có
            String imageUrl = Optional.ofNullable(request.getImage())
                    .filter(image -> !image.isEmpty())
                    .map(image -> {
                        try {
                            return Base64.getEncoder().encodeToString(image.getBytes());
                        } catch (IOException e) {
                            throw new AppException(ErrorCode.ERROR_PROCESSING_IMAGE);
                        }
                    }).orElse(null);

            // Xử lý danh mục sách
            log.info("category request save: {}", request.getCategories());
            Set<Category> categories = request.getCategories().stream()
                    .map(name -> categoryRepository.findById(name)
                            .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND)))
                    .collect(Collectors.toSet());

            // Tạo đối tượng Book
            Book book = bookMapper.toBook(request);
            book.setImage(imageUrl);
            book.setCategories(categories);
            book = bookRepository.save(book);
            return bookMapper.toBookResponse(book);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.BOOK_ALREADY_EXISTS);
        }
    }

    public List<BookResponse> searchBooks(String searchTerm, String categoryName) {
        return bookRepository.findAllWithJoin().stream()
                .map(bookMapper::toBookResponse)
                .filter(book -> {
                    boolean matchesTitle = Optional.ofNullable(searchTerm)
                            .map(term -> book.getTitle().toLowerCase().contains(term.toLowerCase()))
                            .orElse(true);

                    boolean matchesCategory = Optional.ofNullable(categoryName)
                            .map(name -> book.getCategories().stream()
                                    .anyMatch(category -> category.getName().toLowerCase().contains(name.toLowerCase())))
                            .orElse(true);
                    return matchesTitle && matchesCategory;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getBookCountByCategory() {
        List<Object[]> results = bookRepository.findBookCountByCategory();
        Map<String, Object> categoryStats = new LinkedHashMap<>();

        for (Object[] row : results) {
            String categoryName = (String) row[0];
            Long totalBooks = (Long) row[1];

            categoryStats.put(categoryName, totalBooks);
        }

        return categoryStats;
    }

}
