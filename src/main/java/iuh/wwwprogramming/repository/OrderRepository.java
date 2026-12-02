package iuh.wwwprogramming.repository;

import iuh.wwwprogramming.entity.Order;
import iuh.wwwprogramming.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

    // =========================================================================
    // 1. NHÓM HÀM CHO ADMIN
    // =========================================================================

    @Query(
            value = """
            SELECT o FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR o.customerPhone LIKE CONCAT('%', :keyword, '%'))
              AND (:status IS NULL OR o.status = :status)
              AND (:startDateTime IS NULL OR o.createdAt >= :startDateTime)
              AND (:endDateTime IS NULL OR o.createdAt <= :endDateTime)
        """,
            countQuery = """
            SELECT COUNT(o) FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR o.customerPhone LIKE CONCAT('%', :keyword, '%'))
              AND (:status IS NULL OR o.status = :status)
              AND (:startDateTime IS NULL OR o.createdAt >= :startDateTime)
              AND (:endDateTime IS NULL OR o.createdAt <= :endDateTime)
        """
    )
    Page<Order> searchOrders(
            @Param("keyword") String keyword,
            @Param("status") OrderStatus status,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            Pageable pageable
    );

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id AND (o.isDeleted = false OR o.isDeleted IS NULL)")
    Optional<Order> findByIdWithItems(@Param("id") String id);

    Optional<Order> findByIdAndIsDeletedFalse(String id);

    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.status <> :excludedStatus
              AND o.createdAt >= :fromDate
              AND o.createdAt < :toDate
            """)
    BigDecimal sumRevenueBetween(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("excludedStatus") OrderStatus excludedStatus
    );

    @Query("""
            SELECT COUNT(o)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.status <> :excludedStatus
              AND o.createdAt >= :fromDate
              AND o.createdAt < :toDate
            """)
    long countNonCancelledOrdersBetween(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("excludedStatus") OrderStatus excludedStatus
    );

    @Query("""
            SELECT COUNT(o)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.status <> :excludedStatus
              AND UPPER(o.paymentStatus) = UPPER(:paymentStatus)
              AND o.createdAt >= :fromDate
              AND o.createdAt < :toDate
            """)
    long countOrdersBetweenByStatusNotAndPaymentStatus(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("excludedStatus") OrderStatus excludedStatus,
            @Param("paymentStatus") String paymentStatus
    );

    @Query("""
            SELECT COUNT(o), COALESCE(SUM(o.totalAmount), 0)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.status = :status
            """)
    List<Object[]> summarizeOrdersByStatus(@Param("status") OrderStatus status);

    @Query("""
            SELECT COUNT(o)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.status <> :cancelledStatus
              AND UPPER(o.paymentMethod) IN ('BANKING', 'VNPAY')
              AND UPPER(o.paymentStatus) <> 'PAID'
            """)
    long countUnpaidOnlineOrders(@Param("cancelledStatus") OrderStatus cancelledStatus);

    @Query("""
            SELECT o.status, COUNT(o)
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND o.createdAt >= :fromDate
              AND o.createdAt < :toDate
            GROUP BY o.status
            """)
    List<Object[]> countOrdersGroupedByStatusBetween(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
            SELECT o
            FROM Order o
            WHERE (o.isDeleted = false OR o.isDeleted IS NULL)
              AND (
                  o.status = iuh.wwwprogramming.entity.OrderStatus.PENDING
                  OR (
                      o.status <> iuh.wwwprogramming.entity.OrderStatus.CANCELLED
                      AND UPPER(o.paymentMethod) IN ('BANKING', 'VNPAY')
                      AND UPPER(o.paymentStatus) <> 'PAID'
                  )
              )
            ORDER BY CASE WHEN o.status = iuh.wwwprogramming.entity.OrderStatus.PENDING THEN 0 ELSE 1 END ASC,
                     o.createdAt ASC
            """)
    List<Order> findPriorityOrders(Pageable pageable);


    // =========================================================================
    // 2. NHÓM HÀM DÙNG CHUNG
    // =========================================================================

    @Query("SELECT o FROM Order o WHERE o.orderCode = :orderCode AND (o.isDeleted = false OR o.isDeleted IS NULL)")
    Optional<Order> findByOrderCode(@Param("orderCode") String orderCode);

    Optional<Order> findByOrderCodeAndIsDeletedFalse(String orderCode);

    long countByCreatedAtBetweenAndStatusNot(LocalDateTime start, LocalDateTime end, OrderStatus excludedStatus);

    boolean existsByOrderCode(String orderCode);

    boolean existsByOrderCodeAndIsDeletedFalse(String orderCode);


    // =========================================================================
    // 3. NHÓM HÀM CHO CUSTOMER / CHECKOUT / AUTH
    // =========================================================================

    @Query("SELECT DISTINCT o FROM Order o " +
            "LEFT JOIN FETCH o.user u " +
            "LEFT JOIN FETCH o.items i " +
            "WHERE o.orderCode = :orderCode AND (o.isDeleted = false OR o.isDeleted IS NULL)")
    Optional<Order> findWithDetailsByOrderCode(@Param("orderCode") String orderCode);

    @Query("SELECT o FROM Order o WHERE o.user.email = :email AND (o.isDeleted = false OR o.isDeleted IS NULL) ORDER BY o.createdAt DESC")
    List<Order> findByUserEmailOrderByCreatedAtDesc(@Param("email") String email);

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.orderCode = :orderCode
              AND o.user.email = :email
              AND (o.isDeleted = false OR o.isDeleted IS NULL)
            """)
    Optional<Order> findWithDetailsByOrderCodeAndUserEmail(
            @Param("orderCode") String orderCode,
            @Param("email") String email
    );

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.status = iuh.wwwprogramming.entity.OrderStatus.PENDING
              AND UPPER(o.paymentMethod) = 'BANKING'
              AND UPPER(o.paymentStatus) = 'UNPAID'
              AND o.createdAt <= :expiredBefore
              AND (o.isDeleted = false OR o.isDeleted IS NULL)
            """)
    List<Order> findExpiredUnpaidBankingOrders(@Param("expiredBefore") LocalDateTime expiredBefore);

    @Query("""
            SELECT COUNT(o)
            FROM Order o
            WHERE o.user.email = :email
              AND o.status = iuh.wwwprogramming.entity.OrderStatus.PENDING
              AND UPPER(o.paymentMethod) = 'BANKING'
              AND UPPER(o.paymentStatus) = 'UNPAID'
              AND o.createdAt > :createdAfter
              AND (o.isDeleted = false OR o.isDeleted IS NULL)
            """)
    long countUnpaidQrOrdersByUserEmail(
            @Param("email") String email,
            @Param("createdAfter") LocalDateTime createdAfter
    );

    // TỪ NHÁNH AUTH-LOGIN: Kiểm tra User có đơn hàng không để xử lý ràng buộc khi xóa tài khoản
    boolean existsByUserId(String userId);

    boolean existsByUserIdAndIsDeletedFalse(String userId);
}
