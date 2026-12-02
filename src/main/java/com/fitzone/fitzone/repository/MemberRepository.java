package com.fitzone.fitzone.repository;

import com.fitzone.fitzone.model.Member;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository
        extends JpaRepository<Member, Long> {

    // Find member by email
    Optional<Member> findByEmail(String email);

    // Find members assigned to a trainer
    List<Member> findByTrainerEmailIgnoreCase(
            String trainerEmail);

}