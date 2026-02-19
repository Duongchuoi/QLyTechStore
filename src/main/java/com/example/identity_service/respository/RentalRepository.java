package com.example.identity_service.respository;

import com.example.identity_service.entity.Rental;
import com.example.identity_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, String> {
    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.book WHERE r.user.id = :userId")
    List<Rental> findByUserId(String userId);

    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.book")
    List<Rental> findAllWithUsersAndBooks();

    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.book WHERE r.id = :id")
    Optional<Rental> findByIdWithUsersAndBooks(@Param("id") String id);

    @Query("SELECT c.name, b, SUM(r.quantity) AS total_rented " +
            "FROM Rental r " +
            "JOIN r.book b " +
            "JOIN b.categories c " +
            "GROUP BY c.name, b " +
            "ORDER BY c.name ASC, total_rented DESC")
    List<Object[]> findMostRentedBooksByCategory();

    List<Rental> findByReturnedFalse();
}
