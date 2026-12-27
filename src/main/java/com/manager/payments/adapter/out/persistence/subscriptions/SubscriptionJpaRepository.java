package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.adapter.out.persistence.payments.PaymentJpaEntity;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
                select pm
                from PaymentJpaEntity pm
                where exists (
                    select 1
                    from SubscriptionJpaEntity s
                    where s.payment = pm
                      and s.player.id = :playerId
                      and s.status != 'CANCELLED'
                )
            """)
    Page<PaymentJpaEntity> findAllPaymentsByPlayerId(@Param("playerId") UUID playerId, Pageable pageable);

    Optional<SubscriptionJpaEntity> findByPlayer_IdAndPayment_IdAndStatus(UUID playerId, UUID paymentId,
                                                                         SubscriptionStatus status);

    List<SubscriptionJpaEntity> findAllByPlayer_IdAndStatus(UUID playerId, SubscriptionStatus status);

    List<SubscriptionJpaEntity> findAllByPayment_IdAndStatus(UUID paymentId, SubscriptionStatus status);
}
