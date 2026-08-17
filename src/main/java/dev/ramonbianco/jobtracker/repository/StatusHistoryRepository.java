package dev.ramonbianco.jobtracker.repository;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.domain.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    List<StatusHistory> findAllByJobApplicationIdOrderByChangedAtAsc(Long jobApplicationId);

    @Query("select count(distinct sh.jobApplication.id) from StatusHistory sh " +
            "where sh.jobApplication.user.id = :userId and sh.status in :statuses")
    long countDistinctApplicationsEverReaching(@Param("userId") Long userId,
                                                @Param("statuses") Collection<ApplicationStatus> statuses);
}
