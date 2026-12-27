package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.model.subscriptions.SubscriptionStatus;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionJpaEntity, UUID> {

    boolean existsByPlayer_IdAndPayment_IdAndStatus(UUID playerId, UUID paymentId, SubscriptionStatus status);

    @Query("""
                select s
                from SubscriptionJpaEntity s
                join fetch s.player p
                join fetch s.payment pm
                where s.status = 'ACTIVE'
                  and p.status = 'ENABLED'
                  and pm.status = 'ACTIVE'
                  and s.startDate <= :currentDate
                  and s.nextBillingDate <= :currentDate
            """)
    List<SubscriptionJpaEntity> findAllForBilling(@Param("currentDate") LocalDate currentDate);

    @Query("""
                select s
                from SubscriptionJpaEntity s
                join fetch s.player
                join fetch s.payment
                where s.player.id = :playerId
                  and (:status is null or s.status = :status)
            """)
    Page<SubscriptionJpaEntity> findAllByPlayerId(@Param("playerId") UUID playerId,
                                                  @Param("status") @Nullable SubscriptionStatus status,
                                                  Pageable pageable);

    List<SubscriptionJpaEntity> findAllByPlayer_IdAndStatus(UUID playerId, SubscriptionStatus status);

    List<SubscriptionJpaEntity> findAllByPayment_IdAndStatus(UUID paymentId, SubscriptionStatus status);
}
