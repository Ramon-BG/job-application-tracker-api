package dev.ramonbianco.jobtracker.repository;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.domain.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long>, JpaSpecificationExecutor<JobApplication> {

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    Page<JobApplication> findAll(org.springframework.data.jpa.domain.Specification<JobApplication> spec, Pageable pageable);

    List<JobApplication> findAllByUserId(Long userId);

    @Query("select ja.status as status, count(ja) as total " +
            "from JobApplication ja where ja.user.id = :userId group by ja.status")
    List<StatusCount> countByStatusForUser(@Param("userId") Long userId);

    interface StatusCount {
        ApplicationStatus getStatus();
        Long getTotal();
    }
}
