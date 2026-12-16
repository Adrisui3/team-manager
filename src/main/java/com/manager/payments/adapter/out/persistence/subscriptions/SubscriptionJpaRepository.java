package com.manager.payments.adapter.out.persistence.subscriptions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionJpaEntity, UUID> {

    boolean existsByPlayer_IdAndPayment_Id(UUID playerId, UUID paymentId);

    void deleteByPlayer_IdAndPayment_Id(UUID playerId, UUID paymentId);

    @Query("""
                select a
                from SubscriptionJpaEntity a
                where a.player.status = 'ENABLED'
                  and a.payment.status = 'ACTIVE'
                  and (
                        :currentDate between a.payment.startDate and a.payment.endDate
                        or a.payment.periodicity = 'ONCE'
                      )
            """)
    List<SubscriptionJpaEntity> findAllForBilling(@Param("currentDate") LocalDate currentDate);

    Page<SubscriptionJpaEntity> findAllByPlayer_Id(UUID playerId, Pageable pageable);
}
