package ru.practicum.shareit.booking.dao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.booking.enums.BookingStatus;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.item.model.Item;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByBooker_IdOrderByStartDesc(Long userId);

    List<Booking> findAllByBooker_IdAndStatusOrderByStartDesc(Long userId, BookingStatus status);

    List<Booking> findAllByItemInOrderByStartDesc(List<Item> items);

    List<Booking> findAllByItemInAndStatusOrderByStartDesc(List<Item> items, BookingStatus status);

    boolean existsByBooker_IdAndItem_IdAndStatusAndEndBefore(
            Long bookerId, Long itemId, BookingStatus status, LocalDateTime now
    );

    List<Booking> findAllByItem(Item item);

    @Query("select b from Booking b " +
            "where b.booker.id = :userId and b.end < :now " +
            "order by b.start desc")
    List<Booking> findPastByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.booker.id = :userId and :now between b.start and b.end " +
            "order by b.start desc")
    List<Booking> findCurrentByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.booker.id = :userId and b.start > :now " +
            "order by b.start desc")
    List<Booking> findFutureByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.item in :items and b.end < :now " +
            "order by b.start desc")
    List<Booking> findPastByItem(
            @Param("items") List<Item> items,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.item in :items and :now between b.start and b.end " +
            "order by b.start desc")
    List<Booking> findCurrentByItem(
            @Param("items") List<Item> items,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.item in :items and b.start > :now " +
            "order by b.start desc")
    List<Booking> findFutureByItem(
            @Param("items") List<Item> items,
            @Param("now") LocalDateTime now
    );

    @Query("select b from Booking b " +
            "where b.item.id = :itemId and b.status = 'APPROVED' and b.end < :now " +
            "order by b.end desc")
    List<Booking> findLastBookingByItem(
            @Param("itemId") Long itemId,
            @Param("now") LocalDateTime now,
            Pageable pageAble
    );

    @Query("select b from Booking b " +
            "where b.item.id = :itemId and b.status = 'APPROVED' and b.start > :now " +
            "order by b.start asc")
    List<Booking> findNextBookingByItem(@Param("itemId") Long itemId,
                                  @Param("now") LocalDateTime now,
                                  Pageable pageable);
}
