package page.clab.api.domain.hiring.recruitment.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import page.clab.api.domain.hiring.recruitment.domain.RecruitmentStatus;

@Repository
public interface RecruitmentRepository extends JpaRepository<RecruitmentJpaEntity, Long> {

    List<RecruitmentJpaEntity> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT r FROM RecruitmentJpaEntity r "
        + "WHERE COALESCE(r.announcementDate, r.endDate) BETWEEN :from AND :to")
    List<RecruitmentJpaEntity> findByAnnouncementDateBetween(@Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to);

    List<RecruitmentJpaEntity> findByStatus(RecruitmentStatus status);
}
