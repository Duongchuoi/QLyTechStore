package com.example.identity_service.respository;

import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.Role;
import com.example.identity_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {
    @Query("SELECT c.name, COUNT(b) AS total_books " +
            "FROM Book b " +
            "JOIN b.categories c " +
            "GROUP BY c.name " +
            "ORDER BY total_books DESC")
    List<Object[]> findBookCountByCategory();

    @Query("SELECT b FROM Book b LEFT JOIN FETCH b.categories WHERE b.id = :id")
    Optional<Book> findByIdWithJoin(@Param("id") String id);

    @Query("SELECT b FROM Book b LEFT JOIN FETCH b.categories")
    List<Book> findAllWithJoin();
}
