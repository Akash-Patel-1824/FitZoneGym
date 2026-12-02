package com.fitzone.fitzone.repository;

import com.fitzone.fitzone.model.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MembershipPlanRepository
        extends JpaRepository<MembershipPlan, Long> {
}