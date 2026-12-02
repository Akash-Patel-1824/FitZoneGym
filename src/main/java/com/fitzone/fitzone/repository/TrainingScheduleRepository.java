package com.fitzone.fitzone.repository;

import com.fitzone.fitzone.model.TrainingSchedule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingScheduleRepository
        extends JpaRepository<TrainingSchedule, Long> {

    List<TrainingSchedule> findAllByOrderBySessionDateAscStartTimeAsc();

    List<TrainingSchedule> findByTrainerEmailIgnoreCaseOrderBySessionDateAscStartTimeAsc(
            String trainerEmail);

    List<TrainingSchedule> findByMemberEmailIgnoreCaseOrderBySessionDateAscStartTimeAsc(
            String memberEmail);

    long countByStatusIgnoreCase(String status);
}